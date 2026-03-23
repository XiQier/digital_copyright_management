import { defineStore } from 'pinia'
import { authApi, pkiApi, type User as ApiUser } from '../api'
import router from '../router'
import { invalidateCertCache } from '@/utils/signature'

export type UserRole = 'BUYER' | 'CREATOR' | 'ADMIN'

export interface User {
  id: string
  username: string
  realName: string
  role: UserRole
  status: 'ACTIVE' | 'PENDING' | 'FROZEN' | 'REJECTED'
  certStatus: 'ISSUED' | 'PENDING' | 'REVOKED'
  // 扩展信息（从后端 /api/auth/me 获取）
  email?: string
  creditScore?: number
  frozenUntil?: string | null
  certFp?: string
  certExpiry?: string
  certIssuedAt?: string
  issuer?: string
  createdAt?: string
}

// 将后端用户数据转换为前端格式，并同步到 localStorage（供签名模块使用）
function mapApiUserToUser(apiUser: ApiUser): User {
  const mapped: User = {
    id: String(apiUser.userId || apiUser.id),
    username: apiUser.username,
    realName: apiUser.realName || '',
    role: apiUser.role as UserRole,
    status: apiUser.status || 'ACTIVE',
    certStatus: (apiUser.certStatus as User['certStatus']) || 'PENDING',
    email: apiUser.email,
    creditScore: apiUser.creditScore,
    frozenUntil: apiUser.frozenUntil ?? null,
    certFp: apiUser.certFp,
    certExpiry: apiUser.certExpiry,
    certIssuedAt: apiUser.certIssuedAt,
    issuer: apiUser.issuer,
    createdAt: apiUser.createdAt
  }

  // 将原始后端用户数据写入 localStorage，供 signature.ts 中 getCurrentUserId 使用
  try {
    const raw = {
      userId: apiUser.userId ?? apiUser.id,
      id: apiUser.id ?? apiUser.userId,
      username: apiUser.username,
      role: apiUser.role,
      status: apiUser.status,
      certStatus: apiUser.certStatus,
      certFp: apiUser.certFp,
      certExpiry: apiUser.certExpiry,
      certIssuedAt: apiUser.certIssuedAt
    }
    localStorage.setItem('user', JSON.stringify(raw))
  } catch {
    // 忽略本地存储异常，避免影响主流程
  }

  return mapped
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isLoggedIn: false,
    token: localStorage.getItem('token') || '',
    user: null as User | null,
    cartCount: 0
  }),
  getters: {
    isAuthenticated(): boolean {
      return !!this.token && this.isLoggedIn
    }
  },
  actions: {
    // 用 PKI 模块的实时结果刷新证书状态，避免 /api/auth/me 返回的 certStatus 滞后导致 UI 显示不一致
    async refreshCertStatusFromPki() {
      if (!this.user?.id) return
      try {
        const cert = await pkiApi.getActiveCert(this.user.id)
        if (cert?.status) {
          this.user.certStatus = cert.status as User['certStatus']
          this.user.certFp = cert.fingerprintSha256 || this.user.certFp
          this.user.certExpiry = cert.expiresAt || this.user.certExpiry
          this.user.certIssuedAt = cert.issuedAt || this.user.certIssuedAt
        }

        // 同步写回 localStorage，供 signature.ts 使用
        try {
          const rawStr = localStorage.getItem('user')
          const raw = rawStr ? JSON.parse(rawStr) : {}
          raw.userId = raw.userId ?? this.user.id
          raw.id = raw.id ?? this.user.id
          raw.certStatus = this.user.certStatus
          raw.certFp = this.user.certFp
          raw.certExpiry = this.user.certExpiry
          raw.certIssuedAt = this.user.certIssuedAt
          localStorage.setItem('user', JSON.stringify(raw))
        } catch {
          // ignore
        }
      } catch {
        // ignore：PKI 不可用时保留 /api/auth/me 的状态
      }
    },

    // 从 localStorage 恢复登录状态
    async initAuth() {
      const token = localStorage.getItem('token')
      if (token) {
        this.token = token
        try {
          const user = await authApi.getCurrentUser()
          this.user = mapApiUserToUser(user)
          // 登录态恢复时也刷新一次证书状态，避免显示滞后
          await this.refreshCertStatusFromPki()
          this.isLoggedIn = true
        } catch (error) {
          // token 无效，清除
          this.logout()
        }
      }
    },

    // 登录
    async login(username: string, password: string) {
      try {
        const response = await authApi.login({ username, password })
        this.token = response.token
        localStorage.setItem('token', response.token)
        
        // 获取用户信息
        const user = await authApi.getCurrentUser()
        this.user = mapApiUserToUser(user)
        // 登录后立刻刷新一次证书状态，避免 UI 显示“审核中”跳到“已签发”
        await this.refreshCertStatusFromPki()
        this.isLoggedIn = true
        
        return { success: true }
      } catch (error: any) {
        return { success: false, error: error.message || '登录失败' }
      }
    },

    // 注册
    async register(data: {
      username: string
      password: string
      realName: string
      idNumber?: string
      email?: string
      role?: 'BUYER' | 'CREATOR'
    }) {
      try {
        await authApi.register(data)
        return { success: true }
      } catch (error: any) {
        return { success: false, error: error.message || '注册失败' }
      }
    },

    // 登出
    logout() {
      this.isLoggedIn = false
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      invalidateCertCache()
      router.push('/login')
    },

    // 刷新用户信息
    async refreshUser() {
      try {
        const user = await authApi.getCurrentUser()
        this.user = mapApiUserToUser(user)
        await this.refreshCertStatusFromPki()
      } catch (error) {
        this.logout()
      }
    },

    setCartCount(count: number) {
      this.cartCount = count
    }
  }
})
