<template>
  <div class="reg-page">
    <header class="reg-header">
      <router-link to="/login" class="logo">
        <div class="logo-mark">勤</div>
        <span class="logo-name">勤工云</span>
      </router-link>
      <div class="login-entry">
        <span>已有账号？</span>
        <router-link to="/login" class="login-link">直接登录</router-link>
      </div>
    </header>

    <main class="reg-main">
      <div class="reg-card">
        <div class="card-head">
          <div class="role-badge">
            <el-icon><Reading /></el-icon>
            <span>学生注册</span>
          </div>
          <h1>创建你的学生账号</h1>
          <p>填写真实信息，方便岗位负责人了解你，也方便学校为你提供保障</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="reg-form">
          <div class="form-grid">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="用于登录" :prefix-icon="User" />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入姓名" :prefix-icon="User" />
            </el-form-item>

            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" placeholder="请输入学号" :prefix-icon="Postcard" />
            </el-form-item>
            <el-form-item label="学院" prop="college">
              <el-input v-model="form.college" placeholder="如：信息工程学院" :prefix-icon="School" />
            </el-form-item>

            <el-form-item label="专业" prop="major">
              <el-input v-model="form.major" placeholder="请输入专业" :prefix-icon="Collection" />
            </el-form-item>
            <el-form-item label="年级" prop="grade">
              <el-select v-model="form.grade" placeholder="请选择年级" style="width: 100%">
                <el-option v-for="g in grades" :key="g" :label="g" :value="g" />
              </el-select>
            </el-form-item>

            <el-form-item label="手机号" prop="phone" class="span-2">
              <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Iphone" maxlength="11" />
            </el-form-item>

            <el-form-item label="设置密码" prop="password" class="span-2">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="至少 6 位字符"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>
          </div>

          <p class="agreement">
            注册即代表你已阅读并同意《平台服务协议》与《隐私政策》，承诺所填信息真实有效
          </p>

          <el-button type="primary" size="large" class="submit-btn" :loading="submitting" @click="submit">
            注册并登录
          </el-button>
        </el-form>

        <div class="switch-tip">
          我是用工方，
          <router-link to="/register/employer">前往岗位负责人注册</router-link>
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
import { User, Lock, Iphone, Reading, School, Postcard, Collection } from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const grades = ['2022级', '2023级', '2024级', '2025级', '2026级']

const form = reactive({
  username: '',
  realName: '',
  studentNo: '',
  college: '',
  major: '',
  grade: '',
  phone: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  college: [{ required: true, message: '请输入学院', trigger: 'blur' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位字符', trigger: 'blur' }
  ]
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res: any = await authApi.registerStudent({
        username: form.username.trim(),
        password: form.password,
        realName: form.realName.trim(),
        phone: form.phone.trim(),
        studentNo: form.studentNo.trim(),
        major: form.major.trim(),
        grade: form.grade,
        college: form.college.trim()
      })
      store.setSession(res.token, res.user)
      ElMessage.success('注册成功，已为你自动登录')
      router.push('/jobs')
    } catch (e: any) {
      if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '注册失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.reg-page {
  width: 100%;
  height: 100%;
  min-height: 100vh;
  background: var(--bg, #f8fafc);
  display: flex;
  flex-direction: column;
}

.reg-header {
  padding: 20px 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--primary, #4f46e5);
  color: #fff;
  font-size: 19px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-name {
  font-size: 20px;
  font-weight: 700;
  color: var(--text, #1e293b);
}

.login-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-sub, #64748b);
}

.login-link {
  font-weight: 600;
  color: var(--primary, #4f46e5);
}

.reg-main {
  flex: 1;
  padding: 32px 64px 64px;
  display: flex;
  justify-content: center;
}

.reg-card {
  width: 100%;
  max-width: 620px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(15, 23, 42, 0.05);
  padding: 40px 44px 32px;
  height: fit-content;
}

.card-head {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 28px;
}

.role-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  align-self: flex-start;
  background: var(--primary-soft, #eef2ff);
  color: #4338ca;
  border-radius: 999px;
  padding: 4px 16px;
  font-size: 13px;
  font-weight: 600;
}

.card-head h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--text, #1e293b);
}

.card-head p {
  margin: 0;
  font-size: 14px;
  color: var(--text-sub, #64748b);
  line-height: 1.6;
}

.reg-form :deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 500;
  color: #334155;
  padding-bottom: 6px;
}

.reg-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 1px 12px;
  box-shadow: 0 0 0 1px var(--border, #e2e8f0) inset;
}

.reg-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary, #4f46e5) inset;
}

.reg-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.span-2 {
  grid-column: span 2;
}

.agreement {
  margin: 2px 0 18px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub, #64748b);
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
}

.switch-tip {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--muted, #94a3b8);
}

.switch-tip a {
  color: var(--primary, #4f46e5);
  font-weight: 500;
}

@media (max-width: 820px) {
  .reg-header {
    padding: 16px 20px;
  }

  .reg-main {
    padding: 16px 16px 40px;
  }

  .reg-card {
    padding: 28px 22px 24px;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .span-2 {
    grid-column: span 1;
  }
}
</style>
