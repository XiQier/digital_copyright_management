<template>
  <div v-if="report" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="router.push('/admin/reports')">
        <el-icon><ArrowLeft /></el-icon>
        返回举报工作台
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">举报详情 — {{ report.reportNo }}</h1>
        <div class="flex gap-2">
          <el-tag size="small" :type="getStatusTagType(report.status)">
            {{ getStatusText(report.status) }}
          </el-tag>
          <el-tag v-if="report.status === 'DECIDED' && report.decision" size="small" :type="report.decision === 'ACCEPTED' ? 'danger' : 'info'">
            {{ report.decision === 'ACCEPTED' ? '举报成立' : '不成立' }}
          </el-tag>
        </div>
      </div>
    </div>

    <el-row :gutter="24">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 举报信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">举报信息</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="举报人">
                <el-link
                  v-if="report.reporterId"
                  type="primary"
                  @click="router.push(`/admin/users/${report.reporterId}`)"
                >
                  {{ report.reporterName || report.reporterId }}
                </el-link>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="关联作品">
                <el-link
                  v-if="report.targetWorkId"
                  type="primary"
                  @click="router.push(`/admin/works/${report.targetWorkId}`)"
                >
                  {{ report.workTitle ? `${report.workTitle} (#${report.targetWorkId})` : `#${report.targetWorkId}` }}
                </el-link>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="侵权链接">
                <el-link :href="report.infringingUrl" target="_blank" type="primary" class="truncate">
                  {{ report.infringingUrl }} <el-icon class="ml-1"><TopRight /></el-icon>
                </el-link>
              </el-descriptions-item>
              <el-descriptions-item label="举报说明">{{ report.description }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 证据材料 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">证据材料</div>
            </template>
            <div class="file-list" v-if="(report.evidenceFiles && report.evidenceFiles.length) || 0">
              <div v-for="(f, i) in report.evidenceFiles || []" :key="i" class="file-item">
                <div class="file-info">
                  <p class="file-name">
                    {{ f.type === 'SCREENSHOT' ? '截图证据' : '文件证据' }}
                  </p>
                  <el-link v-if="f.fileUrl" :href="f.fileUrl" target="_blank" type="primary" class="truncate">
                    {{ f.fileUrl }}
                  </el-link>
                  <code class="file-hash monospace">hash: {{ f.fileHash }}</code>
                </div>
                <el-button v-if="f.fileUrl" link type="primary" size="small" @click="window.open(f.fileUrl, '_blank')">查看</el-button>
              </div>
            </div>
            <el-empty v-else description="暂无举报材料" />
          </el-card>

          <!-- 裁决记录（仅在已裁决且有裁决结果时显示） -->
          <el-card v-if="report.status === 'DECIDED' && report.decision" shadow="never">
            <template #header>
              <div class="card-header">裁决记录</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="裁决结论">
                <el-tag size="small" :type="report.decision === 'ACCEPTED' ? 'danger' : 'info'">
                  {{ report.decision === 'ACCEPTED' ? '举报成立' : '举报不成立' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="裁决原因">{{ report.decisionReason }}</el-descriptions-item>
              <el-descriptions-item label="裁决时间">{{ report.decidedAt }}</el-descriptions-item>
            </el-descriptions>
            <div class="mt-3">
              <el-button 
                type="warning" 
                :loading="rollingBack" 
                @click="showRollbackDialog = true"
              >
                <el-icon class="mr-1"><RefreshLeft /></el-icon>
                回滚裁决
              </el-button>
            </div>
          </el-card>

          <!-- 处罚执行 -->
          <el-card v-if="report.decision === 'ACCEPTED'" shadow="never">
            <template #header>
              <div class="card-header">处罚执行</div>
            </template>
            
            <div v-if="executed" class="space-y-3">
              <div v-for="(p, i) in report.punishments" :key="i" class="punishment-item">
                <span class="punishment-detail">{{ p.detail }}</span>
                <el-tag size="small" type="success">已执行</el-tag>
              </div>
            </div>
            <div v-else class="execute-todo">
              <el-alert
                title="处罚预告"
                type="warning"
                :closable="false"
                class="mb-4"
                description="根据违规规则，举报成立后将自动执行以下处罚。请管理员核实后点击确认执行。"
              >
                <template #default>
                  <div class="mt-2 space-y-1">
                    <p class="text-xs">• 扣除信用分 30 分</p>
                    <p class="text-xs">• 强制下架相关侵权内容</p>
                  </div>
                </template>
              </el-alert>
              <el-button 
                type="danger" 
                :loading="executing" 
                @click="handleExecute"
              >
                <el-icon class="mr-1"><Stamp /></el-icon>
                确认执行处罚
              </el-button>
            </div>
          </el-card>
        </div>
      </el-col>

      <!-- 侧边摘要 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">工单摘要</div>
          </template>
          <div class="summary-list">
            <div class="summary-item">
              <span class="label">工单号</span>
              <span class="val">{{ report.reportNo }}</span>
            </div>
            <div class="summary-item">
              <span class="label">证据数</span>
              <span class="val">{{ (report.evidenceFiles && report.evidenceFiles.length) || 0 }} 份</span>
            </div>
            <div class="summary-item">
              <span class="label">提交日期</span>
              <span class="val">{{ (report.createdAt || '').split('T')[0] || (report.createdAt || '').split(' ')[0] || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 回滚对话框 -->
    <el-dialog v-model="showRollbackDialog" title="回滚裁决" width="500px">
      <el-form ref="rollbackFormRef" :model="rollbackForm" :rules="rollbackRules" label-position="top">
        <el-form-item label="回滚原因" prop="reason" required>
          <el-input
            v-model="rollbackForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细说明回滚原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRollbackDialog = false">取消</el-button>
        <el-button type="warning" :loading="rollingBack" @click="handleRollback">确认回滚</el-button>
      </template>
    </el-dialog>
  </div>
  <el-empty v-else description="举报工单不存在" />
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, TopRight, Stamp, RefreshLeft } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { reportApi } from '@/api'
import type { Report } from '@/api/types'

// allow template to call window.open safely
const window = globalThis.window

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const report = ref<Report | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadReport()
})

const loadReport = async () => {
  loading.value = true
  try {
    // 直接使用字符串ID，避免长整型精度丢失
    report.value = await reportApi.getReportById(id)
  } catch (err: any) {
    ElMessage.error(err.message || '加载举报详情失败')
  } finally {
    loading.value = false
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'SUBMITTED': '待处理',
    'REVIEWING': '审核中',
    'DECIDED': '已裁决',
    'PENDING': '待处理'
  }
  return statusMap[status] || status || '未知状态'
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  if (status === 'DECIDED') return 'success'
  if (status === 'REVIEWING') return 'warning'
  return 'info'
}

const executing = ref(false)
const executed = ref((report.value?.punishments?.length ?? 0) > 0)

const handleExecute = async () => {
  if (!report.value) return
  executing.value = true
  try {
    await reportApi.executePunishment(
      (report.value as any).id || (report.value as any).reportId
    )
    executed.value = true
    ElMessage.success('处罚已成功执行')
    await loadReport()
  } catch (err: any) {
    ElMessage.error(err.message || '执行处罚失败')
  } finally {
    executing.value = false
  }
}

const showRollbackDialog = ref(false)
const rollbackFormRef = ref<FormInstance>()
const rollingBack = ref(false)
const rollbackForm = reactive({
  reason: ''
})

const rollbackRules: FormRules = {
  reason: [{ required: true, message: '请输入回滚原因', trigger: 'blur' }]
}

const handleRollback = async () => {
  if (!report.value) return
  const valid = await rollbackFormRef.value?.validate().catch(() => false)
  if (!valid) return

  rollingBack.value = true
  try {
    await reportApi.rollbackDecision(
      (report.value as any).id || (report.value as any).reportId,
      rollbackForm.reason
    )
    ElMessage.success('裁决已成功回滚，状态已恢复为审核中')
    showRollbackDialog.value = false
    rollbackForm.reason = ''
    // 刷新数据，确保状态和裁决结果更新
    await loadReport()
  } catch (err: any) {
    ElMessage.error(err.message || '回滚失败')
  } finally {
    rollingBack.value = false
  }
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.ml-1 { margin-left: 4px; }
.mr-1 { margin-right: 4px; }

.card-header { font-weight: 600; font-size: 14px; }

.file-list { display: flex; flex-direction: column; gap: 8px; }
.file-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 12px; background: var(--el-fill-color-light);
  border-radius: 8px; border: 1px solid var(--el-border-color-lighter);
}
.file-name { font-size: 13px; color: var(--el-text-color-primary); margin: 0; }
.file-hash { font-size: 11px; color: var(--el-text-color-secondary); }

.punishment-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px; background: var(--el-color-danger-light-9);
  border-radius: 6px; border: 1px solid var(--el-color-danger-light-8);
}
.punishment-detail { font-size: 13px; color: var(--el-color-danger); }

.summary-list { display: flex; flex-direction: column; gap: 12px; }
.summary-item { display: flex; justify-content: space-between; align-items: center; font-size: 13px; }
.summary-item .label { color: var(--el-text-color-secondary); }
.summary-item .val { font-weight: 500; }

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}
.truncate { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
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
