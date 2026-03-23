<script setup lang="ts">
import { computed, ref } from 'vue'
import { Check, Search, ShoppingCart } from '@element-plus/icons-vue'

type WorkType = 'image' | 'audio' | 'text'

type Work = {
  id: number
  title: string
  author: string
  type: WorkType
  price: number
  licenses: number
  image: string
  onChain: boolean
}

const searchQuery = ref('')
const activeType = ref<'all' | WorkType>('all')
const sortBy = ref<'newest' | 'popular' | 'price_asc' | 'price_desc'>('newest')

const works = ref<Work[]>([
  {
    id: 1,
    title: '音乐专辑《静谧之夜》',
    author: '王创作',
    type: 'audio',
    price: 188,
    licenses: 67,
    image: 'https://images.unsplash.com/photo-1514525253361-bee8718a300a?auto=format&fit=crop&q=80&w=400',
    onChain: false,
  },
  {
    id: 2,
    title: '自然山景摄影集',
    author: '李四',
    type: 'image',
    price: 499,
    licenses: 28,
    image: 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=400',
    onChain: true,
  },
  {
    id: 3,
    title: '星河抽象数字艺术 No.1',
    author: '李四',
    type: 'image',
    price: 299,
    licenses: 42,
    image: 'https://images.unsplash.com/photo-1541701494587-cb58502866ab?auto=format&fit=crop&q=80&w=400',
    onChain: true,
  },
  {
    id: 4,
    title: '短篇小说集《城市的声音》',
    author: '赵文章',
    type: 'text',
    price: 99,
    licenses: 155,
    image: 'https://images.unsplash.com/photo-1494438639946-1ebd1d20bf85?auto=format&fit=crop&q=80&w=400',
    onChain: true,
  },
])

const typeLabel = (t: WorkType) => {
  if (t === 'image') return '图片'
  if (t === 'audio') return '音频'
  return '文本'
}

const filteredWorks = computed(() => {
  const q = searchQuery.value.trim().toLowerCase()
  let list = works.value

  if (activeType.value !== 'all') {
    list = list.filter((w) => w.type === activeType.value)
  }

  if (q) {
    list = list.filter((w) => (w.title + w.author).toLowerCase().includes(q))
  }

  const sorted = [...list]
  switch (sortBy.value) {
    case 'popular':
      sorted.sort((a, b) => b.licenses - a.licenses)
      break
    case 'price_asc':
      sorted.sort((a, b) => a.price - b.price)
      break
    case 'price_desc':
      sorted.sort((a, b) => b.price - a.price)
      break
    case 'newest':
    default:
      sorted.sort((a, b) => b.id - a.id)
  }

  return sorted
})
</script>

<template>
  <div class="works-view">
    <div class="hero-section">
      <div class="container">
        <h1 class="hero-title">作品市场</h1>
        <p class="hero-subtitle">发现优质数字创意作品，安全交易，区块链确权</p>
      </div>
    </div>

    <div class="container main-content">
      <div class="filter-bar">
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="搜索作品名称、作者..."
            :prefix-icon="Search"
            size="large"
            clearable
          />
        </div>
        <div class="filter-options">
          <el-select v-model="activeType" size="large">
            <el-option label="所有类型" value="all" />
            <el-option label="图片" value="image" />
            <el-option label="音频" value="audio" />
            <el-option label="文本" value="text" />
          </el-select>
          <el-select v-model="sortBy" size="large">
            <el-option label="最新发布" value="newest" />
            <el-option label="最受欢迎" value="popular" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
          </el-select>
        </div>
      </div>

      <div class="stats-bar">共 <strong>{{ filteredWorks.length }}</strong> 件作品</div>

      <el-row :gutter="20" class="works-grid">
        <el-col v-for="work in filteredWorks" :key="work.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card :body-style="{ padding: '0px' }" class="work-card" shadow="hover">
            <div class="card-image-wrapper">
              <img :src="work.image" class="work-image" />
              <div class="work-type-tag">{{ typeLabel(work.type) }}</div>
              <div v-if="work.onChain" class="chain-tag">
                <el-icon><Check /></el-icon> 已上链
              </div>
            </div>
            <div class="card-content">
              <h3 class="work-title">{{ work.title }}</h3>
              <p class="work-info">创作者：{{ work.author }} · {{ work.licenses }} 次授权</p>
              <div class="card-footer">
                <span class="work-price">¥{{ work.price }}</span>
                <el-button type="primary" size="large" :icon="ShoppingCart">加入购物车</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<style scoped>
.works-view {
  background-color: #f5f7fa;
}

.hero-section {
  background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
  color: white;
  padding: 60px 0;
  text-align: center;
}

.hero-title {
  font-size: 36px;
  margin-bottom: 16px;
}

.hero-subtitle {
  font-size: 18px;
  opacity: 0.92;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.main-content {
  margin-top: -30px;
  padding-bottom: 60px;
}

.filter-bar {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  display: flex;
  gap: 20px;
  align-items: center;
}

.search-box {
  flex: 1;
}

.filter-options {
  display: flex;
  gap: 12px;
}

.stats-bar {
  margin: 20px 0;
  color: #606266;
}

.stats-bar strong {
  color: #409eff;
}

.works-grid {
  margin-top: 20px;
}

.work-card {
  margin-bottom: 20px;
  border: none;
  transition: transform 0.2s ease;
  cursor: pointer;
}

.work-card:hover {
  transform: translateY(-4px);
}

.card-image-wrapper {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.work-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.work-type-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.chain-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  background: #67c23a;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-content {
  padding: 16px;
}

.work-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.work-info {
  margin: 0 0 16px 0;
  font-size: 14px;
  color: #909399;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.work-price {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-options {
    width: 100%;
  }

  .filter-options :deep(.el-select) {
    flex: 1;
  }
}
</style>
