import request from './request'
import type { User, Work, PageResponse, Punishment } from './types'

// 管理员相关 API
export const adminApi = {
  // 获取用户列表（支持按状态筛选）
  getUsers(params?: {
    status?: string
    page?: number
    pageSize?: number
  }): Promise<PageResponse<User>> {
    return request.get('/api/admin/users', { params })
  },

  // 待审核用户列表（别名）
  getPendingUsers(params?: {
    status?: string
    page?: number
    pageSize?: number
  }): Promise<PageResponse<User>> {
    return request.get('/api/admin/users', { params })
  },

  // 审核通过并签发证书（userId 支持 string|number，避免大整数精度丢失）
  approveUser(userId: number | string, certExpireDays: number = 365): Promise<any> {
    return request.post(`/api/admin/users/${userId}/approve`, null, {
      params: { certExpireDays }
    })
  },

  // 审核拒绝（userId 支持 string|number）
  rejectUser(userId: number | string, reason: string): Promise<void> {
    return request.post(`/api/admin/users/${userId}/reject`, null, {
      params: { reason }
    })
  },

  // 获取用户详情
  getUserById(userId: number | string): Promise<User> {
    return request.get(`/api/admin/users/${userId}`)
  },

  // 获取用户当前有效证书
  getUserActiveCert(userId: number | string): Promise<any> {
    return request.get(`/api/admin/certs/user/${userId}/active`)
  },

  // 吊销证书 - 后端路径是 /api/admin/certs/revoke/{certId}，不需要reason参数
  revokeCert(certId: number | string): Promise<void> {
    return request.post(`/api/admin/certs/revoke/${certId}`)
  },

  // 冻结用户账号（userId 支持 string|number，days 为冻结天数，默认30天）
  freezeUser(userId: number | string, days: number = 30): Promise<void> {
    return request.post(`/api/admin/users/${userId}/freeze`, null, {
      params: { days }
    })
  },

  // 解冻用户账号（userId 支持 string|number）
  unfreezeUser(userId: number | string): Promise<void> {
    return request.post(`/api/admin/users/${userId}/unfreeze`)
  },

  // 获取待审核作品列表
  getPendingWorks(params?: {
    status?: string
    page?: number
    pageSize?: number
  }): Promise<PageResponse<Work>> {
    return request.get('/api/admin/works', { params })
  },

  // 敏感词管理
  getSensitiveWords(params?: {
    page?: number
    pageSize?: number
  }): Promise<any> {
    return request.get('/api/admin/config/sensitive-words', { params })
  },

  createSensitiveWord(data: { word: string }): Promise<any> {
    return request.post('/api/admin/config/sensitive-words', data)
  },

  // 后端没有单独的更新接口，使用 POST 保存（会覆盖）
  updateSensitiveWord(id: number, data: { word: string }): Promise<void> {
    return request.post('/api/admin/config/sensitive-words', { id, ...data })
  },

  deleteSensitiveWord(id: number): Promise<void> {
    return request.delete(`/api/admin/config/sensitive-words/${id}`)
  },

  // 违规规则管理
  getViolationRules(params?: {
    page?: number
    pageSize?: number
  }): Promise<any> {
    return request.get('/api/admin/config/violation-rules', { params })
  },

  createViolationRule(data: any): Promise<any> {
    return request.post('/api/admin/config/violation-rules', data)
  },

  // 后端没有单独的更新接口，使用 POST 保存（会覆盖）
  updateViolationRule(id: number, data: any): Promise<void> {
    return request.post('/api/admin/config/violation-rules', { id, ...data })
  },

  deleteViolationRule(id: number): Promise<void> {
    return request.delete(`/api/admin/config/violation-rules/${id}`)
  },

  // 惩罚管理
  getPunishments(params?: {
    status?: string
    page?: number
    pageSize?: number
  }): Promise<PageResponse<Punishment>> {
    return request.get('/api/admin/punishments', { params })
  },

  revokePunishment(id: number | string): Promise<void> {
    return request.post(`/api/admin/punishments/${id}/revoke`)
  }
}
