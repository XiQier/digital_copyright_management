<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">举报处理工作台</h1>
      <p class="page-subtitle">共 {{ reports.length }} 个工单，{{ pendingCount }} 个待裁决</p>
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

    <!-- 过滤器 -->
    <el-card shadow="never" class="mb-4">
      <div class="filter-row">
        <el-input
          v-model="search"
          placeholder="搜索工单号/作品..."
          prefix-icon="Search"
          class="search-input"
          clearable
        />
        <el-radio-group v-model="statusFilter" size="default">
          <el-radio-button label="ALL">全部</el-radio-button>
          <el-radio-button label="PENDING">待处理 ({{ pendingCount }})</el-radio-button>
          <el-radio-button label="DECIDED">已裁决</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 举报列表 -->
    <el-card shadow="never">
      <el-table :data="filteredReports" v-loading="loading" style="width: 100%">
        <el-table-column prop="reportNo" label="工单" width="140">
          <template #default="{ row }">
            <span class="font-600">{{ row.reportNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reporterId" label="举报人ID" width="120" />
        <el-table-column prop="targetWorkId" label="关联作品ID" min-width="120" />
        <el-table-column label="状态" width="160">
          <template #default="{ row }">
            <div class="status-tags">
              <el-tag size="small" :type="row.status === 'DECIDED' ? 'success' : 'warning'">
                {{ getStatusLabel(row.status) }}
              </el-tag>
              <el-tag v-if="row.status === 'DECIDED' && row.decision" size="small" :type="row.decision === 'ACCEPTED' ? 'danger' : 'info'" class="ml-1">
                {{ row.decision === 'ACCEPTED' ? '成立' : '不成立' }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="证据" width="100">
          <template #default="{ row }">
            {{ (row.evidences && row.evidences.length) || 0 }} 份
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="120">
          <template #default="{ row }">
            {{ row.createdAt ? (typeof row.createdAt === 'string' ? row.createdAt.split(' ')[0] : row.createdAt) : 'N/A' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="goDetail(String(row.reportId || row.id))">详情</el-button>
            <el-button 
              v-if="row.status !== 'DECIDED'" 
              link 
              type="primary" 
              size="small" 
              @click="openDecide(row)"
            >裁决</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 裁决弹窗 -->
    <el-dialog v-model="decideVisible" title="举报裁决" width="420px">
      <el-form label-position="top">
        <el-form-item label="裁决结论" required>
          <div class="flex gap-3 w-full">
            <el-button 
              :type="decideForm.result === 'ACCEPTED' ? 'danger' : ''" 
              class="flex-1"
              @click="decideForm.result = 'ACCEPTED'"
            >举报成立</el-button>
            <el-button 
              :type="decideForm.result === 'REJECTED' ? 'info' : ''" 
              class="flex-1"
              @click="decideForm.result = 'REJECTED'"
            >不成立</el-button>
          </div>
        </el-form-item>
        <el-form-item label="裁决依据" required>
          <el-input
            v-model="decideForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入裁决依据及处理说明..."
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
        >确认裁决</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { reportApi } from '@/api'
import type { Report } from '@/api/types'

const router = useRouter()
const reports = ref<Report[]>([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref('ALL')
const processing = ref(false)
const accepting = ref(false)

onMounted(async () => {
  await loadReports()
})

const loadReports = async () => {
  loading.value = true
  try {
    reports.value = await reportApi.getAllReports()
  } catch (err: any) {
    ElMessage.error(err.message || '加载举报列表失败')
  } finally {
    loading.value = false
  }
}

const decideVisible = ref(false)
const currentReport = ref<any>(null)
const decideForm = reactive({
  result: '',
  reason: ''
})

const getStatusLabel = (status?: string) => {
  const map: Record<string, string> = {
    SUBMITTED: '已提交',
    REVIEWING: '审核中',
    DECIDED: '已裁决',
    PENDING: '待处理'
  }
  return map[status || ''] || status || '未知'
}

const pendingCount = computed(() => reports.value.filter(r => r.status !== 'DECIDED').length)

const stats = computed(() => [
  { label: '待裁决', value: pendingCount.value, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
  { label: '已裁决-成立', value: reports.value.filter(r => r.decision === 'ACCEPTED').length, colorClass: 'text-red-600', bgClass: 'bg-red-50' },
  { label: '已裁决-不成立', value: reports.value.filter(r => r.decision === 'REJECTED').length, colorClass: 'text-slate-600', bgClass: 'bg-slate-50' },
])

const filteredReports = computed(() => {
  return reports.value.filter(r => {
    // 状态筛选逻辑
    let matchStatus = true
    if (statusFilter.value === 'PENDING') {
      // 待处理：包含所有非已裁决的状态（SUBMITTED、REVIEWING等）
      matchStatus = r.status !== 'DECIDED'
    } else if (statusFilter.value === 'DECIDED') {
      // 已裁决：只显示已裁决的
      matchStatus = r.status === 'DECIDED'
    } else {
      // 全部：显示所有
      matchStatus = true
    }
    
    // 搜索筛选
    const matchSearch = !search.value || 
      (r.reportNo || '').toLowerCase().includes(search.value.toLowerCase()) || 
      String(r.targetWorkId || '').includes(search.value)
    
    return matchStatus && matchSearch
  })
})

const goDetail = (id: string | number) => router.push(`/admin/reports/${id}`)

const openDecide = async (row: any) => {
  currentReport.value = row
  decideForm.result = ''
  decideForm.reason = ''

  // 如果当前状态还是已提交（SUBMITTED），先调用受理接口，将状态置为 REVIEWING
  if (row.status === 'SUBMITTED') {
    try {
      accepting.value = true
      const id = (row as any).id || (row as any).reportId
      await reportApi.startReview(id)
      ElMessage.success('已受理该举报，状态已更新为审核中')
      // 重新加载列表以获取最新状态
      await loadReports()
    } catch (err: any) {
      ElMessage.error(err.message || '受理举报失败')
      accepting.value = false
      return
    }
    accepting.value = false
  }

  decideVisible.value = true
}

const handleDecide = async () => {
  if (!currentReport.value || !decideForm.result) return
  processing.value = true
  try {
    await reportApi.decideReport(
      (currentReport.value as any).id || (currentReport.value as any).reportId,
      decideForm.result as 'ACCEPTED' | 'REJECTED',
      decideForm.reason
    )
    decideVisible.value = false
    ElMessage.success('裁决已提交')
    await loadReports()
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
.bg-red-50 { background-color: #fef2f2; }
.bg-slate-50 { background-color: #f8fafc; }

.text-orange-600 { color: #ea580c; }
.text-red-600 { color: #dc2626; }
.text-slate-600 { color: #475569; }

.filter-row { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }
.search-input { width: 240px; }

.status-tags { display: flex; gap: 4px; flex-wrap: wrap; }
.font-600 { font-weight: 600; }
.text-muted { color: #94a3b8; }
.text-success { color: #16a34a; }
.text-xs { font-size: 12px; }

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
