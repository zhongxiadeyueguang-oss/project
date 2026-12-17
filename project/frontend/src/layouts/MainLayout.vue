<template>
  <div class="layout">
    <header class="topbar">
      <div class="topbar-inner">
        <div class="left">
          <router-link class="logo" :to="home">
            <div class="logo-icon">勤</div>
            <span class="logo-text">勤工云</span>
          </router-link>
          <nav class="nav">
            <router-link v-for="item in navs" :key="item.path" :to="item.path" class="nav-item"
              :class="{ active: isActive(item.path) }">
              {{ item.label }}
            </router-link>
          </nav>
        </div>
        <div class="right">
          <div v-if="role === 'STUDENT'" class="search">
            <el-icon class="search-icon"><Search /></el-icon>
            <input v-model="keyword" placeholder="搜索岗位 / 用工部门" @keyup.enter="doSearch" />
          </div>
          <router-link to="/messages" class="icon-btn">
            <el-icon><Bell /></el-icon>
            <span v-if="unread" class="badge">{{ unread > 99 ? '99+' : unread }}</span>
          </router-link>
          <el-dropdown @command="onCommand">
            <div class="user">
              <div class="avatar">{{ initial }}</div>
              <span class="uname">{{ user?.realName || user?.username }}</span>
              <el-icon class="muted"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">{{ role === 'EMPLOYER' ? '单位资料' : '个人中心' }}</el-dropdown-item>
                <el-dropdown-item command="security">账号安全</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Bell, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { messageApi } from '@/api'
import { homeOf } from '@/router'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const user = computed(() => store.user)
const role = computed(() => store.role)
const keyword = ref('')
const unread = computed(() => store.unreadCount)

const studentNavs = [
  { label: '岗位大厅', path: '/jobs' },
  { label: '我的申请', path: '/applications' },
  { label: '考勤打卡', path: '/checkin' },
  { label: '薪资记录', path: '/salary' },
  { label: '我的评价', path: '/reviews' },
  { label: '公告中心', path: '/notices' }
]
const employerNavs = [
  { label: '岗位管理', path: '/employer/jobs' },
  { label: '发布岗位', path: '/employer/publish' },
  { label: '申请审核', path: '/employer/applications' },
  { label: '录用确认与考勤管理', path: '/employer/attendance' },
  { label: '薪资结算', path: '/employer/salary' },
  { label: '评价管理', path: '/employer/reviews' }
]
const adminNavs = [
  { label: '数据看板', path: '/admin/dashboard' },
  { label: '岗位审核', path: '/admin/jobs' },
  { label: '用户管理', path: '/admin/users' },
  { label: '审核日志', path: '/admin/logs' },
  { label: '公告管理', path: '/admin/notices' }
]

const navs = computed(() => {
  if (role.value === 'ADMIN') return adminNavs
  if (role.value === 'EMPLOYER') return employerNavs
  return studentNavs
})
const home = computed(() => homeOf(role.value))
const initial = computed(() => (user.value?.realName || user.value?.username || '?').slice(0, 1))

function isActive(path: string) {
  if (path === '/jobs') return route.path === '/jobs' || route.path.startsWith('/jobs/')
  if (path === '/employer/jobs') return route.path.startsWith('/employer/jobs')
  return route.path === path || route.path.startsWith(path + '/')
}

function doSearch() {
  if (role.value !== 'STUDENT') return
  router.push({ path: '/jobs', query: { keyword: keyword.value } })
}

function onCommand(cmd: string) {
  if (cmd === 'logout') {
    store.logout()
    router.push('/login')
    return
  }
  if (cmd === 'profile') router.push(role.value === 'EMPLOYER' ? '/employer/profile' : '/profile')
  if (cmd === 'security') router.push('/security')
}

onMounted(async () => {
  try {
    const data: any = await messageApi.list()
    store.setUnread(data?.unreadCount || 0)
  } catch {
    store.setUnread(0)
  }
  keyword.value = (route.query.keyword as string) || ''
})
</script>

<style scoped>
.layout {
  width: 100%;
  height: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg);
}

.topbar {
  flex: 0 0 auto;
  background: #fff;
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 20;
}

.topbar-inner {
  width: 100%;
  padding: 12px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.left,
.right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.left {
  gap: 40px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  background: var(--primary);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-item {
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-sub);
  transition: all 0.2s;
}

.nav-item:hover {
  color: var(--primary);
}

.nav-item.active {
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 500;
}

.search {
  width: 220px;
  height: 36px;
  background: var(--chip);
  border-radius: 8px;
  display: flex;
  align-items: center;
  padding: 0 12px;
  gap: 8px;
}

.search input {
  border: none;
  background: transparent;
  outline: none;
  font-size: 13px;
  color: var(--text);
  width: 100%;
}

.search-icon {
  color: var(--muted);
  font-size: 16px;
}

.icon-btn {
  position: relative;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: var(--chip);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #475569;
}

.badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: var(--danger);
  color: #fff;
  border-radius: 999px;
  font-size: 10px;
  line-height: 14px;
  padding: 0 4px;
  min-width: 14px;
  text-align: center;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.uname {
  font-size: 14px;
  color: var(--text);
}

.main {
  flex: 1;
  width: 100%;
  padding: 24px 40px 40px;
}

@media (max-width: 1200px) {
  .nav {
    display: none;
  }
}
</style>
