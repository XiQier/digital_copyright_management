<template>
  <div v-if="user" class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="router.push('/admin/users')">
        <el-icon><ArrowLeft /></el-icon>
        返回用户列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">用户详情 — {{ user.realName }}</h1>
        <el-tag :type="getStatusType(user.status)" size="default">{{ getStatusLabel(user.status) }}</el-tag>
      </div>
    </div>

    <el-row :gutter="20" class="main-row">
      <el-col :xs="24" :lg="12" class="equal-col">
        <!-- 基本信息 -->
        <el-card shadow="never" class="mb-4 full-height-card">
          <template #header>
            <div class="card-header">基本信息</div>
          </template>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ user.realName || '—' }}</el-descriptions-item>
            <el-descriptions-item label="证件号码">
              {{ formatIdNumber(user.idNumber) }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ user.email || '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag :type="user.role === 'CREATOR' ? 'purple' : 'primary'" size="small">
                {{ user.role === 'CREATOR' ? '创作者' : user.role === 'BUYER' ? '买方' : '管理员' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatDate(user.createdAt || '') }}</el-descriptions-item>
            <el-descriptions-item label="信用分">
              <div v-if="user.creditScore !== null && user.creditScore !== undefined" class="credit-display">
                <el-progress 
                  :percentage="user.creditScore" 
                  :show-text="false" 
                  :stroke-width="8"
                  status="success"
                  style="width: 100px"
                />
                <span class="ml-2 font-bold">{{ user.creditScore }}/100</span>
              </div>
              <span v-else class="text-muted">未初始化</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12" class="equal-col">
        <!-- 数字证书 -->
        <el-card shadow="never" class="mb-4 full-height-card">
          <template #header>
            <div class="card-header flex items-center gap-2">
              <el-icon color="var(--el-color-primary)"><Lock /></el-icon>
              数字证书
            </div>
          </template>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="证书状态">
              <el-tag size="small" :type="getCertType(user.certStatus || 'PENDING')">
                {{ getCertLabel(user.certStatus || 'PENDING') }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item v-if="user.certStatus === 'ISSUED' || user.certStatus === 'REVOKED' || user.certFp" label="签发机构">
              {{ user.issuer || '数字版权平台 CA' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="user.certFp" label="证书指纹">
              <code class="monospace truncate">{{ user.certFp }}</code>
            </el-descriptions-item>
            <el-descriptions-item v-if="user.certIssuedAt" label="签发时间">
              {{ formatDate(user.certIssuedAt || '') }}
            </el-descriptions-item>
            <el-descriptions-item v-if="user.certExpiry" label="有效期至">
              {{ formatDate(user.certExpiry || '') }}
            </el-descriptions-item>
            <el-descriptions-item v-if="!user.certFp && !user.certExpiry && user.certStatus === 'PENDING'" label="证书信息">
              <span class="text-muted">暂无证书信息</span>
            </el-descriptions-item>
          </el-descriptions>

          <div v-if="user.status === 'PENDING'" class="mt-4 flex gap-2">
            <el-button 
              type="success" 
              class="flex-1" 
              :loading="processing"
              @click="handleApprove"
            >
              通过审核并签发证书
            </el-button>
            <el-button 
              type="danger" 
              plain 
              class="flex-1"
              :disabled="processing"
              @click="handleReject"
            >
              拒绝申请
            </el-button>
          </div>
          <div v-else-if="user.certStatus === 'ISSUED' && user.status === 'ACTIVE'" class="mt-4">
            <el-button type="danger" plain class="w-full" @click="handleRevoke">
              吊销数字证书
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 审核历史 - 全宽布局 -->
    <el-row>
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">审核历史</div>
          </template>
          <div v-if="user.status === 'PENDING'" class="empty-history text-muted">
            待处理，尚无审核记录
          </div>
          <div v-else class="history-list">
            <div class="history-item">
              <div class="history-meta">
                <span class="time">{{ formatDate(user.createdAt || '') }}</span>
                <span class="action">用户注册申请</span>
              </div>
              <el-tag size="small" :type="user.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ user.status === 'ACTIVE' ? '通过' : '拒绝' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  <el-empty v-else description="用户不存在" />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Lock } from '@element-plus/icons-vue'
import { adminApi } from '@/api'
import type { User } from '@/api/types'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

const user = ref<User | null>(null)
const loading = ref(false)

onMounted(async () => {
  await loadUser()
})

const loadUser = async () => {
  loading.value = true
  try {
    // 使用字符串ID避免雪花ID精度丢失
    user.value = await adminApi.getUserById(id)
  } catch (err: any) {
    ElMessage.error(err.message || '加载用户详情失败')
  } finally {
    loading.value = false
  }
}

const processing = ref(false)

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

// 格式化证件号码（脱敏显示）
const formatIdNumber = (idNumber: string | undefined | null) => {
  if (!idNumber || idNumber.trim() === '') return '—'
  // 如果是哈希值，显示为脱敏格式
  if (idNumber.length === 64) {
    return idNumber.substring(0, 6) + '***' + idNumber.substring(idNumber.length - 4)
  }
  // 如果是普通身份证号，脱敏显示
  if (idNumber.length >= 15) {
    return idNumber.substring(0, 6) + '***' + idNumber.substring(idNumber.length - 4)
  }
  return idNumber
}

// 格式化日期
const formatDate = (dateStr: string | undefined) => {
  if (!dateStr) return '—'
  try {
    const date = new Date(dateStr)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return dateStr
  }
}

const handleApprove = async () => {
  if (!user.value) return
  try {
    await ElMessageBox.confirm(`确认通过用户 ${user.value.realName || user.value.username} 的实名审核并签发证书吗？`, '通过审核')
    processing.value = true
    await adminApi.approveUser(String(user.value.id), 365)
    await loadUser()
    ElMessage.success('审核通过，证书已签发')
  } catch (err: any) {
    ElMessage.error(err.message || '审核失败')
  } finally {
    processing.value = false
  }
}

const handleReject = async () => {
  if (!user.value) return
  try {
    const result = await ElMessageBox.prompt(`请输入拒绝用户 ${user.value.realName} 申请的原因：`, '拒绝申请', {
      inputPattern: /\S+/,
      inputErrorMessage: '原因不能为空'
    }) as { value: string } | undefined
    const reason = result?.value
    if (!reason) return
    processing.value = true
    await adminApi.rejectUser(String(user.value.id || user.value.userId), reason)
    await loadUser()
    ElMessage.warning('申请已拒绝')
  } catch (err: any) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err.message || '操作失败')
    }
  } finally {
    processing.value = false
  }
}

const handleRevoke = async () => {
  if (!user.value) return
  try {
    await ElMessageBox.confirm(
      `确定要吊销用户 ${user.value.realName || user.value.username} 的数字证书吗？此操作将导致该用户无法进行签名交易。`,
      '警告',
      {
        type: 'warning',
        confirmButtonText: '确认吊销',
        cancelButtonText: '取消'
      }
    )
    
    processing.value = true
    const userId = String(user.value.id ?? user.value.userId)
    
    // 先获取用户的证书ID
    const cert = await adminApi.getUserActiveCert(userId)
    if (!cert || !cert.id) {
      ElMessage.error('未找到该用户的有效证书')
      return
    }
    
    // 吊销证书
    await adminApi.revokeCert(cert.id)
    ElMessage.success('证书已成功吊销')
    
    // 更新本地状态
    if (user.value) {
      user.value.certStatus = 'REVOKED'
    }
    
    // 重新加载用户数据
    await loadUser()
  } catch (err: any) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err.message || '吊销证书失败')
    }
  } finally {
    processing.value = false
  }
}

</script>

<style scoped>
.page-wrapper { padding: 16px 0; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.ml-2 { margin-left: 8px; }

.card-header { font-weight: 600; font-size: 14px; }

.credit-display { display: flex; align-items: center; }

.empty-history { text-align: center; padding: 20px 0; font-size: 13px; }

.history-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 12px 0; border-bottom: 1px solid var(--el-border-color-lighter);
}
.history-item:last-child { border-bottom: none; }
.history-meta { display: flex; flex-direction: column; gap: 4px; }
.history-meta .time { font-size: 12px; color: var(--el-text-color-secondary); }
.history-meta .action { font-size: 13px; color: var(--el-text-color-primary); }

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
  background: var(--el-fill-color-light);
  padding: 2px 4px;
  border-radius: 4px;
}

.truncate { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.w-full { width: 100%; }

.font-bold { font-weight: 700; }

.space-y-4 > * + * { margin-top: 16px; }

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-card {
  border-radius: 12px;
}

/* 让左侧“基本信息”和右侧“数字证书”卡片高度对齐 */
.main-row {
  align-items: stretch;
}

.equal-col {
  display: flex;
  flex-direction: column;
}

.full-height-card {
  flex: 1;
}
</style>
