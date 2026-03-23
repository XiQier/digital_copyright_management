/**
 * 数字签名工具模块
 * 用于生成数字签名，支持关键操作的抗抵赖
 */

import { pkiApi } from '@/api'
import { getPrivateKey } from './keyStorage'

export interface UserCert {
  id?: number
  userId?: number
  serialNo?: string
  certPem?: string
  fingerprintSha256?: string
  status?: 'ISSUED' | 'PENDING' | 'REVOKED'
  issuedAt?: string
  expiresAt?: string
  revokedAt?: string | null
  createdAt?: string
}

export interface SignatureResult {
  certFp: string
  signPayloadHash: string
  signature: string
}

// 缓存用户证书
let cachedCert: UserCert | null = null
let certCacheTime: number = 0
const CERT_CACHE_TTL = 5 * 60 * 1000 // 5分钟缓存

/**
 * 证书缓存失效（在前端重新绑定公钥/签发证书后调用）
 */
export function invalidateCertCache() {
  cachedCert = null
  certCacheTime = 0
}

/**
 * 获取用户当前有效证书
 * @param includePending 是否包含待审核状态的证书（用于显示证书信息）
 */
export async function getUserCert(includePending: boolean = false): Promise<UserCert | null> {
  try {
    // 检查缓存（仅在获取有效证书时使用缓存）
    const now = Date.now()
    if (!includePending && cachedCert && (now - certCacheTime) < CERT_CACHE_TTL) {
      return cachedCert
    }

    // 从API获取
    const userId = getCurrentUserId()
    if (!userId) {
      return null
    }

    const cert = await pkiApi.getActiveCert(userId)
    if (cert) {
      // 如果包含待审核状态，或者证书状态是 ISSUED，都返回证书信息
      if (includePending || (cert.status === 'ISSUED' && cert.fingerprintSha256)) {
        // 仅在证书状态为 ISSUED 时缓存（用于签名功能）
        if (cert.status === 'ISSUED' && cert.fingerprintSha256) {
          cachedCert = cert
          certCacheTime = now
        }
        return cert
      }
    }

    return null
  } catch (error) {
    console.error('获取用户证书失败:', error)
    return null
  }
}

/**
 * 计算字符串的SHA256哈希（十六进制）
 */
async function sha256Hex(text: string): Promise<string> {
  const encoder = new TextEncoder()
  const data = encoder.encode(text)
  const hashBuffer = await crypto.subtle.digest('SHA-256', data)
  const hashArray = Array.from(new Uint8Array(hashBuffer))
  return hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
}

/**
 * 使用私钥签名（浏览器环境使用Web Crypto API）
 * 私钥以 PEM(PKCS#8) 形式存储在本地 IndexedDB 中
 */
async function signWithPrivateKey(payloadHash: string, privateKeyPem: string): Promise<string> {
  try {
    // 1. 解析 PEM，获取 base64 编码的 PKCS#8 私钥
    const pemLines = privateKeyPem.replace(/\r/g, '').split('\n')
    const base64Lines = pemLines.filter(
      line => !line.includes('BEGIN PRIVATE KEY') && !line.includes('END PRIVATE KEY') && line.trim().length > 0
    )
    const base64 = base64Lines.join('')
    const binary = atob(base64)
    const keyBytes = new Uint8Array(binary.length)
    for (let i = 0; i < binary.length; i++) {
      keyBytes[i] = binary.charCodeAt(i)
    }

    // 2. 导入 RSA 私钥（用于签名）
    const cryptoKey = await crypto.subtle.importKey(
      'pkcs8',
      keyBytes.buffer,
      {
        name: 'RSASSA-PKCS1-v1_5',
        hash: 'SHA-256'
      },
      false,
      ['sign']
    )

    // 3. 对 payloadHash（十六进制字符串）进行签名
    const encoder = new TextEncoder()
    const data = encoder.encode(payloadHash)
    const signatureBuffer = await crypto.subtle.sign(
      {
        name: 'RSASSA-PKCS1-v1_5'
      },
      cryptoKey,
      data
    )

    // 4. 将签名结果编码为 Base64 便于传输
    const sigBytes = new Uint8Array(signatureBuffer)
    const sigBinary = String.fromCharCode(...sigBytes)
    const signatureBase64 = btoa(sigBinary)

    return signatureBase64
  } catch (error) {
    console.error('签名失败:', error)
    throw new Error('签名生成失败')
  }
}

/**
 * 生成数字签名
 * @param payload 要签名的数据（通常是请求体或关键参数）
 * @returns 签名结果
 */
export async function generateSignature(payload: string | object): Promise<SignatureResult | null> {
  try {
    // 1. 获取用户证书（用于获取指纹等身份信息）
    const cert = await getUserCert()
    if (!cert) {
      console.warn('用户未持有有效证书，无法生成签名')
      return null
    }

    // 1.1 获取本地私钥
    const privateKeyPem = await getPrivateKey()
    if (!privateKeyPem) {
      console.warn('本地未找到私钥，无法生成签名')
      return null
    }

    // 2. 计算 payload 的哈希
    // 注意：JSON.stringify 会忽略 undefined 值，但会保留 null 值
    // 为了与后端保持一致，确保只序列化实际存在的字段
    // 重要：大整数ID需要作为字符串处理，避免精度损失
    let payloadStr: string
    if (typeof payload === 'string') {
      payloadStr = payload
    } else {
      // 移除 undefined 值，但保留 null 值（与后端 ObjectMapper 行为一致）
      // 注意：保持字段顺序，使用 Map 确保顺序一致
      // 处理大整数：如果值是数字且超过安全整数范围，转换为字符串
      const cleanedPayload: Record<string, any> = {}
      for (const [key, value] of Object.entries(payload)) {
        if (value !== undefined) {
          // 如果是数字且超过安全整数范围，转换为字符串（避免精度损失）
          if (typeof value === 'number' && (value > Number.MAX_SAFE_INTEGER || value < Number.MIN_SAFE_INTEGER)) {
            cleanedPayload[key] = String(value)
          } else {
            cleanedPayload[key] = value
          }
        }
      }
      payloadStr = JSON.stringify(cleanedPayload)
      console.log('Signature payload JSON:', payloadStr)
    }
    const payloadHash = await sha256Hex(payloadStr)
    console.log('Signature payload hash:', payloadHash)

    // 3. 使用本地私钥对哈希做签名
    const signature = await signWithPrivateKey(payloadHash, privateKeyPem)

    return {
      certFp: cert.fingerprintSha256!,
      signPayloadHash: payloadHash,
      signature: signature
    }
  } catch (error) {
    console.error('生成签名失败:', error)
    return null
  }
}

/**
 * 为需要签名的API请求生成签名头
 * @param requestBody 请求体数据
 * @returns 签名头对象
 */
export async function generateSignatureHeaders(requestBody?: any): Promise<Record<string, string>> {
  const signature = await generateSignature(requestBody || '')
  if (!signature) {
    return {}
  }

  return {
    'X-Cert-Fp': signature.certFp,
    'X-Sign-Payload-Hash': signature.signPayloadHash,
    'X-Signature': signature.signature
  }
}

/**
 * 获取当前用户ID
 */
function getCurrentUserId(): string | null {
  try {
    // 从localStorage获取用户ID（避免循环依赖）
    const userStr = localStorage.getItem('user')
    if (userStr) {
      const user = JSON.parse(userStr)
      // 注意：雪花ID可能超过 JS 安全整数范围，必须按字符串处理
      const id = user.userId ?? user.id
      return id != null ? String(id) : null
    }
    return null
  } catch {
    return null
  }
}
