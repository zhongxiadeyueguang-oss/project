import { test, expect } from '@playwright/test'
import { loginAs } from './helpers'

test.describe('学生端', () => {
  test('岗位大厅展示统计、分类与岗位卡片', async ({ page }) => {
    await loginAs(page, 'student')
    await expect(page.locator('.banner')).toBeVisible()
    await expect(page.getByText(/在架岗位|在招岗位/).first()).toBeVisible()
    await expect(page.locator('.el-empty')).toHaveCount(0)
    const detailBtns = page.getByRole('button', { name: '查看详情' })
    await expect(detailBtns.first()).toBeVisible()
    expect(await detailBtns.count()).toBeGreaterThanOrEqual(3)
  })

  test('岗位详情页展示岗位信息与申请入口', async ({ page }) => {
    await loginAs(page, 'student')
    await page.getByRole('button', { name: '查看详情' }).first().click()
    await page.waitForURL(/\/jobs\/\d+/)
    await expect(page.getByText('岗位描述').first()).toBeVisible()
    await expect(page.getByText('任职要求').first()).toBeVisible()
    await expect(page.locator('.el-message--error')).toHaveCount(0)
  })

  test('我的申请、打卡考勤、薪资记录页面正常渲染', async ({ page }) => {
    await loginAs(page, 'student')

    await page.goto('/applications')
    await expect(page.getByText('我的申请').first()).toBeVisible()
    await expect(page.locator('.el-message--error')).toHaveCount(0)

    await page.goto('/checkin')
    await expect(page.getByText('打卡考勤').first()).toBeVisible()

    await page.goto('/salary')
    await expect(page.getByText('薪资记录').first()).toBeVisible()

    await page.goto('/reviews')
    await expect(page.getByText('我的评价').first()).toBeVisible()
  })

  test('公告中心、消息中心、个人中心、账号安全可用', async ({ page }) => {
    await loginAs(page, 'student')

    await page.goto('/notices')
    await expect(page.getByText('公告中心').first()).toBeVisible()

    await page.goto('/messages')
    await expect(page.getByText('消息中心').first()).toBeVisible()

    await page.goto('/profile')
    await expect(page.getByText('个人中心').first()).toBeVisible()

    await page.goto('/security')
    await expect(page.getByText('账号安全').first()).toBeVisible()
  })

  test('消息中心可标记已读', async ({ page }) => {
    await loginAs(page, 'student')
    await page.goto('/messages')
    const items = page.locator('.msg-item')
    if (await items.count()) {
      await items.first().click()
      await expect(page.locator('.el-dialog')).toBeVisible()
      await page.keyboard.press('Escape')
    }
  })
})
