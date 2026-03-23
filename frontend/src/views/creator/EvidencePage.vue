<template>
  <div v-if="work" class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <div>
          <h1 class="page-title">确权/存证信息</h1>
          <p class="page-subtitle">{{ work.title }}</p>
        </div>
        <el-tag v-if="isOnChain" type="success" size="small" effect="plain" class="onchain-badge">
          <el-icon><CircleCheck /></el-icon>
          已上链确权
        </el-tag>
      </div>
    </div>

    <div class="container">
      <div class="space-y-4">
        <!-- 文件哈希 -->
        <el-card shadow="never">
          <template #header>
            <div class="card-header flex items-center gap-2">
              <el-icon color="var(--el-color-primary)"><Lock /></el-icon>
              文件哈希 (fileHash)
            </div>
          </template>
          <div class="hash-box">
            <code class="hash-code monospace">{{ fileHash }}</code>
            <el-button link type="primary" size="small" @click="handleCopy(fileHash, 'fileHash')">
              <el-icon v-if="copied === 'fileHash'" color="var(--el-color-success)"><Check /></el-icon>
              <el-icon v-else><CopyDocument /></el-icon>
              复制
            </el-button>
          </div>
          <p class="help-text">由上传文件自动计算的 SHA-256 哈希值，是确权的核心标识</p>
        </el-card>

        <!-- 区块链存证信息 -->
        <el-card shadow="never">
          <template #header>
            <div class="card-header flex items-center gap-2">
              <el-icon color="var(--el-color-primary)"><Link /></el-icon>
              区块链存证信息
            </div>
          </template>

          <div v-if="isOnChain">
            <el-alert
              class="mb-4"
              title="确权上链成功！以下是您的存证凭证。"
              type="success"
              show-icon
              :closable="false"
            />

            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="存证哈希 (evidenceHash)">
                <div class="flex-row">
                  <code class="monospace truncate">{{ evidenceHash }}</code>
                  <el-button link type="primary" size="small" @click="handleCopy(evidenceHash, 'evidenceHash')">
                    <el-icon v-if="copied === 'evidenceHash'" color="var(--el-color-success)"><Check /></el-icon>
                    <el-icon v-else><CopyDocument /></el-icon>
                  </el-button>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="交易哈希 (txHash)">
                <div class="flex-row">
                  <code class="monospace truncate">{{ txHash }}</code>
                  <div class="flex items-center gap-1">
                    <el-button link type="primary" size="small" @click="handleCopy(txHash, 'txHash')">
                      <el-icon v-if="copied === 'txHash'" color="var(--el-color-success)"><Check /></el-icon>
                      <el-icon v-else><CopyDocument /></el-icon>
                    </el-button>
                    <el-link :href="explorerUrl || `https://etherscan.io/tx/${txHash}`" target="_blank" type="primary">
                      <el-icon><TopRight /></el-icon>
                      查看交易
                    </el-link>
                  </div>
                </div>
              </el-descriptions-item>
              <el-descriptions-item v-if="explorerUrl" label="区块链浏览器 (explorerUrl)">
                <div class="flex-row">
                  <el-link :href="explorerUrl" target="_blank" type="primary" class="explorer-link">
                    {{ explorerUrl }}
                  </el-link>
                  <el-button link type="primary" size="small" @click="handleCopy(explorerUrl, 'explorerUrl')">
                    <el-icon v-if="copied === 'explorerUrl'" color="var(--el-color-success)"><Check /></el-icon>
                    <el-icon v-else><CopyDocument /></el-icon>
                  </el-button>
                </div>
              </el-descriptions-item>
              <el-descriptions-item v-if="blockNumber" label="区块高度 (blockNumber)">
                {{ blockNumber }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <div v-else>
            <el-alert
              class="mb-4"
              title="尚未上链确权"
              type="warning"
              show-icon
              :closable="false"
              description="上链后，您的作品文件哈希将被永久记录在以太坊区块链上，作为版权归属的不可篡改证明。"
            />

            <el-alert
              class="mb-4"
              title="提示"
              type="info"
              show-icon
              :closable="false"
              description="发起上链需要使用您的数字证书进行签名（X-Cert-Fp / X-Signature），确保操作的合法性与可追溯性。"
            />

            <el-button
              type="primary"
              data-testid="work-onchain"
              size="large"
              class="w-full"
              :loading="onchaining"
              @click="handleOnchain"
            >
              <el-icon class="mr-1"><Link /></el-icon>
              {{ onchaining ? '上链中（签名→广播→确认）...' : '发起确权上链（数字签名）' }}
            </el-button>
          </div>
        </el-card>

        <!-- 存证验证 -->
        <el-card shadow="never">
          <template #header>
            <div class="card-header">存证验证</div>
          </template>
          <p class="help-text mb-3">输入 evidenceHash 或 txHash，可在平台或区块链浏览器上验证存证真实性。</p>
          <div class="flex gap-2">
            <el-input v-model="verifyInput" placeholder="输入 evidenceHash / txHash 进行验证..." size="small" />
            <el-button type="primary" size="small" @click="handleVerify">验证</el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
  <el-empty v-else description="作品不存在" />
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeft,
  Link,
  CircleCheck,
  CopyDocument,
  Check,
  TopRight,
  Lock
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { workApi } from '@/api'
import type { Work } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const work = ref<Work | null>(null)
const loading = ref(false)

// 文件哈希：后端字段为 fileHashSha256，兼容 fileHash
const fileHash = computed(() => work.value?.fileHashSha256 || work.value?.fileHash || '')

onMounted(async () => {
  await loadWork()
})

const loadWork = async () => {
  loading.value = true
  try {
    // 直接使用字符串ID，避免大整数精度丢失
    work.value = await workApi.getWorkById(id)
    updateOnChainStatus()
  } catch (err: any) {
    ElMessage.error(err.message || '加载作品详情失败')
  } finally {
    loading.value = false
  }
}

const onchaining = ref(false)
const isOnChain = ref(false)
const txHash = ref('')
const blockNumber = ref<number | string | null>(null)
const evidenceHash = ref('')
const explorerUrl = ref('')
const copied = ref<string | null>(null)
const verifyInput = ref('')

// 在loadWork后更新上链状态；若已有 txHash（刚上链成功）则保持成功态
const updateOnChainStatus = () => {
  if (work.value) {
    isOnChain.value = !!work.value.evidenceId || !!txHash.value
  }
}

const handleOnchain = async () => {
  if (!work.value || !work.value.fileHashSha256) {
    ElMessage.warning('作品文件哈希不存在')
    return
  }
  onchaining.value = true
  try {
    // 生成数字签名
    const { generateSignatureHeaders } = await import('@/utils/signature')
    // 保持ID为字符串格式，避免大整数精度丢失
    const workIdStr = String(work.value.id || '')
    const payload = {
      bizType: 'WORK',
      bizId: workIdStr, // 使用字符串ID
      fileHash: work.value.fileHashSha256
    }
    const signatureHeaders = await generateSignatureHeaders(payload)
    
    const evidence = await workApi.onChainEvidence(
      workIdStr, // 使用字符串ID
      work.value.fileHashSha256,
      signatureHeaders['X-Cert-Fp'] ? {
        certFp: signatureHeaders['X-Cert-Fp'],
        signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
        signature: signatureHeaders['X-Signature']
      } : undefined
    )
    isOnChain.value = true
    txHash.value = evidence.txHash || ''
    blockNumber.value = evidence.blockNumber ?? null
    evidenceHash.value = evidence.evidenceHash || evidence.evidenceHashSha256 || ''
    explorerUrl.value = evidence.explorerUrl || ''
    ElMessage.success('确权上链成功')
    await loadWork()
  } catch (err: any) {
    ElMessage.error(err.message || '上链失败')
  } finally {
    onchaining.value = false
  }
}

const handleCopy = async (text: string, key: string) => {
  try {
    await navigator.clipboard.writeText(text)
    copied.value = key
    ElMessage.success('已复制')
    setTimeout(() => (copied.value = null), 2000)
  } catch {
    ElMessage.warning('复制失败')
  }
}

const handleVerify = () => {
  if (!verifyInput.value) {
    ElMessage.warning('请输入哈希值')
    return
  }
  ElMessage.info('正在查询区块链数据...')
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}
.container {
  max-width: 800px;
}
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mr-1 { margin-right: 4px; }

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.onchain-badge {
  display: flex;
  align-items: center;
  gap: 4px;
}

.hash-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--el-color-primary-light-9);
  border-radius: 8px;
  border: 1px solid var(--el-color-primary-light-8);
}

.hash-code {
  flex: 1;
  font-size: 13px;
  color: var(--el-color-primary-dark-2);
  word-break: break-all;
}

.help-text {
  margin-top: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.flex-row {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}

.explorer-link {
  flex: 1;
  word-break: break-all;
  font-size: 13px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.w-full { width: 100%; }

.space-y-4 > * + * { margin-top: 16px; }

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

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.el-card {
  border-radius: 12px;
}
</style>
