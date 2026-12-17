<template>
  <div class="layout">
    <aside class="sidebar" :class="{ collapsed: collapsed }">
      <div class="brand">
        <div class="logo">云</div>
        <div v-show="!collapsed" class="brand-text">
          <strong>云仓 WMS</strong>
          <span>Supply Chain</span>
        </div>
      </div>

      <div class="menu-area">
        <el-menu
          ref="menuRef"
          :default-active="route.path"
          :collapse="collapsed"
          :collapse-transition="false"
          router
          class="side-menu"
        >
          <el-menu-item v-for="item in visibleMenus" :key="item.path" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </el-menu>

        <div class="menu-scroll" :class="{ show: scrollVisible }">
          <div
            class="menu-scroll-thumb"
            :style="{ height: thumbHeight + 'px', transform: `translateY(${thumbTop}px)` }"
          ></div>
        </div>
      </div>

      <div class="sidebar-foot">
        <div v-show="!collapsed" class="foot-card">
          <div class="foot-title">今日作业</div>
          <div class="foot-row"><span>待拣波次</span><b>{{ foot.pendingWave ?? 0 }}</b></div>
          <div class="foot-row"><span>待出库</span><b>{{ foot.pendingOutbound ?? 0 }}</b></div>
        </div>
        <span v-show="!collapsed" class="version">v1.0.0 · 云仓仓储</span>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Expand v-if="collapsed" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>工作台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <span class="today">{{ today }}</span>
          <el-dropdown v-if="userStore.isAdmin" trigger="click" @command="switchWarehouse">
            <span class="warehouse-chip clickable">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="warehouse-name">{{ userStore.scopeName }}</span>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="0">全部仓库</el-dropdown-item>
                <el-dropdown-item v-for="w in warehouses" :key="w.id" :command="w.id">{{ w.name }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span v-else class="warehouse-chip">
            <el-icon><OfficeBuilding /></el-icon>
            <span class="warehouse-name">{{ userStore.warehouseName }}</span>
          </span>
          <el-dropdown trigger="click" @command="onUserCommand">
            <div class="user">
              <div class="avatar">{{ avatarText }}</div>
              <div class="user-meta">
                <strong>{{ userStore.displayName }}</strong>
                <span>{{ userStore.roleLabel }}</span>
              </div>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">账号信息</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <el-dialog v-model="profileVisible" title="账号信息" width="620px" top="7vh">
      <div v-loading="profileLoading" class="profile">
        <div class="profile-head">
          <div class="profile-avatar">{{ (profile.realName || profile.username || '仓').slice(0, 1) }}</div>
          <div class="profile-identity">
            <div class="profile-name">{{ profile.realName || profile.username || '-' }}</div>
            <div class="profile-sub">
              <span class="mono">{{ profile.username || '-' }}</span>
              <span>·</span>
              <span>{{ profile.roleName || '-' }}</span>
            </div>
          </div>
          <span class="tag" :class="profile.status === 1 ? 'tag-done' : 'tag-warn'">
            {{ profile.status === 1 ? '账号正常' : '账号已禁用' }}
          </span>
        </div>

        <el-descriptions :column="2" border size="small" class="profile-desc">
          <el-descriptions-item label="账号">
            <span class="mono">{{ profile.username || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="姓名">{{ profile.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ profile.roleName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="所属仓库">{{ profile.warehouseName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="仓库地址" :span="2">{{ profile.warehouseAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数据范围">{{ profile.scopeAll ? '全部仓库' : '仅所属仓库' }}</el-descriptions-item>
          <el-descriptions-item label="账号创建">{{ dateTime(profile.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="角色说明" :span="2">{{ profile.roleDescription || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="profile-perms">
          <div class="profile-perms-title">
            功能权限
            <span class="muted">（{{ (profile.permissionLabels || []).length }} 项）</span>
          </div>
          <div class="perm-tags">
            <span v-for="item in profile.permissionLabels || []" :key="item" class="perm-tag">{{ item }}</span>
          </div>
        </div>
        <div class="profile-tip muted">姓名、角色与所属仓库由管理员在「系统管理」中维护。</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="profileVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px" destroy-on-close>
      <el-form label-width="88px">
        <el-form-item label="原密码" required>
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少 8 位，需包含字母和数字" />
        </el-form-item>
        <el-form-item label="确认新密码" required>
          <el-input v-model="pwdForm.confirm" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <div class="profile-tip muted">修改成功后当前登录凭证会立即失效，需要使用新密码重新登录。</div>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdSaving" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/store/user'
import { getOverview, getProfile, getWarehouses, changePassword } from '@/api'
import { dateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)
const foot = ref({})
const profileVisible = ref(false)
const profileLoading = ref(false)
const pwdVisible = ref(false)
const pwdSaving = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirm: '' })
const profile = ref({})
const today = dayjs().format('YYYY 年 MM 月 DD 日')

const menus = [
  { path: '/dashboard', title: '库存看板', icon: 'Odometer', perm: 'dashboard:view' },
  { path: '/inbound', title: '入库管理', icon: 'Download', perm: 'inbound:view' },
  { path: '/outbound', title: '出库管理', icon: 'Upload', perm: 'outbound:view' },
  { path: '/inventory', title: '库存查询', icon: 'Box', perm: 'inventory:view' },
  { path: '/location', title: '库位可视化', icon: 'Grid', perm: 'location:view' },
  { path: '/stocktake', title: '盘点作业', icon: 'DocumentChecked', perm: 'stocktake:view' },
  { path: '/settlement', title: '结算对账', icon: 'Coin', perm: 'settlement:view' },
  { path: '/system', title: '系统管理', icon: 'Setting', perms: ['user:manage', 'basedata:manage', 'role:manage', 'audit:view'] }
]

const visibleMenus = computed(() => menus.filter((item) => (
  item.perms ? userStore.canAny(item.perms) : userStore.can(item.perm)
)))

/* ---------- 侧边栏滚动条：仅滚动时出现，静止后淡出 ---------- */
const menuRef = ref()
const menuEl = ref(null)
const scrollVisible = ref(false)
const thumbHeight = ref(0)
const thumbTop = ref(0)
let hideTimer = null
let scrollBound = false

const syncScrollbar = (show = false) => {
  const el = menuEl.value
  if (!el) return
  const { scrollTop, scrollHeight, clientHeight } = el
  if (scrollHeight <= clientHeight + 1) {
    scrollVisible.value = false
    return
  }
  const thumb = Math.max(30, (clientHeight * clientHeight) / scrollHeight)
  thumbHeight.value = thumb
  thumbTop.value = (scrollTop / (scrollHeight - clientHeight)) * (clientHeight - thumb)
  if (show) {
    scrollVisible.value = true
    clearTimeout(hideTimer)
    hideTimer = setTimeout(() => {
      scrollVisible.value = false
    }, 800)
  }
}

const bindMenuScroll = () => {
  const el = menuRef.value?.$el
  if (!el || scrollBound) return
  menuEl.value = el
  el.addEventListener('scroll', () => syncScrollbar(true), { passive: true })
  scrollBound = true
  syncScrollbar(false)
}

const onWindowResize = () => syncScrollbar(false)

watch(collapsed, () => nextTick(() => syncScrollbar(false)))

const avatarText = computed(() => (userStore.displayName || '仓').slice(0, 1))
const warehouses = ref([])

onMounted(async () => {
  bindMenuScroll()
  window.addEventListener('resize', onWindowResize)
  // 角色或权限被调整后，进入系统即刷新，避免沿用登录时的旧权限
  try {
    await userStore.refreshProfile()
  } catch (e) {
    // 刷新失败时沿用本地缓存（接口已统一 toast，此处留痕避免完全静默）
    console.warn('刷新用户信息失败，沿用本地缓存', e)
  }
  try {
    if (userStore.can('dashboard:view')) {
      const data = await getOverview({ warehouseId: userStore.scopeWarehouseId || undefined })
      foot.value = data.overview || {}
    }
  } catch (e) {
    console.warn('看板概览加载失败', e)
  }
  if (userStore.isAdmin) {
    try {
      warehouses.value = await getWarehouses()
    } catch (e) {
      console.warn('仓库列表加载失败', e)
    }
  }
})

const switchWarehouse = (id) => {
  if (id === 0) {
    userStore.setScope({ id: null, name: '全部仓库' })
  } else {
    const target = warehouses.value.find((w) => w.id === id)
    if (!target) return
    userStore.setScope({ id: target.id, name: target.name })
  }
  window.location.reload()
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', onWindowResize)
  clearTimeout(hideTimer)
})

const onUserCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    }).catch(() => Promise.reject())
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (command === 'profile') {
    profileVisible.value = true
    profileLoading.value = true
    try {
      profile.value = (await getProfile()) || {}
    } finally {
      profileLoading.value = false
    }
  } else if (command === 'password') {
    pwdForm.value = { oldPassword: '', newPassword: '', confirm: '' }
    pwdVisible.value = true
  }
}

const submitPassword = async () => {
  const form = pwdForm.value
  if (!form.oldPassword) return ElMessage.warning('请输入原密码')
  if (!form.newPassword || form.newPassword.length < 8) return ElMessage.warning('新密码长度至少 8 位')
  if (!/[A-Za-z]/.test(form.newPassword) || !/\d/.test(form.newPassword)) {
    return ElMessage.warning('新密码必须同时包含字母和数字')
  }
  if (form.newPassword !== form.confirm) return ElMessage.warning('两次输入的新密码不一致')
  pwdSaving.value = true
  try {
    await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    pwdVisible.value = false
    userStore.logout()
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    router.push('/login')
  } finally {
    pwdSaving.value = false
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 232px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: radial-gradient(circle at 18% 0%, #22345a 0%, #141d31 46%, #0f1626 100%);
  color: #9fb0c8;
  transition: width .22s ease;
}

.sidebar.collapsed {
  width: 76px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 20px 18px;
  height: 76px;
}

.logo {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(140deg, #5b9bff, #2f6fed 60%, #1b4fd6);
  color: #fff;
  font-weight: 700;
  font-size: 18px;
  display: grid;
  place-items: center;
  box-shadow: 0 8px 18px rgba(47, 111, 237, .45);
  flex-shrink: 0;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  white-space: nowrap;
}

.brand-text strong {
  color: #fff;
  font-size: 16px;
  letter-spacing: .6px;
}

.brand-text span {
  color: #6f83a3;
  font-size: 10.5px;
  letter-spacing: 1.8px;
  text-transform: uppercase;
}

.menu-area {
  flex: 1;
  min-height: 0;
  position: relative;
  display: flex;
}

.side-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  padding: 4px 0;
  overflow-y: auto;
  overflow-x: hidden;
  /* 隐藏原生滚动条，改用滚动时才出现的浮层滑块 */
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.side-menu::-webkit-scrollbar {
  width: 0;
  height: 0;
  display: none;
}

.menu-scroll {
  position: absolute;
  top: 4px;
  bottom: 4px;
  right: 4px;
  width: 5px;
  opacity: 0;
  pointer-events: none;
  transition: opacity .5s ease;
}

.menu-scroll.show {
  opacity: 1;
  transition: opacity .12s ease;
}

.menu-scroll-thumb {
  width: 100%;
  border-radius: 999px;
  background: rgba(255, 255, 255, .24);
}

:deep(.el-menu-item) {
  height: 46px;
  line-height: 46px;
  margin: 4px 12px;
  border-radius: 10px;
  color: #9fb0c8;
  font-size: 14px;
}

:deep(.el-menu-item .el-icon) {
  font-size: 17px;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, .06);
  color: #dbe6ff;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(96deg, #2f6fed, #3f83ff);
  color: #fff;
  box-shadow: 0 10px 20px rgba(47, 111, 237, .35);
}

:deep(.el-menu--collapse .el-menu-item) {
  margin: 4px 10px;
  justify-content: center;
}

.sidebar-foot {
  padding: 12px 14px 18px;
}

.foot-card {
  background: rgba(255, 255, 255, .05);
  border: 1px solid rgba(255, 255, 255, .07);
  border-radius: 12px;
  padding: 12px 14px;
  margin-bottom: 12px;
}

.foot-title {
  color: #cbd7ea;
  font-size: 12px;
  margin-bottom: 8px;
  letter-spacing: .5px;
}

.foot-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #7f92ae;
  padding: 3px 0;
}

.foot-row b {
  color: #fff;
  font-size: 13px;
}

.version {
  display: block;
  color: #5c6d88;
  font-size: 11px;
  text-align: center;
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 68px;
  background: rgba(255, 255, 255, .92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
}

.topbar .left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 19px;
  color: var(--ink-2);
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;
}

.collapse-btn:hover {
  background: #f1f4fa;
}

.topbar .right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.today {
  color: var(--muted);
  font-size: 13px;
}

.warehouse-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  width: 150px;
  box-sizing: border-box;
  background: var(--brand-soft);
  color: var(--brand);
  border-radius: 20px;
  padding: 6px 14px;
  font-size: 12.5px;
  font-weight: 500;
}

.warehouse-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}

.warehouse-chip.clickable {
  cursor: pointer;
  transition: background 0.15s ease;
}

.warehouse-chip.clickable:hover {
  background: #e0eaff;
}

.warehouse-chip .caret {
  font-size: 12px;
  margin-left: 2px;
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 8px;
  border-radius: 10px;
}

.user:hover {
  background: #f4f6fb;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  background: linear-gradient(140deg, #4f8dfd, #2f6fed);
  color: #fff;
  font-weight: 600;
  display: grid;
  place-items: center;
  font-size: 15px;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-meta strong {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink);
}

.user-meta span {
  font-size: 11.5px;
  color: var(--muted);
}

.arrow {
  color: var(--muted);
  font-size: 12px;
}

.content {
  flex: 1;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity .16s ease, transform .16s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.fade-leave-to {
  opacity: 0;
}

.profile {
  min-height: 240px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 4px 2px 18px;
  border-bottom: 1px dashed var(--line);
}

.profile-avatar {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(140deg, #4f8dfd, #2f6fed);
  box-shadow: 0 8px 18px rgba(47, 111, 237, .28);
}

.profile-identity {
  flex: 1;
}

.profile-name {
  font-size: 17px;
  font-weight: 700;
  color: var(--ink);
}

.profile-sub {
  display: flex;
  gap: 6px;
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--muted);
}

.profile-desc {
  margin-top: 16px;
}

.profile-desc :deep(.el-descriptions__label) {
  width: 88px;
  color: var(--muted);
  font-weight: 500;
}

.profile-perms {
  margin-top: 18px;
}

.profile-perms-title {
  font-size: 13.5px;
  font-weight: 650;
  color: var(--ink);
  margin-bottom: 10px;
}

.perm-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 150px;
  overflow: auto;
  padding-right: 4px;
}

.perm-tag {
  padding: 4px 10px;
  border-radius: 7px;
  background: #f2f6ff;
  color: #2f6fed;
  font-size: 12px;
  line-height: 1.5;
}

.profile-tip {
  margin-top: 16px;
  font-size: 12px;
}
</style>
