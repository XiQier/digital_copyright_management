import request from './request'
import type { CartItem, Order, LicenseToken, PageResponse } from './types'

// 交易相关 API
export const tradeApi = {
  // 添加到购物车（workId 使用字符串避免精度损失）
  addToCart(workId: number | string, quantity: number = 1): Promise<void> {
    return request.post('/api/trade/cart/add', null, {
      params: { workId: String(workId), quantity }
    })
  },

  // 获取购物车列表
  getCartList(): Promise<CartItem[]> {
    return request.get('/api/trade/cart/list')
  },

  // 从购物车移除（cartItemId 使用字符串避免精度损失）
  removeFromCart(cartItemId: number | string): Promise<void> {
    return request.delete(`/api/trade/cart/${String(cartItemId)}`)
  },

  // 创建订单（cartItemIds 使用字符串数组避免精度损失）
  createOrder(cartItemIds: (number | string)[]): Promise<Order> {
    // 转换为字符串数组，避免大整数精度损失
    const ids = cartItemIds.map(id => String(id))
    return request.post('/api/trade/order/create', ids)
  },

  // 获取订单列表
  getOrders(): Promise<Order[]> {
    return request.get('/api/trade/orders')
  },

  // 获取订单详情（orderId 使用字符串避免精度损失）
  getOrderById(orderId: number | string): Promise<Order> {
    return request.get(`/api/trade/orders/${String(orderId)}`)
  },

  // 签署授权条款（需要签名，orderId 使用字符串避免精度损失）
  signLicenseTerms(
    orderId: number | string,
    termsVersion: string = 'v1.0',
    scope: string = 'SELF',
    signature?: {
      certFp: string
      signPayloadHash?: string
      signature?: string
    }
  ): Promise<{ orderId: number; termsSigned: boolean }> {
    const headers: Record<string, string> = {}
    if (signature) {
      headers['X-Cert-Fp'] = signature.certFp
      if (signature.signPayloadHash) headers['X-Sign-Payload-Hash'] = signature.signPayloadHash
      if (signature.signature) headers['X-Signature'] = signature.signature
    }
    return request.post(`/api/trade/orders/${String(orderId)}/license-terms/sign`, undefined, {
      params: { termsVersion, licenseScope: scope },
      headers
    })
  },

  // 模拟支付（orderId 使用字符串避免精度损失）
  mockPay(orderId: number | string): Promise<Order> {
    return request.post(`/api/trade/order/pay/${String(orderId)}`)
  },

  // 查询我的授权令牌
  getMyLicenses(params?: {
    page?: number
    pageSize?: number
  }): Promise<PageResponse<LicenseToken>> {
    return request.get('/api/trade/licenses/me', { params })
  },

  // 检查是否已签署授权条款
  async hasSignedLicenseTerms(orderId: number): Promise<boolean> {
    try {
      // 通过订单详情或其他方式判断，这里简化处理
      await this.getOrderById(orderId)
      // 如果有签署记录，返回true（实际应该调用专门的接口）
      return false // 简化处理，实际需要后端提供接口
    } catch {
      return false
    }
  }
}
