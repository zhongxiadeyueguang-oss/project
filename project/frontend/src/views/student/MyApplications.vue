<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">我的申请</h2>
        <p class="sub">查看你投递的所有岗位申请及处理状态</p>
      </div>
      <div class="stat-row">
        <div class="stat-card">
          <div class="stat-value">{{ stats.all }}</div>
          <div class="stat-label">全部申请</div>
        </div>
        <div class="stat-card pending">
          <div class="stat-value">{{ stats.pending }}</div>
          <div class="stat-label">待处理</div>
        </div>
        <div class="stat-card hired">
          <div class="stat-value">{{ stats.hired }}</div>
          <div class="stat-label">已录用</div>
        </div>
        <div class="stat-card rejected">
          <div class="stat-value">{{ stats.rejected }}</div>
          <div class="stat-label">已拒绝</div>
        </div>
      </div>
    </div>

    <div class="card tabs-card">
      <div class="tabs">
        <button v-for="tab in tabs" :key="tab.key" class="tab" :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key">
          {{ tab.label }} ({{ tab.count }})
        </button>
      </div>
    </div>

    <div v-loading="loading" class="list-wrap">
      <div v-if="filtered.length" class="list">
        <div v-for="app in filtered" :key="app.id" class="card app-card">
          <div class="card-top">
            <div class="job">
              <div class="job-icon" :class="statusClass(app.status)">
                <el-icon><Briefcase /></el-icon>
              </div>
              <div class="job-info">
                <div class="job-title">{{ app.jobTitle }}</div>
                <div class="job-meta">
                  <span>{{ app.employerName || '用工部门待确认' }}</span>
                  <span class="dot">·</span>
                  <span>{{ salaryText(app) }}</span>
                </div>
              </div>
            </div>
            <span class="status-tag" :class="statusClass(app.status)">{{ statusText(app.status) }}</span>
          </div>

          <div v-if="app.coverLetter" class="letter">
            <div class="letter-label">
              <el-icon><Document /></el-icon>
              <span>我的申请理由</span>
            </div>
            <p>{{ app.coverLetter }}</p>
          </div>

          <div v-if="app.reply" class="reply" :class="{ 'reply-red': app.status === 'REJECTED' }">
            <div class="reply-label">
              <el-icon><ChatLineRound /></el-icon>
              <span>岗位负责人回复</span>
            </div>
            <p>{{ app.reply }}</p>
          </div>

          <div class="card-bottom">
            <div class="time">
              <el-icon><Clock /></el-icon>
              <span>
                投递于 {{ dateText(app.createdAt) }}
                <template v-if="app.handledAt"> · 处理于 {{ dateText(app.handledAt) }}</template>
                <template v-else-if="app.status === 'PENDING'"> · 等待岗位负责人处理</template>
              </span>
            </div>
            <div class="actions">
              <el-button size="small" @click="goJob(app)">查看岗位</el-button>
              <el-button v-if="app.status === 'PENDING'" size="small" :loading="withdrawingId === app.id"
                :disabled="withdrawingId !== null && withdrawingId !== app.id" @click="withdraw(app)">
                撤回申请
              </el-button>
              <el-button v-if="isHired(app)" type="primary" size="small" @click="goCheckIn">
                去打卡
              </el-button>
              <el-button v-if="app.status === 'HIRED'" size="small" :loading="resigningId === app.id"
                :disabled="resigningId !== null && resigningId !== app.id" @click="resign(app)">
                辞职
              </el-button>
              <el-button v-if="app.status === 'COMPLETED' || app.status === 'RESIGNED'" type="primary" size="small"
                @click="goReview">
                去评价
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="!loading" class="card empty-card">
        <el-empty :description="emptyText" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Briefcase, ChatLineRound, Clock, Document } from '@element-plus/icons-vue'
import { applicationApi } from '@/api'
import type { Application } from '@/types'

const router = useRouter()
const applications = ref<Application[]>([])
const loading = ref(false)
const activeTab = ref('ALL')
const withdrawingId = ref<number | null>(null)
const resigningId = ref<number | null>(null)

const stats = computed(() => ({
  all: applications.value.length,
  pending: applications.value.filter((a) => a.status === 'PENDING').length,
  approved: applications.value.filter((a) => a.status === 'APPROVED').length,
  hired: applications.value.filter((a) => a.status === 'HIRED').length,
  completed: applications.value.filter((a) => a.status === 'COMPLETED').length,
  resigned: applications.value.filter((a) => a.status === 'RESIGNED').length,
  rejected: applications.value.filter((a) => a.status === 'REJECTED').length
}))

const tabs = computed(() => [
  { key: 'ALL', label: '全部', count: stats.value.all },
  { key: 'PENDING', label: '待处理', count: stats.value.pending },
  { key: 'APPROVED', label: '已通过', count: stats.value.approved },
  { key: 'HIRED', label: '已录用', count: stats.value.hired },
  { key: 'COMPLETED', label: '已完成', count: stats.value.completed },
  { key: 'RESIGNED', label: '已辞职', count: stats.value.resigned },
  { key: 'REJECTED', label: '已拒绝', count: stats.value.rejected }
])

const filtered = computed(() => {
  if (activeTab.value === 'ALL') return applications.value
  return applications.value.filter((a) => a.status === activeTab.value)
})

const emptyText = computed(() => {
  if (activeTab.value === 'ALL') return '你还没有投递任何岗位，去岗位大厅看看吧'
  return '该分类下暂无申请记录'
})

function isHired(app: Application) {
  return app.status === 'HIRED'
}

function statusText(status: string) {
  return ({
    PENDING: '待处理',
    APPROVED: '已通过',
    HIRED: '已录用',
    COMPLETED: '已完成',
    RESIGNED: '已辞职',
    REJECTED: '已拒绝',
    WITHDRAWN: '已撤回'
  } as any)[status] || status
}

function statusClass(status: string) {
  return ({
    PENDING: 'st-pending',
    APPROVED: 'st-approved',
    HIRED: 'st-hired',
    COMPLETED: 'st-hired',
    RESIGNED: 'st-withdrawn',
    REJECTED: 'st-rejected',
    WITHDRAWN: 'st-withdrawn'
  } as any)[status] || 'st-withdrawn'
}

function salaryText(app: Application) {
  const data = app as any
  const amount = Number(data.salaryAmount ?? 0)
  const value = amount.toLocaleString('zh-CN', { maximumFractionDigits: 2 })
  const unit = data.salaryType === 'DAILY' ? '天' : data.salaryType === 'MONTHLY' ? '月' : '时'
  return `￥${value}/${unit}`
}

function dateText(value?: string) {
  if (!value) return '—'
  const text = value.replace('T', ' ')
  return text.slice(0, 16)
}

async function load() {
  loading.value = true
  try {
    const res: any = await applicationApi.mine()
    applications.value = Array.isArray(res) ? res : res?.list || []
  } finally {
    loading.value = false
  }
}

function goJob(app: Application) {
  router.push(`/jobs/${app.jobId}`)
}

function goCheckIn() {
  router.push('/checkin')
}

function goReview() {
  router.push('/reviews')
}

async function resign(app: Application) {
  if (resigningId.value !== null) return
  try {
    await ElMessageBox.confirm(
      `辞职后该岗位的用工关系将结束，确认辞去「${app.jobTitle}」吗？`,
      '申请辞职',
      { type: 'warning', confirmButtonText: '确认辞职', cancelButtonText: '再想想' }
    )
  } catch {
    return
  }
  resigningId.value = app.id
  try {
    await applicationApi.resign(app.id)
    ElMessage.success('已提交辞职')
    await load()
  } finally {
    resigningId.value = null
  }
}

async function withdraw(app: Application) {
  if (withdrawingId.value !== null) return
  try {
    await ElMessageBox.confirm(
      `撤回后将无法恢复，确认撤回对「${app.jobTitle}」的申请吗？`,
      '撤回申请',
      { type: 'warning', confirmButtonText: '确认撤回', cancelButtonText: '再想想' }
    )
  } catch {
    return
  }
  withdrawingId.value = app.id
  try {
    await applicationApi.withdraw(app.id)
    ElMessage.success('申请已撤回')
    await load()
  } finally {
    withdrawingId.value = null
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
  flex-wrap: wrap;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.stat-row {
  display: flex;
  align-items: stretch;
  gap: 12px;
  flex-wrap: wrap;
}

.stat-card {
  min-width: 92px;
  padding: 10px 20px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.7);
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 20px;
  font-weight: 800;
  color: var(--text);
  line-height: 26px;
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
}

.stat-card.pending {
  background: #fffbeb;
  border-color: #fef3c7;
}

.stat-card.pending .stat-value,
.stat-card.pending .stat-label {
  color: #d97706;
}

.stat-card.hired {
  background: #dcfce7;
  border-color: #bbf7d0;
}

.stat-card.hired .stat-value,
.stat-card.hired .stat-label {
  color: #16a34a;
}

.stat-card.rejected {
  background: var(--chip);
  border-color: #e2e8f0;
}

.stat-card.rejected .stat-value,
.stat-card.rejected .stat-label {
  color: var(--text-sub);
}

.tabs-card {
  padding: 10px 16px;
}

.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.tab {
  border: none;
  background: transparent;
  padding: 7px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-sub);
  cursor: pointer;
  transition: all 0.2s;
}

.tab:hover {
  color: var(--primary);
}

.tab.active {
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-weight: 600;
}

.list-wrap {
  min-height: 120px;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.app-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.job {
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.job-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.job-icon.st-pending {
  background: #fffbeb;
  color: #d97706;
}

.job-icon.st-approved {
  background: var(--primary-soft);
  color: var(--primary);
}

.job-icon.st-hired {
  background: #dcfce7;
  color: #059669;
}

.job-icon.st-rejected {
  background: #fee2e2;
  color: var(--danger);
}

.job-icon.st-withdrawn {
  background: var(--chip);
  color: var(--text-sub);
}

.job-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.job-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
  word-break: break-word;
}

.job-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 13px;
  color: var(--text-sub);
}

.job-meta .dot {
  color: var(--muted);
}

.status-tag {
  flex-shrink: 0;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 16px;
}

.status-tag.st-pending {
  background: #fffbeb;
  color: #d97706;
}

.status-tag.st-approved {
  background: var(--primary-soft);
  color: var(--primary);
}

.status-tag.st-hired {
  background: #dcfce7;
  color: #15803d;
}

.status-tag.st-rejected {
  background: #fee2e2;
  color: #b91c1c;
}

.status-tag.st-withdrawn {
  background: var(--chip);
  color: var(--text-sub);
}

.letter,
.reply {
  padding: 12px 16px;
  border-radius: 10px;
  background: var(--bg);
}

.letter-label,
.reply-label {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
  font-size: 12px;
  font-weight: 500;
  color: var(--muted);
}

.letter-label .el-icon,
.reply-label .el-icon {
  font-size: 14px;
}

.letter p,
.reply p {
  margin: 0;
  font-size: 13px;
  line-height: 22px;
  color: #475569;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply {
  background: #f0fdf4;
}

.reply .reply-label {
  color: #059669;
}

.reply p {
  color: #166534;
}

.reply.reply-red {
  background: #fef2f2;
}

.reply.reply-red .reply-label {
  color: #dc2626;
}

.reply.reply-red p {
  color: #991b1b;
}

.card-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}

.time .el-icon {
  font-size: 14px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.empty-card {
  padding: 40px;
}

@media (max-width: 720px) {
  .page-head {
    flex-direction: column;
  }

  .card-top {
    flex-direction: column;
  }

  .status-tag {
    align-self: flex-start;
  }
}
</style>
