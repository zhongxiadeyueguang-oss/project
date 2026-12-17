<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">岗位管理</h2>
        <p class="sub">管理你发布的所有岗位，查看审核状态与申请情况</p>
      </div>
      <el-button type="primary" @click="router.push('/employer/publish')">
        <el-icon style="margin-right: 6px"><Plus /></el-icon>发布岗位
      </el-button>
    </div>

    <div class="stats">
      <div class="stat-card">
        <div class="stat-value">{{ stats.published }}</div>
        <div class="stat-label">在招岗位</div>
      </div>
      <div class="stat-card warning">
        <div class="stat-value">{{ stats.pending }}</div>
        <div class="stat-label">待审核</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.applications }}</div>
        <div class="stat-label">累计申请</div>
      </div>
      <div class="stat-card success">
        <div class="stat-value">{{ stats.hired }}</div>
        <div class="stat-label">已录用</div>
      </div>
    </div>

    <div class="card list-card" v-loading="loading">
      <div class="card-head">
        <span class="section-title">岗位列表</span>
        <span class="muted">共 {{ jobs.length }} 个岗位</span>
      </div>

      <el-table v-if="jobs.length" :data="jobs" style="width: 100%">
        <el-table-column label="岗位名称" min-width="220">
          <template #default="{ row }">
            <div class="job-title">
              <span class="title-text">{{ row.title }}</span>
              <span v-if="row.urgent" class="tag-soft tag-red">急招</span>
            </div>
            <div v-if="row.status === 'REJECTED' && row.rejectReason" class="reject-reason">
              拒绝原因：{{ row.rejectReason }}
            </div>
            <div class="job-loc muted">{{ row.location }}</div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <span class="tag-soft tag-indigo">{{ row.category }}</span>
          </template>
        </el-table-column>
        <el-table-column label="薪资" width="140">
          <template #default="{ row }">
            <span class="salary">{{ salaryText(row as Job) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="招聘人数" width="100" align="center">
          <template #default="{ row }">{{ row.headcount }} 人</template>
        </el-table-column>
        <el-table-column label="申请数" width="100" align="center">
          <template #default="{ row }">
            <span class="apply-count">{{ row.applicationCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span :class="['tag-soft', statusClass(row.status)]">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="120">
          <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewApplications(row as Job)">
              查看申请（{{ row.applicationCount || 0 }}）
            </el-button>
            <el-button v-if="row.status !== 'CLOSED'" link type="warning" size="small"
              @click="editJob(row as Job)">编辑</el-button>
            <el-button v-if="row.status !== 'CLOSED'" link type="danger" size="small"
              @click="closeJob(row as Job)">关闭岗位</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else-if="!loading" description="还没有发布岗位，点击右上角发布你的第一个岗位" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { applicationApi, jobApi } from '@/api'
import type { Job } from '@/types'

const router = useRouter()
const jobs = ref<Job[]>([])
const loading = ref(false)
const hiredCount = ref(0)

const stats = computed(() => ({
  published: jobs.value.filter((j) => j.status === 'PUBLISHED').length,
  pending: jobs.value.filter((j) => j.status === 'PENDING').length,
  applications: jobs.value.reduce((sum, j) => sum + (j.applicationCount || 0), 0),
  hired: hiredCount.value
}))

function salaryText(row: Job) {
  const label = row.salaryType === 'DAILY' ? '日薪' : row.salaryType === 'MONTHLY' ? '月薪' : '时薪'
  const unit = row.salaryType === 'DAILY' ? '天' : row.salaryType === 'MONTHLY' ? '月' : '时'
  return `${label} ￥${row.salaryAmount}/${unit}`
}

function statusText(status: string) {
  return ({ PUBLISHED: '已上架', PENDING: '待审核', REJECTED: '已拒绝', CLOSED: '已关闭' } as any)[status] || status
}

function statusClass(status: string) {
  return ({
    PUBLISHED: 'tag-green',
    PENDING: 'tag-yellow',
    REJECTED: 'tag-red',
    CLOSED: ''
  } as any)[status] || ''
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function loadHiredCount(list: Job[]) {
  hiredCount.value = 0
  if (list.some((j) => typeof (j as any).hiredCount === 'number')) {
    hiredCount.value = list.reduce((sum, j) => sum + ((j as any).hiredCount || 0), 0)
    return
  }
  const targets = list.filter((j) => (j.applicationCount || 0) > 0)
  await Promise.all(
    targets.map(async (j) => {
      try {
        const res: any = await applicationApi.byJob(j.id)
        const items = Array.isArray(res) ? res : res?.list || []
        hiredCount.value += items.filter((a: any) => a.status === 'HIRED' || a.status === 'COMPLETED').length
      } catch {
        // 单个岗位统计失败不影响整体列表
      }
    })
  )
}

async function load() {
  loading.value = true
  try {
    const data: any = await jobApi.mine()
    jobs.value = Array.isArray(data) ? data : data?.list || []
    await loadHiredCount(jobs.value)
  } finally {
    loading.value = false
  }
}

function viewApplications(row: Job) {
  router.push({ path: '/employer/applications', query: { jobId: String(row.id) } })
}

function editJob(row: Job) {
  router.push({ path: '/employer/publish', query: { id: String(row.id) } })
}

async function closeJob(row: Job) {
  try {
    await ElMessageBox.confirm(
      `关闭「${row.title}」后将不再接收新的学生申请，已投递的申请仍可继续处理。确认关闭该岗位吗？`,
      '关闭岗位',
      { type: 'warning', confirmButtonText: '确认关闭', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  await jobApi.close(row.id)
  ElMessage.success('岗位已关闭')
  load()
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

.stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.stat-card {
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.7);
  border-radius: 12px;
  padding: 12px 20px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 22px;
  font-weight: 800;
  color: var(--text);
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
}

.stat-card.warning {
  background: #fef9c3;
}

.stat-card.warning .stat-value,
.stat-card.warning .stat-label {
  color: #a16207;
}

.stat-card.success {
  background: #dcfce7;
}

.stat-card.success .stat-value,
.stat-card.success .stat-label {
  color: #15803d;
}

.list-card {
  padding: 20px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-head .muted {
  font-size: 12px;
}

.job-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  font-weight: 600;
  color: var(--text);
}

.job-loc {
  margin-top: 2px;
  font-size: 12px;
}

.reject-reason {
  margin-top: 4px;
  font-size: 12px;
  color: #b91c1c;
}

.salary {
  font-weight: 600;
  color: var(--text);
}

.apply-count {
  font-weight: 700;
  color: var(--primary);
}

@media (max-width: 900px) {
  .stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
