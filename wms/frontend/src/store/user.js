import { defineStore } from 'pinia'
import { getProfile, login as loginApi, logout as logoutApi } from '@/api'
import { hasAnyPerm, hasPerm } from '@/utils/perms'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: sessionStorage.getItem('wms_token') || '',
    user: JSON.parse(sessionStorage.getItem('wms_user') || 'null'),
    scope: JSON.parse(sessionStorage.getItem('wms_scope') || 'null')
  }),
  getters: {
    displayName: (state) => state.user?.realName || state.user?.username || '未登录',
    roleLabel: (state) => state.user?.roleName || state.user?.role || '未知角色',
    warehouseName: (state) => state.user?.warehouseName || '未分配仓库',
    // 是否具有跨仓数据范围（由角色的 * 或 warehouse:all 权限决定）
    isAdmin: (state) => !!state.user?.scopeAll,
    permissions: (state) => state.user?.permissions || [],
    scopeWarehouseId: (state) => (state.user?.scopeAll
      ? (state.scope?.id ?? null)
      : (state.user?.warehouseId ?? null)),
    scopeName: (state) => (state.user?.scopeAll
      ? (state.scope?.name || '全部仓库')
      : (state.user?.warehouseName || '未分配仓库')),
    can: (state) => (perm) => hasPerm(state.user?.permissions, perm),
    canAny: (state) => (perms) => hasAnyPerm(state.user?.permissions, perms)
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.user = data.user
      this.scope = null
      sessionStorage.setItem('wms_token', data.token)
      sessionStorage.setItem('wms_user', JSON.stringify(data.user))
      sessionStorage.removeItem('wms_scope')
    },
    /**
     * 每次进入系统重新拉取账号信息，确保角色/权限调整后及时生效
     */
    async refreshProfile() {
      if (!this.token) return null
      const data = await getProfile()
      if (!data) return null
      this.user = { ...(this.user || {}), ...data }
      sessionStorage.setItem('wms_user', JSON.stringify(this.user))
      return this.user
    },
    setScope(scope) {
      this.scope = scope
      sessionStorage.setItem('wms_scope', JSON.stringify(scope))
    },
    /**
     * 先通知后端递增 token_version 使当前 token 立即失效，
     * 再清本地会话。后端可能返回 401（token 已过期），忽略之。
     */
    async logout() {
      if (this.token) {
        try {
          await logoutApi()
        } catch (e) {
          // token 已过期、网络错误等都不影响本地登出
        }
      }
      this.token = ''
      this.user = null
      this.scope = null
      sessionStorage.removeItem('wms_token')
      sessionStorage.removeItem('wms_user')
      sessionStorage.removeItem('wms_scope')
    }
  }
})
