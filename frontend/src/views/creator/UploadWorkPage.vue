<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">{{ isEditMode ? '修改作品' : '上传作品' }}</h1>
      <p class="page-subtitle">填写作品信息，上传文件，保存草稿后提交审核</p>
    </div>

    <div class="container">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <!-- 类型选择 -->
        <el-card shadow="never" class="mb-4">
          <template #header>
            <div class="card-header">作品类型 <span class="req">*</span></div>
          </template>

          <el-row :gutter="12">
            <el-col v-for="t in typeOptions" :key="t.value" :xs="24" :sm="8">
              <div
                class="type-tile"
                :class="{ active: form.type === t.value }"
                @click="form.type = t.value"
              >
                <el-icon class="type-icon"><component :is="t.icon" /></el-icon>
                <div class="type-label">{{ t.label }}</div>
                <div class="type-desc">{{ t.desc }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <!-- 标题与价格 -->
        <el-card shadow="never" class="mb-4">
          <template #header>
            <div class="card-header">基本信息</div>
          </template>

          <el-row :gutter="12">
            <el-col :xs="24" :sm="12">
              <el-form-item label="作品标题" prop="title" required>
                <el-input v-model="form.title" placeholder="请输入作品标题" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="授权价格（元）" prop="price" required>
                <el-input v-model="form.price" data-testid="upload-work-price" placeholder="0.00">
                  <template #prefix>¥</template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <!-- 描述 -->
        <el-card shadow="never" class="mb-4">
          <template #header>
            <div class="card-header">作品描述</div>
          </template>
          <el-form-item prop="description" data-testid="upload-work-description-field">
            <el-input
              v-model="form.description"
              data-testid="upload-work-description"
              type="textarea"
              :rows="4"
              placeholder="请描述作品内容、创作背景、授权使用场景等..."
            />
          </el-form-item>
        </el-card>

        <!-- 上传文件 -->
        <el-card shadow="never" class="mb-4">
          <template #header>
            <div class="card-header">上传文件 <span class="req">*</span></div>
          </template>

          <div v-if="file || existingFile" class="file-ok">
            <el-icon class="ok-icon"><CircleCheck /></el-icon>
            <div class="file-meta">
              <div class="file-name">{{ file?.name || existingFile?.name }}</div>
              <div class="file-hash monospace">fileHash: {{ file?.hash || existingFile?.hash || '—' }}</div>
            </div>
            <el-button link type="danger" @click="file = null; existingFile = null">重新上传</el-button>
          </div>

          <div v-else class="upload-wrapper">
            <label class="upload-label">
              <input
                ref="fileInputRef"
                type="file"
                data-testid="upload-work-file"
                :accept="getAcceptType()"
                style="display: none"
                @change="handleFileChange"
              />
              <div class="upload-box">
                <el-icon class="upload-icon"><Upload /></el-icon>
                <div class="upload-title">点击上传</div>
                <div class="upload-sub">系统将自动计算文件哈希（fileHash）</div>
              </div>
            </label>
          </div>
        </el-card>

        <el-alert
          class="mb-4"
          title="下一步流程"
          type="info"
          show-icon
          :closable="false"
          description="保存草稿 → 提交审核（需数字签名）→ 审核通过 → 确权上链（需数字签名）→ 上架出售"
        />

        <el-button
          type="primary"
          data-testid="upload-work-save"
          size="large"
          class="w-full"
          :loading="saving"
          :disabled="saving"
          @click.stop.prevent="handleSave"
        >
          {{ saving ? '保存中...' : (isEditMode ? '保存修改' : '保存草稿') }}
        </el-button>
      </el-form>

      <!-- 保存成功 -->
      <el-dialog v-model="saved" title="草稿已保存" width="420px">
        <el-result
          icon="success"
          title="草稿已保存"
          sub-title="作品已保存为草稿，您可以在“我的作品”中提交审核。"
        />
        <template #footer>
          <el-button @click="continueUpload">继续上传</el-button>
          <el-button type="primary" @click="goMyWorks">查看我的作品</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Upload,
  Document,
  Picture,
  Headset,
  CircleCheck
} from '@element-plus/icons-vue'
import { workApi, fileApi } from '@/api'

const router = useRouter()
const route = useRoute()
const isEditMode = computed(() => route.name === 'edit-work')
const editWorkId = computed(() => String(route.params.id || ''))

const formRef = ref<FormInstance>()
const fileInputRef = ref<HTMLInputElement>()

const form = reactive({
  title: '',
  type: 'IMAGE',
  description: '',
  price: ''
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入作品标题', trigger: 'blur' }],
  price: [{ required: true, message: '请输入授权价格', trigger: 'blur' }]
}

const typeOptions = [
  { value: 'IMAGE', label: '图片', icon: Picture, desc: 'PNG, JPG, WebP等' },
  { value: 'AUDIO', label: '音频', icon: Headset, desc: 'MP3, WAV, FLAC等' },
  { value: 'TEXT', label: '文本', icon: Document, desc: 'PDF, DOCX, TXT等' }
]

const file = ref<{ name: string; hash: string; file: File } | null>(null)
const existingFile = ref<{ name: string; hash: string } | null>(null)
const saving = ref(false)
const saved = ref(false)

// 获取文件接受类型
const getAcceptType = () => {
  if (form.type === 'IMAGE') {
    // 明确支持常见图片格式，包括 .jfif
    return 'image/*,.jfif,.jpeg,.jpg,.png,.gif,.webp,.bmp'
  } else if (form.type === 'AUDIO') {
    return 'audio/*'
  } else {
    return '.pdf,.doc,.docx,.txt'
  }
}

// 注意：现在使用 label 包裹 input，点击会自动触发，不需要这个函数了
// 但保留函数以防需要手动触发
const triggerFileInput = () => {
  if (fileInputRef.value) {
    fileInputRef.value.click()
  }
}

// 处理文件选择变化
const handleFileChange = async (event: Event) => {
  console.log('handleFileChange 被调用')
  const target = event.target as HTMLInputElement
  const selectedFile = target.files?.[0]
  
  // 重置input，允许重复选择同一文件
  if (target) {
    target.value = ''
  }
  
  if (!selectedFile) {
    console.log('未选择文件')
    return
  }
  
  console.log('选择的文件:', selectedFile.name, '大小:', selectedFile.size, '类型:', selectedFile.type)
  
  try {
    ElMessage.info('正在计算文件哈希...')
    
    // 计算文件哈希（SHA256）
    const arrayBuffer = await selectedFile.arrayBuffer()
    const hashBuffer = await crypto.subtle.digest('SHA-256', arrayBuffer)
    const hashArray = Array.from(new Uint8Array(hashBuffer))
    const hashHex = hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
    
    console.log('文件哈希计算完成:', hashHex)
    
    file.value = {
      name: selectedFile.name,
      hash: hashHex,
      file: selectedFile
    }
    
    ElMessage.success('文件上传成功')
  } catch (error) {
    console.error('文件处理失败:', error)
    ElMessage.error('文件处理失败，请重试')
  }
}

const handleSave = async () => {
  console.log('handleSave 被调用')

  // 先进行表单验证
  try {
    await formRef.value?.validate()
  } catch (error) {
    console.log('表单验证失败:', error)
    return
  }

  // 验证必填字段
  if (!form.title || !form.title.trim()) {
    ElMessage.warning('请输入作品标题')
    return
  }

  if (!isEditMode.value && (!file.value || !file.value.hash)) {
    ElMessage.warning('请先上传文件')
    return
  }

  // 验证价格
  const price = parseFloat(form.price)
  if (isNaN(price) || price < 0) {
    ElMessage.warning('请输入有效的价格')
    return
  }

  saving.value = true

  try {
    const workData: any = {
      title: form.title.trim(),
      workType: form.type,
      description: form.description?.trim() || '',
      priceAmount: price,
      currency: 'CNY'
    }

    // 仅在重新选择文件时更新文件字段
    if (file.value?.file) {
      const uploadResult = await fileApi.upload(file.value.file)
      workData.fileUrl = uploadResult.fileUrl
      workData.fileHashSha256 = uploadResult.fileHash
    }

    if (isEditMode.value) {
      await workApi.updateWork(editWorkId.value, workData)
      ElMessage.success('作品已更新')
    } else {
      await workApi.createWork(workData)
      saved.value = true
      ElMessage.success('草稿已保存')
    }
  } catch (err: any) {
    console.error('保存作品失败:', err)
    const errorMsg = err.message || err.response?.data?.msg || err.response?.data?.message || '保存失败'
    ElMessage.error(errorMsg)
  } finally {
    saving.value = false
  }
}

const goMyWorks = () => {
  saved.value = false
  router.push('/creator/works')
}

const continueUpload = () => {
  saved.value = false
  form.title = ''
  form.description = ''
  form.price = ''
  file.value = null
}

const loadWorkForEdit = async () => {
  if (!isEditMode.value) return
  if (!editWorkId.value || editWorkId.value === '0' || editWorkId.value === 'null' || editWorkId.value === 'undefined') {
    ElMessage.error('无效的作品ID')
    router.push('/creator/works')
    return
  }

  try {
    const data = await workApi.getWorkById(editWorkId.value)
    if (!data) {
      ElMessage.error('作品不存在')
      router.push('/creator/works')
      return
    }

    form.title = data.title || ''
    form.type = (data.workType || data.type || 'IMAGE') as string
    form.description = data.description || ''
    form.price = String(data.priceAmount ?? data.price ?? '')

    if (data.fileUrl || data.fileHashSha256) {
      existingFile.value = {
        name: data.fileUrl ? String(data.fileUrl).split('/').pop() || '已上传文件' : '已上传文件',
        hash: data.fileHashSha256 || ''
      }
    }
  } catch (err: any) {
    ElMessage.error(err.message || '加载作品失败')
    router.push('/creator/works')
  }
}

onMounted(async () => {
  await loadWorkForEdit()
})
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}

.container {
  max-width: 900px;
}

.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }

.subtitle {
  margin: 0 0 16px;
  color: var(--el-text-color-secondary);
}

.card-header {
  font-weight: 600;
}

.req {
  color: var(--el-color-danger);
}

.type-tile {
  border: 2px solid var(--el-border-color);
  border-radius: 14px;
  padding: 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.type-tile:hover {
  border-color: var(--el-color-primary-light-5);
}

.type-tile.active {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.type-icon {
  font-size: 22px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.type-tile.active .type-icon {
  color: var(--el-color-primary);
}

.type-label {
  font-size: 14px;
  font-weight: 600;
}

.type-desc {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.upload-box {
  border: 2px dashed var(--el-border-color);
  border-radius: 14px;
  padding: 32px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  user-select: none;
  -webkit-user-select: none;
}

.upload-wrapper {
  position: relative;
}

.upload-label {
  display: block;
  cursor: pointer;
}

.upload-box:hover {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.upload-icon {
  font-size: 28px;
  color: var(--el-text-color-secondary);
}

.upload-title {
  margin-top: 10px;
  font-weight: 600;
}

.upload-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.file-ok {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid var(--el-color-success-light-7);
  background: var(--el-color-success-light-9);
}

.ok-icon {
  font-size: 20px;
  color: var(--el-color-success);
}

.file-meta {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 13px;
}

.file-hash {
  margin-top: 4px;
  font-size: 12px;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.w-full { width: 100%; }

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

.el-card {
  border-radius: 12px;
}
</style>
