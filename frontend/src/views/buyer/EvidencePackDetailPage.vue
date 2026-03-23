<template>
  <div class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="$router.push('/evidence-packs')">
        <el-icon><ArrowLeft /></el-icon>
        返回证据包列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">证据包详情 — #{{ ep?.id }}</h1>
        <el-tag :type="getStatusTag(ep?.status)" size="small">{{ getStatusLabel(ep?.status) }}</el-tag>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 证据包信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">证据包信息</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusTag(ep?.status)" size="small">{{ getStatusLabel(ep?.status) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="PDF 哈希">
                <code class="monospace">{{ ep?.pdfHash || ep?.pdfHashSha256 || '-' }}</code>
              </el-descriptions-item>
              <el-descriptions-item label="CA 签名">
                <span :class="isSigned() ? 'text-success' : 'text-warning'">
                  {{ isSigned() ? '✓ 已签名' : '未签名' }}
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="TSA 时间戳">
                <span :class="isStamped() ? 'text-success' : 'text-warning'">
                  {{ isStamped() ? '✓ 已盖戳' : '未盖戳' }}
                </span>
              </el-descriptions-item>
              <el-descriptions-item v-if="ep?.tsaTime" label="时间戳时间">
                {{ ep.tsaTime }}
              </el-descriptions-item>
              <el-descriptions-item label="生成时间">{{ ep?.createdAt }}</el-descriptions-item>
              <el-descriptions-item label="就绪时间">{{ ep?.readyAt || ep?.updatedAt || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 链上存证 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><Link /></el-icon>
                链上存证
              </div>
            </template>
            
            <div v-if="onchained && onchainRecord">
              <el-descriptions :column="1" size="small" border>
                <el-descriptions-item label="交易哈希">
                  <div class="flex items-center gap-2">
                    <code class="monospace truncate">{{ onchainRecord.txHash }}</code>
                    <el-link :href="onchainRecord.explorerUrl" target="_blank" type="primary">
                      <el-icon><TopRight /></el-icon>
                    </el-link>
                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="区块高度">{{ onchainRecord.blockNumber }}</el-descriptions-item>
              </el-descriptions>
            </div>
            <div v-else class="text-center py-4">
              <p class="text-muted mb-4">证据包可选择性上链存证，获得区块链不可篡改证明。</p>
              <el-button 
                type="primary" 
                plain 
                :loading="onchaining" 
                @click="handleOnchain"
              >
                {{ onchaining ? '上链中...' : '发起证据包上链（数字签名）' }}
              </el-button>
            </div>
          </el-card>
        </div>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">操作</div>
          </template>
          <el-button type="primary" class="w-full" @click="handleDownload">
            <el-icon class="mr-1"><Download /></el-icon>
            下载证据包
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Download, Link, TopRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { evidenceApi } from '@/api'
import type { EvidencePackage, EvidenceRecord } from '@/api/types'

const route = useRoute()
const ep = ref<EvidencePackage | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadPack()
})

const loadPack = async () => {
  loading.value = true
  try {
    // 证据包ID为雪花ID，使用字符串避免 Number 精度丢失
    ep.value = await evidenceApi.getPackageById(route.params.id as string)
    
    // 检查是否已有链上存证记录（后端会在详情接口中填充）
    if (ep.value?.evidenceTxHash) {
      onchained.value = true
      onchainRecord.value = {
        evidenceId: 0, // 后端未返回完整记录时使用默认值
        bizType: 'EVIDENCE_PACKAGE',
        bizId: typeof ep.value.id === 'string' ? parseInt(ep.value.id) : (ep.value.id || 0),
        fileHash: ep.value.pdfHashSha256 || ep.value.pdfHash || '',
        evidenceHash: ep.value.evidenceHashSha256 || '',
        txHash: ep.value.evidenceTxHash,
        blockNumber: ep.value.evidenceBlockNumber ? (typeof ep.value.evidenceBlockNumber === 'string' ? parseInt(ep.value.evidenceBlockNumber) : ep.value.evidenceBlockNumber) : 0,
        explorerUrl: ep.value.evidenceExplorerUrl,
        status: 'SUCCESS'
      }
    }
  } catch (err: any) {
    ElMessage.error(err.message || '加载证据包详情失败')
  } finally {
    loading.value = false
  }
}

const onchaining = ref(false)
const onchained = ref(false)
const onchainRecord = ref<EvidenceRecord | null>(null)

// 后端使用 caSignStatus = 'DONE' 表示已签名，这里兼容 'SIGNED' 和 'DONE'
const isSigned = () => {
  const status = ep.value?.caSignStatus
  return status === 'DONE' || status === ('SIGNED' as typeof status)
}

// 后端使用 tsaStatus = 'DONE' 表示已盖戳，这里兼容 'STAMPED' 和 'DONE'
const isStamped = () => {
  const status = ep.value?.tsaStatus
  return status === 'DONE' || status === ('STAMPED' as typeof status)
}

const getStatusTag = (status?: string) => {
  const map: Record<string, string> = {
    READY: 'success',
    GENERATING: 'warning',
    FAILED: 'danger'
  }
  return map[status || ''] || 'info'
}

const getStatusLabel = (status?: string) => {
  const map: Record<string, string> = {
    READY: '已就绪',
    GENERATING: '生成中',
    FAILED: '生成失败'
  }
  return map[status || ''] || status
}

const handleOnchain = async () => {
  if (!ep.value) {
    ElMessage.error('证据包不存在，无法上链')
    return
  }
  try {
    onchaining.value = true
    const pkgId = ep.value.id ?? ep.value.packageId
    if (pkgId == null) {
      ElMessage.error('证据包ID不存在，无法上链')
      return
    }
    const record = await evidenceApi.onChainEvidence(pkgId)
    onchainRecord.value = record
    onchained.value = true
    
    // 更新证据包对象中的链上存证信息，以便界面实时更新
    if (ep.value) {
      ep.value.evidenceTxHash = record.txHash
      ep.value.evidenceHashSha256 = record.evidenceHash
      ep.value.evidenceExplorerUrl = record.explorerUrl
      ep.value.evidenceBlockNumber = record.blockNumber
    }
    
    ElMessage.success('上链存证成功')
  } catch (err: any) {
    ElMessage.error(err?.message || '上链存证失败')
  } finally {
    onchaining.value = false
  }
}

const handleDownload = async () => {
  if (!ep.value) return
  try {
    ElMessage.info('开始下载证据包...')
    // 下载时同样避免将长整型ID转换为 Number
    const pkgId = ep.value.id ?? ep.value.packageId
    if (pkgId == null) {
      ElMessage.error('证据包ID不存在，无法下载')
      return
    }
    const blob = await evidenceApi.downloadPackage(pkgId)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    // 根据后端返回的 pdfUrl 判断真实文件类型，保证扩展名与实际一致
    let ext = 'pdf'
    const filePath = (ep.value.pdfUrl || '').toLowerCase()
    if (filePath.endsWith('.zip')) {
      ext = 'zip'
    } else if (filePath.endsWith('.pdf')) {
      ext = 'pdf'
    }
    a.download = `证据包_${ep.value.id}.${ext}`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (err: any) {
    ElMessage.error(err.message || '下载失败')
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

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
  word-break: break-all;
  font-size: 12px;
  background: var(--el-fill-color-light);
  padding: 2px 4px;
  border-radius: 4px;
}

.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }
.text-muted { color: var(--el-text-color-secondary); }

.w-full {
  width: 100%;
}

.mr-1 { margin-right: 4px; }

.space-y-4 > * + * {
  margin-top: 16px;
}

.truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
