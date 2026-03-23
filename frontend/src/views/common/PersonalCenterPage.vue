<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <h1 class="page-title">个人中心</h1>
    </div>

    <el-row :gutter="16">
      <!-- 左侧：头像 + 概览 -->
      <el-col :xs="24" :lg="8">
        <el-card class="mb-3" shadow="hover">
          <div class="profile-avatar">
            <div class="avatar-circle">
              {{ userInitial }}
            </div>
            <div class="profile-main">
              <div class="profile-name">{{ user?.realName }}</div>
              <div class="profile-username">@{{ user?.username }}</div>
              <el-tag size="small" type="success" v-if="user?.certStatus === 'ISSUED'">证书已签发</el-tag>
              <el-tag size="small" type="warning" v-else-if="user?.certStatus === 'PENDING'">证书审核中</el-tag>
              <el-tag size="small" type="danger" v-else>证书已吊销</el-tag>
            </div>
          </div>
          <div class="profile-meta text-muted">
            <span>角色：{{ roleLabel }}</span>
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header>
            <div class="card-header">数据概览</div>
          </template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item v-for="stat in stats" :key="stat.label" :label="stat.label">
              <span :class="stat.class">{{ stat.value }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：基本信息 + 证书信息 -->
      <el-col :xs="24" :lg="16" class="right-col">
        <el-card class="mb-3" shadow="hover">
          <template #header>
            <div class="card-header flex-between">
              <span>基本信息</span>
              <el-button link type="primary" size="small" @click="toggleEdit">
                {{ editing ? '取消' : '编辑' }}
              </el-button>
            </div>
          </template>
          <el-form :model="form" label-width="80px" label-position="left" size="small">
            <el-row :gutter="16">
              <el-col :xs="24" :md="12">
                <el-form-item label="真实姓名">
                  <el-input v-model="form.realName" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="角色">
                  <el-input :model-value="roleLabel" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="邮箱">
                  <el-input v-model="form.email" :disabled="!editing" placeholder="暂未绑定邮箱" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
          <div v-if="editing" class="mt-2">
            <el-button type="primary" size="small" @click="handleSave" :loading="saving">保存修改</el-button>
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header>
            <div class="card-header">数字证书</div>
          </template>
          <el-descriptions :column="2" size="small" border>
            <el-descriptions-item label="证书状态">
              <el-tag size="small" type="success" v-if="user?.certStatus === 'ISSUED'">已签发</el-tag>
              <el-tag size="small" type="warning" v-else-if="user?.certStatus === 'PENDING'">审核中</el-tag>
              <el-tag size="small" type="danger" v-else>已吊销</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="证书指纹">
              <span class="monospace">{{ user?.certFp || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="有效期至">
              <span>{{ user?.certExpiry || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="信用分">
              <el-progress
                :percentage="Math.min(Math.max(user?.creditScore ?? 100, 0), 100)"
                :stroke-width="10"
                status="success"
                style="width: 140px"
              />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { tradeApi, workApi, reportApi, adminApi, authApi } from '@/api'

const auth = useAuthStore()
const user = computed(() => auth.user)

const editing = ref(false)
const saving = ref(false)

const form = reactive({
  realName: user.value?.realName ?? '',
  username: user.value?.username ?? '',
  email: user.value?.email ?? ''
})

// 监听用户信息变化，同步更新表单
const updateFormFromUser = () => {
  if (user.value) {
    form.realName = user.value.realName ?? ''
    form.username = user.value.username ?? ''
    form.email = user.value.email ?? ''
  }
}

// 当用户信息变化时更新表单
watch(() => user.value, () => {
  updateFormFromUser()
}, { immediate: true })

const userInitial = computed(() => (user.value?.realName ?? '').charAt(0) || '用')

const roleLabel = computed(() => {
  if (!user.value) return ''
  if (user.value.role === 'ADMIN') return '管理员'
  // 其余统一展示为“用户”
  return '用户'
})

type StatItem = { label: string; value: string | number; class: string }
const stats = ref<StatItem[]>([])
const loadingStats = ref(false)

const loadBuyerStats = async () => {
  try {
    // 订单数
    const orders = await tradeApi.getOrders()
    const orderCount = Array.isArray(orders) ? orders.length : 0

    // 授权令牌数
    let licenseCount = 0
    try {
      const licenseResp = await tradeApi.getMyLicenses({ page: 1, pageSize: 1 })
      licenseCount = (licenseResp as any).total ?? 
        ((Array.isArray((licenseResp as any).records) ? (licenseResp as any).records.length : 0) ||
        (Array.isArray((licenseResp as any).list) ? (licenseResp as any).list.length : 0) ||
        0)
    } catch {
      licenseCount = 0
    }

    // 举报记录数
    let reportCount = 0
    try {
      const reportResp = await reportApi.getMyReports({ page: 1, pageSize: 1 })
      reportCount = (reportResp as any).total ?? 
        ((Array.isArray((reportResp as any).records) ? (reportResp as any).records.length : 0) ||
        (Array.isArray((reportResp as any).list) ? (reportResp as any).list.length : 0) ||
        0)
    } catch {
      reportCount = 0
    }

    stats.value = [
      { label: '累计订单', value: orderCount, class: 'text-primary' },
      { label: '授权令牌', value: licenseCount, class: 'text-success' },
      { label: '举报记录', value: reportCount, class: 'text-warning' }
    ]
  } catch (err: any) {
    console.error('加载购买者统计数据失败:', err)
    stats.value = [
      { label: '累计订单', value: 0, class: 'text-primary' },
      { label: '授权令牌', value: 0, class: 'text-success' },
      { label: '举报记录', value: 0, class: 'text-warning' }
    ]
  }
}

const loadCreatorStats = async () => {
  try {
    const resp = await workApi.getWorks({ page: 1, pageSize: 200 })
    const records = (resp as any).records || (resp as any).list || []

    const totalWorks = records.length
    const onChainWorks = records.filter((w: any) => w.evidenceId).length
    const totalIncome = records.reduce(
      (sum: number, w: any) => sum + Number(w.income || w.priceAmount || 0),
      0
    )

    stats.value = [
      { label: '我的作品', value: totalWorks, class: 'text-primary' },
      { label: '已上链', value: onChainWorks, class: 'text-info' },
      { label: '累计收入', value: `¥${totalIncome.toLocaleString()}`, class: 'text-success' }
    ]
  } catch (err: any) {
    console.error('加载创作者统计数据失败:', err)
    stats.value = [
      { label: '我的作品', value: 0, class: 'text-primary' },
      { label: '已上链', value: 0, class: 'text-info' },
      { label: '累计收入', value: '¥0', class: 'text-success' }
    ]
  }
}

const loadAdminStats = async () => {
  try {
    // 待审用户
    let pendingUserCount = 0
    try {
      const pendingUsers = await adminApi.getUsers({ status: 'PENDING', page: 1, pageSize: 1 })
      pendingUserCount = (pendingUsers as any).total ?? 
        ((Array.isArray((pendingUsers as any).records) ? (pendingUsers as any).records.length : 0) ||
        (Array.isArray((pendingUsers as any).list) ? (pendingUsers as any).list.length : 0) ||
        0)
    } catch {
      pendingUserCount = 0
    }

    // 待审作品
    let pendingWorkCount = 0
    try {
      const pendingWorks = await adminApi.getPendingWorks({ status: 'PENDING', page: 1, pageSize: 1 })
      pendingWorkCount = (pendingWorks as any).total ?? 
        ((Array.isArray((pendingWorks as any).records) ? (pendingWorks as any).records.length : 0) ||
        (Array.isArray((pendingWorks as any).list) ? (pendingWorks as any).list.length : 0) ||
        0)
    } catch {
      pendingWorkCount = 0
    }

    // 举报工单（全部举报中状态为 SUBMITTED/PROCESSING 的）
    let reportCount = 0
    try {
      const allReports = await reportApi.getAllReports()
      if (Array.isArray(allReports)) {
        reportCount = allReports.filter(
          (r: any) => r.status === 'SUBMITTED' || r.status === 'PROCESSING'
        ).length
      }
    } catch {
      reportCount = 0
    }

    stats.value = [
      { label: '待审用户', value: pendingUserCount, class: 'text-warning' },
      { label: '待审作品', value: pendingWorkCount, class: 'text-primary' },
      { label: '举报工单', value: reportCount, class: 'text-danger' }
    ]
  } catch (err: any) {
    console.error('加载管理员统计数据失败:', err)
    stats.value = [
      { label: '待审用户', value: 0, class: 'text-warning' },
      { label: '待审作品', value: 0, class: 'text-primary' },
      { label: '举报工单', value: 0, class: 'text-danger' }
    ]
  }
}

const loadStats = async () => {
  if (!user.value) return
  loadingStats.value = true
  try {
    if (user.value.role === 'ADMIN') {
      await loadAdminStats()
    } else {
      // 普通用户：统一视为既可购买又可创作，合并展示两类统计
      await loadBuyerStats()
      await loadCreatorStats()
    }
  } catch (err: any) {
    ElMessage.error(err?.message || '加载统计数据失败')
  } finally {
    loadingStats.value = false
  }
}

onMounted(() => {
  loadStats()
})

const toggleEdit = () => {
  editing.value = !editing.value
}

const handleSave = async () => {
  saving.value = true
  try {
    // 调用后端API更新用户信息
    const updatedUser = await authApi.updateProfile({
      email: form.email || undefined
    })
    
    // 更新auth store中的用户信息
    await auth.refreshUser()
    
    // 更新表单数据
    form.email = updatedUser.email || ''
    
    editing.value = false
    ElMessage.success('个人信息已保存')
  } catch (err: any) {
    console.error('保存个人信息失败:', err)
    ElMessage.error(err?.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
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

.profile-avatar {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-circle {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  font-weight: 700;
}

.profile-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.profile-name {
  font-size: 16px;
  font-weight: 600;
}

.profile-username {
  font-size: 13px;
  color: #909399;
}

.profile-meta {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.text-primary {
  color: #409eff;
}

.text-success {
  color: #67c23a;
}

.text-warning {
  color: #e6a23c;
}

.text-danger {
  color: #f56c6c;
}

.right-col {
  display: flex;
  flex-direction: column;
}

.mt-2 {
  margin-top: 8px;
}
</style>
