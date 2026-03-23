<template>
  <div v-if="work" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="router.push('/admin/works')">
        <el-icon><ArrowLeft /></el-icon>
        返回作品审核列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">作品审核 — {{ work.title }}</h1>
        <el-tag :type="getAuditTag(work.auditStatus)" size="default">
          {{ getAuditLabel(work.auditStatus) }}
        </el-tag>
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
              <p class="work-meta text-muted">
                创作者：{{ work.author }} · {{ getTypeLabel(work.type) }} · ¥{{ work.price }}
              </p>
              <p class="work-desc">{{ work.description }}</p>
            </div>
          </el-card>

          <!-- 审核操作：仅在作品为待审核状态时展示 -->
          <el-card v-if="!auditDone && isPendingAudit" shadow="never">
            <template #header>
              <div class="card-header">审核裁决</div>
            </template>
            <div class="audit-action-buttons mb-4">
              <el-button 
                :type="auditResult === 'APPROVED' ? 'success' : ''" 
                class="flex-1"
                data-testid="admin-audit-approve-option"
                @click="auditResult = 'APPROVED'"
              >
                <el-icon class="mr-1"><Check /></el-icon>审核通过
              </el-button>
              <el-button 
                :type="auditResult === 'REJECTED' ? 'danger' : ''" 
                class="flex-1"
                data-testid="admin-audit-reject-option"
                @click="auditResult = 'REJECTED'"
              >
                <el-icon class="mr-1"><Close /></el-icon>审核驳回
              </el-button>
            </div>
            
            <el-form label-position="top">
              <el-form-item :label="auditResult === 'REJECTED' ? '驳回原因 *' : '审核意见'">
                <el-input
                  v-model="auditReason"
                  type="textarea"
                  :rows="3"
                  :placeholder="auditResult === 'REJECTED' ? '请填写审核意见（驳回时必填）...' : '填写审核意见...'"
                />
              </el-form-item>
              <el-button 
                type="primary" 
                data-testid="admin-audit-submit"
                class="w-full" 
                :disabled="!auditResult || (auditResult === 'REJECTED' && !auditReason)"
                :loading="submitting"
                @click="handleAudit"
              >
                提交审核结果
              </el-button>
            </el-form>
          </el-card>

          <el-alert
            v-else
            title="审核结果已提交，已通知创作者。"
            type="success"
            show-icon
            :closable="false"
          />
        </div>
      </el-col>

      <el-col :xs="24" :lg="8">
        <div class="space-y-4">
          <!-- 敏感词检测 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">敏感词检测</div>
            </template>
            <div v-if="sensitiveHits[String(work.id || work.workId || '')]" class="hits-content">
              <p class="text-warning text-sm mb-2">检测到以下敏感词：</p>
              <div class="flex flex-wrap gap-2">
                <el-tag v-for="hit in sensitiveHits[String(work.id || work.workId || '')]" :key="hit" type="danger" size="small">
                  {{ hit }}
                </el-tag>
              </div>
            </div>
            <div v-else class="hits-content text-success text-sm">
              <el-icon class="mr-1"><CircleCheck /></el-icon>
              未检测到敏感词命中
            </div>
          </el-card>

          <!-- 文件哈希 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">文件哈希</div>
            </template>
            <code class="monospace-box">{{ work.fileHash }}</code>
          </el-card>

          <!-- 审核日志 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">审核日志</div>
            </template>
            <p class="text-muted text-xs">首次审核，暂无历史记录</p>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
  <el-empty v-else description="作品不存在" />
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Check, Close, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { workApi } from '@/api'
import type { Work } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const work = ref<Work | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadWork()
})

const loadWork = async () => {
  loading.value = true
  try {
    // 直接使用字符串ID，避免大整数精度丢失
    const workData = await workApi.getWorkById(id)
    if (!workData) {
      ElMessage.error('作品不存在')
      return
    }
    // 统一字段映射，确保前端能正确显示
    const mapped = {
      ...workData,
      id: workData.id || workData.workId,
      workId: workData.workId || workData.id,
      // 统一类型字段
      type: workData.type || workData.workType,
      workType: workData.workType || workData.type,
      // 统一状态字段映射
      status: workData.status || workData.auditStatus,
      auditStatus: workData.status === 'PENDING_AUDIT' ? 'PENDING' : 
                   workData.status === 'ONLINE' ? 'APPROVED' : 
                   workData.status === 'REJECTED' ? 'REJECTED' : 
                   workData.auditStatus || 'DRAFT',
      // 创作者信息
      author: workData.author || workData.creatorName || workData.creator?.realName || workData.creator?.username || '未知',
      creatorName: workData.creatorName || workData.author || workData.creator?.realName || workData.creator?.username || '未知',
      // 价格字段
      price: workData.price || workData.priceAmount,
      priceAmount: workData.priceAmount || workData.price,
      // 文件哈希
      fileHash: workData.fileHash || workData.fileHashSha256,
      fileHashSha256: workData.fileHashSha256 || workData.fileHash,
      // 缩略图
      thumbnail: workData.thumbnail || workData.fileUrl
    } as Work

    work.value = mapped

    // 根据作品当前状态设置审核完成标记
    // 只有待审核状态才认为未完成审核，其他状态（已通过/已驳回）视为已完成
    if (mapped.status === 'PENDING_AUDIT' || mapped.auditStatus === 'PENDING') {
      auditDone.value = false
    } else {
      auditDone.value = true
    }
  } catch (err: any) {
    console.error('加载作品详情失败:', err)
    const errorMsg = err.response?.data?.msg || err.message || '加载作品详情失败'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

const auditResult = ref('')
const auditReason = ref('')
const submitting = ref(false)
const auditDone = ref(false)

// 是否为待审核状态（后端状态为 PENDING_AUDIT）
const isPendingAudit = computed(() => {
  if (!work.value) return false
  // 优先看原始 status 字段，其次看映射后的 auditStatus
  return work.value.status === 'PENDING_AUDIT' || work.value.auditStatus === 'PENDING'
})

const sensitiveHits: Record<string, string[]> = {
  'w006': ['盗版', '免费下载'],
}

const getTypeLabel = (type?: string) => {
  const map: any = { IMAGE: '图片', AUDIO: '音频', TEXT: '文本' }
  return map[type || ''] || type || ''
}

const getAuditLabel = (status?: string) => {
  const map: any = { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已驳回' }
  return map[status || ''] || '草稿'
}

const getAuditTag = (status?: string) => {
  const map: any = { APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }
  return map[status || ''] || 'info'
}

const handleAudit = async () => {
  if (!work.value || !auditResult.value) return
  submitting.value = true
  try {
    // 使用字符串ID，避免大整数精度丢失
    const workId = String(work.value.id || work.value.workId || '')
    // 前端 UI 使用 APPROVED/REJECTED，后端只接受 APPROVE/REJECT，这里做一层映射
    const action: 'APPROVE' | 'REJECT' = auditResult.value === 'APPROVED' ? 'APPROVE' : 'REJECT'
    await workApi.auditWork(workId, action, auditReason.value)
    auditDone.value = true
    ElMessage.success('审核结果已提交')
    await loadWork()
  } catch (err: any) {
    console.error('审核失败:', err)
    const errorMsg = err.response?.data?.msg || err.message || '审核失败'
    ElMessage.error(errorMsg)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mr-1 { margin-right: 4px; }

.card-header { font-weight: 600; font-size: 14px; }

.preview-card :deep(.el-card__body) { padding: 0; }
.preview-img { width: 100%; height: 280px; display: block; }
.preview-info { padding: 20px; }
.work-title { margin: 0 0 8px; font-size: 18px; color: var(--el-text-color-primary); }
.work-meta { font-size: 13px; margin-bottom: 12px; }
.work-desc { font-size: 14px; line-height: 1.6; color: var(--el-text-color-regular); }

.audit-action-buttons { display: flex; gap: 12px; }

.monospace-box {
  display: block;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
  font-size: 12px;
  background: var(--el-fill-color-light);
  padding: 8px;
  border-radius: 4px;
  word-break: break-all;
  color: var(--el-color-primary);
}

.text-muted { color: #94a3b8; }
.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }

.w-full { width: 100%; }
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
