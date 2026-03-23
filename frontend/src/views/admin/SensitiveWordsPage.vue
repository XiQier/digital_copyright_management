<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <div>
          <h1 class="page-title">敏感词库管理</h1>
          <p class="page-subtitle">共 {{ words.length }} 条词条，{{ activeCount }} 条已启用</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增词条</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="mb-6">
      <el-col v-for="(s, i) in stats" :key="i" :xs="24" :sm="8">
        <div :class="['stat-card', s.bgClass]">
          <p class="stat-label">{{ s.label }}</p>
          <p :class="['stat-value', s.colorClass]">{{ s.value }}</p>
        </div>
      </el-col>
    </el-row>

    <!-- 过滤器 -->
    <el-card shadow="never" class="mb-4">
      <div class="filter-row">
        <el-input
          v-model="search"
          placeholder="搜索词条/分类..."
          :prefix-icon="Search"
          class="search-input"
          clearable
        />
      </div>
    </el-card>

    <!-- 词条列表 -->
    <el-card shadow="never">
      <el-table :data="filteredWords" style="width: 100%" v-loading="loading">
        <el-table-column prop="word" label="词条" min-width="150">
          <template #default="{ row }">
            <span class="font-600">{{ row.word }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="150" />
        <el-table-column label="危险等级" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getLevelTag(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              @change="handleToggle(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editItem ? '编辑词条' : '新增词条'" width="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="词条" prop="word">
          <el-input v-model="form.word" placeholder="请输入敏感词条" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-input v-model="form.category" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="危险等级" prop="level">
          <el-select v-model="form.level" class="w-full">
            <el-option label="HIGH - 高危" value="HIGH" />
            <el-option label="MEDIUM - 中危" value="MEDIUM" />
            <el-option label="LOW - 低危" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态" prop="enabled">
          <el-checkbox v-model="form.enabled">立即启用</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { adminApi } from '@/api'

const words = ref<any[]>([])
const loading = ref(false)
const search = ref('')
const dialogVisible = ref(false)
const editItem = ref<any>(null)
const saving = ref(false)
const formRef = ref<FormInstance>()

onMounted(async () => {
  await loadWords()
})

const loadWords = async () => {
  loading.value = true
  try {
    const response = await adminApi.getSensitiveWords({ page: 1, pageSize: 100 })
    // 将后端的 Integer enabled (1/0) 转换为 Boolean (true/false) 以便前端显示
    words.value = (response.records || []).map((w: any) => ({
      ...w,
      enabled: w.enabled === 1 || w.enabled === true
    }))
  } catch (err: any) {
    ElMessage.error(err.message || '加载敏感词列表失败')
  } finally {
    loading.value = false
  }
}

const activeCount = computed(() => words.value.filter(w => w.enabled === true || w.enabled === 1).length)

const stats = computed(() => [
  { label: 'HIGH 高危', value: words.value.filter(w => w.level === 'HIGH').length, colorClass: 'text-red-600', bgClass: 'bg-red-50' },
  { label: 'MEDIUM 中危', value: words.value.filter(w => w.level === 'MEDIUM').length, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
  { label: 'LOW 低危', value: words.value.filter(w => w.level === 'LOW').length, colorClass: 'text-yellow-600', bgClass: 'bg-yellow-50' },
])

const filteredWords = computed(() => {
  const keyword = search.value.trim().toLowerCase()
  if (!keyword) {
    return words.value
  }

  return words.value.filter(w => {
    const wordText = (w.word ?? '').toString().toLowerCase()
    const categoryText = (w.category ?? '').toString().toLowerCase()
    return wordText.includes(keyword) || categoryText.includes(keyword)
  })
})

const form = reactive({
  word: '',
  category: '',
  level: 'MEDIUM',
  enabled: true
})

const rules: FormRules = {
  word: [{ required: true, message: '请输入词条', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }]
}

const getLevelTag = (level: string) => {
  const map: any = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'info' }
  return map[level] || 'info'
}

const handleToggle = async (row: any) => {
  try {
    // 将 Boolean 转换为 Integer 发送给后端
    // 明确构建提交数据，确保类型正确
    const submitData: any = {
      word: row.word,
      category: row.category,
      level: row.level,
      enabled: (row.enabled === true || row.enabled === 1) ? 1 : 0,
      id: Number(row.id)
    }
    await adminApi.updateSensitiveWord(Number(row.id), submitData)
    ElMessage.success(`状态已${row.enabled ? '启用' : '禁用'}`)
  } catch (err: any) {
    // 如果更新失败，恢复原状态
    row.enabled = !row.enabled
    ElMessage.error(err.message || '状态更新失败')
  }
}

const handleAdd = () => {
  editItem.value = null
  Object.assign(form, { word: '', category: '', level: 'MEDIUM', enabled: true })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  editItem.value = row
  // 确保 enabled 是 Boolean 类型
    Object.assign(form, { 
      ...row, 
      enabled: row.enabled === 1 || row.enabled === true 
    })
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除词条 "${row.word}" 吗？`, '删除确认', { type: 'warning' })
    await adminApi.deleteSensitiveWord(Number(row.id))
    await loadWords()
    ElMessage.success('词条已删除')
  } catch {}
}

const handleSave = async () => {
  const ok = await formRef.value?.validate().catch(() => false)
  if (!ok) return

  saving.value = true
  try {
    // 将 Boolean 类型的 enabled 转换为 Integer (true -> 1, false -> 0)
    // 明确构建提交数据，确保类型正确
    const submitData: any = {
      word: form.word,
      category: form.category,
      level: form.level,
      enabled: form.enabled ? 1 : 0
    }
    
    // 如果是编辑模式，需要包含 id
    if (editItem.value) {
      submitData.id = Number(editItem.value.id)
      await adminApi.updateSensitiveWord(Number(editItem.value.id), submitData)
    } else {
      await adminApi.createSensitiveWord(submitData)
    }
    await loadWords()
    dialogVisible.value = false
    ElMessage.success('保存成功')
  } catch (err: any) {
    ElMessage.error(err.message || '保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }

.stat-card { padding: 16px; border-radius: 12px; }
.stat-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.stat-value { font-size: 20px; font-weight: 700; }

.bg-red-50 { background-color: #fef2f2; }
.bg-orange-50 { background-color: #fff7ed; }
.bg-yellow-50 { background-color: #fefce8; }

.text-red-600 { color: #dc2626; }
.text-orange-600 { color: #ea580c; }
.text-yellow-600 { color: #ca8a04; }

.search-input { width: 320px; }
.font-600 { font-weight: 600; }
.text-muted { color: #94a3b8; }
.text-success { color: #16a34a; }
.text-xs { font-size: 12px; }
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

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.el-card {
  border-radius: 12px;
}
</style>
