<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">我的作品</h1>
        <el-button type="primary" :icon="Plus" @click="$router.push('/creator/works/new')">
          上传作品
        </el-button>
      </div>
    </div>

    <!-- 统计数据 -->
    <el-row :gutter="16" class="mb-6">
      <el-col v-for="(s, i) in stats" :key="i" :xs="12" :sm="6">
        <div :class="['stat-card', s.bgClass]">
          <p class="stat-label">{{ s.label }}</p>
          <p :class="['stat-value', s.colorClass]">{{ s.value }}</p>
        </div>
      </el-col>
    </el-row>

    <!-- 作品列表（包含我创作的作品 + 我购买的作品） -->
    <el-card shadow="never">
      <el-table :data="works" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="作品ID" width="120" />
        <el-table-column label="作品" min-width="200">
          <template #default="{ row }">
            <div class="work-info">
              <el-image :src="row.thumbnail" class="work-thumb" fit="cover" />
              <div class="work-text">
                <p class="work-title">{{ row.title }}</p>
                <p class="work-date">{{ row.createdAt }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeTag(row.type)">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getAuditTag(row.auditStatus)">
              {{ getAuditLabel(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上架" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-if="row.auditStatus === 'APPROVED' && row.creatorId === currentUserId"
              v-model="row.status"
              active-value="ONLINE"
              inactive-value="OFFLINE"
              @change="handleToggleStatus(row)"
            />
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="已售/收入" width="120">
          <template #default="{ row }">
            <p class="sales-text">{{ row.sales || 0 }} 次</p>
            <p class="income-text">¥{{ (row.income || 0).toLocaleString() }}</p>
          </template>
        </el-table-column>
        <el-table-column label="上链" width="120">
          <template #default="{ row }">
            <div v-if="row.isOnChain" class="onchain-status success">
              <el-icon><CircleCheck /></el-icon>
              <span>已上链</span>
            </div>
            <el-button
              v-else-if="row.auditStatus === 'APPROVED' && row.creatorId === currentUserId"
              link
              type="primary"
              size="small"
              :icon="Link"
              @click="$router.push(`/creator/works/${row.id}/evidence`)"
            >
              确权上链
            </el-button>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :icon="Edit"
              @click="$router.push(`/creator/works/${row.id}`)"
              v-if="row.creatorId === currentUserId"
            >
              管理
            </el-button>
            <el-button
              v-if="(row.status === 'DRAFT' || row.auditStatus === 'REJECTED') && row.creatorId === currentUserId"
              link
              type="primary"
              @click="$router.push(`/creator/works/${row.id}/edit`)"
            >
              修改
            </el-button>
            <el-button
              v-if="(row.status === 'DRAFT' || row.auditStatus === 'REJECTED') && row.creatorId === currentUserId"
              link
              type="primary"
              @click="handleSubmitAudit(row)"
              :loading="submitting === row.id"
            >
              提交审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated } from 'vue'
import { Plus, Edit, Link, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { workApi } from '@/api'
import type { Work } from '@/api/types'
import { useAuthStore } from '@/store/auth'

const auth = useAuthStore()
const currentUserId = computed<string | number | null>(() => auth.user?.id ? String(auth.user.id) : null)

const works = ref<Work[]>([])
const loading = ref(false)
const submitting = ref<string | number | null>(null)

onMounted(async () => {
  await loadWorks()
})

// 从确权上链页面返回时刷新列表
onActivated(async () => {
  await loadWorks()
})

const loadWorks = async () => {
  loading.value = true
  try {
    // 调用后端“我的作品”接口：返回我创作的 + 我购买的作品
    const response = await workApi.getMyWorks({ page: 1, pageSize: 100 })
    // 处理返回数据，统一 id 字段
    const records = response.records || response.list || []
    works.value = records.map((work: any) => ({
      ...work,
      id: work.id || work.workId, // 统一使用 id
      workId: work.workId || work.id, // 保留 workId 字段
      type: work.type || work.workType,
      workType: work.workType || work.type,
      price: work.price || work.priceAmount,
      priceAmount: work.priceAmount || work.price,
      auditStatus: work.auditStatus || (work.status === 'ONLINE' || work.status === 'OFFLINE' ? 'APPROVED' : work.status === 'PENDING_AUDIT' ? 'PENDING' : work.status === 'REJECTED' ? 'REJECTED' : 'DRAFT'),
      status: work.status || 'DRAFT',
      sales: work.sales || 0,
      income: work.income || 0,
      isOnChain: work.isOnChain || !!work.evidenceId,
      evidenceId: work.evidenceId,
      thumbnail: work.thumbnail || work.fileUrl
    }))
  } catch (err: any) {
    ElMessage.error(err.message || '加载作品列表失败')
  } finally {
    loading.value = false
  }
}

const stats = computed(() => [
  { label: '全部作品', value: works.value.length, colorClass: 'text-slate-700', bgClass: 'bg-slate-50' },
  { label: '已上架', value: works.value.filter(w => w.status === 'ONLINE').length, colorClass: 'text-green-700', bgClass: 'bg-green-50' },
  { label: '已上链', value: works.value.filter(w => w.evidenceId).length, colorClass: 'text-indigo-700', bgClass: 'bg-indigo-50' },
  { label: '总收入', value: `¥${works.value.reduce((s, w) => s + Number(w.income || 0), 0).toLocaleString()}`, colorClass: 'text-purple-700', bgClass: 'bg-purple-50' },
])

const getTypeTag = (type: string) => {
  const map: any = { IMAGE: '', AUDIO: 'success', TEXT: 'warning' }
  return map[type] || 'info'
}

const getTypeLabel = (type: string) => {
  const map: any = { IMAGE: '图片', AUDIO: '音频', TEXT: '文本' }
  return map[type] || type
}

const getAuditTag = (status: string) => {
  const map: any = { APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getAuditLabel = (status: string) => {
  const map: any = { APPROVED: '已通过', PENDING: '审核中', REJECTED: '未通过' }
  return map[status] || '草稿'
}

const handleToggleStatus = (row: any) => {
  ElMessage.success(`${row.status === 'ONLINE' ? '作品已上架' : '作品已下架'}`)
}

const handleSubmitAudit = async (row: Work) => {
  submitting.value = row.id ?? row.workId ?? null
  try {
    // 生成数字签名
    const { generateSignatureHeaders } = await import('@/utils/signature')
    // 保持ID为字符串格式，避免大整数精度丢失
    const workIdRaw = String(row.id || row.workId || '')
    if (!workIdRaw || workIdRaw === '0' || workIdRaw === 'null' || workIdRaw === 'undefined') {
      ElMessage.error('作品ID无效: ' + (row.id || row.workId))
      return
    }
    
    // 对于API调用，直接使用字符串ID（后端会转换为Long）
    const workId = workIdRaw
    console.log('提交审核，作品ID:', workId, '作品信息:', row)
    
    // 签名payload使用字符串ID
    const payload = { workId: workIdRaw }
    const signatureHeaders = await generateSignatureHeaders(payload)
    
    // 检查是否成功生成签名
    if (!signatureHeaders['X-Cert-Fp']) {
      // 前端直接拦截，避免无效请求打到后端
      ElMessage.error('当前账号未持有有效数字证书，无法提交审核。请先完成实名认证并通过管理员审核后再试。')
      return
    }

    await workApi.submitAudit(workId, {
      certFp: signatureHeaders['X-Cert-Fp'],
      signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
      signature: signatureHeaders['X-Signature']
    })
    
    await loadWorks()
    ElMessage.success('审核申请已提交')
  } catch (err: any) {
    console.error('提交审核失败:', err)
    const errorMsg = err.response?.data?.msg || err.message || '提交审核失败'
    if (errorMsg.includes('签名') || errorMsg.includes('证书') || errorMsg.includes('42201')) {
      ElMessage.error('提交审核失败：缺少有效的数字签名。请确保您已申请并激活数字证书。')
    } else {
      ElMessage.error(errorMsg)
    }
  } finally {
    submitting.value = null
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }

.stat-card {
  padding: 16px;
  border-radius: 12px;
}
.stat-label {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 20px;
  font-weight: 700;
}

.bg-slate-50 { background-color: #f8fafc; }
.bg-green-50 { background-color: #f0fdf4; }
.bg-indigo-50 { background-color: #eef2ff; }
.bg-purple-50 { background-color: #faf5ff; }

.text-slate-700 { color: #334155; }
.text-green-700 { color: #15803d; }
.text-indigo-700 { color: #4338ca; }
.text-purple-700 { color: #7e22ce; }

.work-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.work-thumb {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  flex-shrink: 0;
}
.work-title {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}
.work-date {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.sales-text { margin: 0; font-size: 13px; color: #475569; }
.income-text { margin: 0; font-size: 12px; color: #10b981; }

.onchain-status {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}
.onchain-status.success { color: #4f46e5; }

.text-muted { color: #94a3b8; font-size: 12px; }

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-card {
  border-radius: 12px;
}
</style>
