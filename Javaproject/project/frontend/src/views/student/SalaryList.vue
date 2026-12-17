<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">我的薪资</h2>
        <p class="sub">查看你所有岗位的薪资结算记录与明细</p>
      </div>
    </div>

    <div class="stats">
      <div class="card stat">
        <div class="stat-label">
          <span class="stat-icon indigo"><el-icon><Wallet /></el-icon></span>
          <span>累计收入</span>
        </div>
        <div class="stat-value">{{ money(stats.total) }}</div>
        <div class="stat-note">全部结算记录合计</div>
      </div>
      <div class="card stat">
        <div class="stat-label">
          <span class="stat-icon yellow"><el-icon><Clock /></el-icon></span>
          <span>待发放</span>
        </div>
        <div class="stat-value warning">{{ money(stats.pending) }}</div>
        <div class="stat-note">等待岗位负责人确认发放</div>
      </div>
      <div class="card stat">
        <div class="stat-label">
          <span class="stat-icon green"><el-icon><CircleCheck /></el-icon></span>
          <span>已发放</span>
        </div>
        <div class="stat-value success">{{ money(stats.paid) }}</div>
        <div class="stat-note">已到账的薪资总额</div>
      </div>
    </div>

    <div class="card record-card" v-loading="loading">
      <div class="card-head">
        <span class="section-title">薪资记录</span>
        <span class="muted">共 {{ records.length }} 条结算记录</span>
      </div>

      <el-table v-if="records.length" :data="records" style="width: 100%">
        <el-table-column label="结算周期" width="210">
          <template #default="{ row }">{{ periodText(row.period) }}</template>
        </el-table-column>
        <el-table-column label="岗位" min-width="200">
          <template #default="{ row }">
            <span class="job-title">{{ row.jobTitle }}</span>
          </template>
        </el-table-column>
        <el-table-column label="工时" width="90">
          <template #default="{ row }">
            <span class="hours">{{ hoursText(row.hours) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="时薪" width="120">
          <template #default="{ row }">{{ money(row.rate) }}/时</template>
        </el-table-column>
        <el-table-column label="金额" width="140">
          <template #default="{ row }">
            <span class="amount" :class="{ pending: row.status === 'PENDING' }">{{ money(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="statusClass(row.status)">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="发放时间" width="160">
          <template #default="{ row }">
            <span :class="{ muted: !row.paidAt }">{{ row.paidAt ? dateText(row.paidAt) : '—' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else-if="!loading" description="暂无薪资记录，完成考勤结算后会显示在这里" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { CircleCheck, Clock, Wallet } from '@element-plus/icons-vue'
import { salaryApi } from '@/api'
import type { SalaryRecord } from '@/types'

const records = ref<SalaryRecord[]>([])
const summary = ref<any>(null)
const loading = ref(false)

const stats = computed(() => {
  const list = records.value
  const total = summary.value?.totalAmount
    ?? list.reduce((sum, item) => sum + Number(item.amount || 0), 0)
  const paid = summary.value?.paidAmount
    ?? list.filter((item) => item.status === 'PAID').reduce((sum, item) => sum + Number(item.amount || 0), 0)
  const pending = summary.value?.pendingAmount
    ?? list.filter((item) => item.status === 'PENDING').reduce((sum, item) => sum + Number(item.amount || 0), 0)
  return { total, paid, pending }
})

function money(value?: number) {
  return `￥${Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

function hoursText(hours?: number) {
  return `${Number(hours || 0).toFixed(1)} h`
}

function periodText(period?: string) {
  if (!period) return '—'
  const matched = /^(\d{4})-(\d{2})/.exec(period)
  if (!matched) return period
  const year = Number(matched[1])
  const month = Number(matched[2])
  const days = new Date(year, month, 0).getDate()
  return `${matched[1]}-${matched[2]}-01 至 ${matched[1]}-${matched[2]}-${String(days).padStart(2, '0')}`
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 16)
}

function statusText(status: string) {
  return ({ PENDING: '待发放', PAID: '已发放' } as any)[status] || status
}

function statusClass(status: string) {
  return ({ PENDING: 'st-yellow', PAID: 'st-green' } as any)[status] || 'st-gray'
}

async function load() {
  loading.value = true
  try {
    const res: any = await salaryApi.mine()
    records.value = Array.isArray(res) ? res : res?.list || []
    summary.value = Array.isArray(res) ? null : res?.summary ?? null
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
  gap: 20px;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.stat {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-sub);
}

.stat-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.stat-icon.indigo {
  background: var(--primary-soft);
  color: var(--primary);
}

.stat-icon.yellow {
  background: #fef3c7;
  color: #d97706;
}

.stat-icon.green {
  background: var(--success-soft);
  color: var(--success);
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: var(--text);
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.stat-value.warning {
  color: #d97706;
}

.stat-value.success {
  color: #16a34a;
}

.stat-note {
  font-size: 12px;
  color: var(--muted);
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

.job-title {
  font-weight: 600;
  color: var(--text);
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
  color: #d97706;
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

.status-tag.st-yellow {
  background: #fef3c7;
  color: #b45309;
}

.status-tag.st-gray {
  background: var(--chip);
  color: var(--text-sub);
}

@media (max-width: 900px) {
  .stats {
    grid-template-columns: minmax(0, 1fr);
    gap: 12px;
  }
}
</style>
