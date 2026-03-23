<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">作品审核工作台</h1>
      <p class="page-subtitle">共 {{ works.length }} 件作品，{{ pendingCount }} 件待审核</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="mb-6">
      <el-col v-for="(s, i) in stats" :key="i" :xs="12" :sm="6">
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
          placeholder="搜索作品标题/作者..."
          prefix-icon="Search"
          class="search-input"
          clearable
        />
        <el-radio-group v-model="statusFilter" size="default">
          <el-radio-button label="ALL">全部</el-radio-button>
          <el-radio-button label="PENDING">待审核 ({{ pendingCount }})</el-radio-button>
          <el-radio-button label="APPROVED">已通过</el-radio-button>
          <el-radio-button label="REJECTED">已拒绝</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 作品列表 -->
    <el-card shadow="never">
      <el-table :data="filteredWorks" v-loading="loading" style="width: 100%">
        <el-table-column label="作品" min-width="200">
          <template #default="{ row }">
            <div class="work-info">
              <el-image :src="row.thumbnail" class="work-thumb" fit="cover" />
              <div class="work-text">
                <p class="work-title">{{ row.title }}</p>
                <p class="author text-muted">创作者：{{ row.author }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeTag(row.type || row.workType)">
              {{ getTypeLabel(row.type || row.workType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getAuditTag(row.auditStatus || (row.status === 'PENDING_AUDIT' ? 'PENDING' : row.status === 'ONLINE' ? 'APPROVED' : row.status === 'REJECTED' ? 'REJECTED' : 'DRAFT'))">
              {{ getAuditLabel(row.auditStatus || (row.status === 'PENDING_AUDIT' ? 'PENDING' : row.status === 'ONLINE' ? 'APPROVED' : row.status === 'REJECTED' ? 'REJECTED' : 'DRAFT')) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="敏感词命中" min-width="150">
          <template #default="{ row }">
            <div v-if="sensitiveHits[row.id]" class="hits-tags">
              <el-tag
                v-for="hit in sensitiveHits[row.id]"
                :key="hit"
                size="small"
                type="warning"
                effect="plain"
                class="hit-tag"
              >
                <el-icon class="mr-1"><Warning /></el-icon>{{ hit }}
              </el-tag>
            </div>
            <span v-else class="text-success text-xs">✓ 未命中</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="goDetail(row.id)">详情</el-button>
            <template v-if="row.status === 'PENDING_AUDIT' || row.auditStatus === 'PENDING'">
              <el-button 
                link 
                type="success" 
                size="small" 
                @click="handleApprove(row)"
                :loading="processing === row.id"
              >通过</el-button>
              <el-button 
                link 
                type="danger" 
                size="small" 
                @click="handleReject(row)"
              >驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 驳回弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="驳回作品" width="420px">
      <el-form label-position="top">
        <el-form-item label="驳回原因" required>
          <el-input
            v-model="rejectReason"
            type="textarea"
            :rows="3"
            placeholder="请输入驳回原因，将通知创作者..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="!!processing" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Warning } from '@element-plus/icons-vue'
import { adminApi, workApi } from '@/api'
import type { Work } from '@/api/types'

const router = useRouter()
const works = ref<Work[]>([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref('ALL')
const processing = ref<string | number | null>(null)

onMounted(async () => {
  await loadWorks()
})

const loadWorks = async () => {
  loading.value = true
  try {
    // 获取所有作品，不限制状态
    const response = await adminApi.getPendingWorks({ page: 1, pageSize: 100 })
    const records = response.records || response.list || []
    // 统一字段映射，确保前端能正确显示
    works.value = records.map((work: any) => ({
      ...work,
      id: work.id || work.workId,
      workId: work.workId || work.id,
      // 统一类型字段
      type: work.type || work.workType,
      workType: work.workType || work.type,
      // 统一状态字段映射
      status: work.status || work.auditStatus,
      auditStatus: work.status === 'PENDING_AUDIT' ? 'PENDING' : 
                   work.status === 'ONLINE' ? 'APPROVED' : 
                   work.status === 'REJECTED' ? 'REJECTED' : 
                   work.auditStatus || 'DRAFT',
      // 创作者信息
      author: work.author || work.creatorName || work.creator?.realName || work.creator?.username || '未知',
      creatorName: work.creatorName || work.author || work.creator?.realName || work.creator?.username || '未知',
      // 缩略图
      thumbnail: work.thumbnail || work.fileUrl
    }))
  } catch (err: any) {
    ElMessage.error(err.message || '加载作品列表失败')
  } finally {
    loading.value = false
  }
}

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRejectId = ref<string | number | null>(null)

const pendingCount = computed(() => works.value.filter(w => w.status === 'PENDING_AUDIT').length)

const stats = computed(() => [
  { label: '待审核', value: pendingCount.value, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
  { label: '已通过', value: works.value.filter(w => w.status === 'ONLINE').length, colorClass: 'text-green-600', bgClass: 'bg-green-50' },
  { label: '已拒绝', value: works.value.filter(w => w.status === 'REJECTED').length, colorClass: 'text-red-600', bgClass: 'bg-red-50' },
  { label: '已上链', value: works.value.filter(w => w.evidenceId).length, colorClass: 'text-indigo-600', bgClass: 'bg-indigo-50' },
])

const sensitiveHits: Record<string, string[]> = {
  'w006': ['盗版', '免费下载'],
}

const filteredWorks = computed(() => {
  return works.value.filter(w => {
    // 状态过滤：将前端的PENDING映射为后端的PENDING_AUDIT
    let matchStatus = true
    if (statusFilter.value !== 'ALL') {
      if (statusFilter.value === 'PENDING') {
        matchStatus = w.status === 'PENDING_AUDIT' || w.auditStatus === 'PENDING'
      } else if (statusFilter.value === 'APPROVED') {
        matchStatus = w.status === 'ONLINE' || w.auditStatus === 'APPROVED'
      } else if (statusFilter.value === 'REJECTED') {
        matchStatus = w.status === 'REJECTED' || w.auditStatus === 'REJECTED'
      } else {
        matchStatus = w.status === statusFilter.value || w.auditStatus === statusFilter.value
      }
    }
    
    const matchSearch = !search.value || 
      (w.title || '').toLowerCase().includes(search.value.toLowerCase()) || 
      (w.creatorName || w.author || '').toLowerCase().includes(search.value.toLowerCase())
    return matchStatus && matchSearch
  })
})

const getTypeLabel = (type: string) => {
  const map: any = { IMAGE: '图片', AUDIO: '音频', TEXT: '文本' }
  return map[type] || type
}

const getTypeTag = (type: string) => {
  const map: any = { IMAGE: '', AUDIO: 'success', TEXT: 'warning' }
  return map[type] || 'info'
}

const getAuditLabel = (status: string) => {
  const map: any = { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已驳回' }
  return map[status] || '草稿'
}

const getAuditTag = (status: string) => {
  const map: any = { APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }
  return map[status] || 'info'
}

const goDetail = (id?: string | number) => {
  if (id == null) return
  router.push(`/admin/works/${id}`)
}

const handleApprove = async (row: Work) => {
  await ElMessageBox.confirm(`确认通过作品《${row.title}》的审核吗？`, '通过审核')
  processing.value = row.id ?? row.workId ?? null
  try {
    // 使用字符串ID，避免大整数精度丢失
    const workId = String(row.id || row.workId || '')
    if (!workId || workId === '0' || workId === 'null' || workId === 'undefined') {
      ElMessage.error('作品ID无效')
      return
    }
    await workApi.auditWork(workId, 'APPROVE')
    await loadWorks()
    ElMessage.success('审核已通过，作品已上架')
  } catch (err: any) {
    console.error('审核失败:', err)
    const errorMsg = err.response?.data?.msg || err.message || '审核失败'
    ElMessage.error(errorMsg)
  } finally {
    processing.value = null
  }
}

const handleReject = (row: any) => {
  currentRejectId.value = row.id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  const id = currentRejectId.value
  if (!id) return
  processing.value = id
  try {
    // 使用字符串ID，避免大整数精度丢失
    const workId = String(id)
    if (!workId || workId === '0' || workId === 'null' || workId === 'undefined') {
      ElMessage.error('作品ID无效')
      return
    }
    await workApi.auditWork(workId, 'REJECT', rejectReason.value)
    await loadWorks()
    rejectDialogVisible.value = false
    ElMessage.warning('作品已被驳回')
  } catch (err: any) {
    console.error('驳回失败:', err)
    const errorMsg = err.response?.data?.msg || err.message || '驳回失败'
    ElMessage.error(errorMsg)
  } finally {
    processing.value = null
  }
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.mr-1 { margin-right: 4px; }

.stat-card { padding: 16px; border-radius: 12px; }
.stat-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.stat-value { font-size: 20px; font-weight: 700; }

.bg-orange-50 { background-color: #fff7ed; }
.bg-green-50 { background-color: #f0fdf4; }
.bg-red-50 { background-color: #fef2f2; }
.bg-indigo-50 { background-color: #eef2ff; }

.text-orange-600 { color: #ea580c; }
.text-green-600 { color: #16a34a; }
.text-red-600 { color: #dc2626; }
.text-indigo-600 { color: #4f46e5; }

.filter-row { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }
.search-input { width: 240px; }

.work-info { display: flex; align-items: center; gap: 12px; }
.work-thumb { width: 40px; height: 40px; border-radius: 6px; flex-shrink: 0; }
.work-title { margin: 0; font-size: 14px; font-weight: 500; color: #1e293b; }
.author { margin: 0; font-size: 12px; }

.hits-tags { display: flex; flex-wrap: wrap; gap: 4px; }
.hit-tag { border-radius: 4px; }

.text-muted { color: #94a3b8; }
.text-success { color: var(--el-color-success); }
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
