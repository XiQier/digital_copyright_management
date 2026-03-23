import { APIRequestContext, expect, Page } from '@playwright/test'

export const API_BASE_URL = process.env.API_BASE_URL || 'http://localhost:8080'

export type AccountKey = 'buyer' | 'creator' | 'admin'

export interface TestAccount {
  username: string
  password: string
  role: 'BUYER' | 'CREATOR' | 'ADMIN'
  landingPath: string
}

export const ACCOUNTS: Record<AccountKey, TestAccount> = {
  buyer: {
    username: 'xiqi123',
    password: '12345678',
    role: 'BUYER',
    landingPath: '/works'
  },
  creator: {
    username: 'creator_1',
    password: '12345678',
    role: 'CREATOR',
    landingPath: '/creator/works'
  },
  admin: {
    username: 'admin',
    password: '12345678',
    role: 'ADMIN',
    landingPath: '/admin/users'
  }
}

type ApiEnvelope<T> = {
  code: number
  msg?: string
  data: T
}

export const ONE_BY_ONE_PNG = {
  name: 'e2e.png',
  mimeType: 'image/png',
  buffer: Buffer.from(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO0B9pQAAAAASUVORK5CYII=',
    'base64'
  )
}

export async function unwrapApi<T>(promise: Promise<any>): Promise<T> {
  const response = await promise
  const body = (await response.json()) as ApiEnvelope<T>
  if (!response.ok() || body.code !== 0) {
    throw new Error(body.msg || `API request failed with status ${response.status()}`)
  }
  return body.data
}

export async function loginApi(request: APIRequestContext, account: TestAccount): Promise<string> {
  const data = await unwrapApi<{ token: string }>(
    request.post(`${API_BASE_URL}/api/auth/login`, {
      data: {
        username: account.username,
        password: account.password
      }
    })
  )
  return data.token
}

export async function getCurrentUser(request: APIRequestContext, token: string): Promise<any> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/auth/me`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function getActiveCert(request: APIRequestContext, token: string, userId: string): Promise<any> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/pki/active/${userId}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function listMyWorks(request: APIRequestContext, token: string): Promise<any[]> {
  const data = await unwrapApi<{ records?: any[]; list?: any[] }>(
    request.get(`${API_BASE_URL}/api/works/me?page=1&pageSize=100`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
  return data.records || data.list || []
}

export async function getWorkById(request: APIRequestContext, token: string, workId: string): Promise<any> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/works/${workId}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function listCartItems(request: APIRequestContext, token: string): Promise<any[]> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/trade/cart/list`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function clearCart(request: APIRequestContext, token: string): Promise<void> {
  const items = await listCartItems(request, token)
  for (const item of items) {
    const cartItemId = String(item.id || item.cartItemId || '')
    if (!cartItemId) continue
    const response = await request.delete(`${API_BASE_URL}/api/trade/cart/${cartItemId}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    const body = (await response.json()) as ApiEnvelope<null>
    if (!response.ok() || body.code !== 0) {
      throw new Error(body.msg || `Failed to clear cart item ${cartItemId}`)
    }
  }
}

export async function getOrderById(request: APIRequestContext, token: string, orderId: string): Promise<any> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/trade/orders/${orderId}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function listLicenses(request: APIRequestContext, token: string): Promise<any[]> {
  const data = await unwrapApi<{ records?: any[]; list?: any[] }>(
    request.get(`${API_BASE_URL}/api/trade/licenses/me?page=1&pageSize=100`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
  return data.records || data.list || []
}

export async function listContracts(request: APIRequestContext, token: string): Promise<any[]> {
  const data = await unwrapApi<any[] | { records?: any[]; list?: any[] }>(
    request.get(`${API_BASE_URL}/api/contracts/my?page=1&pageSize=100`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
  if (Array.isArray(data)) return data
  return data.records || data.list || []
}

export async function getContract(request: APIRequestContext, token: string, contractId: string): Promise<any> {
  return unwrapApi(
    request.get(`${API_BASE_URL}/api/contracts/${contractId}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
  )
}

export async function uiLogin(page: Page, account: TestAccount): Promise<void> {
  await page.goto('/login')
  await page.getByTestId('login-username').fill(account.username)
  await page.getByTestId('login-password').fill(account.password)
  await page.getByTestId('login-submit').click()
  const escapedPath = account.landingPath.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  await expect(page).toHaveURL(new RegExp(`${escapedPath}$`), { timeout: 15000 })
}

export async function ensureLocalKeyPair(page: Page): Promise<void> {
  await page.goto('/security')

  const publicKeyField = page.locator('textarea').first()
  const clearKeyButton = page.getByRole('button', { name: /清除私钥/ })
  if ((await clearKeyButton.count()) > 0 && await clearKeyButton.isVisible().catch(() => false)) {
    await clearKeyButton.click()
    await page.getByRole('button', { name: /确认清除/ }).click()
  }

  const generateButton = page.getByTestId('security-generate-key')
  await expect(generateButton).toBeVisible({ timeout: 15000 })

  const bindResponsePromise = page.waitForResponse(
    (response) =>
      response.request().method() === 'POST' &&
      response.url().includes('/api/pki/bind-public-key'),
    { timeout: 15000 }
  )
  await generateButton.click()
  const bindResponse = await bindResponsePromise
  const bindBody = (await bindResponse.json()) as ApiEnvelope<any>
  if (!bindResponse.ok() || bindBody.code !== 0) {
    throw new Error(bindBody.msg || 'Failed to bind generated key pair')
  }

  await expect(publicKeyField).toBeVisible({ timeout: 30000 })
  await expect
    .poll(async () => {
      try {
        return (await publicKeyField.inputValue()).trim().length
      } catch {
        return 0
      }
    }, { timeout: 30000 })
    .toBeGreaterThan(50)
}

export async function fillWorkForm(page: Page, title: string, price: string, description: string): Promise<void> {
  await page.goto('/creator/works/new')

  await page.getByRole('textbox', { name: /作品标题/ }).fill(title)
  await page.getByRole('textbox', { name: /授权价格/ }).fill(price)
  await page.locator('textarea').first().fill(description)
  await page.locator('input[type="file"]').setInputFiles(ONE_BY_ONE_PNG)
}
