<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2 class="page-title">{{ isStudent ? '个人中心' : '企业资料' }}</h2>
        <p class="sub">
          {{ isStudent ? '完善个人资料，让岗位负责人更了解你，提升录用机会' : '完善单位资料，让同学们更信任你的岗位' }}
        </p>
      </div>
      <span :class="['tag-soft', verified ? 'tag-green' : 'tag-yellow']">
        {{ verified ? '已认证' : '未认证' }}
      </span>
    </div>

    <div class="body">
      <aside class="side">
        <section class="card profile-card">
          <div class="avatar">{{ initial }}</div>

          <div class="p-name">{{ user.realName || user.username || '未命名用户' }}</div>

          <div class="p-tags">
            <span class="tag-soft tag-indigo">{{ roleLabel }}</span>
            <span :class="['tag-soft', verified ? 'tag-green' : 'tag-yellow']">
              {{ verified ? '已认证' : '未认证' }}
            </span>
          </div>

          <div class="p-sub">{{ subTitle }}</div>
          <div class="p-chip">{{ idChip }}</div>

          <div class="credit">
            <div class="credit-head">
              <span>信用分</span>
              <strong>{{ creditScore }}</strong>
            </div>
            <el-progress
              :percentage="creditPercent"
              :stroke-width="8"
              :show-text="false"
              :color="creditColor"
            />
            <div class="credit-note">依据履约与守时表现综合计算</div>
          </div>
        </section>
      </aside>

      <div class="content">
        <section class="card form-card">
          <div class="card-head">
            <span class="bar"></span>
            <span class="section-title">{{ isStudent ? '基本资料' : '单位资料' }}</span>
          </div>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="profile-form">
            <div class="form-grid" v-if="isStudent">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="form.realName" placeholder="请输入真实姓名" :prefix-icon="User" maxlength="20" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Iphone" maxlength="11" />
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

              <el-form-item label="技能标签" class="span-2">
                <div class="skill-editor">
                  <span v-for="tag in skillTags" :key="tag" class="skill-tag">
                    {{ tag }}
                    <el-icon class="skill-remove" @click="removeSkill(tag)"><Close /></el-icon>
                  </span>
                  <input
                    v-if="skillTags.length < 8"
                    v-model="skillInput"
                    class="skill-input"
                    placeholder="+ 添加标签"
                    @keyup.enter.prevent="addSkill"
                    @blur="addSkill"
                  />
                  <span class="skill-hint">最多 8 个，回车添加</span>
                </div>
              </el-form-item>

              <el-form-item label="个人简介" prop="bio" class="span-2">
                <el-input
                  v-model="form.bio"
                  type="textarea"
                  :rows="4"
                  maxlength="300"
                  show-word-limit
                  placeholder="介绍你的经历、优势与可工作时间，让岗位负责人更了解你……"
                />
              </el-form-item>
            </div>

            <div class="form-grid" v-else>
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="form.realName" placeholder="请输入真实姓名" :prefix-icon="User" maxlength="20" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Iphone" maxlength="11" />
              </el-form-item>

              <el-form-item label="单位名称" prop="companyName">
                <el-input v-model="form.companyName" placeholder="如：图书馆流通部" />
              </el-form-item>
              <el-form-item label="联系人" prop="contact">
                <el-input v-model="form.contact" placeholder="请输入联系人姓名" :prefix-icon="User" />
              </el-form-item>

              <el-form-item label="单位地址" prop="address">
                <el-input v-model="form.address" placeholder="请输入单位地址" />
              </el-form-item>
              <el-form-item label="执照编号" prop="licenseNo">
                <el-input v-model="form.licenseNo" placeholder="请输入营业执照 / 机构编号" />
              </el-form-item>

              <el-form-item label="单位简介" prop="description" class="span-2">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="4"
                  maxlength="300"
                  show-word-limit
                  placeholder="介绍单位情况与用工环境，帮助同学了解岗位背景……"
                />
              </el-form-item>
            </div>

            <div class="form-actions">
              <el-button :disabled="submitting" @click="resetForm">重置</el-button>
              <el-button type="primary" :loading="submitting" @click="submit">保存修改</el-button>
            </div>
          </el-form>
        </section>

        <section v-if="isStudent" class="card verify-card">
          <div class="card-head">
            <span class="bar"></span>
            <span class="section-title">实名认证</span>
            <span :class="['tag-soft', verified ? 'tag-green' : 'tag-yellow']">
              {{ verified ? '已认证' : '未认证' }}
            </span>
          </div>

          <div v-if="verified" class="verified-box">
            <div class="verified-icon">
              <el-icon><CircleCheckFilled /></el-icon>
            </div>
            <div>
              <div class="verified-title">已完成实名认证</div>
              <div class="verified-sub">
                {{ user.realName || '—' }} · 学号 {{ profile.studentNo || '—' }} ·
                证件号 {{ profile.idCardMasked || '已加密' }}
              </div>
            </div>
          </div>

          <template v-else>
            <p class="verify-desc">
              完成实名认证可提升账号信用等级，保障你的用工权益。认证信息仅用于学校数据核验，不会对外展示。
            </p>
            <el-form
              ref="verifyRef"
              :model="verifyForm"
              :rules="verifyRules"
              label-position="top"
              class="verify-form"
            >
              <el-form-item label="学号" prop="studentNo">
                <el-input v-model="verifyForm.studentNo" placeholder="请输入学号" :prefix-icon="Postcard" />
              </el-form-item>
              <el-form-item label="身份证号" prop="idCard">
                <el-input
                  v-model="verifyForm.idCard"
                  placeholder="请输入 18 位身份证号"
                  :prefix-icon="Lock"
                  maxlength="18"
                />
              </el-form-item>
              <div class="verify-actions">
                <el-button type="primary" :loading="verifying" @click="submitVerify">提交认证</el-button>
              </div>
            </el-form>
          </template>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { User, Iphone, Postcard, School, Collection, Close, CircleCheckFilled, Lock } from '@element-plus/icons-vue'
import { profileApi } from '@/api'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const isStudent = computed(() => store.role === 'STUDENT')

const loading = ref(false)
const submitting = ref(false)
const verifying = ref(false)

const user = ref<any>({ ...(store.user || {}) })
const profile = ref<any>({})

const form = reactive({
  realName: '',
  phone: '',
  studentNo: '',
  major: '',
  grade: '',
  college: '',
  bio: '',
  companyName: '',
  contact: '',
  address: '',
  licenseNo: '',
  description: ''
})

const skillTags = ref<string[]>([])
const skillInput = ref('')
const grades = ['2021级', '2022级', '2023级', '2024级', '2025级', '2026级']

const formRef = ref<FormInstance>()
const verifyRef = ref<FormInstance>()
const verifyForm = reactive({ studentNo: '', idCard: '' })

const verifyRules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入 18 位有效身份证号', trigger: 'blur' }
  ]
}

const rules = computed(() => {
  const base: any = {
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
    phone: [
      { required: true, message: '请输入手机号', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
    ]
  }
  if (isStudent.value) {
    return {
      ...base,
      studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }]
    }
  }
  return {
    ...base,
    companyName: [{ required: true, message: '请输入单位名称', trigger: 'blur' }]
  }
})

const roleLabel = computed(() => {
  if (store.role === 'STUDENT') return '学生'
  if (store.role === 'EMPLOYER') return '岗位负责人'
  return '管理员'
})

const verified = computed(() => !!profile.value.verified)

const initial = computed(() => (user.value.realName || user.value.username || '?').slice(0, 1))

const subTitle = computed(() => {
  if (isStudent.value) {
    const text = [profile.value.college, profile.value.major, profile.value.grade].filter(Boolean).join(' · ')
    return text || '完善学院、专业与年级信息'
  }
  const contact = profile.value.contact
  return contact ? `联系人：${contact}` : '完善单位联系人与地址信息'
})

const idChip = computed(() => {
  if (isStudent.value) {
    return profile.value.studentNo ? `学号 ${profile.value.studentNo}` : '学号未填写'
  }
  return profile.value.companyName || '单位名称未填写'
})

const creditScore = computed(() => {
  const value = Number(user.value.creditScore)
  return Number.isFinite(value) ? Math.round(value) : 100
})

const creditPercent = computed(() => Math.min(100, Math.max(0, creditScore.value)))

const creditColor = computed(() => {
  if (creditScore.value >= 90) return '#059669'
  if (creditScore.value >= 75) return '#d97706'
  return '#f43f5e'
})

function parseSkills(value?: string | string[]) {
  const text = Array.isArray(value) ? value.join(',') : value || ''
  return text
    .split(/[,，、;；\s]+/)
    .map((item) => item.trim())
    .filter(Boolean)
}

function fillForm() {
  form.realName = user.value.realName || ''
  form.phone = user.value.phone || ''

  if (isStudent.value) {
    form.studentNo = profile.value.studentNo || ''
    form.major = profile.value.major || ''
    form.grade = profile.value.grade || ''
    form.college = profile.value.college || ''
    form.bio = profile.value.bio || ''
    skillTags.value = parseSkills(profile.value.skills)
  } else {
    form.companyName = profile.value.companyName || ''
    form.contact = profile.value.contact || ''
    form.address = profile.value.address || ''
    form.licenseNo = profile.value.licenseNo || ''
    form.description = profile.value.description || ''
    form.phone = profile.value.phone || user.value.phone || ''
  }

  verifyForm.studentNo = profile.value.studentNo || ''
  verifyForm.idCard = ''
  skillInput.value = ''
}

async function load() {
  loading.value = true
  try {
    const data: any = await profileApi.get()
    user.value = data?.user || store.user || {}
    const fallback = data?.profile || (data?.user ? {} : data || {})
    profile.value = isStudent.value
      ? data?.studentProfile || fallback
      : data?.employerProfile || fallback
    fillForm()
  } catch (e: any) {
    user.value = { ...(store.user || {}) }
    fillForm()
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '资料加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

function addSkill() {
  const value = skillInput.value.trim().replace(/[,，、;；]/g, '')
  if (!value) {
    skillInput.value = ''
    return
  }
  if (skillTags.value.includes(value)) {
    skillInput.value = ''
    return
  }
  if (skillTags.value.length >= 8) {
    ElMessage.warning('技能标签最多添加 8 个')
    skillInput.value = ''
    return
  }
  skillTags.value.push(value)
  skillInput.value = ''
}

function removeSkill(tag: string) {
  skillTags.value = skillTags.value.filter((item) => item !== tag)
}

function resetForm() {
  fillForm()
  ElMessage.info('已还原为当前保存的资料')
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const payload = isStudent.value
      ? {
          realName: form.realName.trim(),
          phone: form.phone.trim(),
          studentNo: form.studentNo.trim(),
          major: form.major.trim(),
          grade: form.grade,
          college: form.college.trim(),
          skills: skillTags.value.join(','),
          bio: form.bio.trim()
        }
      : {
          realName: form.realName.trim(),
          phone: form.phone.trim(),
          companyName: form.companyName.trim(),
          contact: form.contact.trim(),
          address: form.address.trim(),
          licenseNo: form.licenseNo.trim(),
          description: form.description.trim()
        }

    await profileApi.update(payload)
    user.value = { ...user.value, realName: payload.realName, phone: payload.phone }
    profile.value = { ...profile.value, ...payload }
    if (store.user) {
      store.setSession(store.token, {
        ...store.user,
        realName: payload.realName,
        phone: payload.phone
      })
    }
    ElMessage.success('资料已保存')
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '保存失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function submitVerify() {
  if (!verifyRef.value) return
  try {
    await verifyRef.value.validate()
  } catch {
    return
  }

  verifying.value = true
  try {
    const res: any = await profileApi.verify({
      studentNo: verifyForm.studentNo.trim(),
      idCard: verifyForm.idCard.trim()
    })
    profile.value = {
      ...profile.value,
      ...(res?.studentProfile || res?.profile || {}),
      studentNo: verifyForm.studentNo.trim(),
      verified: true
    }
    verifyForm.idCard = ''
    ElMessage.success('实名认证成功')
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '认证失败，请核对信息后重试')
  } finally {
    verifying.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.body {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.side {
  position: sticky;
  top: 84px;
}

.profile-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 12px;
}

.avatar {
  width: 84px;
  height: 84px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 30px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.p-name {
  font-size: 20px;
  font-weight: 700;
  color: var(--text);
}

.p-tags {
  display: flex;
  align-items: center;
  gap: 8px;
}

.p-sub {
  font-size: 13px;
  color: var(--text-sub);
  line-height: 1.6;
}

.p-chip {
  max-width: 100%;
  padding: 4px 12px;
  border-radius: 999px;
  background: var(--chip);
  color: #475569;
  font-size: 12px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.credit {
  width: 100%;
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--border);
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.credit-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-sub);
  font-weight: 500;
}

.credit-head strong {
  font-size: 18px;
  font-weight: 800;
  color: var(--text);
}

.credit-note {
  font-size: 12px;
  color: var(--muted);
}

.content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

.form-card,
.verify-card {
  padding: 24px;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
}

.card-head .tag-soft {
  margin-left: 4px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.span-2 {
  grid-column: span 2;
}

.profile-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #334155;
}

.profile-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.profile-form :deep(.el-input__wrapper),
.verify-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 1px 14px;
  box-shadow: 0 0 0 1px var(--border) inset;
}

.profile-form :deep(.el-input__wrapper.is-focus),
.verify-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary) inset;
}

.profile-form :deep(.el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px var(--border) inset;
  padding: 10px 14px;
  line-height: 1.7;
}

.skill-editor {
  width: 100%;
  min-height: 44px;
  padding: 8px 12px;
  border: 1px solid var(--border);
  border-radius: 10px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  background: #fff;
}

.skill-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 8px;
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-size: 13px;
  font-weight: 600;
}

.skill-remove {
  cursor: pointer;
  font-size: 13px;
  color: #6366f1;
}

.skill-remove:hover {
  color: var(--primary-hover);
}

.skill-input {
  width: 96px;
  border: none;
  outline: none;
  font-size: 13px;
  color: var(--text);
  background: transparent;
}

.skill-hint {
  margin-left: auto;
  font-size: 12px;
  color: var(--muted);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 4px;
}

.verify-desc {
  margin: 0 0 16px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
}

.verify-form {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.verify-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #334155;
}

.verify-actions {
  grid-column: span 2;
  display: flex;
  justify-content: flex-end;
}

.verified-box {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: 14px;
  background: var(--success-soft);
}

.verified-icon {
  width: 48px;
  height: 48px;
  border-radius: 999px;
  background: #dcfce7;
  color: var(--success);
  font-size: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.verified-title {
  font-size: 16px;
  font-weight: 700;
  color: #166534;
}

.verified-sub {
  margin-top: 4px;
  font-size: 13px;
  color: #15803d;
}

@media (max-width: 960px) {
  .body {
    grid-template-columns: 1fr;
  }

  .side {
    position: static;
  }
}

@media (max-width: 680px) {
  .form-grid,
  .verify-form {
    grid-template-columns: 1fr;
  }

  .span-2,
  .verify-actions {
    grid-column: span 1;
  }
}
</style>
