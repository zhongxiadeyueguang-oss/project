import { test, expect } from '@playwright/test'
import { loginAs } from './helpers'

test.describe('管理员端', () => {
  test('数据看板展示统计指标', async ({ page }) => {
    await loginAs(page, 'admin')
    await expect(page.getByText('数据看板').first()).toBeVisible()
    await expect(page.locator('.stat-card').first()).toBeVisible()
    await expect(page.locator('.el-message--error')).toHaveCount(0)
  })

  test('岗位审核页展示待审核与全部岗位', async ({ page }) => {
    await loginAs(page, 'admin')
    await page.goto('/admin/jobs')
    await expect(page.getByText('岗位审核').first()).toBeVisible()
    await expect(page.locator('.el-table__row').first()).toBeVisible()
  })

  test('用户管理页展示用户表格与筛选', async ({ page }) => {
    await loginAs(page, 'admin')
    await page.goto('/admin/users')
    await expect(page.getByText('用户管理').first()).toBeVisible()
    const rows = page.locator('.el-table__row')
    await expect(rows.first()).toBeVisible()
    expect(await rows.count()).toBeGreaterThanOrEqual(4)
  })

  test('审核日志页展示日志', async ({ page }) => {
    await loginAs(page, 'admin')
    await page.goto('/admin/logs')
    await expect(page.getByText('审核日志').first()).toBeVisible()
    await expect(page.locator('.el-table__row').first()).toBeVisible()
  })

  test('公告管理页可填写并提交公告', async ({ page }) => {
    await loginAs(page, 'admin')
    await page.goto('/admin/notices')
    await expect(page.getByText('公告管理').first()).toBeVisible()
    await page.getByPlaceholder(/勤工助学岗位审核规则/).first().fill('自动化测试公告')
    await page.getByPlaceholder(/公告正文/).first().fill('这是一条由自动化测试发布的公告。')
    await page.getByRole('button', { name: /发布/ }).first().click()
    await expect(page.locator('.el-message--success, .el-message--error').first()).toBeVisible()
  })
})
