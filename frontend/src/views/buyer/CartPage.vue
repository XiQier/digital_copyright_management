<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, ArrowRight, ShoppingCart } from '@element-plus/icons-vue'
import { useAuthStore } from '../../store/auth'
import { tradeApi } from '@/api'
import type { CartItem } from '@/api/types'

const router = useRouter()
const auth = useAuthStore()

const cartItems = ref<CartItem[]>([])
const loading = ref(false)

onMounted(async () => {
  await loadCart()
})

const loadCart = async () => {
  loading.value = true
  try {
    const items = await tradeApi.getCartList()
    cartItems.value = items
    auth.setCartCount(items.length)
  } catch (err: any) {
    ElMessage.error(err.message || '加载购物车失败')
  } finally {
    loading.value = false
  }
}

const totalAmount = computed(() =>
  cartItems.value.reduce((sum, item) => {
    // 优先使用 priceAmount，其次 price，最后从 work 对象获取
    const price = item.priceAmount || item.price || item.work?.priceAmount || item.work?.price || 0
    const quantity = item.quantity || 1
    return sum + (typeof price === 'number' ? price : parseFloat(String(price || '0'))) * quantity
  }, 0)
)

const removeItem = async (id: number | string) => {
  try {
    // 直接使用字符串ID，避免精度损失
    await tradeApi.removeFromCart(id)
    await loadCart()
    ElMessage.success('已移除')
  } catch (err: any) {
    ElMessage.error(err.message || '移除失败')
  }
}

const ordering = ref(false)
const handleCheckout = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车为空')
    return
  }
  if (!auth.isLoggedIn) {
    router.push('/login')
    return
  }
  
  ordering.value = true
  try {
    // 使用字符串ID避免精度损失，后端会转换为Long
    const cartItemIds = cartItems.value
      .map(item => {
        const id = item.id || item.cartItemId
        if (!id) {
          console.warn('购物车项缺少ID:', item)
          return null
        }
        // 直接使用字符串，不转换为Number，避免精度损失
        return String(id)
      })
      .filter((id): id is string => id != null && id !== '')
    
    console.log('准备创建订单，购物车项IDs:', cartItemIds, '原始数据:', cartItems.value)
    
    if (cartItemIds.length === 0) {
      ElMessage.error('无法获取购物车项ID，请刷新页面重试')
      return
    }
    
    const order = await tradeApi.createOrder(cartItemIds)
    ElMessage.success('订单创建成功')
    // 使用字符串ID避免精度损失
    const orderId = String(order.id || order.orderId || '')
    router.push(`/orders/${orderId}`)
  } catch (err: any) {
    console.error('创建订单失败:', err)
    ElMessage.error(err.message || '创建订单失败')
  } finally {
    ordering.value = false
  }
}

const getWorkTypeTag = (type: string) => {
  const map: Record<string, string> = {
    IMAGE: '',
    AUDIO: 'success',
    TEXT: 'warning'
  }
  return map[type] || 'info'
}

const getWorkTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    IMAGE: '图片',
    AUDIO: '音频',
    TEXT: '文本'
  }
  return map[type] || type
}
</script>

<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">购物车</h1>
      <p class="page-subtitle">共 {{ cartItems.length }} 件作品</p>
    </div>

    <div v-if="cartItems.length" class="cart-container">
      <el-row :gutter="24">
        <!-- 列表部分 -->
        <el-col :xs="24" :lg="16">
          <div class="items-list">
            <el-card v-for="item in cartItems" :key="item.id" shadow="hover" class="item-card mb-3">
              <div class="item-content">
                <el-image 
                  :src="item.thumbnail || item.fileUrl || item.work?.thumbnail || item.work?.fileUrl" 
                  class="item-img" 
                  fit="cover"
                  :alt="item.title || item.work?.title"
                />
                <div class="item-info">
                  <div class="info-top">
                    <div class="title-area">
                      <h4 class="work-title">{{ item.title || item.work?.title || '未知作品' }}</h4>
                      <div class="tags-area">
                        <el-tag :type="getWorkTypeTag(item.workType || item.type || item.work?.workType || '')" size="small">
                          {{ getWorkTypeLabel(item.workType || item.type || item.work?.workType || '') }}
                        </el-tag>
                        <span class="author">创作者：{{ item.creatorName || item.author || item.work?.creatorName || '未知' }}</span>
                      </div>
                    </div>
                    <el-button 
                      link 
                      type="danger" 
                      :icon="Delete" 
                      @click="removeItem(item.id || item.cartItemId || '')"
                    />
                  </div>
                  <div class="info-bottom">
                    <el-input-number 
                      v-model="item.quantity" 
                      :min="1" 
                      :max="99" 
                      size="small"
                    />
                    <span class="price">
                      ¥{{ ((item.priceAmount || item.price || item.work?.priceAmount || item.work?.price || 0) * (item.quantity || 1)).toFixed(2) }}
                    </span>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-col>

        <!-- 总结部分 -->
        <el-col :xs="24" :lg="8">
          <el-card shadow="never" class="summary-card">
            <template #header>
              <div class="card-header">订单汇总</div>
            </template>
            <div class="summary-items">
              <div v-for="item in cartItems" :key="item.id || item.cartItemId" class="summary-item">
                <span class="label">{{ item.title || item.work?.title || '未知作品' }}</span>
                <span class="val">
                  ¥{{ ((item.priceAmount || item.price || item.work?.priceAmount || item.work?.price || 0) * (item.quantity || 1)).toFixed(2) }}
                </span>
              </div>
            </div>
            <el-divider />
            <div class="total-row">
              <span class="total-label">合计</span>
              <span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
            </div>
            <el-button 
              type="primary" 
              data-testid="cart-checkout"
              class="checkout-btn" 
              size="large" 
              :loading="ordering"
              @click="handleCheckout"
            >
              去结算
              <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
            <p class="notice">结算后需签署授权条款，再完成支付</p>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty
      v-else
      class="empty-state"
      description="购物车为空"
    >
      <template #image>
        <el-icon size="48" color="#dcdfe6"><ShoppingCart /></el-icon>
      </template>
      <el-button type="primary" @click="$router.push('/works')">
        去逛作品市场
      </el-button>
    </el-empty>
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

.item-card {
  border-radius: 12px;
}

.item-card :deep(.el-card__body) {
  padding: 16px;
}

.summary-card {
  border-radius: 12px;
}

.item-content {
  display: flex;
  gap: 16px;
}

.item-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-width: 0;
}

.info-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.work-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.tags-area {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.info-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-weight: 600;
  color: var(--el-color-primary);
}

.summary-card :deep(.el-card__header) {
  padding: 12px 16px;
  font-weight: 600;
}

.summary-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.summary-item .label {
  color: var(--el-text-color-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 8px;
}

.summary-item .val {
  color: var(--el-text-color-primary);
  flex-shrink: 0;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.total-label {
  font-weight: 500;
  color: var(--el-text-color-regular);
}

.total-amount {
  font-size: 18px;
  font-weight: 700;
  color: var(--el-color-primary);
}

.checkout-btn {
  width: 100%;
  font-weight: 600;
}

.notice {
  text-align: center;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 12px;
}

.empty-state {
  padding: 60px 0;
}
</style>
