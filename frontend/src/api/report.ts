import request from './request'
import type { Report, Appeal, PageResponse, Punishment } from './types'

// 举报相关 API
export const reportApi = {
  // 提交举报（需要签名）- 后端使用 @RequestBody
  // 注意：targetWorkId 可以是 number 或 string（大整数时使用字符串避免精度损失）
  submitReport(
    data: {
      targetWorkId?: number | string
      infringingUrl: string
      description?: string
      evidences?: Array<{
        type: 'SCREENSHOT' | 'FILE'
        fileUrl: string
        fileHash: string
      }>
    },
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<Report> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    // 直接以 JSON Body 方式提交举报，包含 evidences 等字段
    return request.post('/api/reports/submit', data, {
      headers
    })
  },

  // 获取我的举报列表 - 后端直接返回 List<ReportCase>
  getMyReports(params?: {
    page?: number
    pageSize?: number
  }): Promise<Report[]> {
    return request.get('/api/reports/my', { params })
  },

  // 管理员获取所有举报列表
  getAllReports(): Promise<Report[]> {
    return request.get('/api/reports/admin/all')
  },

  // 管理员受理举报，将状态从 SUBMITTED 置为 REVIEWING
  startReview(reportId: number | string): Promise<void> {
    return request.post(`/api/reports/admin/${reportId}/start-review`)
  },

  // 获取举报详情
  getReportById(reportId: number | string): Promise<Report> {
    return request.get(`/api/reports/${reportId}`)
  },

  // 管理员裁决 - 后端路径是 /api/reports/admin/{id}/decide
  decideReport(reportId: number | string, decision: 'ACCEPTED' | 'REJECTED', reason: string): Promise<void> {
    return request.post(`/api/reports/admin/${reportId}/decide`, null, {
      params: { decision, reason }
    })
  },

  // 执行处罚
  executePunishment(reportId: number | string): Promise<void> {
    return request.post(`/api/reports/admin/${reportId}/execute`)
  },

  // 回滚裁决
  rollbackDecision(reportId: number | string, reason: string): Promise<void> {
    return request.post(`/api/reports/admin/${reportId}/rollback`, null, {
      params: { reason }
    })
  },

  // 获取我的处罚列表
  getMyPunishments(): Promise<Punishment[]> {
    return request.get('/api/punishments/my')
  }
}

// 申诉相关 API
export const appealApi = {
  // 提交申诉（需要签名）- 后端使用 @RequestParam
  submitAppeal(
    data: {
      reportId?: number | string
      punishmentId?: number | string
      reason: string
      evidences?: Array<{
        type: 'FILE'
        fileUrl: string
        fileHash: string
      }>
    },
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<Appeal> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post('/api/appeals', undefined, {
      params: {
        reportId: data.reportId,
        punishmentId: data.punishmentId,
        reason: data.reason
      },
      headers
    })
  },

  // 获取我的申诉列表 - 后端路径是 /api/appeals/my
  getMyAppeals(params?: {
    page?: number
    pageSize?: number
  }): Promise<PageResponse<Appeal>> {
    return request.get('/api/appeals/my', { params })
  },

  // 获取申诉详情 - 后端路径 /api/appeals/{id}
  getAppealById(appealId: number | string): Promise<Appeal> {
    return request.get(`/api/appeals/${appealId}`)
  },

  // 管理员申诉裁决 - 后端路径是 /api/appeals/admin/{id}/decide
  // 使用 string | number，避免长整型ID在前端精度丢失
  decideAppeal(appealId: number | string, decision: 'APPROVED' | 'REJECTED', reason: string): Promise<void> {
    return request.post(`/api/appeals/admin/${appealId}/decide`, null, {
      params: { decision, reason }
    })
  },

  // 管理员获取所有申诉列表
  getAllAppeals(): Promise<Appeal[]> {
    return request.get('/api/appeals/admin/all')
  }
}
