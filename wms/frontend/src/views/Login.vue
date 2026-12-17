<template>
  <div class="login-page">
    <div class="glow glow-a"></div>
    <div class="glow glow-b"></div>

    <div class="login-shell">
      <section class="intro">
        <div class="intro-top">
          <div class="logo">云</div>
          <div class="logo-text">
            <strong>云仓 WMS</strong>
            <span>SUPPLY CHAIN PLATFORM</span>
          </div>
        </div>

        <h1>让每一件商品<br />都有迹可循</h1>
        <p class="intro-desc">
          覆盖入库、出库、波次拣货、库存预警、盘点与结算对账的
          全流程仓储作业平台，为中小电商与连锁门店提供实时库存视图。
        </p>

        <ul class="feature-list">
          <li><el-icon><CircleCheck /></el-icon> 实时库存与批次追溯</li>
          <li><el-icon><CircleCheck /></el-icon> 波次合并拣货，路径更短</li>
          <li><el-icon><CircleCheck /></el-icon> 库存预警与盘点差异修正</li>
        </ul>

        <div class="mini-board">
          <div class="mini-card">
            <span>功能模块</span>
            <b>8</b>
            <em>个</em>          </div>
          <div class="mini-card highlight">
            <span>出库链路</span>
            <b>4</b>
            <em>步</em>
          </div>
          <div class="mini-card">
            <span>单据类型</span>
            <b>5</b>
            <em>类</em>
          </div>
        </div>
      </section>

      <section class="form-panel">
        <div class="form-inner">
          <h2>欢迎回来</h2>
          <p class="form-desc">登录云仓 WMS 工作台，开始今天的仓储作业</p>

          <el-form ref="formRef" :model="form" :rules="rules" size="large" @submit.prevent>
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable autocomplete="off" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                show-password
                autocomplete="new-password"
                @keyup.enter="submit"
              />
            </el-form-item>

            <div class="form-row">
              <el-checkbox v-model="remember">记住密码</el-checkbox>
            </div>

            <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">
              登录工作台
            </el-button>
          </el-form>

          <div class="form-foot">
            <span>© 2026 云仓供应链 · 演示环境</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const REMEMBER_KEY = 'wms_remember_cred'

// 进入登录页时读取已保存的凭据：仅当上次勾选了「记住密码」才回填账号、密码与勾选状态
const loadRemembered = () => {
  try {
    return JSON.parse(localStorage.getItem(REMEMBER_KEY) || 'null')
  } catch (e) {
    return null
  }
}
const remembered = loadRemembered()
const remember = ref(!!remembered?.remember)

// 清理旧版本可能残留的「记住账号」数据
localStorage.removeItem('wms_remember_name')

const form = reactive({
  username: remembered?.remember ? remembered.username || '' : '',
  password: remembered?.remember ? remembered.password || '' : ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const submit = async () => {
  if (loading.value) return
  await formRef.value.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    await userStore.login({ ...form })
    // 勾选则保存账号密码；不勾选则清除，确保下次进入时输入框为空
    if (remember.value) {
      localStorage.setItem(REMEMBER_KEY, JSON.stringify({
        username: form.username,
        password: form.password,
        remember: true
      }))
    } else {
      localStorage.removeItem(REMEMBER_KEY)
    }
    ElMessage.success(`欢迎回来，${userStore.displayName}`)
    router.push(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eef2f9;
  padding: 32px;
  position: relative;
  overflow: hidden;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: .55;
}

.glow-a {
  width: 420px;
  height: 420px;
  background: #cfe0ff;
  top: -120px;
  right: 6%;
}

.glow-b {
  width: 360px;
  height: 360px;
  background: #d7e9ff;
  bottom: -140px;
  left: 4%;
}

.login-shell {
  position: relative;
  width: 100%;
  max-width: 1060px;
  min-height: 600px;
  display: grid;
  grid-template-columns: 1.05fr .95fr;
  background: #fff;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(23, 43, 99, .18);
}

.intro {
  position: relative;
  padding: 44px 46px;
  color: #fff;
  background:
    radial-gradient(circle at 82% 12%, rgba(120, 178, 255, .45), transparent 42%),
    radial-gradient(circle at 12% 88%, rgba(56, 132, 255, .35), transparent 46%),
    linear-gradient(150deg, #1d3f92 0%, #2f6fed 58%, #1c4fd6 100%);
  display: flex;
  flex-direction: column;
}

.intro::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, .06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, .06) 1px, transparent 1px);
  background-size: 42px 42px;
  mask-image: linear-gradient(180deg, rgba(0, 0, 0, .8), transparent 78%);
  pointer-events: none;
}

.intro-top {
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
}

.intro .logo {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: rgba(255, 255, 255, .16);
  border: 1px solid rgba(255, 255, 255, .35);
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 19px;
  backdrop-filter: blur(4px);
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.logo-text strong {
  font-size: 17px;
  letter-spacing: .6px;
}

.logo-text span {
  font-size: 9.5px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, .62);
}

.intro h1 {
  position: relative;
  margin: 54px 0 16px;
  font-size: 36px;
  line-height: 1.32;
  letter-spacing: 1px;
  font-weight: 700;
}

.intro-desc {
  position: relative;
  margin: 0;
  font-size: 13.5px;
  line-height: 1.9;
  color: rgba(255, 255, 255, .78);
  max-width: 380px;
}

.feature-list {
  position: relative;
  list-style: none;
  padding: 0;
  margin: 26px 0 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13.5px;
  color: rgba(255, 255, 255, .9);
}

.feature-list .el-icon {
  color: #9ff0cb;
  font-size: 16px;
}

.mini-board {
  position: relative;
  margin-top: auto;
  padding-top: 36px;
  display: flex;
  gap: 12px;
}

.mini-card {
  flex: 1;
  background: rgba(255, 255, 255, .12);
  border: 1px solid rgba(255, 255, 255, .18);
  border-radius: 14px;
  padding: 14px 16px;
  backdrop-filter: blur(6px);
}

.mini-card.highlight {
  background: rgba(255, 255, 255, .24);
}

.mini-card span {
  display: block;
  font-size: 11.5px;
  color: rgba(255, 255, 255, .7);
  margin-bottom: 8px;
}

.mini-card b {
  font-size: 24px;
  font-weight: 700;
}

.mini-card em {
  font-style: normal;
  font-size: 11.5px;
  color: rgba(255, 255, 255, .65);
  margin-left: 6px;
}

.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 44px 54px;
  background: #fff;
}

.form-inner {
  width: 100%;
  max-width: 340px;
}

.form-inner h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: .3px;
}

.form-desc {
  color: var(--muted);
  font-size: 13px;
  margin: 10px 0 30px;
}

.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 22px;
  font-size: 12.5px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  letter-spacing: 1px;
  border-radius: 10px;
  background: linear-gradient(96deg, #2f6fed, #3f83ff);
  border: none;
}

.form-foot {
  margin-top: 34px;
  text-align: center;
  color: #a3adbd;
  font-size: 11.5px;
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
  box-shadow: 0 0 0 1px var(--line) inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px var(--brand) inset;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

@media (max-width: 900px) {
  .login-shell {
    grid-template-columns: 1fr;
    max-width: 460px;
  }

  .intro {
    display: none;
  }
}
</style>
