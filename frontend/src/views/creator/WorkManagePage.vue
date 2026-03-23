<template>
  <div v-if="loading" class="page-wrapper">
    <el-skeleton :rows="5" animated />
  </div>
  <div v-else-if="work" class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">{{ work.title }}</h1>
        <div class="flex gap-2">
          <el-tag size="small">{{ getTypeLabel(work.type) }}</el-tag>
          <el-tag size="small" :type="getStatusTag(work.status)">{{ getStatusLabel(work.status) }}</el-tag>
        </div>
      </div>
    </div>

    <el-row :gutter="24">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 作品预览 -->
          <el-card shadow="never" class="preview-card">
            <el-image :src="work.thumbnail" class="preview-img" fit="cover" />
            <div class="preview-info">
              <h3 class="work-title">{{ work.title }}</h3>
              <div class="work-meta text-muted">
                <span>发布：{{ work.createdAt }}</span>
                <el-divider direction="vertical" />
                <span>已售：{{ work.sales }} 次</span>
                <el-divider direction="vertical" />
                <span>定价：¥{{ work.price }}</span>
              </div>
            </div>
          </el-card>

          <!-- 审核信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">审核信息</div>
            </template>
            <div class="audit-status-row mb-4">
              <span class="text-muted">当前审核状态：</span>
              <el-tag :type="getAuditTag(auditStatus)" size="default">{{ getAuditLabel(auditStatus) }}</el-tag>
            </div>

            <div v-if="auditStatus === 'APPROVED'" class="audit-hint success">
              <el-icon><CircleCheck /></el-icon>
              <span>审核已通过，作品可以上架销售并发起确权上链。</span>
            </div>

            <div v-else-if="auditStatus === 'PENDING'" class="audit-hint warning">
              <div>
                <p class="hint-title">审核中</p>
                <p class="hint-desc">管理员正在审核您的作品，通常在1-3个工作日内完成。</p>
              </div>
            </div>

            <div v-else-if="auditStatus === 'REJECTED' || work.status === 'DRAFT'" class="audit-actions">
              <div v-if="auditStatus === 'REJECTED'" class="audit-hint danger mb-4">
                <div>
                  <p class="hint-title">审核未通过</p>
                  <p class="hint-desc">原因：作品内容需要调整，请修改后重新提交。</p>
                </div>
              </div>
              <el-alert
                class="mb-4"
                title="提交审核说明"
                type="info"
                show-icon
                :closable="false"
                description="提交审核将使用您的数字证书签名（X-Cert-Fp / X-Signature），确保请求真实性。"
              />
              <el-button
                type="primary"
                data-testid="work-submit-audit"
                :loading="submitting"
                @click="handleSubmitAudit"
              >
                <el-icon class="mr-1"><EditPen /></el-icon>
                {{ submitting ? '提交中（签名中...）' : '提交审核（数字签名）' }}
              </el-button>
            </div>
          </el-card>

          <!-- 确权上链入口 -->
          <el-card v-if="auditStatus === 'APPROVED'" shadow="never">
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><Link /></el-icon>
                确权上链
              </div>
            </template>
            <div v-if="work.isOnChain" class="onchain-ok">
              <el-icon color="var(--el-color-success)"><CircleCheck /></el-icon>
              <span>已完成区块链确权</span>
            </div>
            <div v-else>
              <p class="text-muted text-sm mb-4">将作品的文件哈希上链存证，获得不可篡改的版权证明。</p>
              <el-button 
                type="primary" 
                plain 
                @click="$router.push(`/creator/works/${id}/evidence`)"
              >
                <el-icon class="mr-1"><Link /></el-icon>
                前往确权上链
              </el-button>
            </div>
          </el-card>
        </div>
      </el-col>

      <!-- 侧边摘要 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">作品概览</div>
          </template>
          <div class="summary-list">
            <div class="summary-item">
              <span class="label">类型</span>
              <el-tag size="small" :type="getTypeTag(work.type)">{{ getTypeLabel(work.type) }}</el-tag>
            </div>
            <div class="summary-item">
              <span class="label">定价</span>
              <span class="price-val">¥{{ work.price }}</span>
            </div>
            <div class="summary-item">
              <span class="label">销售量</span>
              <span class="val">{{ work.sales }} 次</span>
            </div>
            <div class="summary-item">
              <span class="label">总收入</span>
              <span class="income-val">¥{{ (work.income || 0).toLocaleString() }}</span>
            </div>
            <div class="summary-item">
              <span class="label">上链状态</span>
              <el-tag size="small" :type="work.isOnChain ? 'success' : 'info'">
                {{ work.isOnChain ? '已上链' : '未上链' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  <el-empty v-else description="作品不存在" />
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  ArrowLeft, 
  CircleCheck, 
  EditPen, 
  Link 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { workApi } from '@/api'
import type { Work } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const work = ref<Work | null>(null)
const loading = ref(false)

// 计算审核状态
const auditStatus = computed(() => {
  if (!work.value) return 'DRAFT'
  return work.value.auditStatus || 
    (work.value.status === 'ONLINE' || work.value.status === 'OFFLINE' ? 'APPROVED' :
     work.value.status === 'PENDING_AUDIT' ? 'PENDING' : 
     work.value.status === 'REJECTED' ? 'REJECTED' : 
     'DRAFT')
})

onMounted(async () => {
  // 验证路由参数（ID可以是字符串，避免大整数精度问题）
  if (!id || id === '0' || id === 'null' || id === 'undefined') {
    ElMessage.error('无效的作品ID')
    router.push('/creator/works')
    return
  }
  await loadWork()
})

// 当页面激活时（从其他页面返回时）刷新数据（需要 keep-alive）
onActivated(async () => {
  if (id && id !== '0' && id !== 'null' && id !== 'undefined') {
    await loadWork()
  }
})

// 监听路由名称变化，当从确权上链页面返回时刷新数据
watch(() => route.name, async (newName, oldName) => {
  // 如果是从确权上链页面（work-evidence）返回到作品管理页面（work-manage），刷新数据
  if (oldName === 'work-evidence' && newName === 'work-manage') {
    await loadWork()
  }
})

// 监听路由路径变化，当从确权上链页面返回时刷新数据（备用方案）
watch(() => route.fullPath, async (newPath, oldPath) => {
  // 如果是从确权上链页面返回，刷新数据
  if (oldPath && oldPath.includes('/evidence') && newPath.includes(`/creator/works/${id}`) && !newPath.includes('/evidence')) {
    await loadWork()
  }
}, { immediate: false })

const loadWork = async () => {
  loading.value = true
  work.value = null // 重置作品数据
  try {
    // 直接使用字符串ID，避免大整数精度丢失
    const workData = await workApi.getWorkById(id)
    if (!workData) {
      ElMessage.error('作品不存在或已被删除')
      return
    }
    // 统一处理 id 字段
    work.value = {
      ...workData,
      id: workData.id || workData.workId,
      workId: workData.workId || workData.id,
      type: workData.type || workData.workType,
      workType: workData.workType || workData.type,
      price: workData.price || workData.priceAmount,
      priceAmount: workData.priceAmount || workData.price,
      auditStatus: workData.auditStatus || (workData.status === 'ONLINE' || workData.status === 'OFFLINE' ? 'APPROVED' : workData.status === 'PENDING_AUDIT' ? 'PENDING' : workData.status === 'REJECTED' ? 'REJECTED' : 'DRAFT'),
      status: workData.status || 'DRAFT',
      sales: workData.sales || 0,
      income: workData.income || 0,
      isOnChain: workData.isOnChain || !!workData.evidenceId,
      evidenceId: workData.evidenceId,
      thumbnail: workData.thumbnail || workData.fileUrl
    } as Work
  } catch (err: any) {
    const errorMsg = err.message || err.response?.data?.msg || '加载作品详情失败'
    if (errorMsg.includes('不存在') || errorMsg.includes('404') || err.response?.status === 404) {
      ElMessage.error('作品不存在或已被删除')
      work.value = null
    } else {
      ElMessage.error(errorMsg)
      work.value = null
    }
  } finally {
    loading.value = false
  }
}

const submitting = ref(false)

const getTypeLabel = (type?: string) => {
  if (!type) return '未知'
  const map: any = { IMAGE: '图片', AUDIO: '音频', TEXT: '文本' }
  return map[type] || type
}

const getTypeTag = (type?: string) => {
  if (!type) return 'info'
  const map: any = { IMAGE: '', AUDIO: 'success', TEXT: 'warning' }
  return map[type] || 'info'
}

const getStatusLabel = (status?: string) => {
  if (!status) return '未知'
  const map: any = { ONLINE: '已上架', OFFLINE: '已下架', PENDING_AUDIT: '审核中', DRAFT: '草稿' }
  return map[status] || status
}

const getStatusTag = (status?: string) => {
  if (!status) return 'info'
  const map: any = { ONLINE: 'success', OFFLINE: 'info', PENDING_AUDIT: 'warning', DRAFT: '' }
  return map[status] || 'info'
}

const getAuditLabel = (status?: string) => {
  if (!status) return '未提交'
  const map: any = { APPROVED: '已通过', PENDING: '审核中', REJECTED: '未通过' }
  return map[status] || '未提交'
}

const getAuditTag = (status?: string) => {
  if (!status) return 'info'
  const map: any = { APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }
  return map[status] || 'info'
}

const handleSubmitAudit = async () => {
  if (!work.value) return
  submitting.value = true
  try {
    // 生成数字签名
    const { generateSignatureHeaders } = await import('@/utils/signature')
    // 保持ID为字符串格式，避免大整数精度丢失
    const workIdRaw = String(work.value.id || work.value.workId || '')
    if (!workIdRaw || workIdRaw === '0' || workIdRaw === 'null' || workIdRaw === 'undefined') {
      ElMessage.error('作品ID无效: ' + (work.value.id || work.value.workId))
      return
    }
    
    // 对于API调用，直接使用字符串ID（后端会转换为Long）
    const workId = workIdRaw
    console.log('提交审核，作品ID:', workId, '作品信息:', work.value)
    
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
    
    await loadWork()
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
    submitting.value = false
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mr-1 { margin-right: 4px; }

.card-header {
  font-weight: 600;
}

.preview-card :deep(.el-card__body) {
  padding: 0;
}

.preview-img {
  width: 100%;
  height: 220px;
  display: block;
}

.preview-info {
  padding: 20px;
}

.work-title {
  margin: 0 0 12px;
  font-size: 18px;
  color: var(--el-text-color-primary);
}

.work-meta {
  font-size: 13px;
  display: flex;
  align-items: center;
}

.audit-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  font-size: 13px;
}

.audit-hint.success {
  background: var(--el-color-success-light-9);
  border: 1px solid var(--el-color-success-light-8);
  color: var(--el-color-success);
}

.audit-hint.warning {
  background: var(--el-color-warning-light-9);
  border: 1px solid var(--el-color-warning-light-8);
  color: var(--el-color-warning);
}

.audit-hint.danger {
  background: var(--el-color-danger-light-9);
  border: 1px solid var(--el-color-danger-light-8);
  color: var(--el-color-danger);
}

.hint-title {
  font-weight: 600;
  margin: 0 0 4px;
}

.hint-desc {
  margin: 0;
  font-size: 12px;
}

.onchain-ok {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--el-color-success);
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.summary-item .label {
  color: var(--el-text-color-secondary);
}

.price-val {
  color: var(--el-color-primary);
  font-weight: 600;
}

.income-val {
  color: var(--el-color-success);
  font-weight: 600;
}

.text-muted { color: var(--el-text-color-secondary); }

.space-y-4 > * + * { margin-top: 16px; }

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
