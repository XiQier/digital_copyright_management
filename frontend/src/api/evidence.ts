import request from './request'
import type { EvidencePackage, EvidenceRecord } from './types'

// 证据包相关 API
export const evidenceApi = {
  // 生成证据包（需要签名）- 后端使用 @RequestParam
  generatePackage(
    data: {
      relatedType: 'REPORT' | 'APPEAL'
      // 使用 string | number，避免长整型ID在前端精度丢失
      relatedId: number | string
    },
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<EvidencePackage> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post('/api/evidence-packs/export', undefined, {
      params: {
        relatedType: data.relatedType,
        relatedId: data.relatedId
      },
      headers
    })
  },

  // 查询证据包状态（雪花ID可能是长整型，使用 string | number 避免精度丢失）
  getPackageById(packageId: number | string): Promise<EvidencePackage> {
    return request.get(`/api/evidence-packs/${packageId}`)
  },

  // 下载证据包
  downloadPackage(packageId: number | string): Promise<Blob> {
    return request.get(`/api/evidence-packs/${packageId}/download`, {
      responseType: 'blob'
    })
  },

  // 证据包 hash 上链存证（后端会创建 EvidenceRecord）
  onChainEvidence(packageId: number | string): Promise<EvidenceRecord> {
    return request.post(`/api/evidence-packs/${packageId}/evidence/onchain`)
  },

  // 获取我的证据包列表
  getMyPackages(params?: {
    page?: number
    pageSize?: number
  }): Promise<any> {
    return request.get('/api/evidence-packs/my', { params })
  }
}
