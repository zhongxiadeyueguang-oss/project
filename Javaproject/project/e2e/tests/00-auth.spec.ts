import { test, expect } from '@playwright/test'
import { loginAs } from './helpers'

test.describe('登录与注册', () => {
  test('登录页展示品牌、表单与注册入口', async ({ page }) => {
    await page.goto('/login')
    await expect(page.getByText('勤工云').first()).toBeVisible()
    await expect(page.getByPlaceholder('请输入用户名')).toBeVisible()
    await expect(page.getByPlaceholder('请输入密码')).toBeVisible()
    await expect(page.getByRole('button', { name: /登\s*录/ })).toBeVisible()
    await expect(page.getByText('学生注册')).toBeVisible()
    await expect(page.getByText('岗位负责人注册')).toBeVisible()
  })

  test('错误密码给出提示且停留在登录页', async ({ page }) => {
    await page.goto('/login')
    await page.getByPlaceholder('请输入用户名').fill('student1')
    await page.getByPlaceholder('请输入密码').fill('wrong-password')
    await page.locator('.submit-btn').click()
    await expect(page.locator('.el-message--error').first()).toBeVisible()
    await expect(page).toHaveURL(/\/login/)
  })

  test('三种角色登录后进入各自首页', async ({ page }) => {
    await loginAs(page, 'student')
    await expect(page.getByText('岗位大厅').first()).toBeVisible()

    await page.context().clearCookies()
    await page.evaluate(() => localStorage.clear())
    await loginAs(page, 'employer')
    await expect(page.getByText('我的岗位').first()).toBeVisible()

    await page.evaluate(() => localStorage.clear())
    await loginAs(page, 'admin')
    await expect(page.getByText('数据看板').first()).toBeVisible()
  })
})
