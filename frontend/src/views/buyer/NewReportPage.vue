<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">新建举报</h1>
      <p class="page-subtitle">提交侵权举报，维护您的版权权益</p>
    </div>

    <el-card shadow="never" class="card">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="侵权作品ID" prop="infrWorkId" required>
          <el-input v-model="form.infrWorkId" placeholder="请输入侵权作品的作品ID，如：1234567890" />
          <div class="help">请填写涉嫌侵权作品的作品ID，可在作品市场详情页中查看。</div>
        </el-form-item>

        <el-form-item label="被侵权作品ID（可选）" prop="workId">
          <el-select v-model="form.workId" placeholder="-- 请选择被侵权作品 --" clearable filterable>
            <el-option v-for="w in works" :key="w.id" :label="`${w.title}（ID：${w.id}` + '）'" :value="w.id" />
          </el-select>
          <div class="help">如该侵权行为侵犯了您自己的作品，请在此选择原始作品。</div>
        </el-form-item>

        <el-form-item label="截图证据">
          <div v-if="files.length" class="file-list">
            <div v-for="(f, idx) in files" :key="f.hash" class="file-item">
              <div class="file-meta">
                <div class="file-name">{{ f.name }}</div>
                <div class="file-hash monospace">{{ f.hash }}</div>
              </div>
              <el-button link type="danger" @click="removeFile(idx)">删除</el-button>
            </div>
          </div>

          <!-- 隐藏的原生文件选择框 -->
          <input
            ref="fileInputRef"
            class="hidden-input"
            type="file"
            multiple
            accept="image/png,image/jpeg,image/jpg,application/pdf"
            @change="handleFileChange"
          />
          <el-button class="w-full" dashed :loading="uploading" @click="openFileDialog">
            <el-icon><Upload /></el-icon>
            点击上传截图（系统自动计算文件哈希）
          </el-button>
          <div class="help">支持 PNG/JPG/PDF，每张不超过10MB</div>
        </el-form-item>

        <el-form-item label="举报说明" prop="description" required>
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述侵权情况，包括侵权内容、发现时间等..."
          />
        </el-form-item>

        <el-alert
          class="mb-3"
          title="提交说明"
          type="warning"
          show-icon
          :closable="false"
          description="提交举报将使用您的数字证书进行签名（X-Cert-Fp / X-Signature），以确保举报的真实性和不可抵赖性。虚假举报将承担相应法律责任。"
        />

        <el-button
          type="danger"
          class="w-full"
          :loading="submitting"
          :disabled="submitting"
          @click="handleSubmit"
        >
          {{ submitting ? '提交中（签名中...）' : '提交举报（数字签名）' }}
        </el-button>
      </el-form>
    </el-card>

    <el-dialog v-model="submitted" title="举报已提交" width="420px">
      <el-result
        icon="success"
        title="举报已提交"
        sub-title="您的举报工单已提交，管理员将在3个工作日内处理，请关注站内消息通知。"
      />
      <template #footer>
        <el-button @click="continueNew">继续新建</el-button>
        <el-button type="primary" @click="goList">查看举报列表</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Upload } from '@element-plus/icons-vue'
import { workApi, reportApi, fileApi } from '@/api'
import type { Work } from '@/api/types'

const router = useRouter()
const route = useRoute()

const prefillWorkId = computed(() => (route.query.workId as string) || '')
const prefillInfrWorkId = computed(() => (route.query.infrWorkId as string) || '')
const works = ref<Work[]>([])

onMounted(async () => {
  await loadWorks()
})

const loadWorks = async () => {
  try {
    const response = await workApi.getWorks({ status: 'ONLINE', page: 1, pageSize: 100 })
    works.value = response.records || []
  } catch (err: any) {
    // 忽略错误，不影响举报提交
  }
}

const formRef = ref<FormInstance>()

const form = reactive({
  infrWorkId: prefillInfrWorkId.value || '',
  workId: prefillWorkId.value,
  description: ''
})

const rules: FormRules = {
  infrWorkId: [{ required: true, message: '请输入侵权作品ID', trigger: 'blur' }],
  description: [{ required: true, message: '请输入举报说明', trigger: 'blur' }]
}

const files = ref<Array<{ name: string; hash: string; url: string }>>([])
const submitting = ref(false)
const submitted = ref(false)
const uploading = ref(false)
const fileInputRef = ref<HTMLInputElement>()

const openFileDialog = () => {
  fileInputRef.value?.click()
}

const handleFileChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  if (!input.files || input.files.length === 0) return

  uploading.value = true
  try {
    const fileList = Array.from(input.files)
    for (const file of fileList) {
      // 验证文件大小（10MB）
      if (file.size > 10 * 1024 * 1024) {
        ElMessage.error(`文件 ${file.name} 超过10MB限制，已跳过`)
        continue
      }
      
      // 验证文件类型
      const validTypes = ['image/png', 'image/jpeg', 'image/jpg', 'application/pdf']
      if (!validTypes.includes(file.type)) {
        ElMessage.error(`文件 ${file.name} 格式不支持，仅支持 PNG/JPG/PDF，已跳过`)
        continue
      }

      try {
        const res = await fileApi.upload(file)
        files.value.push({
          name: res.fileName,
          hash: res.fileHash,
          url: res.fileUrl
        })
        ElMessage.success(`文件 ${file.name} 上传成功`)
      } catch (err: any) {
        console.error('上传文件失败:', err)
        ElMessage.error(`上传文件失败：${file.name}`)
      }
    }
  } finally {
    uploading.value = false
    // 重置 input，避免同一文件无法重复选择
    if (input) {
      input.value = ''
    }
  }
}

const removeFile = (idx: number) => {
  files.value.splice(idx, 1)
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 处理被侵权作品ID（可选）
    let targetWorkId: number | string | undefined = undefined
    if (form.workId) {
      targetWorkId = String(form.workId)
    }

    // 生成数字签名
    // 注意：这里将侵权作品ID作为字符串存入 infringingUrl 字段，后端据此解析
    const { generateSignatureHeaders } = await import('@/utils/signature')
    const payload: Record<string, any> = {
      infringingUrl: String(form.infrWorkId),
      description: form.description
    }
    if (targetWorkId !== undefined) {
      payload.targetWorkId = targetWorkId
    }
    const signatureHeaders = await generateSignatureHeaders(payload)
    
    // 如果签名生成失败，提示用户
    if (!signatureHeaders['X-Cert-Fp']) {
      ElMessage.warning('数字证书签名失败，请确保您已申请并激活数字证书。正在尝试提交...')
    }
    
    // 发送请求时，如果 targetWorkId 是字符串，后端需要能够接收并转换为 Long
    // Spring 的 Jackson 可以自动将字符串转换为 Long
    await reportApi.submitReport({
      targetWorkId: targetWorkId as any,
      infringingUrl: String(form.infrWorkId),
      description: form.description,
      evidences: files.value.map(f => ({
        type: 'SCREENSHOT' as const,
        fileUrl: f.url,
        fileHash: f.hash
      }))
    }, signatureHeaders['X-Cert-Fp'] ? {
      certFp: signatureHeaders['X-Cert-Fp'],
      signPayloadHash: signatureHeaders['X-Sign-Payload-Hash'],
      signature: signatureHeaders['X-Signature']
    } : undefined)
    submitted.value = true
    ElMessage.success('举报已提交')
  } catch (err: any) {
    const errorMsg = err.message || '提交举报失败'
    if (errorMsg.includes('签名') || errorMsg.includes('证书')) {
      ElMessage.error('提交失败：' + errorMsg + '。请确保您已申请并激活数字证书。')
    } else {
      ElMessage.error(errorMsg)
    }
  } finally {
    submitting.value = false
  }
}

const goList = () => {
  submitted.value = false
  router.push('/reports')
}

const continueNew = () => {
  submitted.value = false
  form.infrWorkId = ''
  form.description = ''
  files.value = []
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
  margin: 0 0 4px 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.mb-3 {
  margin-bottom: 12px;
}

.mb-4 {
  margin-bottom: 16px;
}

.card {
  max-width: 820px;
}

.help {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 10px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  background: var(--el-fill-color-light);
}

.file-meta {
  min-width: 0;
}

.file-name {
  font-size: 13px;
}

.file-hash {
  font-size: 12px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.w-full {
  width: 100%;
}

.hidden-input {
  display: none;
}
</style>
