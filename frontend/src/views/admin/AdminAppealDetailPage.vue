<template>
  <div v-if="appeal" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="router.push('/admin/appeals')">
        <el-icon><ArrowLeft /></el-icon>
        返回申诉工作台
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">申诉详情 — {{ appeal.appealNo }}</h1>
        <div class="flex gap-2">
          <el-tag size="small" :type="getStatusTagType(appeal.status)">
            {{ getStatusText(appeal.status) }}
          </el-tag>
        </div>
      </div>
    </div>

    <el-row :gutter="24">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 申诉信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">申诉信息</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="申诉人ID">
                <span>{{ appeal.appellantId || '-' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="关联举报">
                <el-link
                  v-if="appeal.reportId"
                  type="primary"
                  @click="router.push(`/admin/reports/${appeal.reportId}`)"
                >
                  举报工单 #{{ appeal.reportId }}
                </el-link>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="关联处罚ID">
                <span>{{ appeal.punishmentId || '-' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="申诉理由">
                {{ appeal.reason }}
              </el-descriptions-item>
              <el-descriptions-item label="提交时间">
                {{ appeal.createdAt || '-' }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 复核结果 -->
          <el-card
            v-if="appeal.status === 'APPROVED' || appeal.status === 'REJECTED' || appeal.decisionReason"
            shadow="never"
            :class="['decision-card', appeal.status === 'APPROVED' ? 'upheld' : 'rejected']"
          >
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon v-if="appeal.status === 'APPROVED'" color="var(--el-color-success)">
                  <CircleCheck />
                </el-icon>
                <el-icon v-else color="var(--el-color-info)">
                  <CircleClose />
                </el-icon>
                复核结果
              </div>
            </template>
            <el-descriptions :column="1" size="small">
              <el-descriptions-item label="结论">
                <el-tag :type="appeal.status === 'APPROVED' ? 'success' : 'info'">
                  {{ appeal.status === 'APPROVED' ? '申诉通过' : '申诉驳回' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="说明">
                {{ appeal.decisionReason || '管理员暂未填写说明' }}
              </el-descriptions-item>
              <el-descriptions-item label="裁决时间">
                {{ appeal.decidedAt || '-' }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
  <el-empty v-else description="申诉记录不存在" />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { appealApi } from '@/api'
import type { Appeal } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const appeal = ref<Appeal | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadAppeal()
})

const loadAppeal = async () => {
  loading.value = true
  try {
    appeal.value = await appealApi.getAppealById(id)
  } catch (err: any) {
    ElMessage.error(err.message || '加载申诉详情失败')
  } finally {
    loading.value = false
  }
}

const getStatusText = (status?: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    UNDER_REVIEW: '审核中',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[status || ''] || status || '未知'
}

const getStatusTagType = (status?: string) => {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'danger'
  if (status === 'UNDER_REVIEW') return 'warning'
  return 'info'
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0 0 4px 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.space-y-4 > * + * {
  margin-top: 16px;
}

.decision-card.upheld {
  background-color: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-8);
}

.decision-card.rejected {
  background-color: var(--el-color-info-light-9);
  border-color: var(--el-color-info-light-8);
}
</style>

