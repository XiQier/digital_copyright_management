<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { contractApi } from '@/api'
import type { Contract } from '@/api/types'

const router = useRouter()
const contracts = ref<Contract[]>([])
const loading = ref(false)

onMounted(async () => {
  await loadContracts()
})

const loadContracts = async () => {
  loading.value = true
  try {
    const list = await contractApi.getMyContracts()
    contracts.value = Array.isArray(list) ? list : []
  } catch (err: any) {
    ElMessage.error(err.message || '加载合同列表失败')
  } finally {
    loading.value = false
  }
}

const getStatusTag = (status: string) => {
  return status === 'SIGNED' ? 'success' : 'warning'
}

const getStatusLabel = (status: string) => {
  return status === 'SIGNED' ? '已签署' : '草稿'
}
</script>

<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">我的合同</h1>
      <p class="page-subtitle">数字版权授权合同管理</p>
    </div>

    <el-empty v-if="contracts.length === 0" description="暂无合同记录">
      <template #image>
        <el-icon size="40" color="#dcdfe6"><Document /></el-icon>
      </template>
    </el-empty>

    <div v-else class="space-y-4">
      <el-card
        v-for="con in contracts"
        :key="String(con.id || con.contractId || '')"
        shadow="hover"
        class="contract-card"
        @click="$router.push(`/contracts/${String(con.id || con.contractId || '')}`)"
      >
        <div class="header">
          <div class="left">
            <span class="label">合同号</span>
            <span class="no">{{ con.contractNo }}</span>
            <el-tag :type="getStatusTag(con.status)" size="small">{{ getStatusLabel(con.status) }}</el-tag>
          </div>
          <el-icon class="text-muted"><ArrowRight /></el-icon>
        </div>

        <div class="work-title">{{ con.workTitle }}</div>

        <el-row :gutter="12" class="meta">
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <div class="meta-label">关联订单</div>
              <div class="meta-val monospace">{{ con.orderId }}</div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <div class="meta-label">买方签署</div>
              <div :class="['meta-val', con.buyerSigned ? 'text-success' : 'text-warning']">
                {{ con.buyerSigned ? '✓ 已签署' : '待签署' }}
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <div class="meta-label">卖方签署</div>
              <div :class="['meta-val', con.creatorSigned ? 'text-success' : 'text-warning']">
                {{ con.creatorSigned ? '✓ 已签署' : '待签署' }}
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6">
            <div class="meta-item">
              <div class="meta-label">签署时间</div>
              <div class="meta-val">
                {{ (con.buyerSignedAt || con.creatorSignedAt || con.signedAt) 
                  ? ((con.buyerSignedAt || con.creatorSignedAt || con.signedAt) as string).split('T')[0] 
                  : '待签署' }}
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </div>
  </div>
</template>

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

.mb-4 { margin-bottom: 16px; }

.contract-card {
  cursor: pointer;
  border-radius: 12px;
}

.contract-card :deep(.el-card__body) {
  padding: 16px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.no {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.work-title {
  font-size: 14px;
  color: var(--el-text-color-primary);
  margin-bottom: 12px;
}

.meta {
  font-size: 12px;
}

.meta-item {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 10px 12px;
}

.meta-label {
  color: var(--el-text-color-secondary);
  margin-bottom: 4px;
}

.meta-val {
  color: var(--el-text-color-primary);
}

.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }
.text-muted { color: var(--el-text-color-secondary); }

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.space-y-4 > * + * { margin-top: 16px; }
</style>
