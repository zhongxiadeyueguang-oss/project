<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">审核日志</h2>
        <p class="sub">岗位审核与关键业务操作自动留痕，可追溯可审计</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新数据</el-button>
    </header>

    <section class="card filter-card">
      <div class="filters">
        <el-select v-model="action" placeholder="全部操作" clearable class="action-select">
          <el-option label="岗位审核" value="AUDIT" />
          <el-option label="申请处理" value="APPLICATION" />
          <el-option label="考勤登记" value="ATTENDANCE" />
          <el-option label="薪资结算" value="SALARY" />
          <el-option label="公告发布" value="NOTICE" />
        </el-select>
        <span class="filter-note">类型筛选按当前页日志展示</span>
      </div>
      <span class="muted total-text">共 {{ total }} 条日志</span>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="filteredLogs" style="width: 100%">
        <el-table-column label="操作时间" width="170">
          <template #default="{ row }">
            <span class="time-text">{{ dateText(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="关联对象" min-width="220">
          <template #default="{ row }">
            <span class="job-text">{{ row.objectTitle || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作人" width="120">
          <template #default="{ row }">
            <span class="operator">{{ row.operatorName || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作类型" width="110">
          <template #default="{ row }">
            <span :class="['tag-soft', actionClass(row.action)]">{{ actionText(row.action) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="240">
          <template #default="{ row }">
            <span class="reason">{{ row.reason || '—' }}</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty
            :description="action ? '当前页没有该类型的操作日志' : '暂无操作日志记录'"
            :image-size="90"
          />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          background
          layout="total, prev, pager, next, jumper"
          @current-change="load"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { adminApi } from '@/api'

const logs = ref<any[]>([])
const action = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)

const filteredLogs = computed(() => {
  if (!action.value) return logs.value
  return logs.value.filter((item) => {
    const value = String(item.action || '')
    if (action.value === 'AUDIT') return value === 'PASS' || value === 'REJECT'
    return value.startsWith(action.value + '_')
  })
})

function actionText(value: string) {
  return ({
    PASS: '审核通过',
    REJECT: '审核拒绝',
    APPLICATION_APPROVE: '申请通过',
    APPLICATION_REJECT: '申请拒绝',
    APPLICATION_HIRE: '确认录用',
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

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 16)
}

async function load() {
  loading.value = true
  try {
    const res: any = await adminApi.logs({ page: page.value, size })
    logs.value = Array.isArray(res) ? res : res?.list || []
    total.value = Number(res?.total ?? logs.value.length)
  } catch (e: any) {
    logs.value = []
    total.value = 0
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '操作日志加载失败')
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

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.filter-card {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.filters {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.action-select {
  width: 140px;
}

.filter-note {
  font-size: 12px;
  color: var(--muted);
}

.total-text {
  font-size: 12px;
  white-space: nowrap;
}

.table-card {
  padding: 20px;
}

.time-text {
  color: var(--text);
  font-variant-numeric: tabular-nums;
}

.job-text {
  font-weight: 600;
  color: var(--text);
}

.operator {
  color: var(--text);
}

.reason {
  color: var(--text-sub);
  font-size: 13px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 720px) {
  .action-select {
    width: 100%;
  }

  .page-head {
    flex-wrap: wrap;
  }
}
</style>
