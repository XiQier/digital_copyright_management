<template>
  <div class="page-wrapper">
    <div v-if="view === 'new' && !submitted">
      <div class="mb-3">
        <el-button link type="primary" @click="view = 'list'">
          <el-icon><ArrowLeft /></el-icon>
          返回申诉列表
        </el-button>
      </div>
      <div class="page-header mb-4">
        <h1 class="page-title">提交申诉</h1>
        <p class="page-subtitle">对平台处罚决定提出申诉复核</p>
      </div>

      <el-card shadow="never" class="card">
        <el-form :model="form" label-position="top">
          <el-form-item label="关联类型（可选）">
            <el-select
              v-model="form.relationType"
              placeholder="请选择关联类型"
              clearable
              style="width: 100%"
              @change="handleRelationTypeChange"
            >
              <el-option label="举报" value="REPORT" />
              <el-option label="处罚" value="PUNISHMENT" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.relationType === 'REPORT'" label="关联举报">
            <el-select
              v-model="form.reportId"
              placeholder="请选择举报工单"
              clearable
              filterable
              style="width: 100%"
              @change="handleReportChange"
            >
              <el-option
                v-for="report in availableReports"
                :key="report.id"
                :label="`${report.reportNo}${report.workTitle ? ' - ' + report.workTitle : ''}`"
                :value="report.id"
              >
                <div class="flex-between">
                  <span>{{ report.reportNo }}</span>
                  <el-tag v-if="report.decision === 'ACCEPTED'" type="success" size="small" class="ml-2">
                    举报成立
                  </el-tag>
                  <el-tag v-else-if="report.decision === 'REJECTED'" type="info" size="small" class="ml-2">
                    不成立
                  </el-tag>
                </div>
              </el-option>
            </el-select>
            <div class="help-text">提示：选择对应的举报工单，系统将自动填充举报ID</div>
          </el-form-item>
          <el-form-item v-if="form.relationType === 'PUNISHMENT'" label="关联处罚">
            <el-select
              v-model="form.punishmentId"
              placeholder="请选择处罚记录"
              clearable
              filterable
              style="width: 100%"
              @change="handlePunishmentChange"
            >
              <el-option
                v-for="punishment in availablePunishments"
                :key="punishment.id"
                :label="`${getPunishmentTypeLabel(punishment.actionType)} - ${formatDate(punishment.createdAt)}`"
                :value="punishment.id"
              >
                <div class="flex-between">
                  <span>{{ getPunishmentTypeLabel(punishment.actionType) }}</span>
                  <span class="text-muted">{{ formatDate(punishment.createdAt) }}</span>
                </div>
              </el-option>
            </el-select>
            <div class="help-text">提示：选择对应的处罚记录，系统将自动填充处罚ID</div>
          </el-form-item>
          <el-form-item label="申诉理由" required>
            <el-input
              v-model="form.reason"
              type="textarea"
              :rows="5"
              placeholder="请详细说明您的申诉理由，以及认为处罚决定不当的依据..."
            />
          </el-form-item>
          <el-form-item label="补充证据（可选）">
            <div v-if="files.length" class="file-list">
              <div v-for="(f, i) in files" :key="i" class="file-item">
                <div class="file-meta">
                  <div class="file-name">{{ f.name }}</div>
                  <div class="file-hash monospace">{{ f.hash }}</div>
                </div>
                <el-button link type="danger" @click="removeFile(i)">删除</el-button>
              </div>
            </div>
            <!-- 隐藏的原生文件选择框 -->
            <input
              ref="fileInputRef"
              class="hidden-input"
              type="file"
              multiple
              @change="handleFileChange"
            />
            <el-button class="w-full" dashed :loading="uploading" @click="openFileDialog">
              <el-icon><Upload /></el-icon>
              选择文件上传补充证据
            </el-button>
            <div class="help-text">支持多文件上传，系统会自动计算文件哈希并保存链接</div>
          </el-form-item>

          <el-button
            type="primary"
            class="w-full"
            :loading="submitting"
            :disabled="!form.reason"
            @click="handleSubmit"
          >
            {{ submitting ? '提交中（签名中...）' : '提交申诉（数字签名）' }}
          </el-button>
        </el-form>
      </el-card>
    </div>

    <div v-else-if="submitted">
      <div class="page-header mb-4">
        <h1 class="page-title">我的申诉</h1>
      </div>
      <el-card shadow="never" class="text-center py-5">
        <el-result
          icon="success"
          title="申诉已提交"
          sub-title="管理员将在5个工作日内完成复核，请关注站内消息。"
        >
          <template #extra>
            <el-button type="primary" @click="backToList">查看申诉列表</el-button>
          </template>
        </el-result>
      </el-card>
    </div>

    <div v-else>
      <div class="page-header mb-4">
        <div class="header-top">
          <h1 class="page-title">我的申诉</h1>
        </div>
        <p class="page-subtitle">对平台处罚决定提出复核申请</p>
      </div>

      <el-empty v-if="appeals.length === 0" description="暂无申诉记录" />

      <div v-else class="space-y-4">
        <el-card
          v-for="appeal in appeals"
          :key="appeal.id"
          shadow="hover"
          class="appeal-card"
        >
          <div class="flex-between mb-2">
            <span class="appeal-no">{{ appeal.appealNo }}</span>
            <div class="flex gap-2">
              <el-tag v-if="appeal.status === 'PENDING'" type="warning" size="small">待处理</el-tag>
              <el-tag v-else type="success" size="small">已裁决</el-tag>
              <el-tag v-if="appeal.decision === 'REJECTED'" type="info" size="small">申诉驳回</el-tag>
              <el-tag v-else-if="appeal.decision === 'UPHELD'" type="success" size="small">申诉通过</el-tag>
            </div>
          </div>
          <div class="info-item">
            <span class="label">关联举报：</span>
            <span class="value">{{ appeal.reportId }}</span>
          </div>
          <div class="info-item mb-3">
            <span class="label">申诉理由：</span>
            <span class="value truncate">{{ appeal.reason }}</span>
          </div>

          <div v-if="appeal.decisionReason" class="result-box">
            <span class="label">复核结果：</span>
            <span class="value">{{ appeal.decisionReason }}</span>
          </div>
          <div class="time mt-2 flex-between">
            <span>{{ appeal.createdAt }}</span>
            <el-button
              v-if="appeal.status === 'APPROVED' || appeal.status === 'REJECTED'"
              size="small"
              type="primary"
              link
              :loading="generatingForAppealId === String(appeal.id)"
              @click.stop="handleGenerateAppealPack(appeal)"
            >
              {{ generatingForAppealId === String(appeal.id) ? '生成中...' : '生成证据包' }}
            </el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { appealApi, reportApi, fileApi } from '@/api'
import type { Appeal, Report, Punishment } from '@/api/types'

const route = useRoute()
const router = useRouter()

const view = ref<'list' | 'new'>('list')
const appeals = ref<Appeal[]>([])
const loading = ref(false)
const form = ref({ 
  relationType: '' as 'REPORT' | 'PUNISHMENT' | '',
  reportId: '' as string | number,
  punishmentId: '' as string | number,
  reason: '' 
})
const files = ref<Array<{ name: string; hash: string; url?: string }>>([])
const submitting = ref(false)
const submitted = ref(false)
const generatingForAppealId = ref<string | null>(null)

// 可用的举报列表
const availableReports = ref<Report[]>([])
const loadingReports = ref(false)

// 可用的处罚列表
const availablePunishments = ref<Punishment[]>([])
const loadingPunishments = ref(false)

// 文件上传
const fileInputRef = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

onMounted(async () => {
  // 先加载数据
  await Promise.all([
    loadAppeals(),
    loadReports(),
    loadPunishments()
  ])
  
  // 检查路由参数，自动填充reportId或punishmentId
  const reportId = route.query.reportId as string
  const punishmentId = route.query.punishmentId as string
  const reportNo = route.query.reportNo as string
  
  if (reportId) {
    form.value.relationType = 'REPORT'
    form.value.reportId = reportId
    view.value = 'new'
  } else if (reportNo) {
    // 如果传入的是工单号，查找对应的ID
    const report = availableReports.value.find(r => r.reportNo === reportNo)
    if (report?.id) {
      form.value.relationType = 'REPORT'
      form.value.reportId = report.id
      view.value = 'new'
    }
  } else if (punishmentId) {
    form.value.relationType = 'PUNISHMENT'
    form.value.punishmentId = punishmentId
    view.value = 'new'
  }
})

const loadAppeals = async () => {
  loading.value = true
  try {
    const response = await appealApi.getMyAppeals({ page: 1, pageSize: 100 })
    // 后端目前直接返回 List<AppealCase>，不是分页结构
    appeals.value = Array.isArray(response)
      ? response
      : (response as any).records || (response as any).list || []
  } catch (err: any) {
    ElMessage.error(err.message || '加载申诉列表失败')
  } finally {
    loading.value = false
  }
}

const loadReports = async () => {
  loadingReports.value = true
  try {
    const reports = await reportApi.getMyReports()
    // 只显示已裁决的举报（可以申诉）
    availableReports.value = reports.filter(r => r.status === 'DECIDED' && r.decision)
  } catch (err: any) {
    console.error('加载举报列表失败:', err)
    availableReports.value = []
  } finally {
    loadingReports.value = false
  }
}

const loadPunishments = async () => {
  loadingPunishments.value = true
  try {
    const punishments = await reportApi.getMyPunishments()
    // 只显示已执行的处罚（可以申诉）
    availablePunishments.value = punishments.filter(p => p.status === 'DONE')
  } catch (err: any) {
    console.error('加载处罚列表失败:', err)
    availablePunishments.value = []
  } finally {
    loadingPunishments.value = false
  }
}

const openFileDialog = () => {
  fileInputRef.value?.click()
}

const handleFileChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  if (!input.files || input.files.length === 0) return

  uploading.value = true
  try {
    const fileList = Array.from(input.files)
    for (const file of fileList) {
      try {
        const res = await fileApi.upload(file)
        files.value.push({
          name: res.fileName,
          hash: res.fileHash,
          url: res.fileUrl
        })
      } catch (err) {
        console.error('上传文件失败:', err)
        ElMessage.error(`上传文件失败：${file.name}`)
      }
    }
  } finally {
    uploading.value = false
    // 重置 input，避免同一文件无法重复选择
    if (input) {
      input.value = ''
    }
  }
}

const handleRelationTypeChange = () => {
  // 切换类型时清空已选择的ID
  form.value.reportId = ''
  form.value.punishmentId = ''
}

const handleReportChange = () => {
  // 选择举报后，清空处罚ID
  form.value.punishmentId = ''
}

const handlePunishmentChange = () => {
  // 选择处罚后，清空举报ID
  form.value.reportId = ''
}

const getPunishmentTypeLabel = (actionType: string): string => {
  const map: Record<string, string> = {
    'TAKEDOWN': '下架作品',
    'DEDUCT_SCORE': '扣减信用分',
    'FREEZE': '冻结账户',
    'WARN': '警告'
  }
  return map[actionType] || actionType
}

const formatDate = (dateStr?: string): string => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const removeFile = (idx: number) => {
  files.value.splice(idx, 1)
}

// 一键生成针对申诉的证据包
const handleGenerateAppealPack = async (appeal: Appeal) => {
  const appealId = appeal?.id != null ? String(appeal.id) : ''
  if (!appealId) {
    ElMessage.error('申诉ID不存在，无法生成证据包')
    return
  }

  try {
    generatingForAppealId.value = appealId
    const payload = { relatedType: 'APPEAL' as const, relatedId: appealId }
    const { generateSignature } = await import('@/utils/signature')
    const sig = await generateSignature(payload)
    if (!sig) {
      ElMessage.error('未找到有效证书或私钥，无法生成证据包')
      return
    }

    const { evidenceApi } = await import('@/api')
    const ep = await evidenceApi.generatePackage(
      payload,
      { certFp: sig.certFp, signPayloadHash: sig.signPayloadHash, signature: sig.signature }
    )

    const newPackId = (ep as any)?.id ?? (ep as any)?.packageId
    if (newPackId != null) {
      ElMessage.success('证据包生成成功')
      router.push(`/evidence-packs/${newPackId}`)
    } else {
      ElMessage.success('证据包已发起生成')
    }
  } catch (err: any) {
    ElMessage.error(err?.message || '生成证据包失败')
  } finally {
    generatingForAppealId.value = null
  }
}

const handleSubmit = async () => {
  if (!form.value.reason) {
    ElMessage.warning('请输入申诉原因')
    return
  }
  submitting.value = true
  try {
    // 生成数字签名
    // 注意：payload 构建必须与后端 SignatureInterceptor.buildPayloadHashFromRequest 保持一致
    // 后端按照 reportId, punishmentId, reason 的顺序构建，只包含非 null/空字符串的字段
    const { generateSignatureHeaders } = await import('@/utils/signature')
    
    // 按照后端顺序构建 payload：reportId, punishmentId, reason
    // 使用 Map 确保字段顺序，然后转换为对象
    const payloadMap = new Map<string, any>()
    
    // 1. reportId（可选）
    // 注意：大整数不能使用 Number() 转换，会丢失精度，直接使用字符串
    if (form.value.reportId) {
      const reportIdStr = String(form.value.reportId).trim()
      if (reportIdStr) {
        // 验证是否为有效数字字符串（不转换，避免精度丢失）
        if (/^\d+$/.test(reportIdStr)) {
          // 使用字符串形式，后端会解析为 Long
          payloadMap.set('reportId', reportIdStr)
        }
      }
    }
    
    // 2. punishmentId（可选）
    // 注意：大整数不能使用 Number() 转换，会丢失精度，直接使用字符串
    if (form.value.punishmentId) {
      const punishmentIdStr = String(form.value.punishmentId).trim()
      if (punishmentIdStr) {
        // 验证是否为有效数字字符串（不转换，避免精度丢失）
        if (/^\d+$/.test(punishmentIdStr)) {
          // 使用字符串形式，后端会解析为 Long
          payloadMap.set('punishmentId', punishmentIdStr)
        }
      }
    }
    
    // 3. reason（必填）
    const reason = (form.value.reason || '').trim()
    if (reason) {
      payloadMap.set('reason', reason)
    } else {
      // 如果 reason 为空，仍然添加到 payload（与后端保持一致）
      payloadMap.set('reason', '')
    }
    
    // 转换为对象，保持字段顺序
    const payload: Record<string, any> = {}
    for (const [key, value] of payloadMap) {
      payload[key] = value
    }
    
    console.log('=== 申诉提交签名调试 ===')
    console.log('Form values:', {
      reportId: form.value.reportId,
      punishmentId: form.value.punishmentId,
      reason: form.value.reason
    })
    console.log('Payload object:', payload)
    console.log('Payload JSON string:', JSON.stringify(payload))
    
    const signatureHeaders = await generateSignatureHeaders(payload)
    console.log('Signature headers:', {
      'X-Cert-Fp': signatureHeaders['X-Cert-Fp'],
      'X-Sign-Payload-Hash': signatureHeaders['X-Sign-Payload-Hash'],
      'X-Signature': signatureHeaders['X-Signature']?.substring(0, 50) + '...'
    })
    console.log('========================')
    
    // 确保发送的参数值与构建 payload 时使用的值完全一致
    // 注意：大整数保持字符串格式，避免精度丢失
    const submitData = {
      reportId: payload.reportId ? String(payload.reportId) : undefined,
      punishmentId: payload.punishmentId ? String(payload.punishmentId) : undefined,
      reason: payload.reason || form.value.reason,
      evidences: files.value.map(f => ({
        type: 'FILE' as const,
        fileUrl: f.url || `/uploads/appeals/${f.name}`,
        fileHash: f.hash
      }))
    }
    console.log('提交的数据（确保与 payload 一致）:', submitData)

    await appealApi.submitAppeal(
      submitData,
      signatureHeaders['X-Cert-Fp']
        ? {
            certFp: signatureHeaders['X-Cert-Fp'],
            signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
            signature: signatureHeaders['X-Signature']
          }
        : undefined
    )
    submitted.value = true
    ElMessage.success('申诉已提交')
    await loadAppeals()
  } catch (err: any) {
    ElMessage.error(err.message || '提交申诉失败')
  } finally {
    submitting.value = false
  }
}

const backToList = () => {
  submitted.value = false
  view.value = 'list'
  form.value = { 
    relationType: '',
    reportId: '',
    punishmentId: '',
    reason: '' 
  }
  files.value = []
  // 清除路由参数
  router.replace({ query: {} })
}
</script>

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

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.mb-4 {
  margin-bottom: 16px;
}

.card {
  max-width: 800px;
}

.file-list {
  margin-bottom: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--el-fill-color-light);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
}

.file-name {
  font-size: 13px;
}

.file-hash {
  font-size: 11px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.w-full {
  width: 100%;
}

.appeal-card {
  margin-bottom: 12px;
  border-radius: 12px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.appeal-no {
  font-weight: 600;
  font-size: 14px;
}

.info-item {
  font-size: 13px;
  margin-bottom: 4px;
}

.info-item .label {
  color: var(--el-text-color-secondary);
}

.truncate {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.result-box {
  background: var(--el-fill-color-extra-light);
  padding: 10px;
  border-radius: 8px;
  font-size: 13px;
  border: 1px solid var(--el-border-color-lighter);
}

.result-box .label {
  font-weight: 600;
}

.time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.mt-2 {
  margin-top: 8px;
}

.py-5 {
  padding: 40px 0;
}

.space-y-4 > * + * {
  margin-top: 16px;
}

.help-text {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

.text-muted {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.hidden-input {
  display: none;
}
</style>
