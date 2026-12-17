<template>
  <div class="auth-page">
    <aside class="brand">
      <div class="brand-top">
        <div class="logo-mark">勤</div>
        <span class="logo-text">勤工云 · 校园勤工俭学平台</span>
      </div>

      <div class="brand-body">
        <div class="headline">
          <p class="line-1">让每一次勤工俭学</p>
          <p class="line-2">都值得被信任与记录</p>
        </div>
        <p class="lead">
          连接学生、校内用工部门与商户，从岗位发布、申请录用到打卡考勤、薪资结算，
          全流程线上闭环，记录可追溯，权益有保障。
        </p>
        <ul class="features">
          <li>
            <span class="feature-icon"><el-icon><CircleCheck /></el-icon></span>
            <span>岗位管理员审核上架，信息真实可查</span>
          </li>
          <li>
            <span class="feature-icon"><el-icon><Clock /></el-icon></span>
            <span>打卡签到签退留痕，工时自动汇总</span>
          </li>
          <li>
            <span class="feature-icon"><el-icon><Wallet /></el-icon></span>
            <span>薪资线上核算结算，明细清清楚楚</span>
          </li>
          <li>
            <span class="feature-icon"><el-icon><Star /></el-icon></span>
            <span>学生与岗位负责人双向评价，校内信用沉淀</span>
          </li>
        </ul>
      </div>

      <div class="brand-foot">
        <el-icon><Lock /></el-icon>
        <span>支持单校私有化部署 · 数据不出校园</span>
      </div>
    </aside>

    <main class="panel">
      <div class="form-card">
        <div class="form-head">
          <h1>欢迎回来 👋</h1>
          <p>登录你的账号，开启校园勤工俭学之旅</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              size="large"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
              @keyup.enter="submit"
            />
          </el-form-item>

          <el-form-item prop="password">
            <template #label>
              <div class="pwd-label">
                <span>密码</span>
                <a href="#" @click.prevent="forgot">忘记密码？</a>
              </div>
            </template>
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="submit"
            />
          </el-form-item>

          <div class="remember">
            <el-checkbox v-model="remember">记住我的登录状态</el-checkbox>
          </div>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form>

        <div class="divider">
          <span class="line" />
          <span class="divider-text">还没有账号？</span>
          <span class="line" />
        </div>

        <div class="reg-btns">
          <el-button class="reg-btn" @click="router.push('/register/student')">
            <el-icon><Reading /></el-icon>
            学生注册
          </el-button>
          <el-button class="reg-btn" @click="router.push('/register/employer')">
            <el-icon><OfficeBuilding /></el-icon>
            岗位负责人注册
          </el-button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { User, Lock, CircleCheck, Clock, Wallet, Star, Reading, OfficeBuilding } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { homeOf } from '@/router'

const router = useRouter()
const store = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const remember = ref(true)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function forgot() {
  ElMessage.info('请联系学校管理员重置登录密码')
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const user: any = await store.login(form.username.trim(), form.password)
      localStorage.setItem('ws_remember', remember.value ? '1' : '0')
      ElMessage.success(`欢迎回来，${user?.realName || user?.username || form.username}`)
      router.push(homeOf(user?.role || ''))
    } catch (e: any) {
      // 错误提示由 axios 拦截器统一处理，这里只结束 loading
      loading.value = false
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.auth-page {
  width: 100%;
  height: 100%;
  min-height: 100vh;
  display: flex;
  overflow: hidden;
  background: var(--bg, #f8fafc);
}

.brand {
  flex: 0 0 48%;
  background: #4338ca;
  color: #fff;
  padding: 56px 64px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 40px;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-mark {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: #fff;
  color: var(--primary, #4f46e5);
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.brand-body {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.headline p {
  margin: 0;
  font-size: 44px;
  line-height: 1.36;
  font-weight: 800;
  letter-spacing: 1px;
}

.headline .line-1 {
  color: #fff;
}

.headline .line-2 {
  color: #c7d2fe;
}

.lead {
  margin: 0;
  max-width: 460px;
  font-size: 16px;
  line-height: 1.75;
  color: #c7d2fe;
}

.features {
  list-style: none;
  margin: 8px 0 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.features li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: #e0e7ff;
}

.feature-icon {
  width: 32px;
  height: 32px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.feature-icon .el-icon {
  font-size: 16px;
  color: #fff;
}

.brand-foot {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #a5b4fc;
}

.brand-foot .el-icon {
  font-size: 16px;
}

.panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 64px 120px;
  background: #f8fafc;
}

.form-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 20px;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.06);
  padding: 40px 36px 28px;
}

.form-head {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 28px;
}

.form-head h1 {
  margin: 0;
  font-size: 30px;
  font-weight: 700;
  color: var(--text, #1e293b);
}

.form-head p {
  margin: 0;
  font-size: 15px;
  color: var(--text-sub, #64748b);
}

.login-form :deep(.el-form-item__label) {
  display: flex;
  align-items: center;
  width: 100%;
  font-size: 14px;
  font-weight: 500;
  color: #334155;
  padding-bottom: 6px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 1px 14px;
  box-shadow: 0 0 0 1px var(--border, #e2e8f0) inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary, #4f46e5) inset;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.pwd-label {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.pwd-label a {
  font-size: 13px;
  font-weight: 500;
  color: var(--primary, #4f46e5);
}

.remember {
  margin: -4px 0 22px;
}

.remember :deep(.el-checkbox__label) {
  font-size: 14px;
  color: var(--text-sub, #64748b);
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
}

.divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 22px 0 18px;
}

.divider .line {
  flex: 1;
  height: 1px;
  background: var(--border, #e2e8f0);
}

.divider-text {
  font-size: 13px;
  color: var(--muted, #94a3b8);
  white-space: nowrap;
}

.reg-btns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.reg-btn {
  height: 48px;
  border-radius: 10px;
  border-color: var(--border, #e2e8f0);
  color: #334155;
  font-size: 14px;
  font-weight: 500;
}

.reg-btn .el-icon {
  color: var(--primary, #4f46e5);
  font-size: 18px;
  margin-right: 6px;
}

.reg-btn:hover {
  color: var(--primary, #4f46e5);
  border-color: var(--primary-soft, #eef2ff);
  background: #fff;
}

@media (max-width: 1180px) {
  .brand {
    flex-basis: 44%;
    padding: 40px;
  }

  .headline p {
    font-size: 34px;
  }

  .panel {
    padding: 40px;
  }
}

@media (max-width: 900px) {
  .brand {
    display: none;
  }

  .panel {
    padding: 32px 20px;
  }
}
</style>
