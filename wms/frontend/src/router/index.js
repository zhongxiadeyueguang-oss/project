import { createRouter, createWebHistory } from 'vue-router'
import { hasAnyPerm, hasPerm } from '@/utils/perms'

const menuRoutes = [
  { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '库存看板', perm: 'dashboard:view' } },
  { path: 'inbound', component: () => import('@/views/inbound/index.vue'), meta: { title: '入库管理', perm: 'inbound:view' } },
  { path: 'outbound', component: () => import('@/views/outbound/index.vue'), meta: { title: '出库管理', perm: 'outbound:view' } },
  { path: 'inventory', component: () => import('@/views/inventory/index.vue'), meta: { title: '库存查询', perm: 'inventory:view' } },
  { path: 'location', component: () => import('@/views/location/index.vue'), meta: { title: '库位可视化', perm: 'location:view' } },
  { path: 'stocktake', component: () => import('@/views/stocktake/index.vue'), meta: { title: '盘点作业', perm: 'stocktake:view' } },
  { path: 'settlement', component: () => import('@/views/settlement/index.vue'), meta: { title: '结算对账', perm: 'settlement:view' } },
  {
    path: 'system',
    component: () => import('@/views/system/index.vue'),
    meta: { title: '系统管理', perms: ['user:manage', 'basedata:manage', 'role:manage', 'audit:view'] }
  },
  { path: 'no-permission', component: () => import('@/views/NoPermission.vue'), meta: { title: '无可用权限' } },
  { path: 'not-found', component: () => import('@/views/NotFound.vue'), meta: { title: '页面不存在' } }
]

const routes = [
  {
    path: '/login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: 'dashboard',
    children: menuRoutes
  },
  { path: '/:pathMatch(.*)*', redirect: '/not-found' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const readPermissions = () => {
  try {
    return JSON.parse(sessionStorage.getItem('wms_user') || 'null')?.permissions || []
  } catch (e) {
    return []
  }
}

/**
 * 客户端校验 Token 是否仍有效（解析 exp 过期时间）。
 * 过期或损坏的 Token 视为未登录，避免先闪一下看板再被接口 401 弹回登录。
 */
const isTokenValid = (token) => {
  if (!token) return false
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
    if (payload.exp && payload.exp * 1000 < Date.now()) return false
    return true
  } catch (e) {
    return false
  }
}

const clearAuth = () => {
  sessionStorage.removeItem('wms_token')
  sessionStorage.removeItem('wms_user')
}

const allowed = (meta, permissions) => {
  if (meta.perms) return hasAnyPerm(permissions, meta.perms)
  return !meta.perm || hasPerm(permissions, meta.perm)
}

const firstAllowedPath = (permissions) => {
  const target = menuRoutes.find((item) => item.path !== 'no-permission' && allowed(item.meta, permissions))
  return target ? `/${target.path}` : '/no-permission'
}

router.beforeEach((to) => {
  document.title = `${to.meta.title || '工作台'} · 云仓 WMS`
  let token = sessionStorage.getItem('wms_token')
  // Token 过期或损坏：先清掉，当作未登录处理
  if (!isTokenValid(token)) {
    clearAuth()
    token = null
  }
  if (!token && !to.meta.noAuth) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (token && to.path === '/login') {
    return firstAllowedPath(readPermissions())
  }
  if (token && to.path !== '/no-permission' && !allowed(to.meta, readPermissions())) {
    return firstAllowedPath(readPermissions())
  }
  return true
})

export default router
