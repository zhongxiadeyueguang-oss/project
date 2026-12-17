<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">录用确认与考勤管理</h2>
        <p class="sub">查看岗位的已录用学生与打卡记录，掌握每月工时与异常情况</p>
      </div>
      <div class="filters">
        <el-select v-model="jobId" placeholder="请选择岗位" style="width: 260px" :disabled="!jobs.length">
          <el-option v-for="job in jobs" :key="job.id" :value="job.id" :label="job.title" />
        </el-select>
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" format="YYYY 年 MM 月"
          placeholder="选择月份" style="width: 180px" />
        <el-button type="primary" :disabled="!jobId" @click="openRegister">登记考勤</el-button>
      </div>
    </div>

    <el-dialog v-model="registerVisible" title="补登考勤" width="460px">
      <el-form :model="registerForm" label-width="90px">
        <el-form-item label="录用学生">
          <el-select v-model="registerForm.applicationId" placeholder="请选择学生" style="width: 100%">
            <el-option v-for="s in hiredStudents" :key="s.id" :value="s.id"
              :label="s.studentName || ('申请 #' + s.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期">
          <el-date-picker v-model="registerForm.workDate" type="date" value-format="YYYY-MM-DD"
            placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-picker v-model="registerForm.startTime" value-format="HH:mm" format="HH:mm"
            placeholder="开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-picker v-model="registerForm.endTime" value-format="HH:mm" format="HH:mm"
            placeholder="结束时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="registerForm.note" maxlength="100" placeholder="选填，如补登原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="registering" @click="submitRegister">提交</el-button>
      </template>
    </el-dialog>

    <div v-if="!jobs.length && !loadingJobs" class="card empty-card">
      <el-empty description="暂无可查看考勤的岗位（仅显示已上架或已关闭的岗位）" />
    </div>

    <template v-else>
      <div class="stats">
        <div class="stat-card">
          <div class="stat-value">{{ students.length }}</div>
          <div class="stat-label">已录用学生</div>
        </div>
        <div class="stat-card primary">
          <div class="stat-value">{{ monthHours }}<small>h</small></div>
          <div class="stat-label">{{ month || '全部' }} 总工时</div>
        </div>
        <div class="stat-card danger">
          <div class="stat-value">{{ abnormalCount }}<small>次</small></div>
          <div class="stat-label">异常次数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ filteredRecords.length }}</div>
          <div class="stat-label">考勤记录</div>
        </div>
      </div>

      <div class="card student-card" v-loading="loading">
        <div class="card-head">
          <span class="section-title">已录用学生</span>
          <span class="muted">按打卡记录汇总</span>
        </div>
        <div v-if="students.length" class="student-grid">
          <div v-for="s in students" :key="s.name" class="student-item">
            <span class="avatar">{{ s.name.slice(0, 1) }}</span>
            <div class="student-info">
              <div class="student-name">{{ s.name }}</div>
              <div class="muted small">{{ s.records }} 次打卡 · 累计 {{ (s.minutes / 60).toFixed(1) }} h</div>
            </div>
            <span class="tag-soft tag-green">在聘</span>
          </div>
        </div>
        <el-empty v-else-if="!loading" description="该岗位暂无打卡记录，学生录用并签到后会显示在这里" :image-size="80" />
      </div>

      <div class="card record-card" v-loading="loading">
        <div class="card-head">
          <span class="section-title">考勤记录</span>
          <span class="muted">{{ month || '全部月份' }}</span>
        </div>
        <el-table v-if="filteredRecords.length" :data="filteredRecords" style="width: 100%">
          <el-table-column label="学生" width="130">
            <template #default="{ row }">
              <span class="student-name">{{ row.studentName || '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="岗位" min-width="200" prop="jobTitle" />
          <el-table-column label="签到时间" width="120">
            <template #default="{ row }">{{ timeText(row.checkInTime) }}</template>
          </el-table-column>
          <el-table-column label="签退时间" width="120">
            <template #default="{ row }">
              <span :class="{ muted: !row.checkOutTime }">{{ timeText(row.checkOutTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="时长" width="90">
            <template #default="{ row }">
              <span class="hours">{{ durationText(row as AttendanceRecord) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <span :class="['tag-soft', statusClass(row.status)]">{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else-if="!loading" description="当前月份暂无考勤记录" />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { applicationApi, attendanceApi, jobApi } from '@/api'
import type { AttendanceRecord, Job } from '@/types'

const route = useRoute()
const jobs = ref<Job[]>([])
const jobId = ref<number>()
const records = ref<AttendanceRecord[]>([])
const loading = ref(false)
const loadingJobs = ref(false)
const registerVisible = ref(false)
const registering = ref(false)
const hiredStudents = ref<any[]>([])

const registerForm = reactive({
  applicationId: undefined as number | undefined,
  workDate: '',
  startTime: '',
  endTime: '',
  note: ''
})

const now = new Date()
const month = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)

const filteredRecords = computed(() => {
  if (!month.value) return records.value
  return records.value.filter((r) => (r.checkInTime || '').slice(0, 7) === month.value)
})

const monthHours = computed(() => {
  const minutes = filteredRecords.value.reduce((sum, r) => sum + (r.durationMinutes || 0), 0)
  return (minutes / 60).toFixed(1)
})

const abnormalCount = computed(() =>
  filteredRecords.value.filter((r) => r.status === 'ABNORMAL').length
)

const students = computed(() => {
  const map = new Map<string, { name: string; records: number; minutes: number }>()
  records.value.forEach((r) => {
    const name = r.studentName || '未命名学生'
    const key = String(r.studentId ?? name)
    const item = map.get(key) || { name, records: 0, minutes: 0 }
    item.records += 1
    item.minutes += r.durationMinutes || 0
    map.set(key, item)
  })
  return Array.from(map.values())
})

function timeText(value?: string) {
  if (!value) return '--:--'
  const text = value.replace('T', ' ')
  return text.slice(5, 16)
}

function durationText(row: AttendanceRecord) {
  if (!row.durationMinutes) return row.status === 'CHECKED_IN' ? '进行中' : '—'
  return `${(row.durationMinutes / 60).toFixed(1)} h`
}

function statusText(status: string) {
  return ({ CHECKED_IN: '进行中', FINISHED: '正常', ABNORMAL: '异常' } as any)[status] || status
}

function statusClass(status: string) {
  return ({ CHECKED_IN: 'tag-green', FINISHED: 'tag-green', ABNORMAL: 'tag-red' } as any)[status] || ''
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

async function loadRecords() {
  if (!jobId.value) {
    records.value = []
    return
  }
  loading.value = true
  try {
    const data: any = await attendanceApi.byJob(jobId.value)
    records.value = Array.isArray(data) ? data : data?.list || []
  } finally {
    loading.value = false
  }
}

async function openRegister() {
  if (!jobId.value) return
  const data: any = await applicationApi.byJob(jobId.value)
  const list = Array.isArray(data) ? data : data?.list || []
  hiredStudents.value = list.filter((a: any) => a.status === 'HIRED' || a.status === 'COMPLETED')
  if (!hiredStudents.value.length) {
    ElMessage.warning('该岗位暂无已录用学生')
    return
  }
  const today = new Date()
  registerForm.applicationId = hiredStudents.value[0].id
  registerForm.workDate = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
  registerForm.startTime = ''
  registerForm.endTime = ''
  registerForm.note = ''
  registerVisible.value = true
}

async function submitRegister() {
  if (!registerForm.applicationId || !registerForm.workDate || !registerForm.startTime || !registerForm.endTime) {
    ElMessage.warning('请完整选择学生、考勤日期与起止时间')
    return
  }
  registering.value = true
  try {
    await attendanceApi.register({
      applicationId: registerForm.applicationId,
      workDate: registerForm.workDate,
      startTime: registerForm.startTime,
      endTime: registerForm.endTime,
      note: registerForm.note || undefined
    })
    ElMessage.success('考勤已登记')
    registerVisible.value = false
    await loadRecords()
  } finally {
    registering.value = false
  }
}

watch(jobId, () => {
  loadRecords()
})

onMounted(async () => {
  await loadJobs()
  await loadRecords()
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
  flex-wrap: wrap;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.filters {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.empty-card {
  padding: 32px;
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
  padding: 14px 20px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 22px;
  font-weight: 800;
  color: var(--text);
}

.stat-value small {
  margin-left: 2px;
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
}

.stat-card.primary {
  background: var(--primary-soft);
}

.stat-card.primary .stat-value {
  color: var(--primary);
}

.stat-card.primary .stat-label {
  color: var(--primary-brand);
}

.stat-card.danger {
  background: #fef2f2;
}

.stat-card.danger .stat-value {
  color: #dc2626;
}

.stat-card.danger .stat-label {
  color: #b91c1c;
}

.student-card,
.record-card {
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

.student-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 12px;
}

.student-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  background: var(--bg);
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.student-info {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.student-name {
  font-weight: 600;
  color: var(--text);
}

.small {
  font-size: 12px;
}

.hours {
  font-weight: 600;
  color: var(--primary);
}

@media (max-width: 900px) {
  .stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
