import request from './request'
import type { LoginRequest, LoginResponse, RegisterRequest, User } from './types'

// 认证相关 API
export const authApi = {
  // 登录
  login(data: LoginRequest): Promise<LoginResponse> {
    return request.post('/api/auth/login', data)
  },

  // 注册
  register(data: RegisterRequest): Promise<User> {
    return request.post('/api/auth/register', data)
  },

  // 获取当前用户信息
  getCurrentUser(): Promise<User> {
    return request.get('/api/auth/me')
  },

  // 更新当前用户信息
  updateProfile(data: { email?: string }): Promise<User> {
    return request.put('/api/auth/me', data)
  }
}
