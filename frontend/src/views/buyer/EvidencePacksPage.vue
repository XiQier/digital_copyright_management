<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">证据包</h1>
      <p class="page-subtitle">维权证据包列表，包含CA签名与TSA时间戳</p>
    </div>

    <el-empty v-if="evidencePacks.length === 0" description="暂无证据包" />

    <div v-else class="space-y-4">
      <el-card
        v-for="ep in evidencePacks"
        :key="ep.id"
        shadow="hover"
        class="evidence-card"
        @click="$router.push(`/evidence-packs/${ep.id}`)"
      >
        <div class="flex-between mb-3">
          <div class="flex items-center gap-3">
            <span class="evidence-no">证据包 #{{ ep.id }}</span>
            <el-tag :type="getStatusTag(ep.status)" size="small">{{ getStatusLabel(ep.status) }}</el-tag>
          </div>
          <el-icon class="text-muted"><ArrowRight /></el-icon>
        </div>

        <el-row :gutter="20">
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <span class="label">关联类型</span>
              <span class="value">{{ ep.relatedType }}</span>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <span class="label">CA签名</span>
              <span :class="['value', (ep.caSignStatus === 'DONE' || ep.caSignStatus === ('SIGNED' as typeof ep.caSignStatus)) ? 'text-success' : 'text-warning']">
                {{ ep.caSignStatus === 'DONE' || ep.caSignStatus === ('SIGNED' as typeof ep.caSignStatus) ? '✓ 已签名' : '待签名' }}
              </span>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <span class="label">TSA时间戳</span>
              <span :class="['value', (ep.tsaStatus === 'DONE' || ep.tsaStatus === ('STAMPED' as typeof ep.tsaStatus)) ? 'text-success' : 'text-warning']">
                {{ ep.tsaStatus === 'DONE' || ep.tsaStatus === ('STAMPED' as typeof ep.tsaStatus) ? '✓ 已盖戳' : '待盖戳' }}
              </span>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <span class="label">生成时间</span>
              <span class="value">{{ ep.createdAt ? (typeof ep.createdAt === 'string' ? ep.createdAt.split(' ')[0] : ep.createdAt) : 'N/A' }}</span>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { evidenceApi } from '@/api'
import type { EvidencePackage } from '@/api/types'

const router = useRouter()
const evidencePacks = ref<EvidencePackage[]>([])
const loading = ref(false)

onMounted(async () => {
  await loadPacks()
})

const loadPacks = async () => {
  loading.value = true
  try {
    const response = await evidenceApi.getMyPackages({ page: 1, pageSize: 100 })
    evidencePacks.value = Array.isArray(response) ? response : (response.records || response.list || [])
  } catch (err: any) {
    ElMessage.error(err.message || '加载证据包列表失败')
  } finally {
    loading.value = false
  }
}

const goDetail = (id: number | string) => {
  router.push(`/evidence-packs/${id}`)
}

const getStatusTag = (status: string) => {
  const map: Record<string, string> = {
    READY: 'success',
    GENERATING: 'warning',
    FAILED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    READY: '已就绪',
    GENERATING: '生成中',
    FAILED: '生成失败'
  }
  return map[status] || status
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}

.mb-4 {
  margin-bottom: 16px;
}

.subtitle {
  margin: 0 0 16px;
  color: var(--el-text-color-secondary);
}

.evidence-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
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

.evidence-no {
  font-weight: 600;
  font-size: 14px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-item .label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.meta-item .value {
  font-size: 13px;
  color: var(--el-text-color-primary);
}

.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }
.text-muted { color: var(--el-text-color-secondary); }

.space-y-4 > * + * {
  margin-top: 16px;
}
</style>
