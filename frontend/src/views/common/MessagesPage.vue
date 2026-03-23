<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">我的消息</h1>
        <el-button v-if="unreadCount > 0" type="primary" plain size="small" :loading="markingAll" @click="markAllRead">
          全部已读
        </el-button>
      </div>
    </div>

    <div class="filter-tabs mb-4">
      <el-radio-group v-model="filter" size="small">
        <el-radio-button label="ALL">全部</el-radio-button>
        <el-radio-button label="UNREAD">未读 ({{ unreadCount }})</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="filteredMessages.length === 0" class="empty-state">
      <el-empty description="暂无消息" />
    </div>

    <div v-else class="message-list">
      <el-card
        v-for="msg in filteredMessages"
        :key="msg.id"
        shadow="hover"
        :class="['message-card', { unread: !msg.readFlag }]"
        @click="handleMessageClick(msg)"
      >
        <div class="message-content">
          <div class="message-header">
            <div class="header-left">
              <el-badge is-dot :hidden="msg.readFlag" class="unread-dot" />
              <el-tag :type="inferTypeTag(msg)" size="small">
                {{ inferTypeLabel(msg) }}
              </el-tag>
              <span class="time">{{ formatTime(msg.createdAt) }}</span>
            </div>
          </div>

          <div class="message-body">
            <h4 :class="['title', { 'font-bold': !msg.readFlag }]">{{ msg.title }}</h4>
            <p class="content">{{ msg.content }}</p>
            <div v-if="isPunishmentMessage(msg)" class="message-action">
              <el-button link type="primary" size="small" @click.stop="goToAppealFromMessage(msg)">
                立即申诉
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { notificationApi } from '../../api'
import type { SiteMessage } from '../../api/notification'
import { useNotificationStore } from '../../store/notification'

const router = useRouter()
const notificationStore = useNotificationStore()

const messages = ref<SiteMessage[]>([])
const loading = ref(true)
const markingAll = ref(false)
const filter = ref<'ALL' | 'UNREAD'>('ALL')

const unreadCount = computed(() => messages.value.filter(m => !m.readFlag).length)

const filteredMessages = computed(() => {
  return messages.value.filter(m => {
    if (filter.value === 'ALL') return true
    return !m.readFlag
  })
})

function inferTypeLabel(msg: SiteMessage): string {
  const t = msg.title
  if (t?.includes('举报')) return '举报通知'
  if (t?.includes('申诉')) return '申诉通知'
  if (t?.includes('处罚')) return '处罚通知'
  if (t?.includes('作品') || t?.includes('审核')) return '作品审核'
  if (t?.includes('证书') || t?.includes('实名')) return '证书通知'
  if (t?.includes('订单') || t?.includes('支付') || t?.includes('授权')) return '订单消息'
  return '系统通知'
}

function inferTypeTag(msg: SiteMessage): 'warning' | 'success' | 'primary' | 'danger' | 'info' {
  const t = msg.title
  if (t?.includes('举报')) return 'warning'
  if (t?.includes('申诉')) return 'warning'
  if (t?.includes('处罚')) return 'danger'
  if (t?.includes('作品') || t?.includes('审核')) return 'primary'
  if (t?.includes('证书') || t?.includes('实名')) return 'danger'
  if (t?.includes('订单') || t?.includes('支付') || t?.includes('授权')) return 'success'
  return 'info'
}

function formatTime(ts: string): string {
  if (!ts) return ''
  const d = new Date(ts)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)} 小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)} 天前`
  return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

async function loadMessages() {
  loading.value = true
  try {
    const list = await notificationApi.listMyNotifications()
    messages.value = list || []
    // 同步更新全局未读数量，让头部红点状态保持一致
    notificationStore.setUnreadCountFromList(messages.value)
  } catch (err) {
    ElMessage.error('加载消息失败')
    messages.value = []
  } finally {
    loading.value = false
  }
}

async function markRead(msg: SiteMessage) {
  if (msg.readFlag) return
  try {
    await notificationApi.markAsRead(msg.id)
    msg.readFlag = true
    // 单条已读后，同步更新全局未读数量
    notificationStore.setUnreadCountFromList(messages.value)
  } catch {
    // 静默失败，ElMessage 已在 request 中处理
  }
}

function isPunishmentMessage(msg: SiteMessage): boolean {
  return msg.title?.includes('处罚') || msg.content?.includes('处罚')
}

function handleMessageClick(msg: SiteMessage) {
  markRead(msg)
  // 如果是处罚消息，可以跳转到申诉页面
  if (isPunishmentMessage(msg)) {
    // 尝试从消息内容中提取处罚ID
    const punishmentIdMatch = msg.content?.match(/处罚[ID|编号|id]?[：:]\s*(\d+)/i) || 
                               msg.content?.match(/ID[：:]\s*(\d+)/i)
    if (punishmentIdMatch) {
      router.push({
        path: '/appeals/new',
        query: { punishmentId: punishmentIdMatch[1] }
      })
    }
  }
}

function goToAppealFromMessage(msg: SiteMessage) {
  // 尝试从消息内容中提取处罚ID或举报ID
  const punishmentIdMatch = msg.content?.match(/处罚[ID|编号|id]?[：:]\s*(\d+)/i) || 
                           msg.content?.match(/ID[：:]\s*(\d+)/i)
  const reportIdMatch = msg.content?.match(/举报[工单|ID|编号]?[：:]\s*([A-Z0-9-]+)/i) ||
                      msg.content?.match(/工单[号]?[：:]\s*([A-Z0-9-]+)/i)
  
  const query: Record<string, string> = {}
  if (punishmentIdMatch) {
    query.punishmentId = punishmentIdMatch[1] || ''
  } else if (reportIdMatch) {
    // 如果是举报工单号，需要先查找对应的ID
    query.reportNo = reportIdMatch[1] || ''
  }
  
  router.push({
    path: '/appeals/new',
    query
  })
}

async function markAllRead() {
  if (unreadCount.value === 0) return
  markingAll.value = true
  try {
    await notificationApi.markAllRead()
    messages.value.forEach(m => { m.readFlag = true })
    ElMessage.success('已标记全部消息为已读')
    // 全部已读后，清零全局未读数量
    notificationStore.clearUnread()
  } catch {
    // 静默失败
  } finally {
    markingAll.value = false
  }
}

onMounted(() => {
  loadMessages()
})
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

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-4 {
  margin-bottom: 16px;
}

.loading-state {
  padding: 20px 0;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-card {
  cursor: pointer;
  transition: all 0.2s ease;
  border-left: 4px solid transparent;
  border-radius: 12px;
}

.message-card.unread {
  border-left-color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.message-body {
  padding-left: 12px;
}

.title {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.font-bold {
  font-weight: 600;
}

.content {
  margin: 0;
  font-size: 13px;
  color: var(--el-text-color-regular);
  line-height: 1.6;
}

.message-action {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.empty-state {
  padding: 40px 0;
}
</style>
