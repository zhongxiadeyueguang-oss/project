<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">申请审核</h2>
        <p class="sub">
          {{ currentJob ? currentJob.title : '选择一个岗位，查看并审核学生投递的申请' }}
        </p>
      </div>

      <el-select v-model="jobId" placeholder="请选择岗位" style="width: 300px" :disabled="!jobs.length">
        <el-option v-for="job in jobs" :key="job.id" :value="job.id" :label="job.title" />
      </el-select>
    </div>

    <div v-if="!jobs.length && !loadingJobs" class="card empty-card">
      <el-empty description="暂无可管理的岗位，仅显示已上架或已关闭的岗位" />
    </div>

    <template v-else>
      <div class="card tabs-card">
        <div class="tabs">
          <button v-for="tab in tabs" :key="tab.key" class="tab"
            :class="{ active: currentStatus === tab.key }" @click="currentStatus = tab.key">
            {{ tab.label }} ({{ tab.count }})
          </button>
        </div>
      </div>

      <div class="card list-card" v-loading="loading">
        <el-table v-if="filtered.length" :data="filtered" style="width: 100%">
          <el-table-column label="学生姓名" width="130">
            <template #default="{ row }">
              <div class="student">
                <span class="avatar">{{ (row.studentName || '?').slice(0, 1) }}</span>
                <span class="name">{{ row.studentName || '—' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="学号" width="130">
            <template #default="{ row }">{{ row.studentNo || '—' }}</template>
          </el-table-column>
          <el-table-column label="专业 / 年级" min-width="180">
            <template #default="{ row }">
              <div>{{ row.major || '—' }}</div>
              <div class="muted small">{{ row.grade || '—' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="信用分" width="90" align="center">
            <template #default="{ row }">
              <span class="credit">{{ row.creditScore ?? '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="申请理由" min-width="260">
            <template #default="{ row }">
              <el-tooltip :content="row.coverLetter || '未填写申请理由'" placement="top" :show-after="300">
                <div class="cover">{{ row.coverLetter || '未填写申请理由' }}</div>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column label="投递时间" width="120">
            <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span :class="['tag-soft', statusClass(row.status)]">{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button link type="primary" size="small" :loading="actingId === row.id"
                  @click="approve(row as Application)">通过</el-button>
                <el-button link type="danger" size="small" @click="openReject(row as Application)">拒绝</el-button>
              </template>
              <template v-else-if="row.status === 'APPROVED'">
                <el-button link type="success" size="small" :loading="actingId === row.id"
                  @click="hire(row as Application)">录用</el-button>
                <el-button link type="danger" size="small" @click="openReject(row as Application)">拒绝</el-button>
              </template>
              <template v-else-if="row.status === 'HIRED'">
                <el-button link type="warning" size="small" :loading="completingId === row.id"
                  @click="complete(row as Application)">结束用工</el-button>
              </template>
              <span v-else class="muted small">—</span>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-else-if="!loading" description="该岗位暂无符合条件的学生申请" />
      </div>
    </template>

    <el-dialog v-model="rejectVisible" title="拒绝申请" width="480px" :close-on-click-modal="false">
      <div class="reject-target" v-if="rejectTarget">
        <div class="muted small">申请学生</div>
        <div class="reject-name">{{ rejectTarget.studentName || '—' }} · {{ rejectTarget.jobTitle }}</div>
      </div>
      <el-input v-model="rejectReason" type="textarea" :rows="4" maxlength="200" show-word-limit
        placeholder="请填写拒绝理由，方便学生了解结果……" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="rejectSubmitting" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { applicationApi, jobApi } from '@/api'
import type { Application, Job } from '@/types'

const route = useRoute()
const jobs = ref<Job[]>([])
const jobId = ref<number>()
const applications = ref<Application[]>([])
const loading = ref(false)
const loadingJobs = ref(false)
const currentStatus = ref('ALL')
const actingId = ref<number>()
const completingId = ref<number>()

const rejectVisible = ref(false)
const rejectReason = ref('')
const rejectTarget = ref<Application>()
const rejectSubmitting = ref(false)

const currentJob = computed(() => jobs.value.find((j) => j.id === jobId.value))

const tabs = computed(() => [
  { key: 'ALL', label: '全部', count: applications.value.length },
  { key: 'PENDING', label: '待处理', count: applications.value.filter((a) => a.status === 'PENDING').length },
  { key: 'APPROVED', label: '已通过', count: applications.value.filter((a) => a.status === 'APPROVED').length },
  { key: 'HIRED', label: '已录用', count: applications.value.filter((a) => a.status === 'HIRED').length },
  { key: 'COMPLETED', label: '已完成', count: applications.value.filter((a) => a.status === 'COMPLETED').length },
  { key: 'RESIGNED', label: '已辞职', count: applications.value.filter((a) => a.status === 'RESIGNED').length },
  { key: 'REJECTED', label: '已拒绝', count: applications.value.filter((a) => a.status === 'REJECTED').length }
])

const filtered = computed(() => {
  if (currentStatus.value === 'ALL') return applications.value
  return applications.value.filter((a) => a.status === currentStatus.value)
})

function statusText(status: string) {
  return ({
    PENDING: '待处理',
    APPROVED: '已通过',
    HIRED: '已录用',
    REJECTED: '已拒绝',
    WITHDRAWN: '已撤回',
    COMPLETED: '已完成',
    RESIGNED: '已辞职'
  } as any)[status] || status
}

function statusClass(status: string) {
  return ({
    PENDING: 'tag-yellow',
    APPROVED: 'tag-indigo',
    HIRED: 'tag-green',
    COMPLETED: 'tag-green',
    RESIGNED: '',
    REJECTED: 'tag-red',
    WITHDRAWN: ''
  } as any)[status] || ''
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function loadJobs() {
  loadingJobs.value = true
  try {
    const data: any = await jobApi.mine()
    const list: Job[] = Array.isArray(data) ? data : data?.list || []
    jobs.value = list.filter((j) => j.status === 'PUBLISHED' || j.status === 'CLOSED')
    const queryId = Number(route.query.jobId)
    if (queryId && jobs.value.some((j) => j.id === queryId)) {
      jobId.value = queryId
    } else if (jobs.value.length) {
      jobId.value = jobs.value[0].id
    }
  } finally {
    loadingJobs.value = false
  }
}

async function loadApplications() {
  if (!jobId.value) {
    applications.value = []
    return
  }
  loading.value = true
  try {
    const data: any = await applicationApi.byJob(jobId.value)
    applications.value = Array.isArray(data) ? data : data?.list || []
  } finally {
    loading.value = false
  }
}

async function approve(row: Application) {
  actingId.value = row.id
  try {
    await applicationApi.approve(row.id)
    ElMessage.success('已通过该申请')
    await loadApplications()
  } finally {
    actingId.value = undefined
  }
}

async function hire(row: Application) {
  try {
    await ElMessageBox.confirm(
      `录用后将自动建立录用关系并通知学生「${row.studentName || ''}」，确认录用吗？`,
      '录用学生',
      { confirmButtonText: '确认录用', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }
  actingId.value = row.id
  try {
    await applicationApi.hire(row.id)
    ElMessage.success('已录用该学生')
    await loadApplications()
  } finally {
    actingId.value = undefined
  }
}

async function complete(row: Application) {
  try {
    await ElMessageBox.confirm(
      `结束用工后该学生的申请状态将变为已完成，双方可以进行评价，确认结束「${row.studentName || ''}」的用工吗？`,
      '结束用工',
      { confirmButtonText: '确认结束', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }
  completingId.value = row.id
  try {
    await applicationApi.complete(row.id)
    ElMessage.success('用工已结束')
    await loadApplications()
  } finally {
    completingId.value = undefined
  }
}

function openReject(row: Application) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  if (!rejectTarget.value) return
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写拒绝理由')
    return
  }
  rejectSubmitting.value = true
  try {
    await applicationApi.reject(rejectTarget.value.id, rejectReason.value.trim())
    ElMessage.success('已拒绝该申请')
    rejectVisible.value = false
    await loadApplications()
  } finally {
    rejectSubmitting.value = false
  }
}

watch(jobId, () => {
  currentStatus.value = 'ALL'
  loadApplications()
})

onMounted(async () => {
  await loadJobs()
  await loadApplications()
})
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

.empty-card {
  padding: 32px;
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
  padding: 6px 12px;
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

.list-card {
  padding: 20px;
}

.student {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.name {
  font-weight: 600;
  color: var(--text);
}

.small {
  font-size: 12px;
}

.credit {
  font-weight: 700;
  color: var(--primary);
}

.cover {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-size: 13px;
  line-height: 20px;
  color: var(--text-sub);
}

.reject-target {
  margin-bottom: 12px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg);
}

.reject-name {
  margin-top: 2px;
  font-weight: 600;
  color: var(--text);
}

@media (max-width: 800px) {
  .page-head {
    flex-direction: column;
  }
}
</style>
