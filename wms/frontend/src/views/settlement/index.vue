<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">结算对账</h2>
        <p class="page-desc">出库确认后自动生成结算单，按单号与客户核对金额；仅超级管理员可确认结算，其他角色仅查看。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">待结算金额</div>
        <div class="value warn">¥{{ money(summary.pendingAmount) }}</div>
        <div class="foot">{{ summary.pendingCount ?? 0 }} 笔待处理</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #fdb022, #f79009)">
          <el-icon><Wallet /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">已结算金额</div>
        <div class="value">¥{{ money(summary.settledAmount) }}</div>
        <div class="foot">{{ summary.settledCount ?? 0 }} 笔已完成</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #31c48d, #0e9f6e)">
          <el-icon><CircleCheck /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">结算单总数</div>
        <div class="value">{{ totalCount }}<small>笔</small></div>
        <div class="foot">待结算 {{ summary.pendingCount ?? 0 }} · 已结算 {{ summary.settledCount ?? 0 }}</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #4f8dfd, #2f6fed)">
          <el-icon><DocumentChecked /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">结算完成率</div>
        <div class="value">{{ settleRate }}<small>%</small></div>
        <div class="foot">按结算单笔数统计</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #b79bff, #7c3aed)">
          <el-icon><TrendCharts /></el-icon>
        </div>
      </div>
    </div>

    <div class="card" style="margin-top: 16px">
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="搜索业务单号 / 客户" clearable :prefix-icon="Search" @keyup.enter="search" />
        <el-select v-if="userStore.isAdmin" v-model="query.warehouseId" placeholder="全部仓库" clearable @change="loadAll">
          <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="结算状态" clearable @change="search">
          <el-option label="待结算" value="待结算" />
          <el-option label="已结算" value="已结算" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <span class="muted">共 {{ total }} 笔结算单</span>
      </div>

      <el-table v-loading="loading" :data="rows" size="large">
        <el-table-column prop="bizNo" label="业务单号" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono">{{ row.bizNo }}</span></template>
        </el-table-column>
        <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column prop="customer" label="客户" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ row.customer || '-' }}</template>
        </el-table-column>
        <el-table-column prop="bizType" label="结算类型" width="120">
          <template #default="{ row }"><span class="type-pill">{{ row.bizType }}</span></template>
        </el-table-column>
        <el-table-column label="结算金额" width="140" align="right">
          <template #default="{ row }"><span class="amount">¥{{ money(row.amount) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="生成时间" width="160">
          <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === '待结算' && userStore.can('settlement:write')" link type="primary" @click="settle(row)">确认结算</el-button>
            <span v-else-if="row.status === '待结算'" class="muted">待管理员结算</span>
            <span v-else class="muted">已完成</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="load"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getSettlementSummary, getSettlements, getWarehouses, settleOrder } from '@/api'
import { dateTime, money, statusClass } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const summary = ref({})
const warehouses = ref([])
const query = reactive({ page: 1, size: 10, kw: '', status: '', warehouseId: userStore.scopeWarehouseId })

const totalCount = computed(() => Number(summary.value.pendingCount || 0) + Number(summary.value.settledCount || 0))
const settleRate = computed(() => {
  if (!totalCount.value) return 0
  return Math.round((Number(summary.value.settledCount || 0) / totalCount.value) * 100)
})

const load = async () => {
  loading.value = true
  try {
    const data = await getSettlements({ ...query, warehouseId: query.warehouseId || undefined })
    rows.value = data.records || []
    total.value = Number(data.total || 0)
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  summary.value = (await getSettlementSummary({ warehouseId: query.warehouseId || undefined })) || {}
  load()
}

const search = () => {
  query.page = 1
  load()
}

const reset = () => {
  query.kw = ''
  query.status = ''
  query.page = 1
  load()
}

// 防止结算操作在请求未完成时被重复点击
const submitting = ref(false)
const settle = async (row) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(`确认结算单 ${row.bizNo}（¥${money(row.amount)}）已完成对账？`, '确认结算', {
      type: 'warning', confirmButtonText: '确认结算', cancelButtonText: '取消'
    }).catch(() => Promise.reject())
    await settleOrder(row.id)
    ElMessage.success('结算完成')
    loadAll()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loadAll()
  if (userStore.isAdmin) warehouses.value = await getWarehouses()
})
</script>

<style scoped>
.warn {
  color: #cf7a00;
}

.amount {
  font-weight: 650;
  font-variant-numeric: tabular-nums;
}

.type-pill {
  background: #f4f6fb;
  color: #475467;
  border-radius: 6px;
  padding: 3px 9px;
  font-size: 12px;
}

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}
</style>
