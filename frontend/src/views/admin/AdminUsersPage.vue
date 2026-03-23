<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">用户审核与证书</h1>
      <p class="page-subtitle">共 {{ users.length }} 个用户，{{ pendingCount }} 个待审核</p>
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
          placeholder="搜索用户名/姓名..."
          prefix-icon="Search"
          class="search-input"
          clearable
        />
        <el-radio-group v-model="statusFilter" size="default" @change="handleFilterChange">
          <el-radio-button label="ALL">全部</el-radio-button>
          <el-radio-button label="PENDING">待审核 ({{ pendingCount }})</el-radio-button>
          <el-radio-button label="ACTIVE">正常</el-radio-button>
          <el-radio-button label="FROZEN">已冻结</el-radio-button>
          <el-radio-button label="REJECTED">已拒绝</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 用户列表 -->
    <el-card shadow="never">
      <el-table :data="filteredUsers" v-loading="loading" style="width: 100%">
        <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider"></th>
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="user-info">
              <div class="avatar-box">{{ (row.realName || row.username || '?').charAt(0) }}</div>
              <div class="user-text">
                <p class="real-name">{{ row.realName }}</p>
                <p class="username text-muted">@{{ row.username }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'CREATOR' ? 'purple' : 'primary'" size="small">
              {{ row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="证书状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getCertType(row.certStatus)">{{ getCertLabel(row.certStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="信用分" width="120">
          <template #default="{ row }">
            <div v-if="row.creditScore !== null" class="credit-row">
              <el-progress 
                :percentage="row.creditScore" 
                :show-text="false" 
                :stroke-width="6"
                status="success"
                class="flex-1"
              />
              <span class="score-num">{{ row.creditScore }}</span>
            </div>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="120" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="goDetail(getUserId(row))">详情</el-button>
            <template v-if="row.status === 'PENDING'">
              <el-button 
                link 
                type="success" 
                size="small" 
                @click="handleApprove(row)"
                :loading="processing === (row.id ?? row.userId)"
              >通过</el-button>
              <el-button 
                link 
                type="danger" 
                size="small" 
                @click="handleReject(row)"
                :loading="processing === (row.id ?? row.userId)"
              >拒绝</el-button>
            </template>
            <el-button
              v-if="row.status === 'ACTIVE'"
              link
              type="warning"
              size="small"
              @click="handleFreeze(row)"
              :loading="processing === (row.id ?? row.userId)"
            >冻结账号</el-button>
            <el-button
              v-if="row.status === 'FROZEN'"
              link
              type="success"
              size="small"
              @click="handleUnfreeze(row)"
              :loading="processing === (row.id ?? row.userId)"
            >解冻账号</el-button>
            <el-button 
              v-if="row.certStatus === 'ISSUED' && row.status === 'ACTIVE'" 
              link 
              type="warning" 
              size="small"
              @click="handleRevoke(row)"
              :loading="processing === (row.id ?? row.userId)"
            >吊销证书</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminApi, type User } from '@/api'

const router = useRouter()
const users = ref<User[]>([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref('ALL')
const processing = ref<string | number | null>(null)
// 保存已吊销证书的用户ID，避免重新加载时被覆盖
const revokedUserIds = ref<Set<string>>(new Set())

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    const res = await adminApi.getUsers({
      status: statusFilter.value === 'ALL' ? undefined : statusFilter.value,
      page: 1,
      pageSize: 100
    })
    users.value = (res?.list || res?.records || []) as User[]
    // 确保用户有 certStatus（后端可能不返回）
    users.value = users.value.map(u => {
      const uid = String(u.id ?? u.userId)
      // 优先使用后端返回的 certStatus
      let certStatus = u.certStatus
      
      // 如果后端没有返回 certStatus，根据已吊销列表和用户状态判断
      if (!certStatus) {
        if (revokedUserIds.value.has(uid)) {
          certStatus = 'REVOKED'
        } else {
          // 对于没有明确证书状态的用户，不假设有证书
          // 只有明确从后端返回 'ISSUED' 时才显示吊销按钮
          certStatus = 'PENDING'
        }
      }
      
      return {
        ...u,
        id: u.id ?? u.userId,
        certStatus: certStatus || 'PENDING'
      }
    })
  } catch (err: any) {
    ElMessage.error(err.message || '加载用户列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => loadUsers())

// 监听筛选变化
const handleFilterChange = () => {
  loadUsers()
}

const pendingCount = computed(() => users.value.filter(u => u.status === 'PENDING').length)

const stats = computed(() => [
  { label: '待审核', value: pendingCount.value, colorClass: 'text-orange-600', bgClass: 'bg-orange-50' },
  { label: '正常用户', value: users.value.filter(u => u.status === 'ACTIVE').length, colorClass: 'text-green-600', bgClass: 'bg-green-50' },
  { label: '已冻结', value: users.value.filter(u => u.status === 'FROZEN').length, colorClass: 'text-red-600', bgClass: 'bg-red-50' },
  { label: '证书已签发', value: users.value.filter(u => u.certStatus === 'ISSUED').length, colorClass: 'text-indigo-600', bgClass: 'bg-indigo-50' },
])

const filteredUsers = computed(() => {
  return users.value.filter(u => {
    const matchStatus = statusFilter.value === 'ALL' || u.status === statusFilter.value
    const matchSearch = !search.value || 
      (u.realName || '').toLowerCase().includes(search.value.toLowerCase()) || 
      (u.username || '').toLowerCase().includes(search.value.toLowerCase())
    return matchStatus && matchSearch
  })
})

const getStatusLabel = (s: string) => {
  const map: any = { ACTIVE: '正常', FROZEN: '已冻结', PENDING: '待审核', REJECTED: '已拒绝' }
  return map[s] || s
}

const getStatusType = (s: string) => {
  const map: any = { ACTIVE: 'success', FROZEN: 'danger', PENDING: 'warning', REJECTED: 'info' }
  return map[s] || 'info'
}

const getCertLabel = (s: string) => {
  const map: any = { ISSUED: '已签发', PENDING: '待签发', REVOKED: '已吊销' }
  return map[s] || s
}

const getCertType = (s: string) => {
  const map: any = { ISSUED: 'success', PENDING: 'warning', REVOKED: 'danger' }
  return map[s] || 'info'
}

// 使用 String() 确保大整数 ID 不丢失精度（后端 Long 已序列化为 String）
const getUserId = (row: User): string | number => {
  const id = row.id ?? row.userId
  return id != null ? String(id) : 0
}

const goDetail = (id: string | number) => router.push(`/admin/users/${id}`)

const handleApprove = async (row: User) => {
  await ElMessageBox.confirm(`确认通过用户 ${row.realName || row.username} 的实名审核并签发证书吗？`, '通过审核')
  const userId = getUserId(row)
  processing.value = userId
  try {
    await adminApi.approveUser(userId, 365)
    ElMessage.success('审核通过，证书已签发')
    // 等待一小段时间确保数据库已更新
    await new Promise(resolve => setTimeout(resolve, 500))
    await loadUsers()
  } catch (err: any) {
    ElMessage.error(err.message || '审核失败')
  } finally {
    processing.value = null
  }
}

const handleReject = async (row: User) => {
  const promptResult = await ElMessageBox.prompt(`请输入拒绝用户 ${row.realName || row.username} 申请的原因：`, '拒绝申请', {
    inputPattern: /\S+/,
    inputErrorMessage: '原因不能为空'
  })
  const reason = String((promptResult as any).value || '')
  if (!reason) return
  const userId = getUserId(row)
  processing.value = userId
  try {
    await adminApi.rejectUser(userId, reason)
    ElMessage.warning('申请已拒绝')
    await loadUsers()
  } catch (err: any) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    processing.value = null
  }
}

const handleRevoke = async (row: User) => {
  try {
    await ElMessageBox.confirm(
      `确定要吊销用户 ${row.realName || row.username} 的数字证书吗？此操作将导致该用户无法进行签名交易。`,
      '警告',
      {
        type: 'warning',
        confirmButtonText: '确认吊销',
        cancelButtonText: '取消'
      }
    )
    
    const userId = getUserId(row)
    processing.value = userId
    
    // 先获取用户的证书ID
    const cert = await adminApi.getUserActiveCert(userId)
    if (!cert || !cert.id) {
      ElMessage.error('未找到该用户的有效证书')
      processing.value = null
      return
    }
    
    // 吊销证书
    await adminApi.revokeCert(cert.id)
    ElMessage.success('证书已成功吊销')
    
    // 将用户ID添加到已吊销列表
    revokedUserIds.value.add(String(userId))
    
    // 立即更新本地状态，避免等待接口返回
    const userIndex = users.value.findIndex(u => {
      const uid = u.id ?? u.userId
      return String(uid) === String(userId)
    })
    if (userIndex !== -1) {
      const targetUser = users.value[userIndex]
      if (targetUser) {
        targetUser.certStatus = 'REVOKED'
      }
    }
    
    // 重新加载用户列表以获取最新数据
    await loadUsers()
  } catch (err: any) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err.message || '吊销证书失败')
    }
  } finally {
    processing.value = null
  }
}

const handleFreeze = async (row: User) => {
  const userId = getUserId(row)
  try {
    const promptResult = await ElMessageBox.prompt(
      `确定要冻结用户 ${row.realName || row.username} 的账号吗？请输入冻结天数（默认30天）：`,
      '冻结确认',
      {
        inputValue: '30',
        inputPattern: /\d+/,
        inputErrorMessage: '请输入有效的天数'
      }
    )

    const daysValue = (promptResult as any).value
    const days = daysValue ? parseInt(String(daysValue), 10) : 30
    if (isNaN(days) || days <= 0) {
      ElMessage.error('请输入有效的天数')
      return
    }

    processing.value = userId
    await adminApi.freezeUser(userId, days)
    ElMessage.warning(`账号已冻结 ${days} 天`)
    await loadUsers()
  } catch (err: any) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err.message || '冻结失败')
    }
  } finally {
    processing.value = null
  }
}

const handleUnfreeze = async (row: User) => {
  const userId = getUserId(row)
  try {
    await ElMessageBox.confirm(
      `确定要解冻用户 ${row.realName || row.username} 的账号吗？`,
      '解冻确认'
    )

    processing.value = userId
    await adminApi.unfreezeUser(userId)
    ElMessage.success('账号已解冻')
    await loadUsers()
  } catch (err: any) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err.message || '解冻失败')
    }
  } finally {
    processing.value = null
  }
}

</script>

<style scoped>
.page-wrapper { padding: 16px 0; }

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

.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.ml-2 { margin-left: 8px; }

.stat-card { padding: 16px; border-radius: 12px; }
.stat-label { font-size: 12px; color: #64748b; margin-bottom: 4px; }
.stat-value { font-size: 20px; font-weight: 700; }

.bg-orange-50 { background-color: #fff7ed; }
.bg-green-50 { background-color: #f0fdf4; }
.bg-red-50 { background-color: #fef2f2; }
.bg-indigo-50 { background-color: #eef2ff; }

.text-orange-600 { color: #ea580c; }
.text-green-600 { color: #16a34a; }
.text-red-600 { color: #dc2626; }
.text-indigo-600 { color: #4f46e5; }

.filter-row { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }
.search-input { width: 240px; }

.user-info { display: flex; align-items: center; gap: 12px; }
.avatar-box {
  width: 36px; height: 36px; border-radius: 50%;
  background-color: #e0e7ff; color: #4338ca;
  display: flex; align-items: center; justify-content: center;
  font-weight: 600; font-size: 14px; flex-shrink: 0;
}
.real-name { margin: 0; font-size: 14px; font-weight: 500; }
.username { margin: 0; font-size: 12px; }

.credit-row { display: flex; align-items: center; gap: 8px; }
.score-num { font-size: 12px; font-weight: 600; min-width: 24px; }

.text-muted { color: #94a3b8; }
</style>
