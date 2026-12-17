<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">盘点作业</h2>
        <p class="page-desc">按库位生成盘点计划，录入实盘数量后系统自动修正库存并记录差异。</p>
      </div>
      <el-button v-if="userStore.can('stocktake:write')" type="primary" :icon="Plus" @click="openCreate">生成盘点计划</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="搜索计划号 / SKU" clearable :prefix-icon="Search" @keyup.enter="search" />
        <el-select v-if="userStore.isAdmin" v-model="query.warehouseId" placeholder="全部仓库" clearable @change="search">
          <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="盘点状态" clearable @change="search">
          <el-option label="待盘点" value="待盘点" />
          <el-option label="已盘点" value="已盘点" />
          <el-option label="已取消" value="已取消" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <span class="muted">共 {{ total }} 条盘点明细</span>
      </div>

      <el-table v-loading="loading" :data="rows" size="large">
        <el-table-column prop="planNo" label="盘点计划号" min-width="175" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono">{{ row.planNo }}</span></template>
        </el-table-column>
        <el-table-column prop="skuCode" label="SKU" width="110">
          <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品" min-width="140" show-overflow-tooltip />
        <el-table-column label="库位" width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono">{{ row.locationCode }}</span>
            <span class="muted"> · {{ row.zone }} 区</span>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseName" label="仓库" width="110" show-overflow-tooltip />
        <el-table-column label="系统库存" width="100" align="right">
          <template #default="{ row }">{{ int(row.systemQty) }}</template>
        </el-table-column>
        <el-table-column label="实盘数量" width="100" align="right">
          <template #default="{ row }">
            <span v-if="row.actualQty === null || row.actualQty === undefined" class="muted">-</span>
            <span v-else class="number">{{ int(row.actualQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="差异" width="90" align="right">
          <template #default="{ row }">
            <span v-if="row.diff === null || row.diff === undefined" class="muted">-</span>
            <span v-else :class="Number(row.diff) === 0 ? 'muted' : Number(row.diff) > 0 ? 'diff-plus' : 'diff-minus'">
              {{ Number(row.diff) > 0 ? '+' : '' }}{{ row.diff }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="155">
          <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === '待盘点'">
              <el-button v-if="userStore.can('stocktake:write')" link type="primary" @click="openSubmit(row)">录入实盘</el-button>
              <el-button v-if="userStore.can('stocktake:write')" link type="danger" @click="cancelPlan(row)">取消计划</el-button>
              <span v-if="!userStore.can('stocktake:write')" class="muted">待录入</span>
            </template>
            <span v-else class="muted">已处理</span>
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

    <el-dialog v-model="createVisible" title="生成盘点计划" width="460px">
      <p class="dialog-tip">选择库位后，系统将快照该库位当前所有库存生成盘点任务。</p>
      <el-form label-width="76px">
        <el-form-item v-if="userStore.isAdmin" label="盘点仓库" required>
          <el-select v-model="createWarehouseId" placeholder="请选择盘点仓库" style="width: 100%" @change="loadCreateLocations">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="盘点库位" required>
          <el-select v-model="createLocationId" placeholder="请选择库位" filterable style="width: 100%">
            <el-option v-for="l in locations" :key="l.id" :label="`${l.code}（${l.zone} 区 · ${l.type}）`" :value="l.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreate">生成计划</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="submitVisible" title="录入实盘（整计划提交）" width="780px" destroy-on-close>
      <div v-if="planNo" class="submit-info">
        <div class="submit-goods">盘点计划 {{ planNo }}</div>
        <div class="muted">
          共 {{ planRows.length }} 条明细，需一次性提交；差异按「实盘 - 当前库存」计算。
        </div>
      </div>
      <el-table :data="planRows" size="default" border max-height="400">
        <el-table-column prop="skuCode" label="SKU" width="105">
          <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品" min-width="120" show-overflow-tooltip />
        <el-table-column prop="locationCode" label="库位" width="95" />
        <el-table-column label="当前库存" width="90" align="right">
          <template #default="{ row }">{{ int(row.currentQty) }}</template>
        </el-table-column>
        <el-table-column label="已锁定" width="85" align="right">
          <template #default="{ row }"><span class="muted">{{ int(row.lockedQty) }}</span></template>
        </el-table-column>
        <el-table-column label="实盘数量" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.actualInput" :min="0" :max="999999" size="small" controls-position="right" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="差异" width="90" align="right">
          <template #default="{ row }">
            <span :class="rowDiffClass(row)">{{ rowDiffText(row) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="submitVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitResult">整单提交盘点结果</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { cancelStocktakePlan, createStocktake, getLocations, getStocktakePlan, getStocktakes, getWarehouses, submitStocktake } from '@/api'
import { dateTime, int, statusClass } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const creating = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const locations = ref([])
const warehouses = ref([])
const query = reactive({ page: 1, size: 10, kw: '', status: '', warehouseId: userStore.scopeWarehouseId })

const createVisible = ref(false)
const createWarehouseId = ref(null)
const createLocationId = ref(null)
const submitVisible = ref(false)
const planNo = ref('')
const planRows = ref([])

const rowDiff = (row) => Number(row.actualInput || 0) - Number(row.currentQty || 0)
const rowDiffText = (row) => {
  const diff = rowDiff(row)
  if (diff === 0) return '0'
  return `${diff > 0 ? '+' : ''}${diff}`
}
const rowDiffClass = (row) => (rowDiff(row) === 0 ? 'muted' : rowDiff(row) > 0 ? 'diff-plus' : 'diff-minus')

const load = async () => {
  loading.value = true
  try {
    const data = await getStocktakes({ ...query, warehouseId: query.warehouseId || undefined })
    rows.value = data.records || []
    total.value = Number(data.total || 0)
  } finally {
    loading.value = false
  }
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

const openCreate = async () => {
  createWarehouseId.value = query.warehouseId || null
  if (!userStore.isAdmin) createLocationId.value = locations.value[0]?.id || null
  createVisible.value = true
  await loadCreateLocations()
}

const loadCreateLocations = async () => {
  if (!userStore.isAdmin) return
  locations.value = createWarehouseId.value ? await getLocations({ warehouseId: createWarehouseId.value }) : []
  createLocationId.value = locations.value[0]?.id || null
}

const submitCreate = async () => {
  if (userStore.isAdmin && !createWarehouseId.value) return ElMessage.warning('请选择盘点仓库')
  if (!createLocationId.value) return ElMessage.warning('请选择盘点库位')
  creating.value = true
  try {
    const count = await createStocktake({ locationId: createLocationId.value })
    ElMessage.success(`盘点计划已生成，共 ${count} 条明细`)
    createVisible.value = false
    query.page = 1
    load()
  } finally {
    creating.value = false
  }
}

const openSubmit = async (row) => {
  const data = await getStocktakePlan(row.planNo)
  planNo.value = row.planNo
  planRows.value = (data || []).map((item) => ({
    ...item,
    actualInput: item.actualQty != null ? Number(item.actualQty) : Number(item.systemQty || 0)
  }))
  submitVisible.value = true
}

const cancelPlan = async (row) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(
      `确定取消盘点计划 ${row.planNo}？该计划下所有待盘点明细将作废，库存保持不变。`,
      '取消盘点计划', { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '返回' }
    ).catch(() => Promise.reject())
    const count = await cancelStocktakePlan(row.planNo)
    ElMessage.success(`已取消 ${count} 条待盘点明细`)
    load()
  } finally {
    submitting.value = false
  }
}

const submitResult = async () => {
  if (!planRows.value.length) return ElMessage.warning('盘点明细为空')
  submitting.value = true
  try {
    const adjusted = await submitStocktake({
      planNo: planNo.value,
      items: planRows.value.map((row) => ({ id: row.id, actualQty: Number(row.actualInput || 0) }))
    })
    ElMessage.success(adjusted > 0 ? '盘点完成，库存已按实盘数量修正' : '盘点完成，库存无差异')
    submitVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  load()
  locations.value = await getLocations()
  if (userStore.isAdmin) warehouses.value = await getWarehouses()
})
</script>

<style scoped>
.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.diff-plus {
  color: var(--success);
  font-weight: 600;
}

.diff-minus {
  color: var(--danger);
  font-weight: 600;
}

.dialog-tip {
  margin: 0 0 16px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.7;
}

.submit-info {
  background: #f8fafc;
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 14px 16px;
  margin-bottom: 18px;
}

.submit-goods {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 6px;
}
</style>
