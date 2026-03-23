<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">确权上链</h1>
      <p class="page-subtitle">为已审核通过的作品发起区块链存证，建立永久版权证明</p>
    </div>

    <!-- 什么是确权上链 -->
    <div class="info-banner mb-6">
      <div class="banner-icon">
        <el-icon><Link /></el-icon>
      </div>
      <div class="banner-content">
        <h3 class="banner-title">什么是确权上链？</h3>
        <p class="banner-desc">
          确权上链是将作品的文件哈希（fileHash）记录到以太坊区块链上，生成不可篡改的版权证明。
          上链后，任何人都可以通过 txHash 在区块链浏览器上验证版权归属，有效防止侵权纠纷。
        </p>
      </div>
    </div>

    <!-- 流程展示 -->
    <el-row :gutter="16" class="mb-8">
      <el-col v-for="s in processSteps" :key="s.step" :xs="12" :sm="6">
        <div :class="['process-card', s.done ? 'done' : 'todo']">
          <div :class="['step-dot', s.done ? 'done' : 'todo']">
            <el-icon v-if="s.done"><Check /></el-icon>
            <span v-else>{{ s.step }}</span>
          </div>
          <p class="step-title">{{ s.title }}</p>
          <p class="step-desc text-muted">{{ s.desc }}</p>
        </div>
      </el-col>
    </el-row>

    <!-- 可操作列表 -->
    <h3 class="section-title mb-4">可操作的作品</h3>
    <div v-if="approvedWorks.length === 0" class="empty-placeholder">
      <el-empty description="暂无待上链作品" />
    </div>
    <div v-else class="works-list">
      <el-card
        v-for="work in approvedWorks"
        :key="work.id"
        shadow="hover"
        class="work-item-card mb-3"
      >
        <div class="work-item-content">
          <el-image :src="work.thumbnail" class="work-thumb" fit="cover" />
          <div class="work-info">
            <div class="work-title-row">
              <h4 class="work-title">{{ work.title }}</h4>
              <el-tag size="small" :type="getTypeTag(work.type)">{{ getTypeLabel(work.type) }}</el-tag>
            </div>
            <p class="work-date text-muted">{{ work.createdAt }}</p>
          </div>
          <div class="work-action">
            <div v-if="work.evidenceId || work.isOnChain" class="status-ok">
              <el-icon><CircleCheck /></el-icon>
              <span>已上链</span>
            </div>
            <el-button
              v-else
              type="primary"
              size="small"
              @click="$router.push(`/creator/works/${work.id}/evidence`)"
            >
              <el-icon class="mr-1"><Link /></el-icon>
              立即上链
              <el-icon class="ml-1"><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Link, Check, CircleCheck, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { workApi } from '@/api'
import type { Work } from '@/api/types'

const approvedWorks = ref<Work[]>([])
const loading = ref(false)

onMounted(async () => {
  await loadWorks()
})

const loadWorks = async () => {
  loading.value = true
  try {
    const response = await workApi.getWorks({ status: 'ONLINE', page: 1, pageSize: 100 })
    const records = response.records || response.list || []
    approvedWorks.value = records.map((work: any) => ({
      ...work,
      id: work.id || work.workId,
      workId: work.workId || work.id,
      type: work.type || work.workType,
      workType: work.workType || work.type,
      evidenceId: work.evidenceId,
      isOnChain: work.isOnChain ?? !!work.evidenceId,
      thumbnail: work.thumbnail || work.fileUrl
    }))
  } catch (err: any) {
    ElMessage.error(err.message || '加载作品列表失败')
  } finally {
    loading.value = false
  }
}

const processSteps = [
  { step: 1, title: '上传作品', desc: '创作者上传文件，系统计算 fileHash', done: true },
  { step: 2, title: '提交审核', desc: '管理员审核内容合规性', done: true },
  { step: 3, title: '审核通过', desc: '作品通过平台审核', done: true },
  { step: 4, title: '发起上链', desc: '数字签名后上传区块链', done: false },
]

const getTypeLabel = (type?: string) => {
  const map: any = { IMAGE: '图片', AUDIO: '音频', TEXT: '文本' }
  return map[type || ''] || type || ''
}

const getTypeTag = (type?: string) => {
  const map: any = { IMAGE: '', AUDIO: 'success', TEXT: 'warning' }
  return map[type || ''] || 'info'
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.mb-8 { margin-bottom: 32px; }
.mr-1 { margin-right: 4px; }
.ml-1 { margin-left: 4px; }

.info-banner {
  display: flex;
  gap: 16px;
  padding: 20px;
  background-color: var(--el-color-primary-light-9);
  border: 1px solid var(--el-color-primary-light-8);
  border-radius: 12px;
}

.banner-icon {
  width: 40px;
  height: 40px;
  background-color: var(--el-color-primary-light-8);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: var(--el-color-primary);
  flex-shrink: 0;
}

.banner-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-color-primary-dark-2);
}

.banner-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--el-color-primary);
}

.process-card {
  padding: 16px;
  border-radius: 12px;
  border: 1px solid transparent;
}

.process-card.done {
  background-color: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-8);
}

.process-card.todo {
  background-color: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary-light-8);
}

.step-dot {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
}

.step-dot.done { background-color: var(--el-color-success); }
.step-dot.todo { background-color: var(--el-color-primary); }

.step-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.step-desc {
  margin: 0;
  font-size: 12px;
  line-height: 1.4;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.work-item-card :deep(.el-card__body) {
  padding: 12px 16px;
}

.work-item-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.work-thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  flex-shrink: 0;
}

.work-info {
  flex: 1;
  min-width: 0;
}

.work-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.work-title {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.work-date {
  margin: 0;
  font-size: 12px;
}

.status-ok {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--el-color-success);
  font-weight: 500;
}

.text-muted { color: var(--el-text-color-secondary); }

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
