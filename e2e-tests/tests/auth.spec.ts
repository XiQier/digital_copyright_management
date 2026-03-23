import { expect, test } from '@playwright/test'
import { ACCOUNTS, uiLogin } from './helpers/app-helper'

test.describe('认证流程', () => {
  test('根路由会按登录态跳转到登录页', async ({ page }) => {
    await page.goto('/')
    await expect(page).toHaveURL(/\/login$/, { timeout: 10000 })
  })

  test('访客访问受保护页面会跳转到登录页', async ({ page }) => {
    await page.goto('/creator/works')
    await expect(page).toHaveURL(/\/login(?:\?.*)?$/, { timeout: 10000 })
  })

  test('新用户可以提交实名注册申请', async ({ page }) => {
    const suffix = Date.now()

    await page.goto('/register')
    await page.getByTestId('register-username').fill(`e2e_user_${suffix}`)
    await page.getByTestId('register-password').fill('Test123456')
    await page.getByTestId('register-confirm-password').fill('Test123456')
    await page.getByTestId('register-real-name').fill(`测试用户${suffix}`)
    await page.getByTestId('register-id-number').fill(`ID${suffix}`)
    await page.getByTestId('register-email').fill(`e2e_${suffix}@example.com`)
    await page.getByTestId('register-submit').click()

    await expect(page.getByTestId('register-go-login')).toBeVisible({ timeout: 10000 })
  })

  test('错误密码会停留在登录页并显示错误提示', async ({ page }) => {
    await page.goto('/login')
    await page.getByTestId('login-username').fill(ACCOUNTS.buyer.username)
    await page.getByTestId('login-password').fill('WrongPassword123')
    await page.getByTestId('login-submit').click()

    await expect(page).toHaveURL(/\/login$/, { timeout: 10000 })
    await expect(page.locator('.text-red-600').first()).toBeVisible({ timeout: 10000 })
  })

  test('创作者登录后会进入作品管理页', async ({ page }) => {
    await uiLogin(page, ACCOUNTS.creator)
    await expect(page).toHaveURL(/\/creator\/works$/, { timeout: 10000 })
  })

  test('买家访问创作者路由会被拦截', async ({ page }) => {
    await uiLogin(page, ACCOUNTS.buyer)
    await page.goto('/creator/works')
    await expect(page).toHaveURL(/\/works$/, { timeout: 10000 })
  })

  test('创作者访问买家专属路由会被拦截', async ({ page }) => {
    await uiLogin(page, ACCOUNTS.creator)
    await page.goto('/cart')
    await expect(page).toHaveURL(/\/creator\/works$/, { timeout: 10000 })
  })

  test('管理员登录后会进入管理后台', async ({ page }) => {
    await uiLogin(page, ACCOUNTS.admin)
    await expect(page).toHaveURL(/\/admin\/users$/, { timeout: 10000 })
  })

  test('不存在的路由会展示404页面', async ({ page }) => {
    await page.goto('/missing-route-for-e2e')
    await expect(page.getByText('404')).toBeVisible({ timeout: 10000 })
    await expect(page.getByText('页面不存在')).toBeVisible({ timeout: 10000 })
  })
})
