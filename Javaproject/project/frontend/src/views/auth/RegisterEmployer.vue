<template>
  <div class="reg-page">
    <section class="form-side">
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

      <main class="form-main">
        <div class="card-head">
          <div class="role-badge">
            <el-icon><OfficeBuilding /></el-icon>
            <span>岗位负责人注册</span>
          </div>
          <h1>创建你的岗位负责人账号</h1>
          <p>发布校内勤工岗位，高效招募与管理学生，考勤薪资一站式搞定</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="reg-form">
          <div class="form-grid">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="用于登录" :prefix-icon="User" />
            </el-form-item>
            <el-form-item label="联系人姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入联系人" :prefix-icon="Avatar" />
            </el-form-item>

            <el-form-item label="用工单位 / 公司名称" prop="companyName" class="span-2">
              <el-input v-model="form.companyName" placeholder="如：校图书馆 / 校园超市" :prefix-icon="OfficeBuilding" />
            </el-form-item>

            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" :prefix-icon="Iphone" maxlength="11" />
            </el-form-item>
            <el-form-item label="统一社会信用代码 / 证件号" prop="licenseNo">
              <el-input v-model="form.licenseNo" placeholder="用于资质核验" :prefix-icon="Postcard" />
            </el-form-item>

            <el-form-item label="单位地址" prop="address" class="span-2">
              <el-input v-model="form.address" placeholder="如：中心图书馆一层" :prefix-icon="Location" />
            </el-form-item>

            <el-form-item label="单位简介" prop="description" class="span-2">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                maxlength="200"
                show-word-limit
                placeholder="简单介绍你的单位、招聘岗位类型与工作环境，帮助同学了解你……"
              />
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
            注册即代表你已阅读并同意《平台服务协议》与《用工规范》，承诺所发布岗位真实合规
          </p>

          <el-button type="primary" size="large" class="submit-btn" :loading="submitting" @click="submit">
            注册并登录
          </el-button>
        </el-form>

        <div class="switch-tip">
          我是学生，
          <router-link to="/register/student">前往学生注册</router-link>
        </div>
      </main>
    </section>

    <aside class="brand-side">
      <div class="brand-top">
        <p class="brand-eyebrow">岗位负责人专属权益</p>
        <h2>招人更高效</h2>
        <h2 class="soft">管理更省心</h2>
      </div>

      <ul class="brand-features">
        <li>
          <span class="b-icon"><el-icon><Plus /></el-icon></span>
          <div>
            <h3>一键发布岗位</h3>
            <p>填写信息即提交审核，快速触达本校学生</p>
          </div>
        </li>
        <li>
          <span class="b-icon"><el-icon><Files /></el-icon></span>
          <div>
            <h3>集中申请处理</h3>
            <p>查看申请列表，一键录用或拒绝，自动通知</p>
          </div>
        </li>
        <li>
          <span class="b-icon"><el-icon><Clock /></el-icon></span>
          <div>
            <h3>考勤薪资自动化</h3>
            <p>打卡工时自动汇总，结算单在线核算</p>
          </div>
        </li>
        <li>
          <span class="b-icon"><el-icon><CircleCheck /></el-icon></span>
          <div>
            <h3>官方认证保障</h3>
            <p>管理员审核 + 双向评价，树立良好口碑</p>
          </div>
        </li>
      </ul>

      <div class="brand-foot">
        已有 40+ 校内单位入驻，累计发布岗位 200+，服务学生 3000+ 人次。
      </div>
    </aside>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import {
  User,
  Lock,
  Iphone,
  Avatar,
  OfficeBuilding,
  Postcard,
  Location,
  Plus,
  Files,
  Clock,
  CircleCheck
} from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive({
  username: '',
  realName: '',
  companyName: '',
  phone: '',
  licenseNo: '',
  address: '',
  description: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  companyName: [{ required: true, message: '请输入用工单位 / 公司名称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  licenseNo: [{ required: true, message: '请输入统一社会信用代码 / 证件号', trigger: 'blur' }],
  address: [{ required: true, message: '请输入单位地址', trigger: 'blur' }],
  description: [{ required: true, message: '请填写单位简介', trigger: 'blur' }],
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
      const res: any = await authApi.registerEmployer({
        username: form.username.trim(),
        password: form.password,
        realName: form.realName.trim(),
        phone: form.phone.trim(),
        companyName: form.companyName.trim(),
        contact: form.realName.trim(),
        address: form.address.trim(),
        licenseNo: form.licenseNo.trim(),
        description: form.description.trim()
      })
      store.setSession(res.token, res.user)
      ElMessage.success('注册成功，已为你自动登录')
      router.push('/employer/jobs')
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
  min-height: 100vh;
  display: flex;
  background: var(--bg, #f8fafc);
}

.form-side {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  padding: 24px 64px 48px;
}

.reg-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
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

.form-main {
  width: 100%;
  max-width: 620px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(15, 23, 42, 0.05);
  padding: 36px 40px 28px;
  margin: 0 auto;
}

.card-head {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 26px;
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
  line-height: 1.6;
  color: var(--text-sub, #64748b);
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

.reg-form :deep(.el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px var(--border, #e2e8f0) inset;
  font-family: inherit;
}

.reg-form :deep(.el-form-item) {
  margin-bottom: 16px;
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
  margin: 2px 0 16px;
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
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: var(--muted, #94a3b8);
}

.switch-tip a {
  color: var(--primary, #4f46e5);
  font-weight: 500;
}

.brand-side {
  flex: 0 0 460px;
  background: #4338ca;
  color: #fff;
  padding: 56px 48px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 40px;
}

.brand-eyebrow {
  margin: 0 0 6px;
  font-size: 13px;
  font-weight: 600;
  color: #c7d2fe;
}

.brand-top h2 {
  margin: 0;
  font-size: 28px;
  line-height: 1.5;
  font-weight: 800;
  color: #fff;
}

.brand-top h2.soft {
  color: #c7d2fe;
}

.brand-features {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.brand-features li {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.b-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.14);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.b-icon .el-icon {
  font-size: 22px;
  color: #fff;
}

.brand-features h3 {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 700;
  color: #fff;
}

.brand-features p {
  margin: 0;
  font-size: 13px;
  line-height: 1.5;
  color: #c7d2fe;
}

.brand-foot {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 14px;
  padding: 16px 20px;
  font-size: 13px;
  line-height: 1.7;
  color: #e0e7ff;
}

@media (max-width: 1080px) {
  .form-side {
    padding: 20px 32px 40px;
  }

  .brand-side {
    flex-basis: 360px;
    padding: 40px 32px;
  }
}

@media (max-width: 860px) {
  .brand-side {
    display: none;
  }

  .form-side {
    padding: 16px 16px 32px;
  }

  .form-main {
    padding: 26px 20px 22px;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .span-2 {
    grid-column: span 1;
  }
}
</style>
