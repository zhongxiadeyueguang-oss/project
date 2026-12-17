<template>
  <div class="page">
    <div class="back-bar">
      <button class="back-btn" @click="router.push(`/jobs/${jobId}`)">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回岗位详情</span>
      </button>
    </div>

    <div class="sheet" v-loading="loading">
      <div class="page-head">
        <h2 class="page-title">投递岗位申请</h2>
        <p class="sub">填写申请信息，让用工部门更了解你</p>
      </div>

      <template v-if="job">
        <div class="card job-summary">
          <div class="summary-icon">
            <el-icon><Suitcase /></el-icon>
          </div>
          <div class="summary-info">
            <div class="summary-title-row">
              <span class="summary-title">{{ job.title }}</span>
              <span v-if="job.urgent" class="tag-soft tag-red">急招</span>
            </div>
            <span class="summary-sub">
              {{ job.category }} · {{ job.workTime }} · {{ job.location }}
            </span>
          </div>
          <div class="summary-salary">
            ￥{{ job.salaryAmount }}<small>/{{ salaryUnit(job) }}</small>
          </div>
        </div>

        <div class="card form-card">
          <div class="section-head">
            <span class="bar"></span>
            <h3>申请信息</h3>
          </div>

          <div v-if="unavailableTip" class="warning-tip">{{ unavailableTip }}</div>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="apply-form">
            <el-form-item prop="coverLetter">
              <template #label>
                <span class="label-row">
                  <span>自我介绍 / 申请理由</span>
                  <span class="label-hint">必填，建议 50-500 字</span>
                </span>
              </template>
              <el-input v-model="form.coverLetter" type="textarea" :rows="7" maxlength="500" show-word-limit
                placeholder="介绍你的专业背景、相关经验与时间安排，说明你为什么适合这个岗位……" />
            </el-form-item>

            <el-form-item label="联系电话">
              <el-input v-model="form.phone" maxlength="20" placeholder="请填写可联系到你的手机号">
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="可工作时间">
              <div class="time-chips">
                <button v-for="opt in timeOptions" :key="opt" type="button" class="time-chip"
                  :class="{ active: form.workTimes.includes(opt) }" @click="toggleTime(opt)">
                  {{ opt }}
                </button>
              </div>
              <span class="field-hint">可多选，便于用工部门结合课表安排排班</span>
            </el-form-item>
          </el-form>

          <div class="tip-box">
            <el-icon><InfoFilled /></el-icon>
            <span>请确保所填信息真实有效。提交后岗位负责人将在 1-3 个工作日内处理，结果会通过站内消息通知你。</span>
          </div>

          <div class="form-actions">
            <el-button @click="router.push(`/jobs/${jobId}`)">取消</el-button>
            <el-button type="primary" :loading="submitting" :disabled="!canSubmit" @click="submit">
              <el-icon style="margin-right: 6px"><Select /></el-icon>提交申请
            </el-button>
          </div>
        </div>
      </template>

      <div v-else-if="!loading" class="card empty-card">
        <el-empty description="岗位信息加载失败或该岗位已下架" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { ArrowLeft, InfoFilled, Phone, Select, Suitcase } from '@element-plus/icons-vue'
import { applicationApi, jobApi } from '@/api'
import type { Job } from '@/types'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const jobId = Number(route.params.jobId)
const job = ref<Job | null>(null)
const loading = ref(true)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const timeOptions = ['周一晚间', '周三晚间', '周五晚间', '周六上午', '周日上午']

const form = reactive({
  coverLetter: '',
  phone: '',
  workTimes: [] as string[]
})

const rules = {
  coverLetter: [{ required: true, message: '请填写自我介绍与申请理由', trigger: 'blur' }]
}

const unavailableTip = computed(() => {
  if (!job.value) return ''
  if (job.value.applied) return '你已投递过该岗位，无需重复提交。'
  if (job.value.status !== 'PUBLISHED') return '该岗位已下架，暂不能投递。'
  if (typeof job.value.remaining === 'number' && job.value.remaining <= 0) return '该岗位已招满，暂不能投递。'
  return ''
})

const canSubmit = computed(() => {
  if (!job.value) return false
  if (job.value.applied) return false
  if (job.value.status !== 'PUBLISHED') return false
  return typeof job.value.remaining === 'number' ? job.value.remaining > 0 : true
})

function salaryUnit(row: Job) {
  if (row.salaryUnit) return row.salaryUnit
  if (row.salaryType === 'DAILY') return '天'
  if (row.salaryType === 'MONTHLY') return '月'
  return '小时'
}

function toggleTime(value: string) {
  const index = form.workTimes.indexOf(value)
  if (index >= 0) form.workTimes.splice(index, 1)
  else form.workTimes.push(value)
}

async function load() {
  loading.value = true
  try {
    const data: any = await jobApi.detail(jobId)
    job.value = data || null
  } catch {
    job.value = null
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!formRef.value || !canSubmit.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const parts = [form.coverLetter.trim()]
    const phone = form.phone.trim()
    if (phone) parts.push(`联系电话：${phone}`)
    if (form.workTimes.length) parts.push(`可工作时间：${form.workTimes.join('、')}`)
    await applicationApi.apply({ jobId, coverLetter: parts.join('\n') })
    ElMessage.success('申请已提交，请等待用工部门处理')
    router.push('/applications')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  form.phone = store.user?.phone || ''
  load()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.back-bar {
  display: flex;
  align-items: center;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: none;
  background: transparent;
  padding: 0;
  font-size: 14px;
  color: var(--text-sub);
  cursor: pointer;
  transition: color 0.2s;
}

.back-btn:hover {
  color: var(--primary);
}

.sheet {
  width: 100%;
  max-width: 860px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 320px;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.job-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 14px;
}

.summary-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.summary-icon .el-icon {
  font-size: 20px;
}

.summary-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  flex: 1;
}

.summary-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.summary-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.summary-sub {
  font-size: 12px;
  color: var(--muted);
}

.summary-salary {
  font-size: 18px;
  font-weight: 800;
  color: var(--primary);
  flex-shrink: 0;
}

.summary-salary small {
  font-size: 11px;
  font-weight: 400;
  color: var(--muted);
  margin-left: 2px;
}

.form-card {
  padding: 28px;
  border-radius: 14px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-head h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
}

.bar {
  width: 5px;
  height: 16px;
  border-radius: 9999px;
  background: var(--primary);
}

.warning-tip {
  padding: 10px 14px;
  border-radius: 10px;
  background: #fffbeb;
  color: #b45309;
  font-size: 12px;
  line-height: 20px;
}

.apply-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.apply-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
  padding-bottom: 8px;
}

.apply-form :deep(.el-input__wrapper),
.apply-form :deep(.el-textarea__inner) {
  border-radius: 10px;
}

.label-row {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.label-hint {
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
}

.time-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.time-chip {
  border: 1px solid transparent;
  background: var(--chip);
  color: var(--text-sub);
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.time-chip:hover {
  color: var(--primary);
}

.time-chip.active {
  background: var(--primary-soft);
  border-color: #c7d2fe;
  color: var(--primary-brand);
  font-weight: 600;
}

.field-hint {
  display: block;
  width: 100%;
  margin-top: 6px;
  font-size: 12px;
  color: var(--muted);
}

.tip-box {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  border-radius: 10px;
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-size: 12px;
  line-height: 20px;
}

.tip-box .el-icon {
  font-size: 16px;
  margin-top: 2px;
  flex-shrink: 0;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.empty-card {
  padding: 32px;
}

@media (max-width: 720px) {
  .job-summary {
    flex-wrap: wrap;
  }

  .summary-salary {
    margin-left: 56px;
  }

  .form-card {
    padding: 20px;
  }
}
</style>
