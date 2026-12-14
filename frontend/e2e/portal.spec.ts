import { test, expect, type Page } from '@playwright/test'

async function login(page: Page, account: string, role: string) {
  await page.getByRole('button', { name: '登录 / 注册' }).click()
  const dialog = page.getByRole('dialog')
  await dialog.getByLabel('账号', { exact: true }).fill(account)
  await dialog.getByLabel('密码', { exact: true }).fill('EstateDemo123')
  await dialog.getByLabel('账户角色').selectOption(role)
  await dialog.getByRole('button', { name: '登录', exact: true }).click()
  await expect(dialog).not.toBeVisible()
  await expect(page.getByRole('button', { name: '退出', exact: true })).toBeVisible()
}

test('新门户：房源浏览、客户预约、经纪人审批', async ({ page }) => {
  await page.goto('/app/index.html')
  await expect(page.getByRole('heading', { name: '寻找下一处理想居所。' })).toBeVisible()
  await expect(page.locator('.listing-card')).toHaveCount(3)
  await page.screenshot({ path: '../target/portal-preview.png', fullPage: true })

  await page.getByRole('button', { name: '新房', exact: true }).click()
  await expect(page.locator('.listing-card')).toHaveCount(1)
  await login(page, 'buyer', '普通用户')
  await page.locator('.listing-card').filter({ hasText: '城央 · 天际新居' }).click()
  await page.getByRole('dialog').getByRole('button', { name: '预约看房' }).click()
  await page.getByRole('dialog').getByLabel('联系电话').fill('13800000003')
  await page.getByRole('dialog').getByLabel('预约留言').fill('CI 自动化演示预约')
  await page.getByRole('dialog').getByRole('button', { name: '确认提交' }).click()
  await expect(page.getByRole('dialog')).not.toBeVisible()
  await page.getByRole('button', { name: /我的预约/ }).click()
  const customerRow = page.getByRole('row').filter({ hasText: '城央 · 天际新居' })
  await expect(customerRow).toContainText('申请')

  await page.getByRole('button', { name: '退出', exact: true }).click()
  await login(page, 'agent', '经纪人')
  await page.getByRole('button', { name: /预约处理/ }).click()
  const agentRow = page.getByRole('row').filter({ hasText: '城央 · 天际新居' })
  await agentRow.getByRole('button', { name: '同意', exact: true }).click()
  await page.getByRole('dialog').getByLabel('处理说明（选填）').fill('预约已确认')
  await page.getByRole('dialog').getByRole('button', { name: '确认操作' }).click()
  await expect(agentRow).toContainText('预约已确认')
  await expect(agentRow.locator('.tag')).toHaveText('同意')
  await page.screenshot({ path: '../target/workspace-preview.png', fullPage: true })
})
