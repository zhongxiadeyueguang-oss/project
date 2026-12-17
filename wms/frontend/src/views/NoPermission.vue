<template>
  <div class="page">
    <div class="card no-perm">
      <el-icon :size="42"><Lock /></el-icon>
      <h2>当前角色暂无可访问的功能</h2>
      <p class="muted">请联系超级管理员为该角色分配权限，或切换其他账号登录。</p>
      <el-button type="primary" @click="logout">退出登录</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const router = useRouter()

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.no-perm {
  max-width: 520px;
  margin: 80px auto;
  padding: 48px 32px;
  text-align: center;
}

.no-perm .el-icon {
  color: #98a2b3;
}

.no-perm h2 {
  margin: 16px 0 8px;
  font-size: 18px;
}

.no-perm p {
  margin-bottom: 22px;
}
</style>
