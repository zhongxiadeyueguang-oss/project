<template>
  <div class="page">
    <div class="card not-found">
      <div class="code">404</div>
      <h2>页面不存在</h2>
      <p class="muted">你访问的地址无效或已被移除，请检查链接后重试。</p>
      <el-button type="primary" @click="goHome">返回看板</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
const goHome = () => router.push('/dashboard')
</script>

<style scoped>
.not-found {
  max-width: 520px;
  margin: 80px auto;
  padding: 48px 32px;
  text-align: center;
}
.not-found .code {
  font-size: 56px;
  font-weight: 700;
  color: #d0d5dd;
  line-height: 1;
}
.not-found h2 {
  margin: 16px 0 8px;
  font-size: 18px;
}
.not-found p {
  margin-bottom: 22px;
}
</style>
