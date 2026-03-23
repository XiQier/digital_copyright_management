<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Document,
  Lock,
  CreditCard,
  Check,
  Key
} from '@element-plus/icons-vue'
import { tradeApi } from '@/api'
import type { Order } from '@/api/types'

const route = useRoute()
const router = useRouter()

const order = ref<Order | null>(null)
const loading = ref(false)
const termsSigned = ref(false)
const paid = ref(false)

onMounted(async () => {
  await loadOrder()
})

const loadOrder = async () => {
  loading.value = true
  try {
    // 使用字符串ID避免精度损失
    const orderId = route.params.id as string
    order.value = await tradeApi.getOrderById(orderId)
    // 检查是否已签署条款（从后端返回的 OrderVO 中获取）
    termsSigned.value = order.value?.termsSigned ?? false
    paid.value = order.value?.status === 'PAID'
  } catch (err: any) {
    ElMessage.error(err.message || '加载订单详情失败')
  } finally {
    loading.value = false
  }
}

const signing = ref(false)
const paying = ref(false)
const signStep = ref(false)

const currentStatus = computed(() => {
  if (!order.value) return null
  if (paid.value || order.value.status === 'PAID') return 'PAID'
  return order.value.status || 'CREATED'
})

const handleSignTerms = async () => {
  if (!order.value) return
  if (termsSigned.value) {
    ElMessage.info('\u6388\u6743\u6761\u6b3e\u5df2\u7b7e\u7f72')
    return
  }
  signing.value = true
  try {
    const orderId = String(order.value.id ?? order.value.orderId ?? '')
    if (!orderId) {
      throw new Error('\u8ba2\u5355ID\u7f3a\u5931\uff0c\u65e0\u6cd5\u751f\u6210\u7b7e\u540d')
    }

    const { generateSignatureHeaders } = await import('@/utils/signature')
    const signatureHeaders = await generateSignatureHeaders({
      orderId,
      termsVersion: 'v1.0',
      licenseScope: 'SELF'
    })

    await tradeApi.signLicenseTerms(
      orderId,
      'v1.0',
      'SELF',
      signatureHeaders['X-Cert-Fp'] ? {
        certFp: signatureHeaders['X-Cert-Fp'],
        signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
        signature: signatureHeaders['X-Signature']
      } : undefined
    )

    await loadOrder()
    ElMessage.success('\u6388\u6743\u6761\u6b3e\u7b7e\u7f72\u6210\u529f')
  } catch (err: any) {
    ElMessage.error(err.message || '\u7b7e\u7f72\u5931\u8d25')
  } finally {
    signing.value = false
  }
}

const handlePay = async () => {
  if (!order.value) return
  if (!termsSigned.value) {
    ElMessage.warning('请先签署授权条款')
    return
  }
  if (paid.value) {
    ElMessage.info('该订单已支付')
    return
  }
  paying.value = true
  try {
    // 使用字符串ID避免精度损失
    const orderId = String(order.value.id || order.value.orderId || '')
    await tradeApi.mockPay(orderId)
    // 重新加载订单数据，确保状态同步
    await loadOrder()
    ElMessage.success('支付成功')
  } catch (err: any) {
    console.error('支付失败:', err)
    ElMessage.error(err.message || '支付失败')
  } finally {
    paying.value = false
  }
}

const goLicenses = () => router.push('/licenses')
const goContracts = () => router.push('/contracts')
</script>

<template>
  <div v-if="order" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="$router.push('/orders')">
        <el-icon><ArrowLeft /></el-icon>
        返回订单列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">订单详情 — {{ order?.orderNo || '加载中...' }}</h1>
        <el-tag v-if="currentStatus" :type="currentStatus === 'PAID' ? 'success' : currentStatus === 'CREATED' ? 'warning' : 'info'" size="small">
          {{ currentStatus === 'PAID' ? '已支付' : currentStatus === 'CREATED' ? '待支付' : '已取消' }}
        </el-tag>
      </div>
    </div>

    <el-row :gutter="24">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 订单信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><Document /></el-icon>
                订单信息
              </div>
            </template>
            <el-descriptions :column="2" size="small" border>
              <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="支付金额">
                <span class="amount">¥{{ order.totalAmount ?? order.amount ?? 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="作品数量">
                {{ order.itemCount ?? (order.items ? order.items.length : 0) }}
              </el-descriptions-item>
              <el-descriptions-item label="下单时间">{{ order.createdAt }}</el-descriptions-item>
            </el-descriptions>

            <!-- 订单作品明细：展示所有作品名称、类型和金额 -->
            <el-table
              v-if="order.items && order.items.length"
              :data="order.items"
              size="small"
              border
              class="mt-3"
            >
              <el-table-column
                prop="workTitle"
                label="作品名称"
              >
                <template #default="{ row }">
                  {{ row.workTitle || row.work?.title || row.title || '-' }}
                </template>
              </el-table-column>
              <el-table-column
                prop="workType"
                label="类型"
                width="120"
              >
                <template #default="{ row }">
                  {{ row.work?.workType || row.work?.type || row.workType || row.type || '-' }}
                </template>
              </el-table-column>
              <el-table-column
                prop="price"
                label="金额"
                width="140"
                align="right"
              >
                <template #default="{ row }">
                  <span class="amount">
                    ¥{{ row.price ?? row.work?.priceAmount ?? row.work?.price ?? 0 }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <!-- 授权条款 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><Lock /></el-icon>
                授权条款
                <span class="text-muted version">版本 v1.0</span>
              </div>
            </template>

            <div class="terms-box">
              <p class="terms-text">
                购买本作品后，您将获得在约定范围内的使用许可。禁止二次分发、转售或用于违法用途。
              </p>
              <p class="terms-scope text-muted">范围：仅限个人使用</p>
            </div>

            <div v-if="!termsSigned">
              <el-alert
                v-if="signStep && signing"
                class="mb-3"
                title="正在使用您的私钥进行签名... 请稍候"
                type="info"
                show-icon
                :closable="false"
                description="canonicalize body → hash → signature → 注入 X-Cert-Fp, X-Sign-Payload-Hash, X-Signature"
              />
              <el-button type="primary" data-testid="order-sign-terms" :loading="signing" @click="handleSignTerms">
                数字签署授权条款
              </el-button>
            </div>
            <div v-else class="signed-hint">
              <el-icon color="var(--el-color-success)"><Check /></el-icon>
              条款已签署（{{ order.createdAt }}）
            </div>
          </el-card>

          <!-- 支付 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><CreditCard /></el-icon>
                支付
              </div>
            </template>

            <el-alert
              v-if="!termsSigned"
              class="mb-3"
              title="请先签署授权条款，才能进行支付"
              type="warning"
              show-icon
              :closable="false"
            />

            <div v-if="!paid">
              <el-button
                type="success"
                data-testid="order-pay"
                :disabled="!termsSigned"
                :loading="paying"
                @click="handlePay"
              >
                模拟支付 ¥{{ order.totalAmount ?? order.amount ?? 0 }}
              </el-button>
            </div>
            <div v-else class="paid-hint">
              <el-icon color="var(--el-color-success)"><Check /></el-icon>
              支付成功
            </div>
          </el-card>

          <!-- 支付后 -->
          <el-card v-if="paid" shadow="never" class="post-pay">
            <div class="post-pay-title">
              <el-icon color="var(--el-color-success)"><Check /></el-icon>
              <span>支付成功！授权已生效</span>
            </div>
            <div class="post-pay-actions">
              <el-button type="primary" data-testid="order-go-licenses" @click="goLicenses">
                <el-icon><Key /></el-icon>
                查看授权令牌
              </el-button>
              <el-button type="primary" plain data-testid="order-go-contracts" @click="goContracts">
                查看合同
              </el-button>
            </div>
          </el-card>
        </div>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="sticky">
          <template #header>
            <div class="card-header">操作进度</div>
          </template>

          <div class="steps">
            <div class="step">
              <div class="dot done">✓</div>
              <div class="step-body">
                <div class="step-title">创建订单</div>
                <div class="step-time">{{ order.createdAt }}</div>
              </div>
            </div>
            <div class="step">
              <div :class="['dot', termsSigned ? 'done' : 'todo']">{{ termsSigned ? '✓' : '2' }}</div>
              <div class="step-body">
                <div :class="['step-title', termsSigned ? '' : 'muted']">签署授权条款</div>
                <div class="step-time">{{ termsSigned ? '已完成' : '待操作' }}</div>
              </div>
            </div>
            <div class="step">
              <div :class="['dot', paid ? 'done' : 'todo']">{{ paid ? '✓' : '3' }}</div>
              <div class="step-body">
                <div :class="['step-title', paid ? '' : 'muted']">完成支付</div>
                <div class="step-time">{{ paid ? '已完成' : '待操作' }}</div>
              </div>
            </div>
            <div class="step">
              <div :class="['dot', paid ? 'done' : 'todo']">{{ paid ? '✓' : '4' }}</div>
              <div class="step-body">
                <div :class="['step-title', paid ? '' : 'muted']">获取授权令牌</div>
                <div class="step-time">{{ paid ? '已获取' : '等待支付' }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>

  <el-empty v-else description="订单不存在" />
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
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }

.amount {
  color: var(--el-color-primary);
  font-weight: 700;
}

.text-muted {
  color: var(--el-text-color-secondary);
}

.version {
  margin-left: 8px;
  font-size: 12px;
  font-weight: 400;
}

.terms-box {
  padding: 12px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  margin-bottom: 12px;
}

.terms-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
}

.terms-scope {
  margin: 8px 0 0;
  font-size: 12px;
}

.signed-hint,
.paid-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-color-success);
  font-size: 13px;
}

.post-pay {
  border: 1px solid var(--el-color-success-light-7);
  background: var(--el-color-success-light-9);
  margin-top: 16px;
}

.post-pay-title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-color-success);
  font-weight: 600;
  margin-bottom: 12px;
}

.post-pay-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.sticky {
  position: sticky;
  top: 80px;
}

.steps {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
}

.dot.done {
  background: var(--el-color-success);
  color: #fff;
}

.dot.todo {
  background: var(--el-fill-color);
  color: var(--el-text-color-secondary);
}

.step-title {
  font-size: 13px;
  font-weight: 500;
}

.step-title.muted {
  color: var(--el-text-color-secondary);
  font-weight: 400;
}

.step-time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}

.space-y-4 > * + * {
  margin-top: 16px;
}
</style>
