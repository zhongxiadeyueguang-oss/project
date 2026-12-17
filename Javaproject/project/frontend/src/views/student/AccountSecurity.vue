<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h1 class="page-title">账号安全</h1>
        <p class="sub">管理你的登录密码，了解账号安全注意事项</p>
      </div>
    </header>

    <div class="top-grid">
      <section class="card info-card" v-loading="loading">
        <div class="card-head">
          <span class="bar" />
          <span class="section-title">账号信息</span>
        </div>

        <div class="account-top">
          <div class="avatar">{{ initial }}</div>
          <div class="account-id">
            <div class="account-name">{{ username }}</div>
            <span class="tag-soft" :class="roleTag">{{ roleLabel }}</span>
          </div>
        </div>

        <div class="info-rows">
          <div class="info-row">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ username }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">角色</span>
            <span class="info-value">{{ roleLabel }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ dateText(account.createdAt) }}</span>
          </div>
        </div>
      </section>

      <section class="card level-card">
        <div class="level-top">
          <div class="level-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="level-text">
            <div class="level-title">账号安全等级：{{ levelLabel }}</div>
            <div class="level-desc">{{ levelDesc }}</div>
          </div>
        </div>
        <div class="level-track">
          <div
            class="level-fill"
            :style="{ width: levelPercent + '%', background: levelColor }"
          />
        </div>
        <p class="level-hint">建议每 3-6 个月修改一次登录密码，保障账号安全。</p>
      </section>
    </div>

    <section class="card pwd-card">
      <div class="card-head">
        <span class="bar" />
        <span class="section-title">修改登录密码</span>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="pwd-form"
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="form.oldPassword"
            type="password"
            show-password
            placeholder="请输入当前密码"
            autocomplete="current-password"
          />
        </el-form-item>

        <div class="two-col">
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="form.newPassword"
              type="password"
              show-password
              maxlength="20"
              placeholder="至少 6 位，建议字母+数字"
              autocomplete="new-password"
            />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              show-password
              maxlength="20"
              placeholder="请再次输入新密码"
              autocomplete="new-password"
            />
          </el-form-item>
        </div>

        <div v-if="form.newPassword" class="strength">
          <span
            v-for="i in 3"
            :key="i"
            class="strength-bar"
            :style="i <= strength.score ? { background: strength.color } : {}"
          />
          <span class="strength-label" :style="{ color: strength.color }">
            强度：{{ strength.label }}
          </span>
        </div>

        <div class="form-actions">
          <el-button
            type="primary"
            :loading="submitting"
            @click="submit"
          >
            更新密码
          </el-button>
        </div>
      </el-form>
    </section>

    <section class="card tips-card">
      <div class="card-head">
        <span class="bar" />
        <span class="section-title">安全提示</span>
      </div>

      <div class="tip-list">
        <div v-for="tip in tips" :key="tip.title" class="tip-item">
          <div class="tip-icon" :class="'tone-' + tip.tone">
            <el-icon><component :is="tip.icon" /></el-icon>
          </div>
          <div class="tip-body">
            <div class="tip-title-row">
              <span class="tip-title">{{ tip.title }}</span>
              <span class="tag-soft" :class="tip.tagClass">{{ tip.tag }}</span>
            </div>
            <p class="tip-desc">{{ tip.desc }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { CircleCheck, Lock, Monitor, UserFilled, Warning } from '@element-plus/icons-vue'
import { profileApi } from '@/api'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const account = ref<any>(store.user || {})
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const formRef = ref<any>(null)

const rules: any = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '新密码长度需为 6-20 位', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value && value === form.oldPassword) {
          callback(new Error('新密码不能与当前密码相同'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value && value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const username = computed(() => account.value?.username || '—')
const initial = computed(() => String(username.value === '—' ? '?' : username.value).slice(0, 1).toUpperCase())

const roleLabel = computed(
  () =>
    ({ STUDENT: '学生', EMPLOYER: '岗位负责人', ADMIN: '管理员' } as any)[account.value?.role || ''] ||
    '—'
)

const roleTag = computed(
  () =>
    ({ STUDENT: 'tag-indigo', EMPLOYER: 'tag-green', ADMIN: 'tag-yellow' } as any)[
      account.value?.role || ''
    ] || 'tag-soft'
)

const hasPhone = computed(() => !!account.value?.phone)
const levelLabel = computed(() => (hasPhone.value ? '高' : '中'))
const levelPercent = computed(() => (hasPhone.value ? 100 : 80))
const levelColor = computed(() => (hasPhone.value ? '#16a34a' : '#d97706'))
const levelDesc = computed(() =>
  hasPhone.value
    ? '已设置登录密码、已绑定手机号，建议定期修改密码'
    : '已设置登录密码，建议绑定手机号并定期修改密码'
)

const strength = computed(() => {
  const value = form.newPassword
  if (!value) return { score: 0, label: '', color: '#94a3b8' }
  let score = 0
  if (value.length >= 6) score += 1
  if (/[A-Za-z]/.test(value) && /\d/.test(value)) score += 1
  if (value.length >= 10 && /[^A-Za-z0-9]/.test(value)) score += 1
  const labels = ['弱', '弱', '中', '强']
  const colors = ['#f43f5e', '#f43f5e', '#d97706', '#059669']
  return { score, label: labels[score], color: colors[score] }
})

const tips = [
  {
    icon: UserFilled,
    tone: 'green',
    title: '完成实名认证',
    tag: '实名认证',
    tagClass: 'tag-green',
    desc: '完成实名认证后方可正常使用打卡、薪资结算等完整功能，认证信息仅用于校方审核。'
  },
  {
    icon: Lock,
    tone: 'indigo',
    title: '设置高强度密码',
    tag: '密码强度',
    tagClass: 'tag-indigo',
    desc: '建议使用 8 位以上、包含字母与数字的密码，避免使用生日、学号等容易被猜测的组合。'
  },
  {
    icon: Warning,
    tone: 'red',
    title: '不要向他人泄露账号',
    tag: '账号保护',
    tagClass: 'tag-red',
    desc: '平台工作人员不会索要你的密码或验证码，请勿将账号转借他人使用，谨防钓鱼链接。'
  },
  {
    icon: Monitor,
    tone: 'yellow',
    title: '定期检查登录设备',
    tag: '设备安全',
    tagClass: 'tag-yellow',
    desc: '如发现陌生设备或异常登录记录，请立即修改密码并联系勤工助学管理中心。'
  }
]

function dateText(value?: string) {
  if (!value) return '—'
  const d = dayjs(String(value).replace('T', ' ').replace(/-/g, '/'))
  if (!d.isValid()) return String(value).replace('T', ' ').slice(0, 16)
  return d.format('YYYY-MM-DD HH:mm')
}

async function loadProfile() {
  loading.value = true
  try {
    const res: any = await (profileApi as any).get()
    account.value = res?.user || store.user || {}
  } catch {
    account.value = store.user || {}
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!formRef.value || submitting.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await profileApi.password({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword
    })
    ElMessage.success('密码已更新，请牢记新密码')
    formRef.value.resetFields()
  } finally {
    submitting.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-head h1 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
}

.top-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(0, 1fr);
  gap: 20px;
  align-items: stretch;
}

.info-card {
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.account-top {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 52px;
  height: 52px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  flex-shrink: 0;
}

.account-id {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.account-name {
  font-size: 17px;
  font-weight: 700;
  color: var(--text);
}

.info-rows {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 11px 0;
  border-bottom: 1px dashed var(--border);
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 13px;
  color: var(--text-sub);
}

.info-value {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.level-card {
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  justify-content: center;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
}

.level-top {
  display: flex;
  align-items: center;
  gap: 14px;
}

.level-icon {
  width: 48px;
  height: 48px;
  border-radius: 999px;
  background: #dcfce7;
  color: var(--success);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  flex-shrink: 0;
}

.level-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.level-desc {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--muted);
}

.level-track {
  height: 8px;
  border-radius: 999px;
  background: var(--border);
  overflow: hidden;
}

.level-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.3s;
}

.level-hint {
  margin: 0;
  font-size: 12px;
  color: var(--muted);
}

.pwd-card {
  padding: 24px;
}

.pwd-form {
  margin-top: 18px;
  max-width: 720px;
}

.two-col {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.strength {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 18px;
}

.strength-bar {
  width: 56px;
  height: 6px;
  border-radius: 999px;
  background: var(--border);
  transition: background 0.2s;
}

.strength-label {
  font-size: 12px;
  font-weight: 600;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
}

.tips-card {
  padding: 24px;
}

.tip-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 16px;
  border: 1px solid rgba(226, 232, 240, 0.7);
  border-radius: 12px;
  background: #f8fafc;
}

.tip-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.tone-green {
  background: #dcfce7;
  color: var(--success);
}

.tone-indigo {
  background: var(--primary-soft);
  color: var(--primary);
}

.tone-red {
  background: #fee2e2;
  color: #dc2626;
}

.tone-yellow {
  background: #fef9c3;
  color: var(--warning);
}

.tip-body {
  min-width: 0;
}

.tip-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.tip-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.tip-desc {
  margin: 6px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--text-sub);
}

@media (max-width: 960px) {
  .top-grid {
    grid-template-columns: 1fr;
  }

  .tip-list {
    grid-template-columns: 1fr;
  }

  .two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
