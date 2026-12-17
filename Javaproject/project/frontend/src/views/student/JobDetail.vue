<template>
  <div class="page">
    <div class="back-bar">
      <button class="back-btn" @click="router.push('/jobs')">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回岗位大厅</span>
      </button>
      <span v-if="job" class="crumb">{{ job.category }} / {{ job.title }}</span>
    </div>

    <div class="body" v-loading="loading">
      <template v-if="job">
        <div class="layout">
          <main class="main-col">
            <section class="card head-card">
              <div class="head-top">
                <div class="head-left">
                  <div class="head-icon">
                    <el-icon><Suitcase /></el-icon>
                  </div>
                  <div class="head-info">
                    <div class="title-row">
                      <h1 class="job-title">{{ job.title }}</h1>
                      <span v-if="job.urgent" class="tag-soft tag-red urgent">急招</span>
                      <span class="tag-soft" :class="statusClass(job.status)">{{ statusText(job.status) }}</span>
                    </div>
                    <div class="chips">
                      <span class="tag-soft">{{ job.category }}</span>
                      <span class="tag-soft">{{ salaryTypeText(job.salaryType) }}</span>
                      <span v-if="job.workTime" class="tag-soft">{{ job.workTime }}</span>
                    </div>
                  </div>
                </div>
                <div class="head-salary">
                  <div class="amount-row">
                    <span class="amount">￥{{ job.salaryAmount }}</span>
                    <span class="unit">/ {{ salaryUnit(job) }}</span>
                  </div>
                  <span class="updated">发布于 {{ relativeTime(job.createdAt) }}</span>
                </div>
              </div>

              <div class="info-grid">
                <div class="info-item">
                  <el-icon><Clock /></el-icon>
                  <span class="info-label">工作时间</span>
                  <span class="info-value">{{ job.workTime || '—' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span class="info-label">工作地点</span>
                  <span class="info-value">{{ job.location || '—' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span class="info-label">招聘人数</span>
                  <span class="info-value">{{ job.headcount }} 人</span>
                </div>
                <div class="info-item">
                  <el-icon><Wallet /></el-icon>
                  <span class="info-label">结算方式</span>
                  <span class="info-value">{{ settlement }}</span>
                </div>
              </div>
            </section>

            <section class="card section-card">
              <div class="section-head">
                <span class="bar"></span>
                <h3>岗位描述</h3>
              </div>
              <div class="section-body">
                <p v-for="(paragraph, index) in descriptionList" :key="index" class="paragraph">
                  {{ paragraph }}
                </p>
                <p v-if="!descriptionList.length" class="muted">暂无岗位描述</p>
              </div>
            </section>

            <section class="card section-card">
              <div class="section-head">
                <span class="bar"></span>
                <h3>任职要求</h3>
              </div>
              <div class="requirements">
                <div v-for="(item, index) in requirementList" :key="index" class="requirement-item">
                  <el-icon><CircleCheck /></el-icon>
                  <span>{{ item }}</span>
                </div>
                <p v-if="!requirementList.length" class="muted">暂无任职要求</p>
              </div>
            </section>
          </main>

          <aside class="aside">
            <section class="card dept-card">
              <div class="section-head">
                <span class="bar"></span>
                <h3>用工部门</h3>
              </div>
              <div class="dept-head">
                <div class="dept-avatar">
                  <el-icon><OfficeBuilding /></el-icon>
                </div>
                <div class="dept-info">
                  <div class="dept-name">{{ employer.name }}</div>
                  <div class="muted small">{{ job.category }} 岗位发布方</div>
                </div>
              </div>
              <div class="dept-rows">
                <div class="dept-row">
                  <el-icon><User /></el-icon>
                  <span class="dept-label">联系人</span>
                  <span class="dept-value">{{ employer.contact }}</span>
                </div>
                <div v-if="employer.phone" class="dept-row">
                  <el-icon><Phone /></el-icon>
                  <span class="dept-label">联系电话</span>
                  <span class="dept-value">{{ employer.phone }}</span>
                </div>
                <div class="dept-row">
                  <el-icon><Location /></el-icon>
                  <span class="dept-label">地址</span>
                  <span class="dept-value">{{ employer.address }}</span>
                </div>
              </div>
              <p v-if="employer.description" class="dept-desc">{{ employer.description }}</p>
            </section>
          </aside>
        </div>

        <div class="action-bar">
          <div class="action-info">
            <span class="action-label">薪酬待遇</span>
            <span class="action-amount">￥{{ job.salaryAmount }}<small>/ {{ salaryUnit(job) }}</small></span>
            <span class="action-divider"></span>
            <span class="action-dept">{{ job.employerName }} · {{ job.location }}</span>
          </div>
          <div class="action-btns">
            <el-button v-if="closed" size="large" disabled>已招满关闭</el-button>
            <el-button v-else-if="applied" size="large" disabled>已投递</el-button>
            <el-button v-else type="primary" size="large" :disabled="!canApply" @click="goApply">立即申请</el-button>
          </div>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="岗位不存在或已下架" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeft,
  CircleCheck,
  Clock,
  Location,
  OfficeBuilding,
  Phone,
  Suitcase,
  User,
  Wallet
} from '@element-plus/icons-vue'
import { jobApi } from '@/api'
import type { Job } from '@/types'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const job = ref<Job | null>(null)
const loading = ref(true)

const employer = computed(() => {
  const data: any = job.value || {}
  return {
    name: data.employerName || '—',
    contact: data.employerContact || data.contact || data.contactName || '—',
    phone: data.employerPhone || data.phone || '',
    address: data.employerAddress || data.address || data.location || '—',
    description: data.employerDescription || ''
  }
})

const descriptionList = computed(() => {
  const text = job.value?.description || ''
  return text
    .split(/\n+/)
    .map((item) => item.trim())
    .filter(Boolean)
})

const requirementList = computed(() => {
  const text = job.value?.requirements || ''
  return text
    .split(/[\n;；]+/)
    .map((item) => item.trim())
    .filter(Boolean)
})

const settlement = computed(() => {
  if (!job.value) return '—'
  const unit = salaryUnit(job.value)
  return `${salaryTypeText(job.value.salaryType)}结算 · ￥${job.value.salaryAmount}/${unit}`
})

const closed = computed(() => {
  if (!job.value) return true
  if (job.value.status === 'CLOSED') return true
  return typeof job.value.remaining === 'number' && job.value.remaining <= 0
})

const applied = computed(() => !!job.value?.applied)

const canApply = computed(() => {
  if (!job.value) return false
  return job.value.status === 'PUBLISHED' && !closed.value && !applied.value
})

function salaryUnit(row: Job) {
  if (row.salaryUnit) return row.salaryUnit
  if (row.salaryType === 'DAILY') return '天'
  if (row.salaryType === 'MONTHLY') return '月'
  return '小时'
}

function salaryTypeText(type?: string) {
  return ({ HOURLY: '时薪', DAILY: '日薪', MONTHLY: '月薪' } as any)[type || ''] || ''
}

function statusText(status?: string) {
  return ({ PUBLISHED: '招募中', CLOSED: '已关闭', PENDING: '待审核', REJECTED: '已下架' } as any)[status || ''] || status || ''
}

function statusClass(status?: string) {
  return ({
    PUBLISHED: 'tag-green',
    CLOSED: 'tag-yellow',
    PENDING: 'tag-yellow',
    REJECTED: 'tag-red'
  } as any)[status || ''] || ''
}

function relativeTime(value?: string) {
  if (!value) return '—'
  const time = new Date(String(value).replace(' ', 'T')).getTime()
  if (Number.isNaN(time)) return String(value).slice(0, 10)
  const minutes = Math.floor((Date.now() - time) / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} 小时前`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days} 天前`
  return String(value).replace('T', ' ').slice(0, 10)
}

function goApply() {
  if (!job.value || !canApply.value) return
  router.push(`/apply/${job.value.id}`)
}

async function load() {
  loading.value = true
  try {
    const data: any = await jobApi.detail(id)
    job.value = data || null
  } catch {
    job.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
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
  gap: 8px;
  flex-wrap: wrap;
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

.crumb {
  font-size: 14px;
  color: var(--muted);
  border-left: 1px solid var(--border);
  padding-left: 10px;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 360px;
}

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 24px;
  align-items: start;
}

.main-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

.head-card {
  padding: 28px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.head-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
}

.head-left {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  min-width: 0;
}

.head-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.head-icon .el-icon {
  font-size: 32px;
}

.head-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.job-title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--text);
  line-height: 1.35;
}

.urgent {
  font-size: 11px;
  padding: 2px 8px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.head-salary {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}

.amount-row {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.amount {
  font-size: 32px;
  font-weight: 800;
  color: var(--primary);
  line-height: 1;
}

.unit {
  font-size: 14px;
  color: var(--muted);
}

.updated {
  font-size: 12px;
  color: var(--muted);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
  padding: 16px;
  border-radius: 12px;
  background: var(--bg);
}

.info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 4px 8px;
  text-align: center;
  min-width: 0;
}

.info-item + .info-item {
  border-left: 1px solid var(--border);
}

.info-item .el-icon {
  font-size: 18px;
  color: var(--primary);
}

.info-label {
  font-size: 12px;
  color: var(--muted);
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
  word-break: break-all;
}

.section-card {
  padding: 28px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-head h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--text);
}

.bar {
  width: 5px;
  height: 20px;
  border-radius: 9999px;
  background: var(--primary);
}

.section-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.paragraph {
  margin: 0;
  font-size: 14px;
  line-height: 1.85;
  color: #475569;
}

.requirements {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.requirement-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  font-size: 14px;
  line-height: 1.7;
  color: #475569;
}

.requirement-item .el-icon {
  font-size: 18px;
  color: #10b981;
  margin-top: 2px;
  flex-shrink: 0;
}

.aside {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 88px;
}

.dept-card {
  padding: 24px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dept-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dept-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.dept-avatar .el-icon {
  font-size: 24px;
}

.dept-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.dept-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.small {
  font-size: 12px;
}

.dept-rows {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 14px 0;
  border-top: 1px solid var(--border);
  border-bottom: 1px solid var(--border);
}

.dept-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  min-width: 0;
}

.dept-row .el-icon {
  color: var(--muted);
  flex-shrink: 0;
}

.dept-label {
  color: var(--muted);
  flex-shrink: 0;
  width: 56px;
}

.dept-value {
  color: #334155;
  font-weight: 500;
  word-break: break-all;
}

.dept-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.75;
  color: var(--text-sub);
}

.action-bar {
  position: sticky;
  bottom: 12px;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 14px 24px;
  border-radius: 16px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.8);
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.12);
}

.action-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  min-width: 0;
}

.action-label {
  font-size: 13px;
  color: var(--muted);
}

.action-amount {
  font-size: 24px;
  font-weight: 800;
  color: var(--primary);
}

.action-amount small {
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
  margin-left: 2px;
}

.action-divider {
  width: 1px;
  height: 20px;
  background: var(--border);
}

.action-dept {
  font-size: 13px;
  color: var(--text-sub);
}

.action-btns {
  display: flex;
  align-items: center;
  gap: 12px;
}

@media (max-width: 1080px) {
  .layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .aside {
    position: static;
  }
}

@media (max-width: 760px) {
  .head-top {
    flex-direction: column;
  }

  .head-salary {
    align-items: flex-start;
  }

  .info-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px 8px;
  }

  .info-item + .info-item {
    border-left: none;
  }

  .action-bar {
    position: static;
    padding: 14px 16px;
  }
}
</style>
