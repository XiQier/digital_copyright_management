import request from './request'
import type { UserCert } from '@/utils/signature'

export interface SignatureLog {
  action: string
  target: string
  time: string
  status: 'SUCCESS' | 'FAILED'
}

// PKI证书相关 API
export const pkiApi = {
  // 获取当前用户的有效证书
  getActiveCert(userId: number | string): Promise<UserCert> {
    return request.get(`/api/pki/active/${userId}`)
  },

  // 为用户签发证书（管理员操作）
  issueCert(userId: number): Promise<UserCert> {
    return request.post(`/api/pki/issue/${userId}`)
  },

  // 绑定浏览器公钥并签发证书（用户在前端生成密钥对后调用）
  bindPublicKey(publicKeyPem: string): Promise<UserCert> {
    return request.post('/api/pki/bind-public-key', { publicKeyPem })
  },

  // 吊销证书
  revokeCert(certId: number): Promise<void> {
    return request.post(`/api/pki/revoke/${certId}`)
  },

  // 获取我的签名记录
  getMySignatureLogs(): Promise<SignatureLog[]> {
    return request.get('/api/pki/signature-logs')
  }
}
