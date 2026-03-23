<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ShoppingCart, Link as LinkIcon, Music, Image as ImageIcon, FileText } from 'lucide-vue-next'
import { useAuthStore } from '../../store/auth'
import { workApi, tradeApi, type Work } from '../../api'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const router = useRouter()

const search = ref('')
const typeFilter = ref<'ALL' | 'IMAGE' | 'AUDIO' | 'TEXT'>('ALL')
const sortBy = ref<'LATEST' | 'HOT' | 'PRICE_ASC' | 'PRICE_DESC'>('LATEST')
const addedId = ref<string | number | null>(null)
const loading = ref(false)
const works = ref<Work[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)
const canPurchase = computed(() => !auth.isAuthenticated || auth.user?.role === 'BUYER')

// 加载作品列表
const loadWorks = async () => {
  loading.value = true
  try {
    const params: any = {
      status: 'ONLINE',
      page: page.value,
      pageSize: pageSize.value
    }
    if (typeFilter.value !== 'ALL') {
      params.workType = typeFilter.value
    }
    
    const response = await workApi.getWorks(params)
    const records = response.records || response.list || []
    works.value = records.map((w: any) => ({
      ...w,
      workId: w.workId || w.id,
      id: w.id || w.workId,
      evidenceId: w.evidenceId,
      isOnChain: w.isOnChain ?? !!w.evidenceId
    }))
    total.value = response.total ?? 0
  } catch (error: any) {
    ElMessage.error(error.message || '加载作品列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索过滤（前端过滤，因为后端可能不支持搜索）
const filtered = computed(() => {
  let list = works.value
  if (search.value) {
    list = list.filter((w) => 
      w.title?.includes(search.value) || 
      w.description?.includes(search.value)
    )
  }
  
  // 排序
  const sorted = [...list]
  sorted.sort((a, b) => {
    if (sortBy.value === 'PRICE_ASC') {
      return (a.priceAmount || 0) - (b.priceAmount || 0)
    }
    if (sortBy.value === 'PRICE_DESC') {
      return (b.priceAmount || 0) - (a.priceAmount || 0)
    }
    if (sortBy.value === 'LATEST') {
      return new Date(b.createdAt || '').getTime() - new Date(a.createdAt || '').getTime()
    }
    return 0
  })
  
  return sorted
})

const typeLabel = (t?: string) => {
  if (t === 'IMAGE') return '图片'
  if (t === 'AUDIO') return '音频'
  if (t === 'TEXT') return '文本'
  return '未知'
}

const addToCart = async (e: MouseEvent, work: Work) => {
  e.stopPropagation()
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }

  if (auth.user?.role !== 'BUYER') {
    ElMessage.warning('当前账号没有购买权限')
    return
  }
  
  const workId = work.workId || work.id
  if (!workId) {
    ElMessage.error('作品ID无效')
    return
  }
  
  try {
    // 直接传递字符串ID，避免精度损失
    await tradeApi.addToCart(workId, 1)
    auth.setCartCount(auth.cartCount + 1)
    addedId.value = workId
    ElMessage.success('已加入购物车')
    setTimeout(() => (addedId.value = null), 2000)
  } catch (error: any) {
    ElMessage.error(error.message || '加入购物车失败')
  }
}

// 监听筛选条件变化
const handleFilterChange = () => {
  page.value = 1
  loadWorks()
}

onMounted(() => {
  loadWorks()
})
</script>

<template>
  <div>
    <!-- Page Header -->
    <div class="mb-5">
      <h1 class="text-slate-800 mb-1" style="font-size: 1.5rem; font-weight: 700">作品市场</h1>
      <p class="text-slate-500">发现优质数字创意作品，安全交易，区块链确权</p>
    </div>

    <!-- Search & Filters -->
    <div class="bg-white rounded-xl border border-slate-200 p-4 mb-6">
      <div class="flex flex-wrap gap-3">
        <div class="flex-1 min-w-[200px] relative">
          <Search :size="16" class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            v-model="search"
            data-testid="works-search"
            placeholder="搜索作品名称、作者..."
            class="w-full pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          />
        </div>
        <div class="flex gap-2">
          <select
            v-model="typeFilter"
            @change="handleFilterChange"
            class="px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          >
            <option value="ALL">所有类型</option>
            <option value="IMAGE">图片</option>
            <option value="AUDIO">音频</option>
            <option value="TEXT">文本</option>
          </select>
          <select
            v-model="sortBy"
            class="px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          >
            <option value="LATEST">最新发布</option>
            <option value="HOT">最受欢迎</option>
            <option value="PRICE_ASC">价格从低到高</option>
            <option value="PRICE_DESC">价格从高到低</option>
          </select>
        </div>
      </div>
    </div>

    <!-- Stats bar -->
    <div class="flex items-center gap-2 mb-4 text-sm text-slate-500">
      <span>共 <strong class="text-slate-800">{{ total }}</strong> 件作品</span>
      <span v-if="search">· 搜索"{{ search }}"</span>
      <span v-if="typeFilter !== 'ALL'">· 类型：{{ typeLabel(typeFilter) }}</span>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="text-center py-16 text-slate-400">
      <p>加载中...</p>
    </div>

    <!-- Works Grid -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="work in filtered"
        :key="work.workId || work.id"
        :data-testid="`market-work-${String(work.workId || work.id)}`"
        @click="router.push(`/works/${work.workId || work.id}`)"
        class="bg-white rounded-xl border border-slate-200 overflow-hidden hover:shadow-lg hover:border-indigo-300 transition-all cursor-pointer group"
      >
        <!-- Thumbnail -->
        <div class="relative h-48 overflow-hidden bg-slate-100">
          <img
            v-if="work.fileUrl"
            :src="work.fileUrl"
            :alt="work.title"
            class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
            @error="(e: any) => { 
              e.target.style.display = 'none';
              // 如果是 .jfif 文件，尝试添加类型提示
              if (work.fileUrl && work.fileUrl.toLowerCase().endsWith('.jfif')) {
                console.warn('JFIF image load failed, URL:', work.fileUrl);
              }
            }"
            loading="lazy"
          />
          <div v-else class="w-full h-full flex items-center justify-center text-slate-400">
            <FileText :size="40" />
          </div>
          <div class="absolute top-2 left-2 flex gap-1 flex-wrap">
            <span
              class="bg-slate-900/70 text-white text-xs px-2 py-0.5 rounded flex items-center gap-1"
              style="font-weight: 500"
            >
              <ImageIcon v-if="work.workType === 'IMAGE'" :size="14" />
              <Music v-else-if="work.workType === 'AUDIO'" :size="14" />
              <FileText v-else :size="14" />
              {{ typeLabel(work.workType) }}
            </span>
            <span
              v-if="work.evidenceId || work.isOnChain"
              class="bg-indigo-600 text-white text-xs px-2 py-0.5 rounded flex items-center gap-1"
              style="font-weight: 500"
            >
              <LinkIcon :size="14" />
              已上链
            </span>
          </div>
        </div>

        <!-- Info -->
        <div class="p-4 space-y-2">
          <div class="flex items-center justify-between gap-2">
            <div class="min-w-0">
              <h3 class="text-slate-800 truncate" style="font-size: 0.9rem">{{ work.title }}</h3>
              <p class="text-[11px] text-slate-500 mt-0.5 truncate">
                作品ID：{{ work.workId || work.id }}
              </p>
            </div>
          </div>
          <p class="text-xs text-slate-500">{{ work.description || '暂无描述' }}</p>
          <div class="flex items-center justify-between mt-1">
            <span class="text-indigo-600" style="font-size: 1.1rem; font-weight: 700">
              ¥{{ work.priceAmount || 0 }}
            </span>
            <button
              v-if="canPurchase"
              type="button"
              :data-testid="`add-to-cart-${String(work.workId || work.id)}`"
              @click="(e) => addToCart(e as MouseEvent, work)"
              class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs transition-all"
              :class="addedId === (work.workId || work.id) ? 'bg-green-500 text-white' : 'bg-indigo-600 hover:bg-indigo-700 text-white'"
              style="font-weight: 500"
            >
              <ShoppingCart :size="14" />
              {{ addedId === (work.workId || work.id) ? '已加入' : '加入购物车' }}
            </button>
            <span v-else class="text-xs text-slate-400">仅买家可购买</span>
          </div>
          <div class="flex justify-end mt-1">
            <button
              type="button"
              class="text-xs text-red-500 hover:text-red-600 underline"
              @click.stop="router.push({ path: '/reports/new', query: { infrWorkId: String(work.workId || work.id) } })"
            >
              举报侵权
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty -->
    <div v-if="!loading && filtered.length === 0" class="text-center py-16 text-slate-400">
      <Search :size="40" class="mx-auto mb-3 opacity-40" />
      <p>没有找到符合条件的作品</p>
    </div>
  </div>
</template>

<style scoped>
/* 使用 Tailwind 类对齐原型，此处不再需要额外样式 */
</style>
