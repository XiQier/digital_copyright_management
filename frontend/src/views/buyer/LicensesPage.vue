<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, CopyDocument, Download, Link, Key } from '@element-plus/icons-vue'
import { tradeApi } from '@/api'
import type { LicenseToken, Order } from '@/api/types'

const router = useRouter()
const licenses = ref<LicenseToken[]>([])
// 订单详情缓存：key 为 orderId 字符串
const orderMap = ref<Record<string, Order>>({})
const loading = ref(false)
const copied = ref<string | null>(null)

onMounted(async () => {
  await loadLicenses()
})

const loadLicenses = async () => {
  loading.value = true
  try {
    const response = await tradeApi.getMyLicenses({ page: 1, pageSize: 100 })
    const list = response.records || response.list || []
    licenses.value = list

    // 加载每个授权对应的订单详情，用于展示订单中的作品列表
    const orderIds = Array.from(new Set(list.map(lic => String(lic.orderId))))
    if (orderIds.length) {
      const results = await Promise.all(
        orderIds.map(async id => {
          try {
            const order = await tradeApi.getOrderById(id)
            return { id, order }
          } catch {
            return { id, order: undefined as unknown as Order }
          }
        })
      )
      const map: Record<string, Order> = {}
      results.forEach(r => {
        if (r.order) {
          map[r.id] = r.order
        }
      })
      orderMap.value = map
    }
  } catch (err: any) {
    ElMessage.error(err.message || '加载授权列表失败')
  } finally {
    loading.value = false
  }
}

const handleCopy = async (text: string, id: string) => {
  try {
    await navigator.clipboard.writeText(text)
    copied.value = id
    ElMessage.success('已复制')
    setTimeout(() => (copied.value = null), 2000)
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

const getScopeLabel = (scope?: string) => {
  if (!scope) return '个人非商业'
  return scope === 'SELF' ? '个人非商业' : scope
}

// 获取授权对应订单的作品列表
const getOrderItems = (lic: LicenseToken) => {
  const order = orderMap.value[String(lic.orderId)]
  return order?.items || []
}

// 获取订单时间（用于作品行下的小字时间）
const getOrderTime = (lic: LicenseToken) => {
  const order = orderMap.value[String(lic.orderId)]
  return order?.createdAt || lic.issuedAt || lic.createdAt || ''
}

const getLicenseTitle = (lic: LicenseToken) => {
  const firstOrderItem = getOrderItems(lic)[0]
  return (
    lic.workTitle ||
    firstOrderItem?.workTitle ||
    firstOrderItem?.work?.title ||
    '浣滃搧鎺堟潈'
  )
}

const handleDownload = (lic: LicenseToken) => {
  // 优先使用后端返回的 tokenJwt，如果没有则不给下载
  const tokenJwt = lic.tokenJwt
  const tokenHash = lic.tokenHashSha256 || lic.tokenHash

  if (!tokenJwt || !tokenHash) {
    ElMessage.warning('当前令牌缺少必要信息，无法下载文件')
    return
  }

  try {
    // 组装令牌文件内容（JSON），便于后续集成到其他系统
    const payload = {
      id: lic.id,
      orderId: lic.orderId,
      workId: lic.workId,
      workTitle: getLicenseTitle(lic),
      scope: lic.scope,
      status: lic.status,
      issuedAt: lic.issuedAt || lic.createdAt,
      expiresAt: lic.expiresAt ?? null,
      tokenHashSha256: tokenHash,
      tokenJwt
    }

    const content = JSON.stringify(payload, null, 2)
    const blob = new Blob([content], { type: 'application/json;charset=utf-8' })
    const url = window.URL.createObjectURL(blob)

    const a = document.createElement('a')
    // 文件名中带上作品名和令牌ID，便于识别
    const safeTitle = (lic.workTitle || 'license').replace(/[\\\/:*?"<>|]/g, '_')
    a.href = url
    a.download = `${safeTitle}-token-${lic.id}.json`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    console.error('下载令牌文件失败', e)
    ElMessage.error('下载令牌文件失败，请稍后重试')
  }
}

const goContract = (contractId?: string | null) => {
  if (!contractId) {
    ElMessage.info('暂无对应合同')
    return
  }
  router.push(`/contracts/${contractId}`)
}

const licenseRows = computed(() => {
  return licenses.value
})
</script>

<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">我的授权</h1>
      <p class="page-subtitle">已购买的数字版权授权令牌</p>
    </div>

    <el-empty v-if="licenseRows.length === 0" description="暂无授权记录">
      <template #image>
        <el-icon size="40" color="#dcdfe6"><Key /></el-icon>
      </template>
    </el-empty>

    <div v-else class="space-y-4">
      <el-card v-for="lic in licenseRows" :key="lic.id" shadow="never" class="license-card">
        <div class="top">
          <div>
            <h3 class="work-title">{{ getLicenseTitle(lic) }}</h3>
            <div class="meta meta-strong">
              <span>订单：{{ lic.orderId || 'N/A' }}</span>
              <span class="dot">·</span>
              <span>范围：{{ getScopeLabel(lic.scope) }}</span>
            </div>
          </div>
          <el-tag type="success" size="small">生效中</el-tag>
        </div>

        <!-- 订单中的作品列表 -->
        <div v-if="getOrderItems(lic).length" class="order-works mb-3">
          <div
            v-for="item in getOrderItems(lic)"
            :key="item.id || item.orderItemId || item.workId"
            class="work-row"
          >
            <div class="work-info">
              <el-image
                :src="item.thumbnail || item.fileUrl"
                class="work-thumb"
                fit="cover"
              />
              <div class="work-text">
                <p class="work-title-row">{{ item.workTitle || '作品' }}</p>
                <p class="work-date">{{ getOrderTime(lic) }}</p>
              </div>
            </div>
            <div class="work-meta">
              <span class="work-type">{{ item.workType || '' }}</span>
              <span class="work-price">¥{{ (item.price || 0).toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <el-row :gutter="12" class="mb-3">
          <el-col :xs="12" :sm="6">
            <div class="pill">
              <div class="pill-label">授权开始</div>
              <div class="pill-val">{{ lic.issuedAt || lic.createdAt || 'N/A' }}</div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="pill">
              <div class="pill-label">授权到期</div>
              <div class="pill-val">{{ lic.expiresAt || '永久' }}</div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="pill">
              <div class="pill-label">获取时间</div>
              <div class="pill-val">
                {{ lic.issuedAt ? (typeof lic.issuedAt === 'string' ? lic.issuedAt.split('T')[0] : lic.issuedAt) : 'N/A' }}
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="pill">
              <div class="pill-label">令牌ID</div>
              <div class="pill-val monospace truncate">{{ lic.id }}</div>
            </div>
          </el-col>
        </el-row>

        <div class="token-box">
          <div class="token-title">
            <el-icon><Key /></el-icon>
            授权令牌哈希 (tokenHash)
          </div>
          <div class="token-row">
            <code class="token monospace truncate">{{ lic.tokenHashSha256 || lic.tokenHash || 'N/A' }}</code>
            <el-button
              link
              type="primary"
              size="small"
              @click="handleCopy(lic.tokenHashSha256 || lic.tokenHash || '', String(lic.id))"
            >
              <el-icon v-if="copied === String(lic.id)" color="var(--el-color-success)"><Check /></el-icon>
              <el-icon v-else><CopyDocument /></el-icon>
              复制
            </el-button>
          </div>
        </div>

        <div class="actions">
          <el-button @click="handleDownload(lic)">
            <el-icon><Download /></el-icon>
            下载令牌文件
          </el-button>
          <el-button @click="goContract(lic.contractId ? String(lic.contractId) : null)">
            <el-icon><Link /></el-icon>
            查看对应合同
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0 0 4px 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }

.license-card {
  border-radius: 12px;
}

.license-card :deep(.el-card__body) {
  padding: 16px;
}

.top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.work-title {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 600;
}

.meta-strong {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.meta {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.dot { opacity: 0.7; }

.pill {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 10px 12px;
}

.pill-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 4px;
}

.pill-val {
  font-size: 13px;
  color: var(--el-text-color-primary);
}

.order-works {
  margin-top: 8px;
}

.work-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  margin-top: 4px;
}

.work-info {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.work-thumb {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  flex-shrink: 0;
}

.work-text {
  min-width: 0;
}

.work-title-row {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.work-date {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.work-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
}

.work-type {
  color: var(--el-text-color-secondary);
}

.work-price {
  color: var(--el-color-primary);
  font-weight: 600;
}

.token-box {
  background: var(--el-color-primary-light-9);
  border: 1px solid var(--el-color-primary-light-8);
  border-radius: 10px;
  padding: 12px;
  margin-bottom: 14px;
}

.token-title {
  font-size: 12px;
  color: var(--el-color-primary);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
}

.token-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.token {
  flex: 1;
  font-size: 13px;
  color: var(--el-color-primary-dark-2);
  background: rgba(255, 255, 255, 0.7);
  padding: 6px 8px;
  border-radius: 6px;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.space-y-4 > * + * {
  margin-top: 16px;
}
</style>
