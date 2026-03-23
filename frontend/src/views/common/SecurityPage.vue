<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">安全中心</h1>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="mb-3">
          <template #header>
            <div class="card-header">数字证书状态</div>
          </template>

          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="证书状态">
              <el-tag v-if="displayCertStatus === 'ISSUED'" type="success" size="small">已签发</el-tag>
              <el-tag v-else-if="displayCertStatus === 'PENDING'" type="warning" size="small">审核中</el-tag>
              <el-tag v-else type="danger" size="small">已吊销</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="证书指纹 (certFp)">
              <div class="flex-row">
                <span class="monospace">{{ certFp || user?.certFp || '-' }}</span>
                <el-button
                  v-if="certFp || user?.certFp"
                  link
                  type="primary"
                  size="small"
                  @click="copy((certFp || user?.certFp) as string)"
                >
                  复制
                </el-button>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="有效期至">
              <span>{{ certExpiry || user?.certExpiry || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="签发机构">
              <span>{{ user?.issuer || '数字版权平台 CA' }}</span>
            </el-descriptions-item>
          </el-descriptions>

          <el-alert
            v-if="displayCertStatus === 'PENDING'"
            class="mt-3"
            title="证书正在审核中，请等待管理员审核通过后自动签发。"
            type="warning"
            show-icon
            :closable="false"
          />
          <el-alert
            v-else-if="displayCertStatus === 'REVOKED'"
            class="mt-3"
            title="您的证书已被吊销，无法进行关键签名操作，请联系平台客服。"
            type="error"
            show-icon
            :closable="false"
          />
          <el-alert
            v-else-if="displayCertStatus === 'ISSUED'"
            class="mt-3"
            title="证书状态正常，可以进行所有关键操作。"
            type="success"
            show-icon
            :closable="false"
          />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="mb-3">
          <template #header>
            <div class="card-header">本地密钥管理</div>
          </template>

          <el-descriptions :column="1" size="small" border class="mb-3">
            <el-descriptions-item label="私钥状态">
              <el-tag v-if="hasKey" type="success" size="small">已在本地存储</el-tag>
              <el-tag v-else type="warning" size="small">尚未生成</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="存储位置">浏览器 IndexedDB</el-descriptions-item>
          </el-descriptions>

          <div v-if="!hasKey">
            <el-alert
              title="重要说明"
              type="info"
              show-icon
              :closable="false"
              description="生成密钥对后，私钥将存储在您的浏览器中（IndexedDB），平台不会保存您的私钥。请勿在公共设备上使用关键签名功能。"
              class="mb-3"
            />
            <el-button type="primary" data-testid="security-generate-key" class="w-full" :loading="generating" @click="handleGenKey">
              {{ generating ? '生成中...' : '生成密钥对' }}
            </el-button>
          </div>

          <div v-else>
            <el-alert
              v-if="generated"
              title="密钥对生成成功！私钥已安全存储在本地浏览器中。"
              type="success"
              show-icon
              :closable="false"
              class="mb-3"
            />

            <el-form label-position="top" size="small">
              <el-form-item label="公钥（可导出/分享）">
                <el-input v-model="publicKey" data-testid="security-public-key" type="textarea" :rows="6" readonly />
              </el-form-item>
            </el-form>

            <el-row :gutter="8">
              <el-col :span="12">
                <el-button class="w-full" @click="handleExportPub">导出公钥</el-button>
              </el-col>
              <el-col :span="12">
                <el-button class="w-full" type="danger" plain @click="handleClearKey">清除私钥</el-button>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">近期签名记录</div>
          </template>

          <el-table :data="signLogs" size="small" border v-loading="loadingSignLogs">
            <el-table-column prop="action" label="操作" min-width="160" />
            <el-table-column prop="target" label="对象" min-width="220" />
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column label="结果" width="110">
              <template #default="scope">
                <el-tag v-if="scope.row.status === 'SUCCESS'" type="success" size="small">验签成功</el-tag>
                <el-tag v-else type="danger" size="small">失败</el-tag>
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无签名记录" />
            </template>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { getUserCert, invalidateCertCache } from '@/utils/signature'
import { hasKeyPair, getPublicKey, saveKeyPair, clearKeyPair, generateKeyPair } from '@/utils/keyStorage'
import { pkiApi, type SignatureLog } from '@/api/pki'

const auth = useAuthStore()
const user = computed(() => auth.user)

// 证书详情（来自后端 PKI 模块）
const certFp = ref<string | null>(null)
const certExpiry = ref<string | null>(null)
const certIssuedAt = ref<string | null>(null)
const certStatus = ref<'ISSUED' | 'PENDING' | 'REVOKED' | null>(null)

const hasKey = ref(false)
const generating = ref(false)
const generated = ref(false)
const publicKey = ref('')
const loadingSignLogs = ref(false)

// 签名记录（从后端API获取）
const signLogs = ref<SignatureLog[]>([])

const copy = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

const loadCertInfo = async () => {
  try {
    // 先刷新用户信息，确保获取最新的证书状态
    await auth.refreshUser()
    
    // 从 PKI API 获取证书详细信息（包含待审核状态的证书）
    const cert = await getUserCert(true)
    if (cert) {
      certFp.value = cert.fingerprintSha256 || null
      certExpiry.value = cert.expiresAt || null
      certIssuedAt.value = cert.issuedAt || null
      certStatus.value = cert.status || null
      
      // 如果从 PKI API 获取到证书状态，同步更新到 auth store
      if (cert.status && auth.user) {
        auth.user.certStatus = cert.status as 'ISSUED' | 'PENDING' | 'REVOKED'
        auth.user.certFp = cert.fingerprintSha256 || auth.user.certFp
        auth.user.certExpiry = cert.expiresAt || auth.user.certExpiry
        auth.user.certIssuedAt = cert.issuedAt || auth.user.certIssuedAt
      }
    } else {
      // 如果 PKI API 没有返回证书，但用户信息中有证书状态，使用用户信息中的状态
      certStatus.value = auth.user?.certStatus || null
    }
  } catch (err: any) {
    console.error('加载证书信息失败', err)
    // 如果 PKI API 调用失败，使用用户信息中的证书状态
    certStatus.value = auth.user?.certStatus || null
  }
}

// 计算实际显示的证书状态：优先使用从 PKI API 获取的状态，否则使用用户信息中的状态
const displayCertStatus = computed(() => {
  return certStatus.value || user.value?.certStatus || 'PENDING'
})

const loadKeyStatus = async () => {
  try {
    const exists = await hasKeyPair()
    hasKey.value = exists
    if (exists) {
      const pubKey = await getPublicKey()
      if (pubKey) {
        publicKey.value = pubKey
      }
    }
  } catch (error) {
    console.error('加载密钥状态失败:', error)
  }
}

const loadSignatureLogs = async () => {
  loadingSignLogs.value = true
  try {
    const logs = await pkiApi.getMySignatureLogs()
    signLogs.value = logs
  } catch (error: any) {
    // 如果后端暂未实现该接口（返回 404），则静默忽略并视为暂无记录
    const status = error?.response?.status
    if (status === 404 || (error?.message || '').includes('signature-logs')) {
      console.warn('签名记录接口不存在或未开启，视为暂无记录')
      signLogs.value = []
    } else {
      console.error('加载签名记录失败:', error)
      ElMessage.error('加载签名记录失败')
    }
  } finally {
    loadingSignLogs.value = false
  }
}

onMounted(() => {
  loadCertInfo()
  loadKeyStatus()
  loadSignatureLogs()
})

const handleGenKey = async () => {
  try {
    generating.value = true
    const keyPair = await generateKeyPair()
    await saveKeyPair(keyPair.privateKey, keyPair.publicKey)
    publicKey.value = keyPair.publicKey
    hasKey.value = true
    generated.value = true

    // 将浏览器生成的公钥绑定到后端，并重新签发证书
    try {
      const cert = await pkiApi.bindPublicKey(keyPair.publicKey)
      // 证书缓存失效，确保后续签名使用新证书指纹
      invalidateCertCache()
      // 重新加载证书信息（刷新页面展示和用户信息中的状态/指纹）
      await loadCertInfo()
      ElMessage.success('密钥对生成并已绑定证书')
    } catch (e: any) {
      console.error('绑定公钥/签发证书失败:', e)
      ElMessage.error('密钥已生成，但绑定证书失败，请稍后在安全中心重试')
    }
  } catch (error: any) {
    console.error('生成密钥对失败:', error)
    ElMessage.error('生成密钥对失败: ' + (error.message || '未知错误'))
  } finally {
    generating.value = false
  }
}

const handleClearKey = async () => {
  try {
    await ElMessageBox.confirm('确定要清除本地私钥吗？此操作不可恢复，清除后需要重新生成密钥对。', '确认清除', {
      type: 'warning',
      confirmButtonText: '确认清除',
      cancelButtonText: '取消'
    })
    await clearKeyPair()
    hasKey.value = false
    publicKey.value = ''
    generated.value = false
    ElMessage.success('已清除')
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('清除密钥失败:', error)
      ElMessage.error('清除密钥失败')
    }
  }
}

const handleExportPub = () => {
  const blob = new Blob([publicKey.value || ''], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'public_key.pem'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出')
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

.mb-3 {
  margin-bottom: 12px;
}

.mb-4 {
  margin-bottom: 16px;
}

.el-card {
  border-radius: 12px;
}

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
  word-break: break-all;
}

.mt-3 {
  margin-top: 12px;
}

.w-full {
  width: 100%;
}

.flex-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
