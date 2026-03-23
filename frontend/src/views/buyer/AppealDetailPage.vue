<template>
  <div class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="$router.push('/appeals')">
        <el-icon><ArrowLeft /></el-icon>
        返回申诉列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">申诉详情 — {{ appeal?.appealNo }}</h1>
        <div class="flex gap-2">
          <el-tag v-if="appeal?.status === 'PENDING'" type="warning">待处理</el-tag>
          <el-tag v-else-if="appeal?.status === 'UNDER_REVIEW'" type="info">处理中</el-tag>
          <el-tag v-else-if="appeal?.status === 'APPROVED'" type="success">申诉通过</el-tag>
          <el-tag v-else-if="appeal?.status === 'REJECTED'" type="danger">申诉驳回</el-tag>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 申诉信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">申诉信息</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="申诉编号">{{ appeal?.appealNo }}</el-descriptions-item>
              <el-descriptions-item label="关联举报ID">
                <span v-if="appeal?.reportId">{{ appeal.reportId }}</span>
                <span v-else class="text-muted">-</span>
              </el-descriptions-item>
              <el-descriptions-item label="关联处罚ID">
                <span v-if="appeal?.punishmentId">{{ appeal.punishmentId }}</span>
                <span v-else class="text-muted">-</span>
              </el-descriptions-item>
              <el-descriptions-item label="申诉理由">{{ appeal?.reason }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ appeal?.createdAt }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 裁决结果 -->
          <el-card
            v-if="appeal && (appeal.status === 'APPROVED' || appeal.status === 'REJECTED' || appeal.decisionReason)"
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

          <!-- 申诉附件（预留，当前后端暂未实现） -->
          <el-card v-if="appeal?.evidences && appeal.evidences.length" shadow="never">
            <template #header>
              <div class="card-header">申诉补充证据</div>
            </template>
            <div class="file-list">
              <div v-for="(ev, idx) in appeal?.evidences" :key="idx" class="file-item">
                <div class="file-meta">
                  <div class="file-name">{{ ev.fileUrl }}</div>
                  <div class="file-hash monospace">{{ ev.fileHash }}</div>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { appealApi } from '@/api'
import type { Appeal } from '@/api/types'

const route = useRoute()
const appeal = ref<Appeal | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadAppeal()
})

const loadAppeal = async () => {
  loading.value = true
  try {
    const id = route.params.id as string
    appeal.value = await appealApi.getAppealById(id)
  } catch (err: any) {
    ElMessage.error(err.message || '加载申诉详情失败')
  } finally {
    loading.value = false
  }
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
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-3 {
  margin-bottom: 12px;
}

.mb-4 {
  margin-bottom: 16px;
}

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.space-y-4 > * + * {
  margin-top: 16px;
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  background: var(--el-fill-color-extra-light);
}

.file-meta {
  min-width: 0;
}

.file-name {
  font-size: 13px;
  color: var(--el-text-color-primary);
}

.file-hash {
  font-size: 11px;
  color: var(--el-text-color-secondary);
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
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

