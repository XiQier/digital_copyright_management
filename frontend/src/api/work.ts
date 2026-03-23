import request from './request'
import type { Work, PageResponse } from './types'

// 作品相关 API
export const workApi = {
  // 上传作品
  uploadWork(data: FormData): Promise<Work> {
    return request.post('/api/works', data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 创建作品（JSON 方式）
  createWork(data: Partial<Work>): Promise<Work> {
    return request.post('/api/works', data)
  },

  // 获取作品列表
  getWorks(params?: {
    workType?: string
    status?: string
    page?: number
    pageSize?: number
  }): Promise<PageResponse<Work>> {
    return request.get('/api/works', { params })
  },

  // 获取“我的作品”（我创作的 + 我购买的）
  getMyWorks(params?: {
    page?: number
    pageSize?: number
  }): Promise<PageResponse<Work>> {
    return request.get('/api/works/me', { params })
  },

  // 获取作品详情
  getWorkById(id: number | string): Promise<Work> {
    return request.get(`/api/works/${id}`)
  },

  // 更新作品
  updateWork(id: number | string, data: Partial<Work>): Promise<boolean> {
    return request.put(`/api/works/${id}`, data)
  },

  // 提交审核（需要签名）
  submitAudit(workId: number | string, signature?: {
    certFp: string
    signPayloadHash?: string
    signature?: string
  }): Promise<void> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post(`/api/works/${workId}/submit-audit`, { workId }, { headers })
  },

  // 管理员审核作品
  auditWork(workId: number | string, action: 'APPROVE' | 'REJECT', reason?: string): Promise<void> {
    return request.post(`/api/admin/works/${workId}/audit`, null, {
      params: { action, reason }
    })
  },

  // 确权上链存证（需要签名）
  onChainEvidence(workId: number | string, fileHash: string, signature?: {
    certFp: string
    signPayloadHash?: string
    signature?: string
  }): Promise<any> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post('/api/evidences/on-chain', undefined, {
      params: { bizType: 'WORK', bizId: workId, fileHash },
      headers
    })
  }
}
