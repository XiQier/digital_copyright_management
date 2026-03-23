import { expect, test } from '@playwright/test'
import {
  ACCOUNTS,
  clearCart,
  ensureLocalKeyPair,
  fillWorkForm,
  getActiveCert,
  getContract,
  getCurrentUser,
  getOrderById,
  getWorkById,
  listCartItems,
  listContracts,
  listLicenses,
  listMyWorks,
  loginApi,
  uiLogin
} from './helpers/app-helper'

test.describe.serial('跨角色版权交易全链路', () => {
  const workTitle = `E2E作品-${Date.now()}`
  const workDescription = `Playwright 自动化创建的作品 ${Date.now()}`

  let workId = ''
  let orderId = ''
  let contractId = ''

  test('创作者上传作品并提交审核', async ({ page, request }) => {
    const creatorToken = await loginApi(request, ACCOUNTS.creator)
    const creator = await getCurrentUser(request, creatorToken)

    await uiLogin(page, ACCOUNTS.creator)
    await ensureLocalKeyPair(page)

    await expect
      .poll(async () => {
        const cert = await getActiveCert(request, creatorToken, String(creator.id))
        return cert?.id ? String(cert.id) : ''
      }, { timeout: 30000 })
      .not.toBe('')

    await fillWorkForm(page, workTitle, '88.80', workDescription)
    await page.getByRole('button', { name: /保存草稿|保存修改/ }).click()
    await expect(page.locator('.el-dialog')).toBeVisible({ timeout: 15000 })

    await expect
      .poll(async () => {
        const works = await listMyWorks(request, creatorToken)
        const created = works.find((work) => work.title === workTitle)
        return created?.id ? String(created.id) : ''
      }, { timeout: 20000 })
      .not.toBe('')

    const createdWork = (await listMyWorks(request, creatorToken)).find((work) => work.title === workTitle)
    workId = String(createdWork.id)

    await page.goto(`/creator/works/${workId}`)
    const submitAuditResponsePromise = page.waitForResponse(
      (response) =>
        response.request().method() === 'POST' &&
        response.url().includes(`/api/works/${workId}/submit-audit`),
      { timeout: 10000 }
    )
    await page.getByRole('button', { name: /提交审核/ }).click()
    const submitAuditResponse = await submitAuditResponsePromise
    const submitAuditBody = await submitAuditResponse.json()
    expect(submitAuditBody.code, JSON.stringify(submitAuditBody)).toBe(0)

    await expect
      .poll(async () => {
        const work = await getWorkById(request, creatorToken, workId)
        return work.status
      }, { timeout: 20000 })
      .toBe('PENDING_AUDIT')
  })

  test('管理员审核通过作品', async ({ page, request }) => {
    expect(workId).not.toBe('')

    const creatorToken = await loginApi(request, ACCOUNTS.creator)

    await uiLogin(page, ACCOUNTS.admin)
    await page.goto(`/admin/works/${workId}`)
    await page.getByTestId('admin-audit-approve-option').click()
    await page.getByTestId('admin-audit-submit').click()

    await expect
      .poll(async () => {
        const work = await getWorkById(request, creatorToken, workId)
        return work.status
      }, { timeout: 20000 })
      .toBe('ONLINE')
  })

  test('创作者可以完成作品确权上链', async ({ page, request }) => {
    expect(workId).not.toBe('')

    const creatorToken = await loginApi(request, ACCOUNTS.creator)

    await uiLogin(page, ACCOUNTS.creator)
    await ensureLocalKeyPair(page)
    await page.goto(`/creator/works/${workId}/evidence`)
    await page.getByTestId('work-onchain').click()

    await expect
      .poll(async () => {
        const work = await getWorkById(request, creatorToken, workId)
        return work.evidenceId ? String(work.evidenceId) : ''
      }, { timeout: 30000 })
      .not.toBe('')
  })

  test('买家可以下单、签署授权条款并完成支付', async ({ page, request }) => {
    expect(workId).not.toBe('')

    const buyerToken = await loginApi(request, ACCOUNTS.buyer)
    const buyer = await getCurrentUser(request, buyerToken)

    await clearCart(request, buyerToken)
    await uiLogin(page, ACCOUNTS.buyer)
    await ensureLocalKeyPair(page)

    await expect
      .poll(async () => {
        const cert = await getActiveCert(request, buyerToken, String(buyer.id))
        return cert?.id ? String(cert.id) : ''
      }, { timeout: 30000 })
      .not.toBe('')

    await page.goto('/works')
    await page.getByTestId('works-search').fill(workTitle)

    const workCard = page.locator('[data-testid^="market-work-"]').filter({ hasText: workTitle }).first()
    await expect(workCard).toBeVisible({ timeout: 15000 })
    await workCard.locator('[data-testid^="add-to-cart-"]').click()
    await expect
      .poll(async () => {
        const items = await listCartItems(request, buyerToken)
        return items.some((item) => String(item.workId) === workId)
      }, { timeout: 10000 })
      .toBe(true)

    await page.goto('/cart')
    await page.getByTestId('cart-checkout').click()
    await expect(page).toHaveURL(/\/orders\/[^/]+$/, { timeout: 15000 })

    orderId = page.url().split('/orders/')[1].split(/[?#]/)[0]
    await page.getByTestId('order-sign-terms').click()

    await expect
      .poll(async () => {
        const order = await getOrderById(request, buyerToken, orderId)
        return Boolean(order.termsSigned)
      }, { timeout: 20000 })
      .toBe(true)

    await page.getByTestId('order-pay').click()

    await expect
      .poll(async () => {
        const order = await getOrderById(request, buyerToken, orderId)
        return order.status
      }, { timeout: 20000 })
      .toBe('PAID')

    await expect
      .poll(async () => {
        const licenses = await listLicenses(request, buyerToken)
        const license = licenses.find((item) => String(item.orderId) === orderId)
        if (license?.contractId) return String(license.contractId)

        const contracts = await listContracts(request, buyerToken)
        const contract = contracts.find((item) => String(item.orderId) === orderId)
        return contract?.id || contract?.contractId
          ? String(contract.id || contract.contractId)
          : ''
      }, { timeout: 20000 })
      .not.toBe('')

    const license = (await listLicenses(request, buyerToken)).find((item) => String(item.orderId) === orderId)
    if (license?.contractId) {
      contractId = String(license.contractId)
    } else {
      const contract = (await listContracts(request, buyerToken)).find((item) => String(item.orderId) === orderId)
      contractId = String(contract?.id || contract?.contractId || '')
    }
    expect(contractId).not.toBe('')

    await page.goto('/licenses')
    await expect(page.locator('.license-card').filter({ hasText: orderId }).first()).toBeVisible({ timeout: 10000 })
    await expect(page.getByText(workTitle).first()).toBeVisible({ timeout: 10000 })
  })

  test('买家可以签署合同', async ({ page, request }) => {
    expect(contractId).not.toBe('')

    const buyerToken = await loginApi(request, ACCOUNTS.buyer)
    await uiLogin(page, ACCOUNTS.buyer)
    await ensureLocalKeyPair(page)
    await page.goto(`/contracts/${contractId}`)
    await page.getByTestId('contract-sign').click()

    await expect
      .poll(async () => {
        const contract = await getContract(request, buyerToken, contractId)
        return Boolean(contract.buyerSigned)
      }, { timeout: 20000 })
      .toBe(true)
  })

  test('创作者可以完成合同签署并生成链上存证', async ({ page, request }) => {
    expect(contractId).not.toBe('')

    const creatorToken = await loginApi(request, ACCOUNTS.creator)
    await uiLogin(page, ACCOUNTS.creator)
    await ensureLocalKeyPair(page)
    await page.goto(`/contracts/${contractId}`)
    await page.getByTestId('contract-sign').click()

    await expect
      .poll(async () => {
        const contract = await getContract(request, creatorToken, contractId)
        return contract.status
      }, { timeout: 20000 })
      .toBe('SIGNED')

    await page.getByTestId('contract-onchain').click()

    await expect
      .poll(async () => {
        const contract = await getContract(request, creatorToken, contractId)
        return contract.evidenceTxHash ? String(contract.evidenceTxHash) : ''
      }, { timeout: 30000 })
      .not.toBe('')
  })
})
