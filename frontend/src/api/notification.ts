import request from './request'

export interface SiteMessage {
  id: string
  userId: number
  title: string
  content: string
  readFlag: boolean
  createdAt: string
}

export const notificationApi = {
  /** 获取我的站内信列表 */
  listMyNotifications(): Promise<SiteMessage[]> {
    return request.get('/api/notifications')
  },

  /** 标记单条消息为已读 */
  markAsRead(id: string): Promise<void> {
    return request.put(`/api/notifications/${id}/read`)
  },

  /** 标记全部消息为已读 */
  markAllRead(): Promise<void> {
    return request.put('/api/notifications/read-all')
  }
}
