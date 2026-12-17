<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">我的工作 · 考勤打卡</h2>
        <p class="sub">对在聘岗位进行每日签到签退，记录你的工作时间</p>
      </div>
      <div class="clock">
        <div class="clock-time">{{ clockTime }}</div>
        <div class="clock-date">{{ clockDate }}</div>
      </div>
    </div>

    <div v-if="!employments.length" class="card empty-card" v-loading="loadingEmployments">
      <el-empty v-if="!loadingEmployments" description="暂无在聘岗位，被录用后即可在这里打卡" />
    </div>

    <template v-else>
      <div class="card punch-card" v-loading="loading || loadingEmployments">
        <div class="punch-main">
          <div class="job-head">
            <div class="job-icon">
              <el-icon><Briefcase /></el-icon>
            </div>
            <div class="job-info">
              <el-select v-model="selectedAppId" placeholder="请选择打卡岗位" size="large" class="job-select">
                <el-option v-for="emp in employments" :key="emp.applicationId" :value="emp.applicationId"
                  :label="emp.jobTitle" />
              </el-select>
              <div class="job-sub">
                <span>{{ currentEmployment?.employerName || '用工部门' }}</span>
                <span class="tag-soft tag-green">在聘中</span>
              </div>
            </div>
          </div>

          <div class="today-panel">
            <div class="today-item">
              <div class="today-label">今日签到</div>
              <div class="today-value">
                <span class="big" :class="{ empty: !hasCheckedIn }">{{ todayCheckInText }}</span>
                <span class="today-note">{{ hasCheckedIn ? '已签到' : '待签到' }}</span>
              </div>
            </div>
            <div class="divider"></div>
            <div class="today-item">
              <div class="today-label">今日签退</div>
              <div class="today-value">
                <span class="big" :class="{ empty: !hasCheckedOut }">{{ todayCheckOutText }}</span>
                <span class="today-note">{{ hasCheckedOut ? '已签退' : hasCheckedIn ? '待签退' : '待签到' }}</span>
              </div>
            </div>
            <div class="divider"></div>
            <div class="today-item">
              <div class="today-label">今日工时</div>
              <div class="today-value">
                <span class="big primary">{{ todayHoursText }}</span>
                <span class="today-note">小时</span>
              </div>
            </div>
          </div>

          <div class="punch-actions">
            <el-button type="primary" size="large" :loading="checkingIn" :disabled="!canCheckIn"
              @click="doCheckIn">
              <el-icon style="margin-right: 6px"><Timer /></el-icon>上班签到
            </el-button>
            <el-button size="large" :loading="checkingOut" :disabled="!canCheckOut" @click="doCheckOut">
              <el-icon style="margin-right: 6px"><CircleCheck /></el-icon>下班签退
            </el-button>
            <span class="punch-hint">{{ punchHint }}</span>
          </div>
        </div>

        <div class="summary">
          <div class="summary-title">本月工时汇总</div>
          <div class="summary-hours">
            <span>{{ monthHours }}</span>
            <small>小时</small>
          </div>
          <div class="summary-line"></div>
          <div class="summary-item">
            <span>出勤天数</span>
            <b>{{ monthDays }} 天</b>
          </div>
          <div class="summary-item">
            <span>待发薪资</span>
            <b class="primary">{{ money(pendingSalary) }}</b>
          </div>
        </div>
      </div>

      <div class="card record-card" v-loading="loading">
        <div class="card-head">
          <span class="section-title">打卡记录</span>
          <span class="muted">{{ monthLabel }}</span>
        </div>

        <el-table v-if="records.length" :data="records" style="width: 100%">
          <el-table-column label="岗位" min-width="200">
            <template #default="{ row }">
              <span class="job-cell">{{ row.jobTitle }}</span>
            </template>
          </el-table-column>
          <el-table-column label="签到" width="120">
            <template #default="{ row }">{{ dateTimeShort(row.checkInTime) }}</template>
          </el-table-column>
          <el-table-column label="签退" width="120">
            <template #default="{ row }">
              <span :class="{ muted: !row.checkOutTime }">{{ row.checkOutTime ? dateTimeShort(row.checkOutTime) : '--:--' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="时长" width="90">
            <template #default="{ row }">
              <span class="hours">{{ durationText(row as AttendanceRecord) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <span class="status-tag" :class="statusClass(row.status)">{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-else-if="!loading" description="暂无打卡记录，完成首次签到后会显示在这里" />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Briefcase, CircleCheck, Timer } from '@element-plus/icons-vue'
import { attendanceApi, salaryApi } from '@/api'
import type { AttendanceRecord, Employment } from '@/types'

const employments = ref<Employment[]>([])
const records = ref<AttendanceRecord[]>([])
const selectedAppId = ref<number>()
const todayStatus = ref<any>(null)
const pendingSalary = ref(0)

const loading = ref(false)
const loadingEmployments = ref(false)
const checkingIn = ref(false)
const checkingOut = ref(false)

const now = ref(new Date())
let timer: number | undefined

const currentEmployment = computed(() =>
  employments.value.find((e) => e.applicationId === selectedAppId.value)
)

const clockTime = computed(() => {
  const d = now.value
  return `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
})

const clockDate = computed(() => {
  const d = now.value
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${weekday(d)}`
})

const todayStr = computed(() => dateKey(now.value))

const todayRecord = computed(() => {
  if (!selectedAppId.value) return null
  const matched = records.value
    .filter((r) => r.applicationId === selectedAppId.value && dayOf(r.checkInTime) === todayStr.value)
    .sort((a, b) => (a.checkInTime || '').localeCompare(b.checkInTime || ''))
  return matched.length ? matched[matched.length - 1] : null
})

function statusFor(applicationId?: number) {
  const status = todayStatus.value
  if (!status || !applicationId) return null
  if (Array.isArray(status)) {
    return status.find((item: any) => Number(item?.applicationId) === applicationId) || null
  }
  if (typeof status === 'object') {
    if (status.applicationId == null || Number(status.applicationId) === applicationId) return status
  }
  return null
}

function pickText(...values: any[]) {
  return values.find((v) => typeof v === 'string' && v) || ''
}

const todayView = computed(() => {
  const rec = todayRecord.value
  const status: any = statusFor(selectedAppId.value)
  const stateText = typeof status === 'string' ? status.toUpperCase() : status?.status || ''
  return {
    checkIn: pickText(rec?.checkInTime, status?.checkInTime, status?.checkinTime, status?.inTime),
    checkOut: pickText(rec?.checkOutTime, status?.checkOutTime, status?.checkoutTime, status?.outTime),
    durationMinutes: rec?.durationMinutes ?? status?.durationMinutes ?? status?.todayMinutes ?? null,
    checkedIn: !!rec?.checkInTime || !!(status?.checkedIn ?? status?.checkIn) ||
      stateText === 'CHECKED_IN' || stateText === 'FINISHED',
    checkedOut: !!rec?.checkOutTime || !!(status?.checkedOut ?? status?.checkOut) ||
      stateText === 'FINISHED'
  }
})

const hasCheckedIn = computed(() => todayView.value.checkedIn)
const hasCheckedOut = computed(() => todayView.value.checkedOut)

const todayCheckInText = computed(() => timeHM(todayView.value.checkIn))
const todayCheckOutText = computed(() => timeHM(todayView.value.checkOut))

const todayMinutes = computed(() => {
  const rec = todayRecord.value
  if (rec) return minutesOf(rec)
  const view = todayView.value
  if (view.durationMinutes) return Number(view.durationMinutes)
  const start = parseTime(view.checkIn)
  if (!start) return 0
  const end = view.checkOut ? parseTime(view.checkOut) : view.checkedIn && !view.checkedOut ? now.value.getTime() : 0
  if (!end) return 0
  return Math.max(0, (end - start) / 60000)
})

const todayHoursText = computed(() => (todayMinutes.value / 60).toFixed(1))

const canCheckIn = computed(() => !!selectedAppId.value && !hasCheckedIn.value)
const canCheckOut = computed(() => !!selectedAppId.value && hasCheckedIn.value && !hasCheckedOut.value)

const punchHint = computed(() => {
  if (!employments.value.length) return '暂无在聘岗位'
  if (!selectedAppId.value) return '请选择打卡岗位'
  if (checkingIn.value) return '正在签到，请稍候…'
  if (checkingOut.value) return '正在签退，请稍候…'
  if (hasCheckedOut.value) return '今日已完成签退，工时已计入本月汇总'
  if (hasCheckedIn.value) return '今日已签到，下班时请记得签退'
  return '上班前请先签到，签退后将自动计算工时'
})

const monthRecords = computed(() =>
  records.value.filter((r) => dayOf(r.checkInTime).slice(0, 7) === todayStr.value.slice(0, 7))
)

const monthHours = computed(() => {
  const minutes = monthRecords.value.reduce((sum, r) => sum + minutesOf(r), 0)
  return (minutes / 60).toFixed(1)
})

const monthDays = computed(() => {
  const days = new Set(monthRecords.value.map((r) => dayOf(r.checkInTime)).filter(Boolean))
  return days.size
})

const monthLabel = computed(() => `${now.value.getFullYear()} 年 ${now.value.getMonth() + 1} 月`)

function pad(value: number) {
  return String(value).padStart(2, '0')
}

function weekday(d: Date) {
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
}

function dateKey(d: Date) {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

function dayOf(value?: string) {
  if (!value) return ''
  return value.replace('T', ' ').slice(0, 10)
}

function parseTime(value?: string) {
  if (!value) return 0
  return new Date(value.replace('T', ' ').replace(/-/g, '/')).getTime()
}

function timeHM(value?: string) {
  if (!value) return '--:--'
  const text = value.replace('T', ' ')
  return text.length >= 16 ? text.slice(11, 16) : text
}

function dateTimeShort(value?: string) {
  if (!value) return '--:--'
  const text = value.replace('T', ' ')
  return text.slice(5, 16)
}

function minutesOf(record: AttendanceRecord) {
  if (record.durationMinutes) return record.durationMinutes
  const start = parseTime(record.checkInTime)
  if (!start) return 0
  const end = record.checkOutTime ? parseTime(record.checkOutTime) : now.value.getTime()
  return Math.max(0, (end - start) / 60000)
}

function durationText(record: AttendanceRecord) {
  const minutes = minutesOf(record)
  if (!minutes && !record.durationMinutes) return record.status === 'CHECKED_IN' ? '进行中' : '—'
  return `${(minutes / 60).toFixed(1)} h`
}

function statusText(status: string) {
  return ({ CHECKED_IN: '进行中', FINISHED: '正常', ABNORMAL: '异常' } as any)[status] || status
}

function statusClass(status: string) {
  return ({
    CHECKED_IN: 'st-green',
    FINISHED: 'st-green',
    ABNORMAL: 'st-red'
  } as any)[status] || 'st-gray'
}

function money(value: number) {
  return `￥${Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

async function loadEmployments() {
  loadingEmployments.value = true
  try {
    const res: any = await attendanceApi.employments()
    const list: Employment[] = Array.isArray(res) ? res : res?.list || []
    employments.value = list
    if (!selectedAppId.value || !list.some((item) => item.applicationId === selectedAppId.value)) {
      selectedAppId.value = list[0]?.applicationId
    }
  } finally {
    loadingEmployments.value = false
  }
}

async function loadRecords() {
  loading.value = true
  try {
    const res: any = await attendanceApi.mine()
    const list: AttendanceRecord[] = Array.isArray(res) ? res : res?.list || res?.records || []
    records.value = list
      .slice()
      .sort((a, b) => (b.checkInTime || '').localeCompare(a.checkInTime || ''))
    todayStatus.value = Array.isArray(res) ? null : res?.todayStatus ?? res?.today ?? null
  } finally {
    loading.value = false
  }
}

async function loadSalary() {
  try {
    const res: any = await salaryApi.mine()
    const list: any[] = Array.isArray(res) ? res : res?.list || []
    pendingSalary.value = list
      .filter((item) => item.status === 'PENDING')
      .reduce((sum, item) => sum + Number(item.amount || 0), 0)
  } catch {
    pendingSalary.value = 0
  }
}

function pickDefaultEmployment() {
  const todayRecords = records.value.filter((r) => dayOf(r.checkInTime) === todayStr.value)
  const openRecord = todayRecords.find((r) => !r.checkOutTime)
  const preferred = openRecord || todayRecords[0]
  if (preferred && employments.value.some((e) => e.applicationId === preferred.applicationId)) {
    selectedAppId.value = preferred.applicationId
    return
  }
  if (!selectedAppId.value || !employments.value.some((e) => e.applicationId === selectedAppId.value)) {
    selectedAppId.value = employments.value[0]?.applicationId
  }
}

async function refreshRecords() {
  await Promise.all([loadRecords(), loadEmployments()])
}

async function doCheckIn() {
  if (!canCheckIn.value || !selectedAppId.value || checkingIn.value) return
  checkingIn.value = true
  try {
    await attendanceApi.checkin(selectedAppId.value)
    ElMessage.success('上班签到成功，祝你工作顺利')
    await refreshRecords()
  } finally {
    checkingIn.value = false
  }
}

async function doCheckOut() {
  if (!canCheckOut.value || !selectedAppId.value || checkingOut.value) return
  checkingOut.value = true
  try {
    await attendanceApi.checkout(selectedAppId.value)
    ElMessage.success('下班签退成功，本月工时已更新')
    await refreshRecords()
  } finally {
    checkingOut.value = false
  }
}

onMounted(async () => {
  timer = window.setInterval(() => {
    now.value = new Date()
  }, 1000)
  await loadEmployments()
  await loadRecords()
  pickDefaultEmployment()
  await loadSalary()
})

onUnmounted(() => {
  if (timer) window.clearInterval(timer)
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

.clock {
  text-align: right;
}

.clock-time {
  font-size: 22px;
  font-weight: 800;
  color: var(--primary);
  line-height: 1.3;
  font-variant-numeric: tabular-nums;
}

.clock-date {
  font-size: 12px;
  color: var(--muted);
}

.empty-card {
  padding: 40px;
}

.punch-card {
  padding: 24px;
  border-radius: 16px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 24px;
}

.punch-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.job-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.job-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.job-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.job-select {
  width: 100%;
  max-width: 360px;
}

.job-sub {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-sub);
}

.today-panel {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px 20px;
  border-radius: 12px;
  background: var(--bg);
  flex-wrap: wrap;
}

.today-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.today-label {
  font-size: 13px;
  color: var(--muted);
}

.today-value {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.today-value .big {
  font-size: 26px;
  font-weight: 800;
  color: var(--text);
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.today-value .big.empty {
  color: var(--muted);
}

.today-value .big.primary {
  color: var(--primary);
}

.today-note {
  font-size: 13px;
  color: var(--muted);
}

.divider {
  width: 1px;
  height: 48px;
  background: var(--border);
}

.punch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.punch-hint {
  font-size: 12px;
  color: var(--muted);
}

.summary {
  background: var(--bg);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-title {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.summary-hours {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.summary-hours span {
  font-size: 32px;
  font-weight: 800;
  color: var(--primary);
  line-height: 1.15;
}

.summary-hours small {
  font-size: 14px;
  color: var(--muted);
}

.summary-line {
  height: 1px;
  background: var(--border);
}

.summary-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  color: var(--text-sub);
}

.summary-item b {
  font-size: 13px;
  color: #334155;
}

.summary-item b.primary {
  color: var(--primary);
}

.record-card {
  padding: 20px;
  border-radius: 16px;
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

.job-cell {
  font-weight: 600;
  color: var(--text);
}

.hours {
  font-weight: 600;
  color: var(--primary);
}

.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 16px;
}

.status-tag.st-green {
  background: #dcfce7;
  color: #15803d;
}

.status-tag.st-red {
  background: #fee2e2;
  color: #b91c1c;
}

.status-tag.st-gray {
  background: var(--chip);
  color: var(--text-sub);
}

@media (max-width: 1000px) {
  .punch-card {
    grid-template-columns: minmax(0, 1fr);
  }

  .summary {
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    gap: 16px 28px;
  }

  .summary-title,
  .summary-hours {
    width: 100%;
  }

  .summary-line {
    display: none;
  }
}

@media (max-width: 720px) {
  .page-head {
    flex-direction: column;
  }

  .clock {
    text-align: left;
  }
}
</style>
