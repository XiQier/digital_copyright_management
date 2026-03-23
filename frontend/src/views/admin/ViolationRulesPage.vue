<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <div>
          <h1 class="page-title">违规规则配置</h1>
          <p class="page-subtitle">共 {{ rules.length }} 条规则，{{ activeCount }} 条已启用</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="handleNew">新增规则</el-button>
      </div>
    </div>

    <div class="space-y-4">
      <el-card v-for="rule in rules" :key="rule.id" shadow="hover" class="rule-card">
        <div class="card-top">
          <div class="rule-main">
            <div :class="['rule-icon-box', rule.enabled ? 'active' : 'disabled']">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="rule-info">
              <div class="rule-title-row">
                <h3 class="rule-name">{{ rule.name }}</h3>
                <code class="rule-code">{{ rule.code }}</code>
              </div>
              <p class="rule-desc text-muted">{{ rule.description }}</p>
            </div>
          </div>
          <div class="rule-actions">
            <el-switch
              v-model="rule.enabled"
              @change="handleToggle(rule)"
              class="mr-3"
            />
            <el-button link type="primary" :icon="Edit" @click="handleEdit(rule)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(rule)">删除</el-button>
          </div>
        </div>

        <!-- 处罚配置摘要 -->
        <div class="punishment-section">
          <p class="section-label text-muted">处罚配置</p>
          <div class="punishment-tags">
            <div 
              v-for="(action, i) in rule.punishmentJson.actions" 
              :key="i" 
              class="punishment-pill"
            >
              <span class="pill-type">{{ getPunishmentLabel(action.type) }}</span>
              <span v-if="action.amount" class="pill-val amount">-{{ action.amount }}分</span>
              <span v-if="action.days" class="pill-val days">{{ action.days }}天</span>
              <span v-if="action.immediate" class="pill-val immediate">(立即)</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editItem ? '编辑规则' : '新增规则'" width="560px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="规则编码" prop="code" required>
              <el-input v-model="form.code" placeholder="如：RULE_COPYRIGHT" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规则名称" prop="name" required>
              <el-input v-model="form.name" placeholder="请输入规则名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" placeholder="规则详细描述..." />
        </el-form-item>
        <el-form-item label="处罚配置 JSON" prop="punishmentStr">
          <el-input
            v-model="form.punishmentStr"
            type="textarea"
            :rows="6"
            class="monospace-input"
            placeholder='{ "actions": [] }'
          />
          <div class="help-text text-muted">请按规范填入 JSON 配置</div>
        </el-form-item>
        <el-form-item prop="enabled">
          <el-checkbox v-model="form.enabled">立即启用</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { adminApi } from '@/api'

const rules = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editItem = ref<any>(null)
const saving = ref(false)
const formRef = ref<FormInstance>()

onMounted(async () => {
  await loadRules()
})

const loadRules = async () => {
  loading.value = true
  try {
    const response = await adminApi.getViolationRules({ page: 1, pageSize: 100 })
    const records = response.records || response.list || []
    // 将后端的 Integer enabled 转换为 Boolean，并处理 punishmentJson
    rules.value = records.map((r: any) => ({
      ...r,
      code: r.ruleCode || r.code,
      enabled: r.enabled === 1 || r.enabled === true, // Integer 1 -> Boolean true
      punishmentJson: typeof r.punishmentJson === 'string' 
        ? JSON.parse(r.punishmentJson) 
        : r.punishmentJson || { actions: [] }
    }))
  } catch (err: any) {
    ElMessage.error(err.message || '加载违规规则列表失败')
  } finally {
    loading.value = false
  }
}

const activeCount = computed(() => rules.value.filter(r => r.enabled).length)

const form = reactive({
  code: '',
  name: '',
  description: '',
  enabled: true,
  punishmentStr: ''
})

const formRules: FormRules = {
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  punishmentStr: [
    { 
      validator: (rule, value, callback) => {
        try {
          if (value) JSON.parse(value)
          callback()
        } catch (e) {
          callback(new Error('JSON 格式无效'))
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

const punishmentTypeLabels: Record<string, string> = {
  DEDUCT_CREDIT: '扣除信用分',
  FREEZE_ACCOUNT: '冻结账号',
  TAKEDOWN: '强制下架',
  WARN: '发出警告',
}

const getPunishmentLabel = (type: string) => punishmentTypeLabels[type] || type

const handleToggle = async (rule: any) => {
  try {
    // 将 Boolean 转换为 Integer
    const enabledValue = rule.enabled ? 1 : 0
    await adminApi.updateViolationRule(Number(rule.id), {
      ruleCode: rule.code || rule.ruleCode,
      name: rule.name,
      description: rule.description,
      enabled: enabledValue,
      punishmentJson: typeof rule.punishmentJson === 'string' 
        ? rule.punishmentJson 
        : JSON.stringify(rule.punishmentJson || { actions: [] })
    })
    ElMessage.success(`规则 ${rule.name} 已${rule.enabled ? '启用' : '禁用'}`)
    await loadRules() // 重新加载以确保数据同步
  } catch (err: any) {
    // 如果失败，恢复开关状态
    rule.enabled = !rule.enabled
    ElMessage.error(err.message || '操作失败')
  }
}

const handleNew = () => {
  editItem.value = null
  Object.assign(form, {
    code: '',
    name: '',
    description: '',
    enabled: true,
    punishmentStr: '{\n  "actions": []\n}'
  })
  dialogVisible.value = true
}

const handleEdit = (rule: any) => {
  editItem.value = rule
  Object.assign(form, {
    code: rule.code || rule.ruleCode,
    name: rule.name,
    description: rule.description || '',
    enabled: rule.enabled === 1 || rule.enabled === true, // 确保是 Boolean
    punishmentStr: JSON.stringify(rule.punishmentJson || { actions: [] }, null, 2)
  })
  dialogVisible.value = true
}

const handleDelete = async (rule: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除规则 "${rule.name}" 吗？`, '删除确认', { type: 'warning' })
    await adminApi.deleteViolationRule(Number(rule.id))
    await loadRules()
    ElMessage.success('规则已删除')
  } catch {}
}

const handleSave = async () => {
  const ok = await formRef.value?.validate().catch(() => false)
  if (!ok) return

  saving.value = true
  try {
    // 将 Boolean 转换为 Integer (true -> 1, false -> 0)
    // 确保 punishmentJson 是字符串格式
    let punishmentJsonStr = null
    if (form.punishmentStr) {
      try {
        const parsed = JSON.parse(form.punishmentStr)
        punishmentJsonStr = JSON.stringify(parsed)
      } catch (e) {
        ElMessage.error('处罚配置 JSON 格式无效')
        saving.value = false
        return
      }
    }
    
    const data: any = {
      ruleCode: form.code,
      name: form.name,
      description: form.description || '',
      enabled: form.enabled ? 1 : 0, // 转换为 Integer
      punishmentJson: punishmentJsonStr
    }
    
    if (editItem.value) {
      // 更新时需要包含 id
      data.id = editItem.value.id
      await adminApi.updateViolationRule(Number(editItem.value.id), data)
    } else {
      await adminApi.createViolationRule(data)
    }
    await loadRules()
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
.mb-8 { margin-bottom: 32px; }
.mr-3 { margin-right: 12px; }
.mr-1 { margin-right: 4px; }

.rule-card :deep(.el-card__body) { padding: 20px; }

.card-top { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }

.rule-main { display: flex; gap: 16px; align-items: flex-start; }

.rule-icon-box {
  width: 36px; height: 36px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px; flex-shrink: 0;
}
.rule-icon-box.active { background-color: #fff7ed; color: #f97316; }
.rule-icon-box.disabled { background-color: #f1f5f9; color: #94a3b8; }

.rule-title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.rule-name { margin: 0; font-size: 15px; font-weight: 600; color: var(--el-text-color-primary); }
.rule-code { font-size: 11px; background: #f1f5f9; padding: 2px 6px; border-radius: 4px; color: #64748b; font-family: monospace; }
.rule-desc { margin: 0; font-size: 13px; }

.rule-actions { display: flex; align-items: center; }

.punishment-section { padding-left: 52px; }
.section-label { font-size: 12px; font-weight: 600; margin-bottom: 8px; }

.punishment-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.punishment-pill {
  background: #f8fafc; border: 1px solid #e2e8f0;
  border-radius: 6px; padding: 4px 10px; font-size: 12px;
  display: flex; align-items: center; gap: 4px;
}
.pill-type { font-weight: 600; color: #475569; }
.pill-val.amount { color: #dc2626; }
.pill-val.days { color: #ea580c; }
.pill-val.immediate { color: #94a3b8; }

.monospace-input :deep(.el-textarea__inner) {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 12px;
}

.help-text { font-size: 12px; margin-top: 4px; }
.text-muted { color: #94a3b8; }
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
