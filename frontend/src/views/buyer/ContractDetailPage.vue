<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeft,
  Document,
  TopRight,
  Check,
  CopyDocument,
  EditPen,
  Link,
  Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { contractApi } from '@/api'
import { useAuthStore } from '../../store/auth'
import type { Contract } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const contract = ref<Contract | null>(null)
const loading = ref(false)
const signing = ref(false)
const signed = ref(false)
const copied = ref<string | null>(null)
const onchaining = ref(false)
const onchained = ref(false)
const evidence = ref<any | null>(null)

// 是否有 PDF（用于控制预览卡片显示）
const hasPdfUrl = computed(() => !!(contract.value?.pdfUrl))
// 用于 iframe 预览的 Blob URL
const pdfBlobUrl = ref('')
const pdfPreviewLoading = ref(false)

// 根据当前登录用户角色自动决定签署身份（买家 / 创作者）
const authStore = useAuthStore()
const signRole = computed<'BUYER' | 'CREATOR'>(() => {
  return authStore.user?.role === 'CREATOR' ? 'CREATOR' : 'BUYER'
})
const currentRoleSigned = computed(() => {
  if (!contract.value) return false
  return signRole.value === 'CREATOR' ? !!contract.value.creatorSigned : !!contract.value.buyerSigned
})

// 通过 API 获取 PDF Blob 并生成预览 URL（经 API 返回，CORS 正常）
async function loadPdfBlob() {
  if (!id || !hasPdfUrl.value) return
  pdfPreviewLoading.value = true
  try {
    if (pdfBlobUrl.value) {
      URL.revokeObjectURL(pdfBlobUrl.value)
      pdfBlobUrl.value = ''
    }
    const blob = await contractApi.getContractPdf(id)
    pdfBlobUrl.value = URL.createObjectURL(blob)
  } catch (e) {
    console.error('PDF 预览加载失败', e)
    ElMessage.warning('PDF 预览加载失败，请尝试下载')
  } finally {
    pdfPreviewLoading.value = false
  }
}

onMounted(async () => {
  await loadContract()
})

onUnmounted(() => {
  if (pdfBlobUrl.value) {
    URL.revokeObjectURL(pdfBlobUrl.value)
  }
})

watch(
  () => [id, hasPdfUrl.value] as const,
  ([cid, has]) => {
    if (cid && has) loadPdfBlob()
  },
  { immediate: true }
)

const loadContract = async () => {
  loading.value = true
  try {
    // 使用字符串 ID 避免精度损失
    contract.value = await contractApi.getContract(id)
    // 确保 contractId 字段存在（映射 id）
    if (contract.value && !contract.value.contractId && contract.value.id) {
      contract.value.contractId = contract.value.id
    }
    signed.value = contract.value.status === 'SIGNED'
    // 根据后端返回的存证信息恢复“已上链”状态（数据来自 evidence_record 表）
    const c = contract.value
    if (c?.evidenceTxHash || c?.evidenceHashSha256) {
      onchained.value = true
      evidence.value = {
        txHash: c.evidenceTxHash,
        evidenceHashSha256: c.evidenceHashSha256,
        explorerUrl: c.evidenceExplorerUrl
      }
    }
  } catch (err: any) {
    ElMessage.error(err.message || '加载合同详情失败')
  } finally {
    loading.value = false
  }
}

const handleSign = async () => {
  if (!contract.value) return
  signing.value = true
  try {
    const signAs = signRole.value
    const contractId = String(contract.value.id ?? contract.value.contractId ?? '')
    if (!contractId) {
      throw new Error('\u5408\u540cID\u7f3a\u5931\uff0c\u65e0\u6cd5\u751f\u6210\u7b7e\u540d')
    }

    const { generateSignatureHeaders } = await import('@/utils/signature')
    const payload = {
      contractId,
      signAs
    }
    const signatureHeaders = await generateSignatureHeaders(payload)

    const updated = await contractApi.signContract(
      contractId,
      signAs,
      signatureHeaders['X-Cert-Fp'] ? {
        certFp: signatureHeaders['X-Cert-Fp'],
        signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
        signature: signatureHeaders['X-Signature']
      } : undefined
    )
    contract.value = updated
    signed.value = updated.status === 'SIGNED'
    ElMessage.success('\u5408\u540c\u7b7e\u7f72\u6210\u529f')
  } catch (err: any) {
    ElMessage.error(err.message || '\u7b7e\u7f72\u5931\u8d25')
  } finally {
    signing.value = false
  }
}

const handleOnchain = async () => {
  if (!contract.value) return
  onchaining.value = true
  try {
    // 生成数字签名
    const { generateSignatureHeaders } = await import('@/utils/signature')
    const payload = {
      contractId: contract.value.id || contract.value.contractId,
      type: 'CONTRACT'
    }
    const signatureHeaders = await generateSignatureHeaders(payload)
    
    const contractId = String(contract.value.id || contract.value.contractId || '')
    const ev = await contractApi.onChainEvidence(
      contractId,
      signatureHeaders['X-Cert-Fp']
        ? {
            certFp: signatureHeaders['X-Cert-Fp'],
            signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
            signature: signatureHeaders['X-Signature']
          }
        : undefined
    )
    evidence.value = ev
    onchained.value = true
    ElMessage.success('上链存证成功')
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

const downloadLoading = ref(false)
const handleDownload = async () => {
  if (!contract.value) {
    ElMessage.warning('合同信息未加载完成')
    return
  }
  if (!contract.value.pdfUrl) {
    ElMessage.warning('当前合同暂未生成 PDF 文件')
    return
  }
  downloadLoading.value = true
  try {
    const blob = await contractApi.getContractPdf(id)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = (contract.value.contractNo || `contract-${contract.value.id || contract.value.contractId || ''}`) + '.pdf'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('合同 PDF 已下载')
  } catch (e) {
    console.error('下载合同 PDF 失败', e)
    ElMessage.error('下载合同 PDF 失败，请稍后重试')
  } finally {
    downloadLoading.value = false
  }
}
</script>

<template>
  <div v-if="contract" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="router.push('/contracts')">
        <el-icon><ArrowLeft /></el-icon>
        返回合同列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <div>
          <h1 class="page-title">{{ contract.contractNo }}</h1>
          <p class="page-subtitle">{{ contract.workTitle }}</p>
        </div>
        <el-tag :type="signed ? 'success' : 'warning'" size="small">
          {{ signed ? '已签署' : '草稿' }}
        </el-tag>
      </div>
    </div>

    <!-- 第一行：PDF 合同预览（占满宽度），展示合同哈希 -->
    <el-row :gutter="20" class="mb-4">
      <el-col :xs="24">
        <el-card v-if="hasPdfUrl" shadow="never">
          <template #header>
            <div class="card-header flex items-center justify-between gap-4 pdf-header">
              <div class="flex items-center gap-2">
                <el-icon color="var(--el-color-primary)"><Document /></el-icon>
                <span>PDF 合同预览</span>
              </div>
              <div class="hash-inline" v-if="contract.fileHashSha256">
                <span class="label">合同哈希：</span>
                <code class="monospace truncate hash-code-inline">{{ contract.fileHashSha256 }}</code>
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click="handleCopy(contract.fileHashSha256 || '', 'hash')"
                >
                  <el-icon v-if="copied === 'hash'" color="var(--el-color-success)"><Check /></el-icon>
                  <el-icon v-else><CopyDocument /></el-icon>
                </el-button>
              </div>
            </div>
          </template>
          <div class="pdf-preview-wrapper">
            <el-skeleton v-if="pdfPreviewLoading" :rows="8" animated />
            <iframe
              v-else-if="pdfBlobUrl"
              :src="pdfBlobUrl"
              class="pdf-frame"
              title="合同 PDF 预览"
            ></iframe>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：签署状态 / 链上存证 / 合同摘要 水平排列 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">签署状态</div>
          </template>
          <el-row :gutter="12" class="mb-4">
            <el-col :span="12">
              <div
                :class="[
                  'sign-status',
                  contract.buyerSigned ? 'done' : 'pending'
                ]"
              >
                <div class="label">买方签署</div>
                <div class="status-text">
                  <el-icon v-if="contract.buyerSigned"><Check /></el-icon>
                  {{
                    contract.buyerSigned
                      ? '已签署'
                      : '待签署'
                  }}
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div
                :class="[
                  'sign-status',
                  contract.creatorSigned ? 'done' : 'pending'
                ]"
              >
                <div class="label">卖方签署</div>
                <div class="status-text">
                  <el-icon v-if="contract.creatorSigned"><Check /></el-icon>
                  {{
                    contract.creatorSigned
                      ? '已签署'
                      : '待签署'
                  }}
                </div>
              </div>
            </el-col>
          </el-row>

          <div v-if="!currentRoleSigned">
            <el-button type="primary" data-testid="contract-sign" :loading="signing" @click="handleSign">
              <el-icon class="mr-1"><EditPen /></el-icon>
              数字签署合同
            </el-button>
          </div>
          <div v-else class="signed-at">
            <el-icon color="var(--el-color-success)"><Check /></el-icon>
            合同已完成签署（{{ contract.signedAt || '刚才' }}）
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header flex items-center gap-2">
              <el-icon color="var(--el-color-primary)"><Link /></el-icon>
              链上存证
            </div>
          </template>
          
          <div v-if="onchained && evidence">
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="交易哈希">
                <div class="flex-row">
                  <code class="monospace truncate">{{ evidence.txHash }}</code>
                  <el-link :href="evidence.explorerUrl" target="_blank" type="primary">
                    <el-icon><TopRight /></el-icon>
                  </el-link>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="存证哈希">
                <code class="monospace truncate">{{ evidence.evidenceHashSha256 }}</code>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div v-else class="onchain-todo">
            <p class="text-muted mb-3">合同签署后可发起链上存证，获得区块链不可篡改的证明。</p>
            <el-button 
              type="primary" 
              data-testid="contract-onchain"
              plain 
              :disabled="!signed || onchaining" 
              :loading="onchaining"
              @click="handleOnchain"
            >
              发起合同链上存证
            </el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">合同摘要</div>
          </template>
          <div class="summary-list">
            <div class="summary-item">
              <span class="label">合同号</span>
              <span class="val">{{ contract.contractNo }}</span>
            </div>
            <div class="summary-item">
              <span class="label">关联订单</span>
              <span class="val monospace">{{ contract.orderId }}</span>
            </div>
            <div class="summary-item">
              <span class="label">创建时间</span>
              <span class="val">{{ contract.createdAt?.split(' ')[0] || '-' }}</span>
            </div>
            <div class="summary-item">
              <span class="label">当前状态</span>
              <el-tag :type="signed ? 'success' : 'warning'" size="small">
                {{ signed ? '已签署' : '草稿' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>

  <el-empty v-else description="合同不存在" />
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

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mt-4 { margin-top: 16px; }
.mr-1 { margin-right: 4px; }

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.contract-preview {
  background: var(--el-fill-color-light);
  border-radius: 10px;
  padding: 20px;
}

.preview-title {
  text-align: center;
  margin: 0 0 16px;
  color: var(--el-text-color-primary);
}

.preview-body {
  font-size: 13px;
  color: var(--el-text-color-regular);
  line-height: 1.6;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.info-row .label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  width: 60px;
  flex-shrink: 0;
}

.val-area {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.sign-status {
  padding: 12px;
  border-radius: 8px;
  border: 1px solid transparent;
}

.sign-status.done {
  background: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-8);
  color: var(--el-color-success);
}

.sign-status.pending {
  background: var(--el-color-warning-light-9);
  border-color: var(--el-color-warning-light-8);
  color: var(--el-color-warning);
}

.sign-status .label {
  font-size: 12px;
  margin-bottom: 4px;
  opacity: 0.8;
}

.status-text {
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.signed-at {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-color-success);
  font-size: 13px;
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.summary-item .label {
  color: var(--el-text-color-secondary);
}

.summary-item .val {
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.onchain-todo {
  text-align: center;
  padding: 10px 0;
}

.text-muted { color: var(--el-text-color-secondary); }

.w-full { width: 100%; }

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
  font-size: 12px;
  background: rgba(0,0,0,0.04);
  padding: 2px 4px;
  border-radius: 4px;
}

.truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.flex-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.space-y-4 > * + * { margin-top: 16px; }

.pdf-preview-wrapper {
  width: 100%;
  height: 600px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--el-border-color-lighter);
}

.pdf-frame {
  width: 100%;
  height: 100%;
  border: none;
}
</style>
