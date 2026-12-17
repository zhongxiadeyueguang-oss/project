<template>
  <div class="page" v-loading="loading">
    <header class="page-head">
      <div>
        <h1 class="page-title">数据看板</h1>
        <p class="sub">平台核心运营指标一览</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新数据</el-button>
    </header>

    <section class="stat-grid">
      <div v-for="s in stats" :key="s.label" class="card stat-card">
        <div class="stat-top">
          <span class="stat-icon" :style="{ background: s.bg, color: s.color }">
            <el-icon><component :is="s.icon" /></el-icon>
          </span>
          <span class="stat-tag" :style="{ background: s.bg, color: s.color }">{{ s.tag }}</span>
        </div>
        <div class="stat-value">{{ s.value }}</div>
        <div class="stat-label">{{ s.label }}</div>
        <div class="stat-foot">{{ s.foot }}</div>
      </div>
    </section>

    <section class="card panel-card">
      <div class="card-head">
        <div>
          <h2 class="section-title">月度工时与结算趋势</h2>
          <p class="card-sub">近 6 个月考勤工时与已发放薪资</p>
        </div>
        <span class="muted">累计工时 {{ data.totalHours ?? 0 }} h</span>
      </div>
      <div v-if="trend.length" class="trend">
        <div v-for="m in trend" :key="m.period" class="trend-item">
          <div class="trend-bars">
            <div class="trend-bar hours" :style="{ height: m.hoursPercent + '%' }" :title="m.hours + ' 小时'" />
            <div class="trend-bar amount" :style="{ height: m.amountPercent + '%' }" :title="'￥' + m.amount" />
          </div>
          <div class="trend-period">{{ m.period.slice(5) }} 月</div>
          <div class="trend-value">{{ m.hours }}h / ￥{{ m.amount }}</div>
        </div>
      </div>
      <el-empty v-else description="暂无工时与结算数据" :image-size="80" />
      <div class="legend">
        <span class="dot dot-hours"></span>考勤工时
        <span class="dot dot-amount"></span>结算金额
      </div>
    </section>

    <section class="three-col">
      <div class="card panel-card">
        <div class="card-head">
          <div>
            <h2 class="section-title">岗位分类分布</h2>
            <p class="card-sub">按分类统计的岗位占比</p>
          </div>
        </div>
        <div v-if="categories.length" class="cat-list">
          <div v-for="c in categories" :key="c.name" class="cat-item">
            <div class="cat-row">
              <span class="cat-name">{{ c.name }}</span>
              <span class="cat-percent" :style="{ color: c.color }">{{ c.percent }}%</span>
            </div>
            <div class="cat-track">
              <div class="cat-fill" :style="{ width: c.percent + '%', background: c.color }" />
            </div>
            <span class="cat-count">{{ c.value }} 个岗位</span>
          </div>
        </div>
        <el-empty v-else description="暂无分类数据" :image-size="80" />
      </div>

      <div class="card panel-card">
        <div class="card-head">
          <div>
            <h2 class="section-title">学院分布</h2>
            <p class="card-sub">学生所在学院人数分布</p>
          </div>
        </div>
        <div v-if="colleges.length" class="cat-list">
          <div v-for="c in colleges" :key="c.name" class="cat-item">
            <div class="cat-row">
              <span class="cat-name">{{ c.name }}</span>
              <span class="cat-percent" :style="{ color: c.color }">{{ c.percent }}%</span>
            </div>
            <div class="cat-track">
              <div class="cat-fill" :style="{ width: c.percent + '%', background: c.color }" />
            </div>
            <span class="cat-count">{{ c.value }} 名学生</span>
          </div>
        </div>
        <el-empty v-else description="暂无学院数据" :image-size="80" />
      </div>

      <div class="card panel-card">
        <div class="card-head">
          <div>
            <h2 class="section-title">最近岗位</h2>
            <p class="card-sub">岗位负责人最新提交的岗位</p>
          </div>
          <router-link class="more-link" to="/admin/jobs">查看全部 →</router-link>
        </div>
        <el-table v-if="recentJobs.length" :data="recentJobs" size="small" class="mini-table">
          <el-table-column label="岗位" min-width="140">
            <template #default="{ row }">
              <div class="job-title">{{ row.title }}</div>
              <div class="muted job-sub">{{ row.employerName }}</div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="82">
            <template #default="{ row }">
              <span class="tag-soft" :class="statusClass(row.status)">{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无岗位数据" :image-size="80" />
      </div>
    </section>

    <section class="card panel-card">
      <div class="card-head">
        <div>
          <h2 class="section-title">最近日志</h2>
          <p class="card-sub">岗位审核与关键业务操作留痕</p>
        </div>
        <router-link class="more-link" to="/admin/logs">查看全部 →</router-link>
      </div>
      <el-table v-if="recentLogs.length" :data="recentLogs" size="small">
        <el-table-column label="审核时间" width="150">
          <template #default="{ row }">
            <span class="sub">{{ (row.createdAt || '').slice(0, 16) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="关联对象" prop="objectTitle" min-width="160" />
        <el-table-column label="操作人" prop="operatorName" width="120" />
        <el-table-column label="操作" width="110">
          <template #default="{ row }">
            <span class="tag-soft" :class="actionClass(row.action)">{{ actionText(row.action) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="原因 / 备注" prop="reason" min-width="200">
          <template #default="{ row }">
            <span class="sub">{{ row.reason || '—' }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无操作记录" :image-size="80" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, UserFilled, Briefcase, Clock, Tickets } from '@element-plus/icons-vue'
import { adminApi } from '@/api'

const loading = ref(false)
const data = ref<any>({})

const categories = computed(() => {
  const list: any[] = data.value.categoryStats || []
  const total = list.reduce((sum, item) => sum + Number(item.value || 0), 0)
  const colors = ['#4F46E5', '#6366F1', '#818CF8', '#A5B4FC', '#C7D2FE', '#DDD6FE']
  return list.map((item, index) => {
    const value = Number(item.value || 0)
    return {
      name: item.name || '未分类',
      value,
      percent: total ? Math.round((value / total) * 100) : 0,
      color: colors[index % colors.length]
    }
  })
})

const recentJobs = computed(() => data.value.recentJobs || [])
const recentLogs = computed(() => data.value.recentLogs || [])

const trend = computed(() => {
  const list: any[] = data.value.monthlyTrend || []
  const maxHours = Math.max(1, ...list.map((m) => Number(m.hours || 0)))
  const maxAmount = Math.max(1, ...list.map((m) => Number(m.amount || 0)))
  return list.map((m) => ({
    period: m.period,
    hours: Number(m.hours || 0),
    amount: Number(m.amount || 0),
    hoursPercent: Math.max(2, Math.round((Number(m.hours || 0) / maxHours) * 100)),
    amountPercent: Math.max(2, Math.round((Number(m.amount || 0) / maxAmount) * 100))
  }))
})

const colleges = computed(() => {
  const list: any[] = data.value.collegeDistribution || []
  const total = list.reduce((sum, item) => sum + Number(item.value || 0), 0)
  const colors = ['#059669', '#10B981', '#34D399', '#6EE7B7', '#A7F3D0']
  return list.map((item, index) => {
    const value = Number(item.value || 0)
    return {
      name: item.name || '未填写',
      value,
      percent: total ? Math.round((value / total) * 100) : 0,
      color: colors[index % colors.length]
    }
  })
})

const stats = computed(() => [
  {
    label: '用户总数',
    value: data.value.userCount ?? 0,
    icon: UserFilled,
    bg: '#EEF2FF',
    color: '#4F46E5',
    tag: '全平台',
    foot: `学生 ${data.value.studentCount ?? 0} · 岗位负责人 ${data.value.employerCount ?? 0}`
  },
  {
    label: '在架岗位',
    value: data.value.jobCount ?? 0,
    icon: Briefcase,
    bg: '#ECFDF5',
    color: '#059669',
    tag: '已上架',
    foot: `累计录用 ${data.value.hireCount ?? 0} 人次`
  },
  {
    label: '待审核岗位',
    value: data.value.pendingJobCount ?? 0,
    icon: Clock,
    bg: '#FEF3C7',
    color: '#D97706',
    tag: '待处理',
    foot: '审核通过后自动上架'
  },
  {
    label: '累计申请数',
    value: data.value.applicationCount ?? 0,
    icon: Tickets,
    bg: '#FDF2F8',
    color: '#EC4899',
    tag: '累计',
    foot: (() => {
      const salary = Number(data.value.totalSalary || 0)
      return `累计发放薪资 ¥${salary.toLocaleString('zh-CN')}`
    })()
  },
  {
    label: '累计工时',
    value: `${data.value.totalHours ?? 0} h`,
    icon: Clock,
    bg: '#EEF2FF',
    color: '#4F46E5',
    tag: '考勤',
    foot: '按考勤记录累计'
  }
])

function statusText(status: string) {
  if (status === 'PUBLISHED') return '已上架'
  if (status === 'PENDING') return '待审核'
  if (status === 'REJECTED') return '已拒绝'
  if (status === 'CLOSED') return '已关闭'
  return status || '—'
}

function statusClass(status: string) {
  if (status === 'PUBLISHED') return 'tag-green'
  if (status === 'PENDING') return 'tag-yellow'
  if (status === 'REJECTED') return 'tag-red'
  return 'tag-soft'
}

function actionText(value: string) {
  return ({
    PASS: '审核通过',
    REJECT: '审核拒绝',
    APPLICATION_APPROVE: '申请通过',
    APPLICATION_REJECT: '申请拒绝',
    APPLICATION_HIRE: '确认录用',
    APPLICATION_COMPLETE: '结束用工',
    APPLICATION_RESIGN: '学生辞职',
    APPLICATION_WITHDRAW: '学生撤回',
    ATTENDANCE_REGISTER: '考勤补登',
    SALARY_GENERATE: '生成结算',
    SALARY_PAY: '薪资发放',
    NOTICE_PUBLISH: '公告发布'
  } as any)[value] || value || '—'
}

function actionClass(value: string) {
  if (value === 'PASS' || value === 'APPLICATION_APPROVE' || value === 'APPLICATION_HIRE' || value === 'SALARY_PAY') {
    return 'tag-green'
  }
  if (value === 'REJECT' || value === 'APPLICATION_REJECT') return 'tag-red'
  if (value === 'APPLICATION_WITHDRAW') return 'tag-yellow'
  return 'tag-indigo'
}

async function load() {
  loading.value = true
  try {
    const res: any = await adminApi.dashboard()
    data.value = res || {}
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '看板数据加载失败')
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

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.page-head h1 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
  font-size: 14px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.stat-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.stat-tag {
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
}

.stat-value {
  margin-top: 6px;
  font-size: 30px;
  font-weight: 800;
  line-height: 1.2;
  color: var(--text, #1e293b);
}

.stat-label {
  font-size: 13px;
  color: var(--muted, #94a3b8);
}

.stat-foot {
  margin-top: 4px;
  padding-top: 10px;
  border-top: 1px dashed var(--border, #e2e8f0);
  font-size: 12px;
  color: var(--text-sub, #64748b);
}

.three-col {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.trend {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 16px;
  align-items: end;
  min-height: 200px;
}

.trend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.trend-bars {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 6px;
  width: 100%;
  height: 140px;
}

.trend-bar {
  width: 18px;
  border-radius: 6px 6px 0 0;
  transition: height 0.4s ease;
}

.trend-bar.hours {
  background: #4f46e5;
}

.trend-bar.amount {
  background: #34d399;
}

.trend-period {
  font-size: 12px;
  color: var(--muted, #94a3b8);
}

.trend-value {
  font-size: 11px;
  color: var(--text-sub, #64748b);
}

.legend {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted, #94a3b8);
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  display: inline-block;
}

.dot-hours {
  background: #4f46e5;
  margin-left: 4px;
}

.dot-amount {
  background: #34d399;
  margin-left: 12px;
}

.panel-card {
  padding: 20px 24px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.card-head h2 {
  margin: 0 0 2px;
}

.card-sub {
  margin: 0;
  font-size: 12px;
  color: var(--muted, #94a3b8);
}

.more-link {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary, #4f46e5);
  white-space: nowrap;
}

.cat-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cat-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.cat-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.cat-name {
  font-size: 13px;
  font-weight: 500;
  color: #334155;
}

.cat-percent {
  font-size: 12px;
  font-weight: 600;
}

.cat-track {
  height: 8px;
  border-radius: 999px;
  background: #f1f5f9;
  overflow: hidden;
}

.cat-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.4s ease;
}

.cat-count {
  font-size: 11px;
  color: var(--muted, #94a3b8);
}

.job-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text, #1e293b);
}

.job-sub {
  font-size: 11px;
}

.mini-table :deep(td) {
  padding: 10px 0;
}

@media (max-width: 1080px) {
  .three-col {
    grid-template-columns: 1fr;
  }
}
</style>
