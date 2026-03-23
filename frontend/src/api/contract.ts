import request from './request'
import type { Contract } from './types'

// 合同相关 API
export const contractApi = {
  // 获取合同（contractId 使用字符串避免精度损失）
  getContract(contractId: number | string): Promise<Contract> {
    return request.get(`/api/contracts/${String(contractId)}`)
  },

  // 签署合同（需要签名）- 后端使用 @RequestParam signAs（contractId 使用字符串避免精度损失）
  signContract(
    contractId: number | string,
    signAs: 'BUYER' | 'CREATOR',
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<Contract> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post(`/api/contracts/${String(contractId)}/sign`, undefined, {
      params: { signAs },
      headers
    })
  },

  // 合同 hash 上链存证（contractId 使用字符串避免精度损失）
  onChainEvidence(
    contractId: number | string,
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<any> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post(`/api/contracts/${String(contractId)}/evidence/onchain`, null, { headers })
  },

  // 获取我的合同列表 - 后端路径是 /api/contracts/my
  getMyContracts(params?: {
    page?: number
    pageSize?: number
  }): Promise<any> {
    return request.get('/api/contracts/my', { params })
  },

  // 获取合同 PDF 文件（Blob，供预览/下载，经 API 返回以支持 CORS）
  getContractPdf(contractId: number | string): Promise<Blob> {
    return request.get(`/api/contracts/${String(contractId)}/pdf`, { responseType: 'blob' })
  }
}
