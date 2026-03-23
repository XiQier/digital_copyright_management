<template>
  <div class="explorer-wrapper">
    <!-- Header -->
    <header class="explorer-header">
      <div class="header-top">
        <div class="logo-section">
          <h1 class="logo-text">🔗 Qukuailian Explorer</h1>
          <span class="network-badge">Sepolia Testnet</span>
        </div>
        <div class="header-actions">
          <el-button circle size="small" @click="refreshData">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>
      </div>
      
      <!-- Search Bar -->
      <div class="search-section">
        <el-select v-model="searchType" class="search-type-select" size="large">
          <el-option label="All Filters" value="all" />
          <el-option label="Addresses" value="address" />
          <el-option label="Transactions" value="tx" />
          <el-option label="Blocks" value="block" />
        </el-select>
        <el-input
          v-model="searchQuery"
          placeholder="Search by Address / Txn Hash / Block / Token"
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #suffix>
            <el-icon v-if="searchQuery" @click="searchQuery = ''"><Close /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" size="large" @click="handleSearch">
          <el-icon><Search /></el-icon>
        </el-button>
      </div>
    </header>

    <!-- Main Content -->
    <main class="explorer-main">
      <!-- Stats Cards -->
      <div class="stats-grid">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#10b981"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-label">Transactions</div>
              <div class="stat-value">{{ formatNumber(stats.totalTransactions) }}</div>
              <div class="stat-subtitle">{{ stats.tps }} TPS</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#f59e0b"><Coin /></el-icon>
            <div class="stat-info">
              <div class="stat-label">Base Fee</div>
              <div class="stat-value">{{ stats.baseFee }} Wei</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#3b82f6"><Box /></el-icon>
            <div class="stat-info">
              <div class="stat-label">Latest Block</div>
              <div class="stat-value">{{ formatNumber(stats.latestBlock) }}</div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- Transaction Detail View (when viewing a specific tx) -->
      <div v-if="viewMode === 'tx' && selectedTx" class="tx-detail-view">
        <el-card v-loading="txLoading">
          <template #header>
            <div class="card-header">
              <h2>{{ selectedTx.isEvidence ? '存证交易详情' : 'Transaction Details' }}</h2>
            </div>
          </template>
          
          <div class="tx-detail-content">
            <!-- Status Badge -->
            <div class="tx-status-section">
              <el-tag :type="(selectedTx.status === 'Success' || selectedTx.status === 'SUCCESS') ? 'success' : 'danger'" size="large">
                <el-icon><Check v-if="selectedTx.status === 'Success' || selectedTx.status === 'SUCCESS'" /><Close v-else /></el-icon>
                {{ selectedTx.status === 'SUCCESS' ? 'Success' : selectedTx.status }}
              </el-tag>
            </div>

            <!-- Transaction Info -->
            <el-descriptions :column="1" border>
              <el-descriptions-item label="Transaction Hash">
                <div class="hash-row">
                  <code class="hash-code">{{ selectedTx.hash || selectedTx.txHash }}</code>
                  <el-button link type="primary" size="small" @click="copyToClipboard(selectedTx.hash || selectedTx.txHash)">
                    <el-icon><CopyDocument /></el-icon>
                  </el-button>
                </div>
              </el-descriptions-item>
              
              <el-descriptions-item label="Status">
                <el-tag :type="(selectedTx.status === 'Success' || selectedTx.status === 'SUCCESS') ? 'success' : 'danger'">
                  {{ selectedTx.status === 'SUCCESS' ? 'Success' : selectedTx.status }}
                </el-tag>
              </el-descriptions-item>
              
              <el-descriptions-item label="Block">
                <el-link :href="`#/explorer/block/${selectedTx.blockNumber}`" type="primary">
                  {{ selectedTx.blockNumber }}
                </el-link>
                <span v-if="selectedTx.confirmations" class="text-muted ml-2">{{ selectedTx.confirmations }} Block Confirmations</span>
              </el-descriptions-item>
              
              <el-descriptions-item label="Timestamp">
                <el-icon><Clock /></el-icon>
                {{ formatTime(selectedTx.timestamp) }}
              </el-descriptions-item>

              <!-- 存证专属字段 -->
              <template v-if="selectedTx.isEvidence">
                <el-descriptions-item label="存证哈希 (evidenceHash)">
                  <div class="hash-row">
                    <code class="hash-code">{{ selectedTx.evidenceHashSha256 }}</code>
                    <el-button link type="primary" size="small" @click="copyToClipboard(selectedTx.evidenceHashSha256)">
                      <el-icon><CopyDocument /></el-icon>
                    </el-button>
                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="文件哈希 (fileHash)">
                  <div class="hash-row">
                    <code class="hash-code">{{ selectedTx.fileHashSha256 }}</code>
                    <el-button link type="primary" size="small" @click="copyToClipboard(selectedTx.fileHashSha256)">
                      <el-icon><CopyDocument /></el-icon>
                    </el-button>
                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="业务类型">
                  <el-tag size="small">{{ selectedTx.bizType }}</el-tag>
                  <span class="ml-2">ID: {{ selectedTx.bizId }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="签署者">
                  User ID: {{ selectedTx.signerUserId }}
                </el-descriptions-item>
                <el-descriptions-item label="链 ID">
                  {{ selectedTx.chainId }}
                </el-descriptions-item>
              </template>

              <!-- 普通交易字段 -->
              <template v-else>
              <el-descriptions-item v-if="!selectedTx.isEvidence" label="From">
                <div class="address-row">
                  <el-link :href="`#/explorer/address/${selectedTx.from}`" type="primary">
                    {{ formatAddress(selectedTx.from) }}
                  </el-link>
                  <el-button link type="primary" size="small" @click="copyToClipboard(selectedTx.from)">
                    <el-icon><CopyDocument /></el-icon>
                  </el-button>
                </div>
              </el-descriptions-item>
              <el-descriptions-item v-if="!selectedTx.isEvidence" label="To">
                <div class="address-row">
                  <el-link :href="`#/explorer/address/${selectedTx.to}`" type="primary">
                    {{ formatAddress(selectedTx.to) }}
                  </el-link>
                  <el-button link type="primary" size="small" @click="copyToClipboard(selectedTx.to)">
                    <el-icon><CopyDocument /></el-icon>
                  </el-button>
                </div>
              </el-descriptions-item>
              <el-descriptions-item v-if="!selectedTx.isEvidence" label="Value">
                <span class="value-text">{{ selectedTx.value }} ETH</span>
              </el-descriptions-item>
              <el-descriptions-item v-if="!selectedTx.isEvidence" label="Transaction Fee">
                {{ selectedTx.fee }} ETH
              </el-descriptions-item>
              <el-descriptions-item v-if="!selectedTx.isEvidence" label="Gas Price">
                {{ selectedTx.gasPrice }} Gwei
              </el-descriptions-item>
              </template>
            </el-descriptions>
          </div>
        </el-card>
      </div>

      <!-- Block Detail View -->
      <div v-else-if="viewMode === 'block'" class="block-detail-view">
        <el-card v-loading="blockLoading">
          <template #header>
            <div class="card-header">
              <h2>Block {{ selectedBlockNumber !== null ? formatNumber(selectedBlockNumber) : route.params.blockNumber }}</h2>
            </div>
          </template>

          <div class="block-detail-content">
            <el-descriptions :column="2" border class="mb-4">
              <el-descriptions-item label="Block Number">
                {{ selectedBlockNumber !== null ? formatNumber(selectedBlockNumber) : route.params.blockNumber }}
              </el-descriptions-item>
              <el-descriptions-item label="Transactions">
                {{ blockTxs.length }}
              </el-descriptions-item>
            </el-descriptions>

            <div v-if="blockTxs.length > 0" class="list-container">
              <div v-for="tx in blockTxs" :key="tx.hash" class="list-item">
                <div class="item-header">
                  <el-icon class="item-icon"><Document /></el-icon>
                  <div>
                    <el-link
                      :href="`#/explorer/tx/${tx.hash}`"
                      type="primary"
                      class="item-title hash-link"
                      @click.prevent="viewTransactionByHash(tx)"
                    >
                      {{ formatHash(tx.hash) }}
                    </el-link>
                    <div class="item-time">{{ formatTimeAgo(tx.timestamp) }}</div>
                  </div>
                </div>
                <div class="item-details">
                  <div class="detail-row">
                    <span class="detail-label">状态:</span>
                    <el-tag :type="(tx.status === 'Success' || tx.status === 'SUCCESS') ? 'success' : 'danger'" size="small">
                      {{ tx.status === 'SUCCESS' ? 'Success' : tx.status }}
                    </el-tag>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">业务类型:</span>
                    <el-tag size="small">{{ tx.bizType }}</el-tag>
                    <span class="ml-2">ID: {{ tx.bizId }}</span>
                  </div>
                </div>
                <el-divider v-if="tx !== blockTxs[blockTxs.length - 1]" />
              </div>
            </div>
            <el-empty v-else description="该区块暂无存证交易" :image-size="80" />
          </div>
        </el-card>
      </div>

      <!-- Home View (Latest Blocks & Transactions) -->
      <div v-else class="home-view" v-loading="dataLoading">
        <el-row :gutter="24">
          <!-- Latest Blocks -->
          <el-col :xs="24" :lg="12">
            <el-card>
              <template #header>
                <div class="card-header">
                  <h3>Latest Blocks</h3>
                  <el-link :href="`#/explorer/blocks`" type="primary">View all blocks →</el-link>
                </div>
              </template>
              
              <div v-if="latestBlocks.length > 0" class="list-container">
                <div v-for="block in latestBlocks" :key="block.number" class="list-item">
                  <div class="item-header">
                    <el-icon class="item-icon"><Box /></el-icon>
                    <div>
                      <el-link :href="`#/explorer/block/${block.number}`" type="primary" class="item-title">
                        {{ formatNumber(block.number) }}
                      </el-link>
                      <div class="item-time">{{ formatTimeAgo(block.timestamp) }}</div>
                    </div>
                  </div>
                  <div class="item-details">
                    <div class="detail-row">
                      <span class="detail-label">系统区块:</span>
                      <span class="text-muted">存证系统生成</span>
                    </div>
                    <div class="detail-row">
                      <el-link :href="`#/explorer/txs?block=${block.number}`" type="primary">
                        {{ block.txCount }} txns
                      </el-link>
                    </div>
                  </div>
                  <el-divider v-if="block !== latestBlocks[latestBlocks.length - 1]" />
                </div>
              </div>
              <el-empty v-else description="暂无区块数据" :image-size="80" />
            </el-card>
          </el-col>

          <!-- Latest Transactions -->
          <el-col :xs="24" :lg="12">
            <el-card>
              <template #header>
                <div class="card-header">
                  <h3>Latest Transactions</h3>
                  <el-link :href="`#/explorer/txs`" type="primary">View all transactions →</el-link>
                </div>
              </template>
              
              <div v-if="latestTransactions.length > 0" class="list-container">
                <div v-for="tx in latestTransactions" :key="tx.hash" class="list-item">
                  <div class="item-header">
                    <el-icon class="item-icon"><Document /></el-icon>
                    <div>
                      <el-link 
                        :href="`#/explorer/tx/${tx.hash}`" 
                        type="primary" 
                        class="item-title hash-link"
                        @click="viewTransaction(tx)"
                      >
                        {{ formatHash(tx.hash) }}
                      </el-link>
                      <div class="item-time">{{ formatTimeAgo(tx.timestamp) }}</div>
                    </div>
                  </div>
                  <div class="item-details">
                    <template v-if="tx.isEvidence">
                      <div class="detail-row">
                        <span class="detail-label">业务类型:</span>
                        <el-tag size="small">{{ tx.bizType }}</el-tag>
                        <span class="ml-2">ID: {{ tx.bizId }}</span>
                      </div>
                      <div class="detail-row">
                        <span class="detail-label">签署者:</span>
                        <span>User ID: {{ tx.signerUserId }}</span>
                      </div>
                      <div class="detail-row">
                        <span class="detail-label">存证哈希:</span>
                        <code class="hash-code-small">{{ formatHash(tx.evidenceHashSha256 || '') }}</code>
                      </div>
                    </template>
                    <template v-else>
                      <div class="detail-row">
                        <span class="detail-label">From:</span>
                        <el-link :href="`#/explorer/address/${tx.from}`" type="primary" class="address-link">
                          {{ formatAddress(tx.from) }}
                        </el-link>
                      </div>
                      <div class="detail-row">
                        <span class="detail-label">To:</span>
                        <el-link :href="`#/explorer/address/${tx.to}`" type="primary" class="address-link">
                          {{ formatAddress(tx.to) }}
                        </el-link>
                      </div>
                      <div class="detail-row">
                        <span class="value-text">{{ tx.value }} ETH</span>
                      </div>
                    </template>
                  </div>
                  <el-divider v-if="tx !== latestTransactions[latestTransactions.length - 1]" />
                </div>
              </div>
              <el-empty v-else description="暂无交易数据" :image-size="80" />
            </el-card>
          </el-col>
        </el-row>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  Search, 
  Close, 
  Refresh, 
  Document, 
  Coin, 
  Box, 
  CopyDocument,
  Check,
  Clock
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { evidencesApi, type EvidenceRecord } from '@/api'

const route = useRoute()
const router = useRouter()

const searchQuery = ref('')
const searchType = ref('all')
const viewMode = ref<'home' | 'tx' | 'block' | 'address'>('home')
const selectedTx = ref<any>(null)
const txLoading = ref(false)
const dataLoading = ref(false)
const selectedBlockNumber = ref<number | null>(null)
const blockTxs = ref<any[]>([])
const blockLoading = ref(false)

// 真实数据：从后端获取的存证记录
const evidenceList = ref<EvidenceRecord[]>([])

// 统计数据（从真实数据计算）
const stats = computed(() => {
  const total = evidenceList.value.length
  const latestBlock = evidenceList.value.length > 0 
    ? (evidenceList.value[0]?.blockNumber || 0) 
    : 0
  return {
    totalTransactions: total,
    tps: total > 0 ? (total / 60).toFixed(1) : '0', // 简化计算
    baseFee: '13', // 存证交易不涉及 Gas，保持固定值
    latestBlock: latestBlock
  }
})

// 将存证记录转换为交易显示格式
const latestTransactions = computed(() => {
  return evidenceList.value.map(evidence => ({
    hash: evidence.txHash || '',
    txHash: evidence.txHash,
    timestamp: evidence.ts ? new Date(evidence.ts).getTime() : Date.now(),
    status: evidence.status === 'SUCCESS' ? 'Success' : evidence.status || 'Success',
    blockNumber: evidence.blockNumber || 0,
    confirmations: 1, // 存证交易默认已确认
    evidenceHashSha256: evidence.evidenceHashSha256,
    fileHashSha256: evidence.fileHashSha256,
    bizType: evidence.bizType,
    bizId: evidence.bizId,
    signerUserId: evidence.signerUserId,
    chainId: evidence.chainId,
    from: '',
    to: '',
    isEvidence: true,
    value: '0', // 存证交易不涉及 ETH 转账
    fee: '0',
    gasPrice: '0'
  }))
})

// 按区块号分组，生成区块列表
const latestBlocks = computed(() => {
  const blockMap = new Map<number, {
    number: number
    timestamp: number
    txCount: number
    evidences: EvidenceRecord[]
  }>()
  
  evidenceList.value.forEach(evidence => {
    const blockNum = evidence.blockNumber || 0
    if (blockMap.has(blockNum)) {
      const block = blockMap.get(blockNum)!
      block.txCount++
      block.evidences.push(evidence)
    } else {
      blockMap.set(blockNum, {
        number: blockNum,
        timestamp: evidence.ts ? new Date(evidence.ts).getTime() : Date.now(),
        txCount: 1,
        evidences: [evidence]
      })
    }
  })
  
  return Array.from(blockMap.values())
    .sort((a, b) => b.number - a.number)
    .slice(0, 10)
    .map(block => ({
      number: block.number,
      timestamp: block.timestamp,
      txCount: block.txCount,
      blockTime: 12 // 固定值
    }))
})

onMounted(() => {
  // Check route params
  const txHash = route.params.txHash as string
  const blockNumber = route.params.blockNumber as string
  const address = route.params.address as string
  
  if (txHash) {
    viewMode.value = 'tx'
    loadTransaction(txHash)
  } else if (blockNumber) {
    loadBlock(blockNumber)
  } else if (address) {
    viewMode.value = 'address'
    // TODO: Load address details
    ElMessage.info('Address view coming soon')
  } else {
    viewMode.value = 'home'
    refreshData()
  }
})

// Watch route changes
watch(
  () => route.params,
  (newParams) => {
    const txHash = newParams.txHash as string
    const blockNumber = newParams.blockNumber as string

    if (txHash) {
      if (viewMode.value !== 'tx') {
        loadTransaction(txHash)
      }
    } else if (blockNumber) {
      if (viewMode.value !== 'block' || String(selectedBlockNumber.value ?? '') !== blockNumber) {
        loadBlock(blockNumber)
      }
    } else {
      // 回到首页视图
      viewMode.value = 'home'
      selectedTx.value = null
      selectedBlockNumber.value = null
      blockTxs.value = []
    }
  }
)

const refreshData = async () => {
  dataLoading.value = true
  try {
    const list = await evidencesApi.getRecent(20)
    evidenceList.value = list || []
    if (list && list.length === 0) {
      // 无数据时不显示错误，只显示空状态
    }
  } catch (err: any) {
    console.error('加载存证数据失败:', err)
    ElMessage.error(err.message || '加载存证数据失败')
    evidenceList.value = []
  } finally {
    dataLoading.value = false
  }
}

const handleSearch = () => {
  if (!searchQuery.value) return
  
  const query = searchQuery.value.trim()
  
  // 简化规则：当前模拟链主要支持按 txHash / 区块号 查询
  if (query.startsWith('0x')) {
    // 平台生成的 txHash 为 "0x" + UUID（长度不固定为 66），统一按交易哈希处理
    router.push(`/explorer/tx/${query}`)
  } else if (/^\d+$/.test(query)) {
    // Block number
    router.push(`/explorer/block/${query}`)
  } else {
    ElMessage.warning('请输入以 0x 开头的交易哈希，或纯数字区块高度。')
  }
}

const viewTransaction = (tx: any) => {
  viewTransactionByHash(tx)
}

const viewTransactionByHash = (tx: any) => {
  selectedTx.value = tx
  viewMode.value = 'tx'
  router.push(`/explorer/tx/${tx.hash || tx.txHash}`)
}

const loadTransaction = async (hash: string) => {
  // 1. 先查当前已加载的数据
  const localTx = latestTransactions.value.find(t => t.hash === hash)
  if (localTx) {
    viewTransactionByHash(localTx)
    return
  }
  
  // 2. 从后端存证 API 查询（确权上链记录）
  txLoading.value = true
  try {
    const evidence = await evidencesApi.getByTxHash(hash)
    if (evidence && evidence.txHash) {
      const txDisplay = {
        hash: evidence.txHash,
        txHash: evidence.txHash,
        status: evidence.status || 'SUCCESS',
        blockNumber: evidence.blockNumber,
        timestamp: evidence.ts ? new Date(evidence.ts).getTime() : Date.now(),
        evidenceHashSha256: evidence.evidenceHashSha256,
        fileHashSha256: evidence.fileHashSha256,
        bizType: evidence.bizType,
        bizId: evidence.bizId,
        signerUserId: evidence.signerUserId,
        chainId: evidence.chainId,
        isEvidence: true
      }
      viewTransactionByHash(txDisplay)
    } else {
      ElMessage.warning('交易未找到。该哈希可能来自外部链，当前仅支持平台存证记录。')
      selectedTx.value = null
    }
  } catch (err: any) {
    ElMessage.error(err.message || '加载交易详情失败')
    selectedTx.value = null
  } finally {
    txLoading.value = false
  }
}

const loadBlock = async (blockNumberStr: string) => {
  const num = Number(blockNumberStr)
  if (!Number.isFinite(num)) {
    ElMessage.warning('无效的区块号')
    return
  }
  viewMode.value = 'block'
  selectedBlockNumber.value = num
  blockLoading.value = true
  try {
    if (!evidenceList.value.length) {
      await refreshData()
    }
    const list = evidenceList.value.filter(e => (e.blockNumber || 0) === num)
    blockTxs.value = list.map(evidence => ({
      hash: evidence.txHash || '',
      txHash: evidence.txHash,
      timestamp: evidence.ts ? new Date(evidence.ts).getTime() : Date.now(),
      status: evidence.status === 'SUCCESS' ? 'Success' : evidence.status || 'Success',
      blockNumber: evidence.blockNumber || num,
      evidenceHashSha256: evidence.evidenceHashSha256,
      fileHashSha256: evidence.fileHashSha256,
      bizType: evidence.bizType,
      bizId: evidence.bizId,
      signerUserId: evidence.signerUserId,
      chainId: evidence.chainId,
      isEvidence: true
    }))
    if (!blockTxs.value.length) {
      ElMessage.info('该区块暂无存证交易')
    }
  } catch (err: any) {
    console.error('加载区块失败:', err)
    ElMessage.error(err.message || '加载区块详情失败')
    blockTxs.value = []
  } finally {
    blockLoading.value = false
  }
}

const copyToClipboard = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('Copied to clipboard')
  } catch {
    ElMessage.warning('Failed to copy')
  }
}

const formatNumber = (num: number) => {
  return num.toLocaleString()
}

const formatAddress = (address: string) => {
  if (!address) return ''
  return `${address.slice(0, 6)}...${address.slice(-4)}`
}

const formatHash = (hash: string) => {
  if (!hash) return ''
  return `${hash.slice(0, 10)}...${hash.slice(-8)}`
}

const formatTime = (timestamp: number) => {
  const date = new Date(timestamp)
  const now = Date.now()
  const diff = now - timestamp
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  
  if (seconds < 60) return `${seconds} secs ago`
  if (minutes < 60) return `${minutes} mins ago`
  if (hours < 24) return `${hours} hrs ago`
  
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    timeZone: 'UTC',
    timeZoneName: 'short'
  })
}

const formatTimeAgo = (timestamp: number) => {
  const diff = Date.now() - timestamp
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  
  if (seconds < 60) return `${seconds} secs ago`
  if (minutes < 60) return `${minutes} mins ago`
  return `${Math.floor(minutes / 60)} hrs ago`
}
</script>

<style scoped>
.explorer-wrapper {
  min-height: 100vh;
  background: #f5f7fa;
}

.explorer-header {
  background: white;
  border-bottom: 1px solid #e5e7eb;
  padding: 16px 24px;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  color: #1e293b;
}

.network-badge {
  padding: 4px 12px;
  background: #e0e7ff;
  color: #4338ca;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.search-section {
  display: flex;
  gap: 8px;
  max-width: 800px;
}

.search-type-select {
  width: 150px;
}

.search-input {
  flex: 1;
}

.explorer-main {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 12px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 32px;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
}

.stat-subtitle {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2,
.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.list-container {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.list-item {
  padding: 12px 0;
}

.item-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
}

.item-icon {
  font-size: 20px;
  color: #64748b;
  margin-top: 2px;
}

.item-title {
  font-size: 14px;
  font-weight: 500;
  word-break: break-all;
}

.hash-link {
  font-family: ui-monospace, monospace;
}

.item-time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.item-details {
  margin-left: 32px;
  font-size: 13px;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.detail-label {
  color: #64748b;
  font-weight: 500;
}

.address-link {
  font-family: ui-monospace, monospace;
  font-size: 12px;
}

.value-text {
  color: #10b981;
  font-weight: 600;
}

.reward-text {
  color: #3b82f6;
  font-weight: 600;
}

.text-muted {
  color: #94a3b8;
  font-size: 12px;
}

.ml-2 {
  margin-left: 8px;
}

.tx-detail-view {
  margin-bottom: 24px;
}

.tx-status-section {
  margin-bottom: 24px;
  text-align: center;
}

.tx-detail-content {
  padding: 8px 0;
}

.hash-row,
.address-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.hash-code {
  font-family: ui-monospace, monospace;
  font-size: 13px;
  color: #1e293b;
  word-break: break-all;
  flex: 1;
}

.hash-code-small {
  font-family: ui-monospace, monospace;
  font-size: 11px;
  color: #64748b;
  word-break: break-all;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #475569;
}

:deep(.el-descriptions__content) {
  color: #1e293b;
}

:deep(.el-card) {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

:deep(.el-divider) {
  margin: 12px 0;
}
</style>
