<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Box } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { tradeApi } from '@/api'
import type { Order } from '@/api/types'

const router = useRouter()
const statusFilter = ref('ALL')
const orders = ref<Order[]>([])
const loading = ref(false)

onMounted(async () => {
  await loadOrders()
})

const loadOrders = async () => {
  loading.value = true
  try {
    orders.value = await tradeApi.getOrders()
  } catch (err: any) {
    ElMessage.error(err.message || '加载订单列表失败')
  } finally {
    loading.value = false
  }
}

const filteredOrders = computed(() => {
  return orders.value.filter(o => statusFilter.value === 'ALL' || o.status === statusFilter.value)
})

const statusText: Record<string, string> = {
  PAID: '已支付',
  CREATED: '待支付',
  CANCELLED: '已取消',
}

const statusType: Record<string, 'success' | 'warning' | 'info'> = {
  PAID: 'success',
  CREATED: 'warning',
  CANCELLED: 'info',
}

const goDetail = (id: number | string) => {
  router.push(`/orders/${id}`)
}
</script>

<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">我的订单</h1>
      <p class="page-subtitle">共 {{ orders.length }} 笔订单</p>
    </div>

    <!-- 状态筛选 -->
    <div class="filter-tabs mb-4">
      <el-radio-group v-model="statusFilter" size="small">
        <el-radio-button label="ALL">全部</el-radio-button>
        <el-radio-button label="CREATED">待支付</el-radio-button>
        <el-radio-button label="PAID">已支付</el-radio-button>
        <el-radio-button label="CANCELLED">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 订单列表 -->
    <div v-if="filteredOrders.length === 0" class="empty-state">
      <el-empty description="暂无相关订单">
        <template #image>
          <el-icon size="48" color="#dcdfe6"><Box /></el-icon>
        </template>
      </el-empty>
    </div>

    <div v-else class="order-list">
      <el-card
        v-for="order in filteredOrders"
        :key="String((order as any).id || (order as any).orderId || order.orderNo)"
        shadow="hover"
        class="order-card mb-3"
        @click="goDetail(String((order as any).id || (order as any).orderId || ''))"
      >
        <div class="order-header">
          <div class="header-left">
            <span class="label">订单号</span>
            <span class="order-no">{{ order.orderNo }}</span>
          </div>
          <div class="header-right">
            <el-tag :type="statusType[order.status]" size="small">{{ statusText[order.status] }}</el-tag>
            <el-icon class="text-muted ml-2"><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="order-content">
          <div class="order-works">
            <div
              v-for="item in (order.items || [])"
              :key="(item as any).id || (item as any).orderItemId || (item as any).workId"
              class="work-row"
            >
              <el-image
                :src="(item as any).thumbnail || (item as any).fileUrl"
                class="work-thumb"
                fit="cover"
              />
              <div class="work-text">
                <p class="work-title-row">{{ (item as any).workTitle || '作品' }}</p>
                <p class="work-sub">
                  <span class="sub-time">下单时间：{{ order.createdAt }}</span>
                  <span class="work-type">{{ (item as any).workType || '' }}</span>
                  <span class="work-price">¥{{ ((item as any).price || 0).toFixed(2) }}</span>
                </p>
              </div>
            </div>
          </div>
          <div class="order-meta">
            <div class="amount">¥{{ order.totalAmount ?? order.amount ?? 0 }}</div>
            <div v-if="order.status === 'CREATED'" class="pending-hint">
              <span v-if="!order.termsSigned" class="text-warning">待签署条款</span>
              <span v-else class="text-primary">待支付</span>
            </div>
          </div>
        </div>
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

.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.ml-2 { margin-left: 8px; }

.order-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
}

.order-card :deep(.el-card__body) {
  padding: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  margin-bottom: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-left .label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.order-no {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.header-right {
  display: flex;
  align-items: center;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.work-title {
  margin: 0 0 4px;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.time {
  margin: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.order-works {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.work-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.work-info {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.work-thumb {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  flex-shrink: 0;
}

.work-text {
  min-width: 0;
}

.work-title-row {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.work-sub {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.sub-time {
  flex-shrink: 0;
}

.work-type {
  color: var(--el-text-color-secondary);
}

.work-price {
  color: var(--el-color-primary);
  font-weight: 600;
}

.order-meta {
  text-align: right;
}

.amount {
  font-size: 18px;
  font-weight: 700;
  color: var(--el-color-primary);
}

.pending-hint {
  font-size: 12px;
  margin-top: 4px;
}

.text-warning { color: var(--el-color-warning); }
.text-primary { color: var(--el-color-primary); }
.text-muted { color: var(--el-text-color-secondary); }

.empty-state {
  padding: 60px 0;
}
</style>
