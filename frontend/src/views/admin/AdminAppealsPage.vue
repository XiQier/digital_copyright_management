<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">申诉复核工作台</h1>
      <p class="page-subtitle">共 {{ appeals.length }} 个申诉，{{ pendingCount }} 个待复核</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="mb-6">
      <el-col v-for="(s, i) in stats" :key="i" :xs="24" :sm="8">
        <div :class="['stat-card', s.bgClass]">
          <p class="stat-label">{{ s.label }}</p>
          <p :class="['stat-value', s.colorClass]">{{ s.value }}</p>
        </div>
      </el-col>
    </el-row>

    <!-- 申诉列表 -->
    <div class="space-y-4">
      <el-card v-for="appeal in appeals" :key="appeal.id" shadow="hover" class="appeal-card">
        <div class="card-header-row">
          <div class="header-left">
            <div class="title-row">
              <span class="appeal-no">{{ appeal.appealNo }}</span>
              <el-tag size="small" :type="getStatusType(appeal.status)">{{ getStatusLabel(appeal.status) }}</el-tag>
            </div>
            <p class="meta text-muted">
              申诉人ID：{{ appeal.appellantId || appeal.id }} · 关联举报：{{ appeal.reportId }}
            </p>
          </div>
          <div class="header-right">
            <el-button link type="primary" @click="goDetail(String(appeal.appealId || appeal.id))">详情</el-button>
            <el-button 
              v-if="appeal.status === 'PENDING' || appeal.status === 'UNDER_REVIEW'" 
              link 
              type="primary" 
              :icon="DocumentChecked"
              @click="openDecide(appeal)"
            >复核</el-button>
          </div>
        </div>

        <div class="appeal-body">
          <p class="reason">{{ appeal.reason }}</p>
          <div class="footer-row">
            <span class="time text-muted">提交时间：{{ appeal.createdAt }}</span>
          </div>
          
          <div v-if="appeal.decisionReason || appeal.status === 'APPROVED' || appeal.status === 'REJECTED'" class="decision-box mt-3">
            <p class="decision-text">
              <span class="font-600">复核结果：</span>
              {{ appeal.decisionReason || (appeal.status === 'APPROVED' ? '申诉通过' : appeal.status === 'REJECTED' ? '申诉驳回' : '') }}
            </p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 复核弹窗 -->
    <el-dialog v-model="decideVisible" title="申诉复核" width="420px">
      <el-alert
        title="注意：若复核通过，将回滚相关处罚"
        type="warning"
        :closable="false"
        show-icon
        class="mb-4"
      />
      
      <el-form label-position="top">
        <el-form-item label="裁决结论" required>
          <div class="flex gap-3 w-full">
            <el-button 
              :type="decideForm.result === 'APPROVED' ? 'success' : ''" 
              class="flex-1"
              @click="decideForm.result = 'APPROVED'"
            >✓ 复核通过</el-button>
            <el-button 
              :type="decideForm.result === 'REJECTED' ? 'danger' : ''" 
              class="flex-1"
              @click="decideForm.result = 'REJECTED'"
            >✗ 驳回申诉</el-button>
          </div>
        </el-form-item>
        <el-form-item label="复核意见" required>
          <el-input
            v-model="decideForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入复核意见..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="decideVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          :loading="processing" 
          :disabled="!decideForm.result || !decideForm.reason"
          @click="handleDecide"
        >确认复核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DocumentChecked } from '@element-plus/icons-vue'
import { appealApi } from '@/api'
import type { Appeal } from '@/api/types'

const router = useRouter()
const appeals = ref<Appeal[]>([])
const loading = ref(false)
const processing = ref(false)

onMounted(async () => {
  await loadAppeals()
})

const loadAppeals = async () => {
  loading.value = true
  try {
    appeals.value = await appealApi.getAllAppeals()
  } catch (err: any) {
    ElMessage.error(err.message || '加载申诉列表失败')
  } finally {
    loading.value = false
  }
}

const decideVisible = ref(false)
const currentAppeal = ref<any>(null)
const decideForm = reactive({
  result: '',
  reason: ''
})

const pendingCount = computed(() => appeals.value.filter(a => a.status === 'PENDING' || a.status === 'UNDER_REVIEW').length)

const stats = computed(() => [
  { label: '待复核', value: pendingCount.value, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
  { label: '已通过', value: appeals.value.filter(a => a.status === 'APPROVED').length, colorClass: 'text-green-600', bgClass: 'bg-green-50' },
  { label: '已驳回', value: appeals.value.filter(a => a.status === 'REJECTED').length, colorClass: 'text-red-600', bgClass: 'bg-red-50' },
])

const getStatusLabel = (s?: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    UNDER_REVIEW: '审核中',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[s || ''] || s || '未知'
}
const getStatusType = (s?: string) => {
  return s === 'APPROVED' ? 'success' : s === 'REJECTED' ? 'danger' : 'warning'
}

const goDetail = (id: string | number) => {
  router.push(`/admin/appeals/${id}`)
}

const openDecide = (appeal: any) => {
  currentAppeal.value = appeal
  decideForm.result = ''
  decideForm.reason = ''
  decideVisible.value = true
}

const handleDecide = async () => {
  if (!currentAppeal.value || !decideForm.result) return
  processing.value = true
  try {
    const appealId = currentAppeal.value.appealId || currentAppeal.value.id
    // 使用字符串ID，避免雪花ID在 Number 中精度丢失
    await appealApi.decideAppeal(String(appealId), decideForm.result as 'APPROVED' | 'REJECTED', decideForm.reason)
    decideVisible.value = false
    ElMessage.success('申诉裁决已提交')
    await loadAppeals()
  } catch (err: any) {
    ElMessage.error(err.message || '裁决失败')
  } finally {
    processing.value = false
  }
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.ml-1 { margin-left: 4px; }

.stat-card { padding: 16px; border-radius: 12px; }
.stat-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.stat-value { font-size: 20px; font-weight: 700; }

.bg-orange-50 { background-color: #fff7ed; }
.bg-green-50 { background-color: #f0fdf4; }
.bg-red-50 { background-color: #fef2f2; }

.text-orange-600 { color: #ea580c; }
.text-green-600 { color: #16a34a; }
.text-red-600 { color: #dc2626; }

.appeal-card :deep(.el-card__body) { padding: 20px; }

.card-header-row { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.appeal-no { font-size: 14px; font-weight: 600; color: var(--el-text-color-primary); }
.meta { font-size: 12px; }

.reason { font-size: 13px; color: var(--el-text-color-regular); margin: 0 0 12px; line-height: 1.6; }
.time { font-size: 11px; }

.decision-box {
  padding: 12px; background: var(--el-fill-color-light);
  border-radius: 8px; border-top: 1px solid var(--el-border-color-lighter);
}
.decision-text { font-size: 12px; margin: 0; }

.font-600 { font-weight: 600; }
.text-muted { color: #94a3b8; }
.w-full { width: 100%; }
.space-y-4 > * + * { margin-top: 16px; }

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

.el-card {
  border-radius: 12px;
}
</style>
