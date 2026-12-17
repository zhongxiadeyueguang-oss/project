/**
 * 权限判断：权限列表由登录接口返回，管理员在系统管理中动态配置
 */
export function hasPerm(permissions, perm) {
  const list = permissions || []
  return list.includes('*') || list.includes(perm)
}

export function hasAnyPerm(permissions, perms) {
  const list = permissions || []
  if (list.includes('*')) return true
  return (perms || []).some((perm) => list.includes(perm))
}
