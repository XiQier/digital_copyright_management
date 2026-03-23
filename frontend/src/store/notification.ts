import { defineStore } from 'pinia'
import { notificationApi } from '../api'

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    // 未读消息数量
    unreadCount: 0,
    // 是否正在加载（可选，用于后续扩展）
    loading: false
  }),
  actions: {
    // 从后端刷新未读消息数量
    async refreshUnread() {
      this.loading = true
      try {
        const list = await notificationApi.listMyNotifications()
        this.unreadCount = (list || []).filter((m: any) => !m.readFlag).length
      } catch {
        // 静默失败，不影响主流程
      } finally {
        this.loading = false
      }
    },

    // 由已有的消息列表直接更新未读数量（避免重复请求）
    setUnreadCountFromList(list: any[]) {
      this.unreadCount = (list || []).filter((m: any) => !m.readFlag).length
    },

    // 将未读数量清零（例如全部标记已读之后）
    clearUnread() {
      this.unreadCount = 0
    }
  }
})

