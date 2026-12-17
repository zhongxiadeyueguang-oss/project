import { Page, expect } from '@playwright/test'

export async function login(page: Page, username: string, password: string) {
  await page.goto('/login')
  await page.addStyleTag({ content: '*{animation:none!important;transition:none!important;scroll-behavior:auto!important}' })
  await page.getByPlaceholder('请输入用户名').fill(username)
  await page.getByPlaceholder('请输入密码').fill(password)
  await page.locator('.submit-btn').click({ force: true })
}

export async function loginAs(page: Page, role: 'student' | 'employer' | 'admin') {
  const map = {
    student: { username: 'student1', password: '123456', url: /\/jobs/ },
    employer: { username: 'employer1', password: '123456', url: /\/employer\/jobs/ },
    admin: { username: 'admin', password: 'admin123', url: /\/admin\/dashboard/ }
  }
  const cfg = map[role]
  await login(page, cfg.username, cfg.password)
  await page.waitForURL(cfg.url, { timeout: 15000 })
  await page.waitForLoadState('networkidle')
}

export async function expectNoToastError(page: Page) {
  await expect(page.locator('.el-message--error')).toHaveCount(0)
}
