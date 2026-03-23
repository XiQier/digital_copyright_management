<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">处罚与信用管理</h1>
      <p class="page-subtitle">处罚执行记录与用户信用分变化</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="mb-6">
      <el-col v-for="(s, i) in stats" :key="i" :xs="12" :sm="6">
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
          placeholder="搜索对象/内容..."
          :prefix-icon="Search"
          class="search-input"
          clearable
        />
      </div>
    </el-card>

    <!-- 处罚记录 -->
    <el-card shadow="never" class="mb-6">
      <template #header>
        <div class="card-header">处罚记录</div>
      </template>
      <el-table :data="filteredPunishments" style="width: 100%" v-loading="loading">
        <el-table-column label="处罚对象" width="150">
          <template #default="{ row }">
            <p class="font-600 mb-0">{{ row.targetName }}</p>
            <p class="text-muted text-xs mb-0">{{ row.targetType === 'USER' ? '用户' : '作品' }}</p>
          </template>
        </el-table-column>
        <el-table-column label="处罚类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getPunishType(row.type || row.actionType)">{{ getPunishLabel(row.type || row.actionType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" min-width="200" />
        <el-table-column prop="ruleCode" label="关联规则" width="150">
          <template #default="{ row }">
            <code class="monospace-text">{{ row.ruleCode }}</code>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 'DONE' ? 'success' : 'info'">
              {{ row.status === 'DONE' ? '已执行' : '已撤销' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executedAt" label="执行时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'DONE'" 
              link 
              type="warning" 
              :icon="RefreshLeft"
              @click="handleRevoke(row)"
              :loading="revoking === row.id"
            >撤销</el-button>
            <span v-else class="text-muted text-xs">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 信用分变化统计 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">用户信用分变化统计</div>
      </template>
      <el-table :data="creditChanges" style="width: 100%">
        <el-table-column prop="user" label="用户" width="150" />
        <el-table-column prop="before" label="变化前" width="100" align="center" />
        <el-table-column prop="after" label="变化后" width="100" align="center" />
        <el-table-column label="变化量" width="100" align="center">
          <template #default="{ row }">
            <span :class="row.change < 0 ? 'text-danger' : 'text-success'" class="font-600">
              {{ row.change > 0 ? '+' + row.change : row.change }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" min-width="150" />
        <el-table-column prop="time" label="时间" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Search, RefreshLeft } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api'
import type { Punishment, CreditChange } from '@/api/types'

const punishments = ref<Punishment[]>([])
const loading = ref(false)
const search = ref('')
const revoking = ref<string | number | null>(null)
const creditChanges = ref<CreditChange[]>([])

// 加载惩罚记录
const loadPunishments = async () => {
  loading.value = true
  try {
    const res = await adminApi.getPunishments({
      page: 1,
      pageSize: 100
    })
    punishments.value = (res?.list || res?.records || []).map((p: any) => {
      // 数据映射：将后端字段映射到前端期望的格式
      let detail = ''
      let targetName = `用户${p.targetUserId}`
      let targetType: 'USER' | 'WORK' = 'USER'
      
      try {
        const detailJson = p.actionDetailJson ? JSON.parse(p.actionDetailJson) : {}
        detail = detailJson.reason || detailJson.detail || p.actionType || ''
        if (p.bizType === 'WORK') {
          targetType = 'WORK'
          targetName = `作品${p.bizId}`
        }
      } catch (e) {
        detail = p.actionDetailJson || ''
      }
      
      return {
        ...p,
        type: p.actionType === 'DEDUCT_SCORE' ? 'DEDUCT_CREDIT' : 
              p.actionType === 'FREEZE' ? 'FREEZE_ACCOUNT' : 
              p.actionType || 'WARN',
        detail,
        targetName,
        targetType,
        ruleCode: (p.actionDetailJson ? JSON.parse(p.actionDetailJson) : {})?.ruleCode || '—',
        executedAt: p.status === 'DONE' ? (p.updatedAt || p.createdAt) : null
      }
    })
    
    // 计算信用分变化（从扣除信用分的处罚中提取）
    const deductPunishments = punishments.value.filter(p => 
      (p.actionType === 'DEDUCT_SCORE' || p.type === 'DEDUCT_CREDIT') && p.status === 'DONE'
    )
    // 这里简化处理，实际应该从用户信用分变化记录表中获取
    creditChanges.value = deductPunishments.map(p => {
      try {
        const detailJson = JSON.parse(p.actionDetailJson || '{}')
        const scoreChange = detailJson.score || detailJson.amount || 0
        return {
          user: p.targetName || `用户${p.targetUserId}`,
          before: 100, // 实际应该从历史记录中获取
          after: 100 - scoreChange,
          change: -scoreChange,
          reason: detailJson.reason || '违规处罚',
          time: p.updatedAt || p.createdAt || ''
        }
      } catch {
        return {
          user: p.targetName || `用户${p.targetUserId}`,
          before: 100,
          after: 100,
          change: 0,
          reason: '—',
          time: p.updatedAt || p.createdAt || ''
        }
      }
    })
  } catch (err: any) {
    ElMessage.error(err.message || '加载惩罚记录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPunishments()
})

const stats = computed(() => {
  const total = punishments.value.length
  const done = punishments.value.filter(p => p.status === 'DONE').length
  const revoked = punishments.value.filter(p => p.status === 'REVOKED' || p.status === 'REVOKED_P').length
  const totalDeduct = punishments.value
    .filter(p => p.actionType === 'DEDUCT_SCORE' && p.status === 'DONE')
    .reduce((sum, p) => {
      try {
        const detailJson = JSON.parse(p.actionDetailJson || '{}')
        return sum + (detailJson.score || detailJson.amount || 0)
      } catch {
        return sum
      }
    }, 0)
  
  return [
    { label: '总处罚数', value: total, colorClass: 'text-slate-700', bgClass: 'bg-slate-50' },
    { label: '已执行', value: done, colorClass: 'text-green-600', bgClass: 'bg-green-50' },
    { label: '已撤销', value: revoked, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
    { label: '信用扣分总计', value: totalDeduct > 0 ? `-${totalDeduct}` : '0', colorClass: 'text-red-600', bgClass: 'bg-red-50' },
  ]
})

const filteredPunishments = computed(() => {
  return punishments.value.filter(p => 
    !search.value || 
    (p.targetName || '').toLowerCase().includes(search.value.toLowerCase()) || 
    (p.detail || '').toLowerCase().includes(search.value.toLowerCase())
  )
})

const getPunishLabel = (type: string) => {
  const map: any = {
    DEDUCT_CREDIT: '扣除信用分',
    DEDUCT_SCORE: '扣除信用分',
    FREEZE_ACCOUNT: '冻结账号',
    FREEZE: '冻结账号',
    TAKEDOWN: '强制下架',
    WARN: '发出警告',
  }
  return map[type] || type
}

const getPunishType = (type: string) => {
  const map: any = {
    DEDUCT_CREDIT: 'warning',
    DEDUCT_SCORE: 'warning',
    FREEZE_ACCOUNT: 'danger',
    FREEZE: 'danger',
    TAKEDOWN: 'purple',
    WARN: 'info',
  }
  return map[type] || 'info'
}

const handleRevoke = async (row: Punishment) => {
  try {
    await ElMessageBox.confirm(`确定要撤销对 "${row.targetName || '该对象'}" 的处罚吗？此操作将被记录。`, '撤销确认', {
      type: 'warning'
    })
    revoking.value = row.id
    try {
      await adminApi.revokePunishment(row.id)
      await loadPunishments()
      ElMessage.success('处罚已撤销')
    } catch (err: any) {
      ElMessage.error(err.message || '撤销失败')
    } finally {
      revoking.value = null
    }
  } catch {}
}
</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-0 { margin-bottom: 0; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.ml-2 { margin-left: 8px; }

.stat-card { padding: 16px; border-radius: 12px; }
.stat-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.stat-value { font-size: 20px; font-weight: 700; }

.bg-slate-50 { background-color: #f8fafc; }
.bg-green-50 { background-color: #f0fdf4; }
.bg-orange-50 { background-color: #fff7ed; }
.bg-red-50 { background-color: #fef2f2; }

.text-slate-700 { color: #334155; }
.text-green-600 { color: #16a34a; }
.text-orange-600 { color: #ea580c; }
.text-red-600 { color: #dc2626; }

.card-header { font-weight: 600; font-size: 14px; }

.search-input { width: 320px; }
.font-600 { font-weight: 600; }
.text-muted { color: #94a3b8; }
.text-danger { color: var(--el-color-danger); }
.text-success { color: var(--el-color-success); }
.text-xs { font-size: 12px; }

.monospace-text {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
  color: #475569;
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
