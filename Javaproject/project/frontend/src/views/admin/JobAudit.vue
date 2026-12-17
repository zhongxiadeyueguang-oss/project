<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">岗位审核</h2>
        <p class="sub">审核岗位负责人发布的新岗位，通过后即可上架展示</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新数据</el-button>
    </header>

    <div class="card tab-card">
      <div class="tabs">
        <button class="tab" :class="{ active: activeTab === 'pending' }" @click="switchTab('pending')">
          待审核
          <span class="tab-count">{{ pendingTotal }}</span>
        </button>
        <button class="tab" :class="{ active: activeTab === 'all' }" @click="switchTab('all')">
          全部岗位
        </button>
      </div>
    </div>

    <section class="card list-card">
      <div class="toolbar">
        <div v-if="activeTab === 'all'" class="filters">
          <el-input
            v-model="keyword"
            placeholder="搜索岗位名称或用工部门"
            clearable
            class="search-input"
            @keyup.enter="search"
            @clear="search"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="status" placeholder="全部状态" clearable class="status-select" @change="search">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已上架" value="PUBLISHED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已关闭" value="CLOSED" />
          </el-select>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
        <div v-else class="filters">
          <span class="pending-hint">
            <el-icon><Clock /></el-icon>
            共 {{ total }} 个岗位等待审核
          </span>
        </div>
        <span class="muted total-text">共 {{ total }} 条记录</span>
      </div>

      <el-table v-loading="loading" :data="jobs" style="width: 100%">
        <el-table-column label="岗位名称" min-width="200">
          <template #default="{ row }">
            <div class="job-title">
              <span class="title-text">{{ row.title || '—' }}</span>
              <span v-if="row.urgent" class="tag-soft tag-red">急招</span>
            </div>
            <div class="job-loc muted">{{ row.location || '未填写工作地点' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="用工部门" prop="employerName" min-width="150">
          <template #default="{ row }">
            <span class="employer">{{ row.employerName || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="110">
          <template #default="{ row }">
            <span class="tag-soft tag-indigo">{{ row.category || '未分类' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="薪资" width="130">
          <template #default="{ row }">
            <span class="salary">{{ salaryText(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="招聘人数" width="100" align="center">
          <template #default="{ row }">{{ row.headcount ?? 0 }} 人</template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">
            <span class="sub">{{ dateText(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span :class="['tag-soft', statusClass(row.status)]">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button
                link
                type="primary"
                size="small"
                :loading="auditingId === row.id"
                @click="approve(row)"
              >
                通过
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                :disabled="auditingId === row.id"
                @click="openReject(row)"
              >
                拒绝
              </el-button>
            </template>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty
            :description="activeTab === 'pending' ? '暂无待审核岗位，所有提交都已处理完毕' : '没有符合条件的岗位记录'"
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

    <el-dialog v-model="rejectVisible" title="拒绝岗位" width="480px" @closed="rejectReason = ''">
      <div class="dialog-body">
        <div class="dialog-job">
          <span class="muted">岗位</span>
          <span class="dialog-job-name">{{ rejectTarget?.title || '—' }}</span>
        </div>
        <div class="field">
          <label class="field-label">拒绝原因（必填）</label>
          <el-input
            v-model="rejectReason"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="请填写拒绝原因，将展示给岗位负责人"
          />
        </div>
        <p class="dialog-hint">审核结果会通知岗位负责人并记录审核日志，请谨慎操作。</p>
      </div>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button
          type="danger"
          :loading="auditingId === rejectTarget?.id"
          @click="confirmReject"
        >
          确认拒绝
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock, Refresh, Search } from '@element-plus/icons-vue'
import { adminApi } from '@/api'

const activeTab = ref<'pending' | 'all'>('pending')
const jobs = ref<any[]>([])
const total = ref(0)
const pendingTotal = ref(0)
const page = ref(1)
const size = 10
const status = ref('')
const keyword = ref('')
const loading = ref(false)
const auditingId = ref<number | null>(null)

const rejectVisible = ref(false)
const rejectTarget = ref<any>(null)
const rejectReason = ref('')

function salaryUnit(row: any) {
  if (row.salaryUnit) return row.salaryUnit
  if (row.salaryType === 'DAILY') return '天'
  if (row.salaryType === 'MONTHLY') return '月'
  return '时'
}

function salaryText(row: any) {
  const amount = Number(row.salaryAmount || 0)
  return `￥${amount}/${salaryUnit(row)}`
}

function statusText(value: string) {
  return ({
    PENDING: '待审核',
    PUBLISHED: '已上架',
    REJECTED: '已拒绝',
    CLOSED: '已关闭'
  } as any)[value] || value || '—'
}

function statusClass(value: string) {
  return ({
    PENDING: 'tag-yellow',
    PUBLISHED: 'tag-green',
    REJECTED: 'tag-red',
    CLOSED: ''
  } as any)[value] || ''
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 16)
}

async function load() {
  loading.value = true
  try {
    const params: any = { page: page.value, size }
    if (activeTab.value === 'pending') {
      params.status = 'PENDING'
    } else {
      if (status.value) params.status = status.value
      if (keyword.value.trim()) params.keyword = keyword.value.trim()
    }
    const res: any = await adminApi.jobs(params)
    jobs.value = Array.isArray(res) ? res : res?.list || []
    total.value = Number(res?.total ?? jobs.value.length)
    if (activeTab.value === 'pending') pendingTotal.value = total.value
  } catch (e: any) {
    jobs.value = []
    total.value = 0
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '岗位数据加载失败')
  } finally {
    loading.value = false
  }
}

function switchTab(tab: 'pending' | 'all') {
  if (activeTab.value === tab) return
  activeTab.value = tab
  page.value = 1
  load()
}

function search() {
  page.value = 1
  load()
}

function reset() {
  status.value = ''
  keyword.value = ''
  page.value = 1
  load()
}

async function approve(row: any) {
  auditingId.value = row.id
  try {
    await adminApi.audit(row.id, true, '')
    ElMessage.success(`「${row.title}」审核通过，已上架`)
    await load()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '审核操作失败')
  } finally {
    auditingId.value = null
  }
}

function openReject(row: any) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  const reason = rejectReason.value.trim()
  if (!reason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  const id = rejectTarget.value?.id
  if (!id) return

  auditingId.value = id
  try {
    await adminApi.audit(id, false, reason)
    ElMessage.success(`「${rejectTarget.value?.title || '岗位'}」已拒绝`)
    rejectVisible.value = false
    await load()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '审核操作失败')
  } finally {
    auditingId.value = null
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

.tab-card {
  padding: 10px 16px;
}

.tabs {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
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
  background: var(--primary);
  color: #fff;
  font-weight: 600;
}

.tab-count {
  min-width: 18px;
  padding: 0 5px;
  border-radius: 999px;
  font-size: 11px;
  line-height: 18px;
  text-align: center;
  background: rgba(255, 255, 255, 0.18);
  color: inherit;
}

.tab:not(.active) .tab-count {
  background: var(--chip);
  color: var(--text-sub);
}

.list-card {
  padding: 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.filters {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 260px;
}

.status-select {
  width: 140px;
}

.total-text {
  font-size: 12px;
  white-space: nowrap;
}

.pending-hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 8px;
  background: var(--warning-soft);
  color: #a16207;
  font-size: 12px;
  font-weight: 500;
}

.job-title {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.title-text {
  font-weight: 600;
  color: var(--text);
}

.job-loc {
  margin-top: 3px;
  font-size: 12px;
}

.employer {
  color: var(--text);
}

.salary {
  font-weight: 600;
  color: var(--primary);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-job {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg);
  font-size: 13px;
}

.dialog-job-name {
  font-weight: 600;
  color: var(--text);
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

.dialog-hint {
  margin: 0;
  font-size: 12px;
  color: var(--muted);
}

@media (max-width: 720px) {
  .search-input,
  .status-select {
    width: 100%;
  }

  .page-head {
    flex-wrap: wrap;
  }
}
</style>
