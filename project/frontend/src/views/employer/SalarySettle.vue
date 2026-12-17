<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">薪资结算</h2>
        <p class="sub">选择岗位与结算周期，系统按考勤工时自动核算薪资</p>
      </div>
      <el-button :icon="Refresh" @click="loadRecords">刷新明细</el-button>
    </header>

    <div v-if="!loadingJobs && !jobs.length" class="card empty-card">
      <el-empty description="暂无可结算的岗位（仅显示已上架或已关闭的岗位）" />
    </div>

    <template v-else>
      <section class="card gen-card">
        <div class="card-head">
          <span class="bar"></span>
          <h3 class="section-title">发起新结算</h3>
        </div>

        <div class="form-grid">
          <div class="field">
            <label class="field-label">岗位</label>
            <el-select
              v-model="jobId"
              placeholder="请选择岗位"
              filterable
              :disabled="loadingJobs || !jobs.length"
              style="width: 100%"
            >
              <el-option
                v-for="job in jobs"
                :key="job.id"
                :value="job.id"
                :label="`${job.title}（${job.status === 'CLOSED' ? '已关闭' : '已上架'}）`"
              />
            </el-select>
          </div>
          <div class="field">
            <label class="field-label">结算周期</label>
            <el-date-picker
              v-model="period"
              type="month"
              value-format="YYYY-MM"
              format="YYYY 年 MM 月"
              placeholder="选择结算月份"
              style="width: 100%"
            />
          </div>
        </div>

        <div class="gen-foot">
          <span class="hint">
            <el-icon><InfoFilled /></el-icon>
            系统自动汇总该岗位本期考勤工时，生成后的账单可在下方确认发放
          </span>
          <el-button
            type="primary"
            :loading="generating"
            :disabled="!jobId || !period"
            @click="generate"
          >
            <el-icon style="margin-right: 6px"><Tickets /></el-icon>
            生成本期账单
          </el-button>
        </div>
      </section>

      <section class="stat-grid">
        <div class="card stat-card">
          <div class="stat-top">
            <span class="stat-icon indigo"><el-icon><Wallet /></el-icon></span>
            <span class="stat-tag indigo">应发</span>
          </div>
          <div class="stat-value">{{ money(summary.totalAmount) }}</div>
          <div class="stat-label">应发合计</div>
        </div>
        <div class="card stat-card">
          <div class="stat-top">
            <span class="stat-icon green"><el-icon><CircleCheck /></el-icon></span>
            <span class="stat-tag green">已完成</span>
          </div>
          <div class="stat-value success">{{ money(summary.paidAmount) }}</div>
          <div class="stat-label">已发放</div>
        </div>
        <div class="card stat-card">
          <div class="stat-top">
            <span class="stat-icon yellow"><el-icon><Clock /></el-icon></span>
            <span class="stat-tag yellow">待处理</span>
          </div>
          <div class="stat-value warning">{{ money(summary.pendingAmount) }}</div>
          <div class="stat-label">待发放</div>
        </div>
        <div class="card stat-card">
          <div class="stat-top">
            <span class="stat-icon indigo"><el-icon><Timer /></el-icon></span>
            <span class="stat-tag indigo">工时</span>
          </div>
          <div class="stat-value">{{ hoursText(summary.totalHours) }}</div>
          <div class="stat-label">总工时</div>
        </div>
      </section>

      <section class="card table-card">
        <div class="card-head">
          <div>
            <h3 class="section-title">结算明细</h3>
            <p class="muted card-sub">按学生汇总的账单记录，确认发放后学生将收到到账通知</p>
          </div>
          <span class="muted">{{ records.length }} 条记录</span>
        </div>

        <el-table v-loading="loading" :data="records" style="width: 100%">
          <el-table-column label="学生" min-width="190">
            <template #default="{ row }">
              <div class="student-cell">
                <span class="avatar">{{ (row.studentName || '学').slice(0, 1) }}</span>
                <div class="student-info">
                  <span class="student-name">{{ row.studentName || '—' }}</span>
                  <span class="student-sub">{{ row.jobTitle || '—' }} · {{ row.period || '—' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="工时" width="90">
            <template #default="{ row }">
              <span class="hours">{{ hoursText(row.hours) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="时薪" width="120">
            <template #default="{ row }">
              <span class="sub">{{ money(row.rate) }}/时</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="140">
            <template #default="{ row }">
              <span class="amount" :class="{ pending: row.status !== 'PAID' }">{{ money(row.amount) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <span :class="['tag-soft', row.status === 'PAID' ? 'tag-green' : 'tag-yellow']">
                {{ row.status === 'PAID' ? '已发放' : '待发放' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="发放时间" width="160">
            <template #default="{ row }">
              <span :class="{ muted: !row.paidAt }">{{ row.paidAt ? dateText(row.paidAt) : '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status !== 'PAID'"
                link
                type="primary"
                size="small"
                :loading="payingId === row.id"
                @click="pay(row)"
              >
                确认发放
              </el-button>
              <span v-else class="muted">已完成</span>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无结算明细，请选择岗位与结算周期后生成本期账单" :image-size="90" />
          </template>
        </el-table>
      </section>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheck, Clock, InfoFilled, Refresh, Tickets, Timer, Wallet } from '@element-plus/icons-vue'
import { jobApi, salaryApi } from '@/api'
import type { Job } from '@/types'

const jobs = ref<Job[]>([])
const jobId = ref<number>()
const period = ref(currentMonth())
const records = ref<any[]>([])
const summaryRaw = ref<any>(null)
const loading = ref(false)
const loadingJobs = ref(false)
const generating = ref(false)
const payingId = ref<number | null>(null)

function currentMonth() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

const summary = computed(() => {
  const list = records.value
  const totalAmount = summaryRaw.value?.totalAmount != null
    ? Number(summaryRaw.value.totalAmount)
    : list.reduce((sum, item) => sum + Number(item.amount || 0), 0)
  const paidAmount = summaryRaw.value?.paidAmount != null
    ? Number(summaryRaw.value.paidAmount)
    : list.filter((item) => item.status === 'PAID').reduce((sum, item) => sum + Number(item.amount || 0), 0)
  const pendingAmount = summaryRaw.value?.pendingAmount != null
    ? Number(summaryRaw.value.pendingAmount)
    : list.filter((item) => item.status !== 'PAID').reduce((sum, item) => sum + Number(item.amount || 0), 0)
  const totalHours = summaryRaw.value?.totalHours != null
    ? Number(summaryRaw.value.totalHours)
    : list.reduce((sum, item) => sum + Number(item.hours || 0), 0)
  return { totalAmount, paidAmount, pendingAmount, totalHours }
})

function money(value?: number) {
  return `￥${Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

function hoursText(value?: number) {
  return `${Number(value || 0).toFixed(1)} h`
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 16)
}

async function loadJobs() {
  loadingJobs.value = true
  try {
    const data: any = await jobApi.mine()
    const list: Job[] = Array.isArray(data) ? data : data?.list || []
    jobs.value = list.filter((job) => job.status === 'PUBLISHED' || job.status === 'CLOSED')
    if (jobs.value.length) jobId.value = jobs.value[0].id
  } catch (e: any) {
    jobs.value = []
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '岗位列表加载失败')
  } finally {
    loadingJobs.value = false
  }
}

async function loadRecords() {
  if (!jobId.value) {
    records.value = []
    summaryRaw.value = null
    return
  }
  loading.value = true
  try {
    const res: any = await salaryApi.byJob(jobId.value)
    records.value = Array.isArray(res) ? res : res?.list || res?.records || []
    summaryRaw.value = Array.isArray(res) ? null : res?.summary || null
  } catch (e: any) {
    records.value = []
    summaryRaw.value = null
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '结算明细加载失败')
  } finally {
    loading.value = false
  }
}

async function generate() {
  if (!jobId.value || !period.value) {
    ElMessage.warning('请选择岗位与结算周期')
    return
  }
  generating.value = true
  try {
    await salaryApi.generate(jobId.value, period.value)
    ElMessage.success(`${period.value} 账单已生成，请核对后确认发放`)
    await loadRecords()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '账单生成失败')
  } finally {
    generating.value = false
  }
}

async function pay(row: any) {
  try {
    await ElMessageBox.confirm(
      `确认向「${row.studentName || '该学生'}」发放 ${money(row.amount)} 吗？确认后将记录发放时间并通知学生。`,
      '确认发放',
      { type: 'warning', confirmButtonText: '确认发放', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  payingId.value = row.id
  try {
    await salaryApi.pay(row.id)
    ElMessage.success('薪资已确认发放')
    await loadRecords()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '发放操作失败')
  } finally {
    payingId.value = null
  }
}

watch(jobId, () => {
  loadRecords()
})

onMounted(loadJobs)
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

.gen-card,
.table-card {
  padding: 20px 24px;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.card-head h3 {
  margin: 0;
}

.card-head > div {
  flex: 1;
}

.card-sub {
  margin: 2px 0 0;
  font-size: 12px;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
  flex-shrink: 0;
}

.form-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.gen-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 20px;
  padding: 14px 16px;
  border-radius: 12px;
  background: var(--primary-soft);
}

.hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--primary-brand);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-icon {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
}

.stat-icon.indigo {
  background: var(--primary-soft);
  color: var(--primary);
}

.stat-icon.green {
  background: var(--success-soft);
  color: var(--success);
}

.stat-icon.yellow {
  background: var(--warning-soft);
  color: var(--warning);
}

.stat-tag {
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
}

.stat-tag.indigo {
  background: var(--primary-soft);
  color: var(--primary);
}

.stat-tag.green {
  background: var(--success-soft);
  color: var(--success);
}

.stat-tag.yellow {
  background: var(--warning-soft);
  color: #a16207;
}

.stat-value {
  margin-top: 6px;
  font-size: 24px;
  font-weight: 800;
  line-height: 1.2;
  color: var(--text);
  font-variant-numeric: tabular-nums;
}

.stat-value.success {
  color: var(--success);
}

.stat-value.warning {
  color: var(--warning);
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
}

.student-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 13px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.student-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.student-name {
  font-weight: 600;
  color: var(--text);
}

.student-sub {
  font-size: 11px;
  color: var(--muted);
}

.hours {
  font-weight: 600;
  color: var(--primary);
}

.amount {
  font-weight: 700;
  color: var(--text);
}

.amount.pending {
  color: var(--warning);
}

@media (max-width: 1080px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-head {
    flex-wrap: wrap;
  }
}
</style>
