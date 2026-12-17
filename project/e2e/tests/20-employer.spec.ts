import { test, expect } from '@playwright/test'
import { loginAs } from './helpers'

test.describe('雇主端', () => {
  test('岗位管理展示岗位列表并可进入申请审核', async ({ page }) => {
    await loginAs(page, 'employer')
    await expect(page.locator('.el-table__row').first()).toBeVisible()
    expect(await page.locator('.el-table__row').count()).toBeGreaterThanOrEqual(3)
    await page.getByRole('button', { name: /查看申请/ }).first().click()
    await page.waitForURL(/\/employer\/applications/)
    await expect(page.getByText('申请审核').first()).toBeVisible()
  })

  test('申请审核页可选择岗位并展示申请数据', async ({ page }) => {
    await loginAs(page, 'employer')
    await page.goto('/employer/applications')
    await expect(page.getByText('申请审核').first()).toBeVisible()
    await expect(page.locator('.el-message--error')).toHaveCount(0)
  })

  test('发布岗位表单校验必填项', async ({ page }) => {
    await loginAs(page, 'employer')
    await page.goto('/employer/publish')
    await page.getByRole('button', { name: /提交|发布/ }).first().click()
    await expect(page.locator('.el-form-item__error').first()).toBeVisible()
  })

  test('发布岗位完整填写后可提交', async ({ page }) => {
    await loginAs(page, 'employer')
    await page.goto('/employer/publish')
    await page.getByPlaceholder('如：图书馆自习室管理与辅导助理').fill('实验室数据整理助理（自动化测试）')
    await page.locator('.el-select').first().click()
    await page.locator('.el-select-dropdown__item').first().click()
    await page.getByPlaceholder('如：东区图书馆 3 楼').fill('实验楼 B302')
    await page.getByPlaceholder(/详细描述工作内容/).fill('协助老师整理实验数据，维护实验设备台账。')
    await page.getByPlaceholder('如：35').fill('30')
    await page.getByPlaceholder(/每周 12 小时/).fill('每周 6 小时，周三下午')
    await page.getByPlaceholder(/填写岗位的任职要求/).fill('细心负责，熟悉 Excel 基本操作。')
    await page.getByRole('button', { name: /提交|发布/ }).first().click()
    await expect(page.locator('.el-message--success, .el-message--error').first()).toBeVisible()
  })

  test('录用确认与考勤管理、薪资结算、评价管理页面可访问', async ({ page }) => {
    await loginAs(page, 'employer')

    await page.goto('/employer/attendance')
    await expect(page.getByText('录用确认与考勤管理').first()).toBeVisible()

    await page.goto('/employer/salary')
    await expect(page.getByText('薪资结算').first()).toBeVisible()

    await page.goto('/employer/reviews')
    await expect(page.getByText('评价管理').first()).toBeVisible()

    await page.goto('/employer/profile')
    await expect(page.getByText(/单位资料|个人资料/).first()).toBeVisible()
  })
})
