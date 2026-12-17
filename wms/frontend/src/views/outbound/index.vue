<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">出库管理</h2>
        <p class="page-desc">创建出库单自动锁定库存，合并波次拣货，出库确认后扣减库存并生成结算单。</p>
      </div>
      <el-button v-if="userStore.can('outbound:create')" type="primary" :icon="Plus" @click="openCreate">新建出库单</el-button>
    </div>

    <el-tabs v-model="activeTab" class="biz-tabs">
      <el-tab-pane label="出库单" name="orders">
        <div class="card">
          <div class="toolbar">
            <el-input v-model="query.kw" placeholder="搜索单号 / 客户" clearable :prefix-icon="Search" @keyup.enter="loadOrders" />
            <el-select v-if="userStore.isAdmin" v-model="query.warehouseId" placeholder="全部仓库" clearable @change="loadOrders">
              <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
            </el-select>
            <el-select v-model="query.status" placeholder="单据状态" clearable>
              <el-option v-for="s in statusOptions" :key="s" :label="s" :value="s" />
            </el-select>
            <el-button type="primary" plain @click="loadOrders">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
            <el-checkbox v-model="query.overdue" label="仅看锁库超时" @change="searchOrders" />
            <span class="spacer"></span>
            <span v-if="userStore.can('wave:assign') && !selected.length" class="muted">勾选「待分配」单据后可生成波次</span>
            <el-button
              v-if="userStore.can('outbound:cancel') && selected.length"
              type="danger"
              plain
              @click="batchCancel"
            >批量取消（{{ selected.length }}）</el-button>
            <el-button v-if="userStore.can('wave:assign')" type="success" :icon="Connection" @click="openAssign">
              生成波次{{ selected.length ? `（${selected.length}）` : '' }}
            </el-button>
          </div>

          <el-table
            ref="tableRef"
            v-loading="loading"
            :data="orders"
            size="large"
            @selection-change="onSelectionChange"
          >
            <el-table-column
              v-if="userStore.can('wave:assign') || userStore.can('outbound:cancel')"
              type="selection"
              width="44"
              :selectable="selectable"
            />
            <el-table-column prop="orderNo" label="出库单号" min-width="175" show-overflow-tooltip>
              <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
            </el-table-column>
            <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
            <el-table-column prop="customer" label="客户" min-width="160" show-overflow-tooltip />
            <el-table-column label="件数" width="80" align="right">
              <template #default="{ row }">{{ int(row.totalQty) }}</template>
            </el-table-column>
            <el-table-column label="金额" width="120" align="right">
              <template #default="{ row }"><span class="number">¥{{ money(row.amount) }}</span></template>
            </el-table-column>
            <el-table-column label="波次" width="170" show-overflow-tooltip>
              <template #default="{ row }">
                <span v-if="row.waveNo" class="mono">{{ row.waveNo }}</span>
                <span v-else class="muted">未分配</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="195">
              <template #default="{ row }">
                <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
                <span v-if="row.overdue" class="tag tag-warn" style="margin-left: 4px">锁库超时</span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" width="155">
              <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openDetail(row)">详情</el-button>
                <el-button v-if="row.status === '待出库' && userStore.can('outbound:ship')" link type="success" @click="ship(row)">出库确认</el-button>
                <el-button v-if="row.status === '待出库' && userStore.can('warehouse:manage')" link type="danger" @click="revoke(row)">撤销拣货</el-button>
                <el-button v-if="['待分配', '拣货中'].includes(row.status) && userStore.can('outbound:cancel')" link type="danger" @click="cancel(row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="query.page"
            v-model:page-size="query.size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadOrders"
            @current-change="loadOrders"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="波次管理" name="waves">
        <div class="card">
          <div class="card-head">
            <div>
              <h3>波次列表</h3>
              <span class="sub">同区域订单合并拣货，减少行走路径</span>
            </div>
            <el-button :icon="Refresh" @click="loadWaves">刷新</el-button>
          </div>

          <el-table v-loading="waveLoading" :data="waves" size="large">
            <el-table-column prop="waveNo" label="波次号" min-width="170" show-overflow-tooltip>
              <template #default="{ row }"><span class="mono">{{ row.waveNo }}</span></template>
            </el-table-column>
            <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
            <el-table-column prop="picker" label="拣货员" width="110" />
            <el-table-column label="订单数" width="90" align="right">
              <template #default="{ row }">{{ int(row.orderCount) }}</template>
            </el-table-column>
            <el-table-column label="拣货进度" min-width="220">
              <template #default="{ row }">
                <div class="progress-wrap">
                  <el-progress
                    :percentage="pct(row.pickedQty, row.totalQty)"
                    :stroke-width="8"
                    :color="progressColor(row.pickedQty, row.totalQty)"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ int(row.pickedQty) }} / {{ int(row.totalQty) }} 件</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" width="155">
              <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="210" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openWave(row)">查看明细</el-button>
                <template v-if="row.status === '待拣货' && userStore.can('wave:assign')">
                  <el-button link type="primary" @click="openReassign(row)">改派</el-button>
                  <el-button link type="danger" @click="doCancelWave(row)">取消波次</el-button>
                </template>
                <el-button v-if="row.status === '待拣货' && canPickWave(row)" link type="success" @click="openWave(row, true)">拣货</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="waveQuery.page"
            v-model:page-size="waveQuery.size"
            :total="waveTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadWaves"
            @current-change="loadWaves"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新建出库单 -->
    <el-dialog v-model="createVisible" title="新建出库单" width="760px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item v-if="userStore.isAdmin" label="出库仓库" required>
          <el-select v-model="form.warehouseId" placeholder="请选择出库仓库" style="width: 100%" @change="onCreateWarehouseChange">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="14">
            <el-form-item label="客户" required>
              <el-select
                v-model="form.customer"
                filterable
                allow-create
                default-first-option
                clearable
                placeholder="选择已有客户或直接输入"
                style="width: 100%"
              >
                <el-option v-for="c in customerOptions" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="备注">
              <el-input v-model="form.remark" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="items-head">
          <span>出库明细 <em class="muted">（创建即锁定所选库位库存）</em></span>
          <el-button link type="primary" :icon="Plus" @click="form.items.push({ skuId: null, locationId: null, qty: 1 })">添加明细</el-button>
        </div>
        <el-table :data="form.items" size="small" border>
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <el-select v-model="row.skuId" placeholder="选择商品" filterable style="width: 100%">
                <el-option v-for="sku in skus" :key="sku.id" :label="`${sku.skuCode} · ${sku.goodsName}`" :value="sku.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="出库库位" min-width="170">
            <template #default="{ row }">
              <el-select v-model="row.locationId" placeholder="选择库位" filterable style="width: 100%">
                <el-option v-for="l in locations" :key="l.id" :label="`${l.code}（${l.zone}区）`" :value="l.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="130">
            <template #default="{ row }">
              <el-input-number v-model="row.qty" :min="1" :max="99999" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column width="60" align="center">
            <template #default="{ $index }">
              <el-button link type="danger" :icon="Delete" @click="form.items.splice($index, 1)" />
            </template>
          </el-table-column>
        </el-table>
        <div class="items-total">
          合计：<b>{{ form.items.reduce((s, i) => s + Number(i.qty || 0), 0) }}</b> 件
          <span class="muted" style="margin-left:12px">预计金额以商品参考价计算</span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitCreate">创建并锁定库存</el-button>
      </template>
    </el-dialog>

    <!-- 生成 / 改派波次 -->
    <el-dialog v-model="assignVisible" :title="assignMode === 'reassign' ? '改派拣货员' : '生成拣货波次'" width="460px">
      <p v-if="assignMode === 'create'" class="assign-tip">
        波次是把同一仓库的多张「待分配」出库单合并成一次拣货任务，仓库可按库区顺序集中拣货，减少往返。
      </p>
      <p v-if="assignMode === 'create'" class="assign-tip">已选择 <b>{{ selected.length }}</b> 个出库单，将合并为一个拣货波次。</p>
      <el-form label-width="76px">
        <el-form-item label="拣货员" required>
          <el-select
            v-model="picker"
            filterable
            placeholder="请选择拣货员"
            style="width: 100%"
            :loading="pickerLoading"
            no-data-text="该仓库暂无拣货员，请先在用户管理中分配「拣货员」角色"
          >
            <el-option
              v-for="u in pickerOptions"
              :key="u.id"
              :label="`${u.realName || u.username}（${u.username}）`"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="assigning" @click="submitAssign">
          {{ assignMode === 'reassign' ? '保存改派' : '生成波次' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 出库单详情 -->
    <el-drawer v-model="detailVisible" title="出库单详情" size="640px">
      <div v-if="detail.order">
        <div class="detail-head">
          <div>
            <div class="detail-no mono">{{ detail.order.orderNo }}</div>
            <div class="muted">{{ detail.order.customer }}</div>
          </div>
          <span class="tag" :class="statusClass(detail.order.status)">{{ detail.order.status }}</span>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="出库件数">{{ int(detail.order.totalQty) }}</el-descriptions-item>
          <el-descriptions-item label="结算金额">¥{{ money(detail.order.amount) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ dateTime(detail.order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="出库时间">{{ dateTime(detail.order.shippedAt) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detail.order.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="section-title">出库明细</h4>
        <el-table :data="detail.items" size="default" border>
          <el-table-column prop="skuCode" label="SKU" width="105">
            <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
          </el-table-column>
          <el-table-column prop="goodsName" label="商品" min-width="120" show-overflow-tooltip />
          <el-table-column prop="locationCode" label="库位" width="90" />
          <el-table-column prop="qty" label="数量" width="75" align="right" />
          <el-table-column prop="pickedQty" label="已拣" width="75" align="right" />
        </el-table>

        <div v-if="detail.order.status === '待出库'" class="detail-actions">
          <el-button v-if="userStore.can('warehouse:manage')" type="danger" plain @click="revoke(detail.order, true)">撤销拣货并取消</el-button>
          <el-button v-if="userStore.can('outbound:ship')" type="success" @click="ship(detail.order, true)">确认出库</el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 波次拣货 -->
    <el-drawer v-model="waveVisible" :title="waveEdit ? '波次拣货' : '波次明细'" size="720px">
      <div v-if="wave.wave" class="wave-head">
        <div>
          <div class="detail-no mono">{{ wave.wave.waveNo }}</div>
          <div class="muted">拣货员：{{ wave.wave.picker }} · 共 {{ wave.orders.length }} 个出库单</div>
        </div>
        <span class="tag" :class="statusClass(wave.wave.status)">{{ wave.wave.status }}</span>
      </div>

      <div v-if="waveEdit" class="pick-tip">
        整单拣货：实拣数量等于应拣数量。若某张出库单缺货，请先在出库列表取消该「拣货中」订单（释放锁定库存），再提交拣货。
      </div>

      <el-table :data="wave.items" size="default" border>
        <el-table-column prop="skuCode" label="SKU" width="100">
          <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品" min-width="120" show-overflow-tooltip />
        <el-table-column prop="locationCode" label="库位" width="90" />
        <el-table-column prop="orderNo" label="来源单" width="150" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono small">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column prop="qty" label="应拣" width="70" align="right" />
        <el-table-column label="实拣" width="130">
          <template #default="{ row }">
            <span v-if="waveEdit" class="number">{{ row.qty }}</span>
            <span v-else>{{ row.pickedQty }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="waveEdit" class="detail-actions">
        <el-button v-if="waveEdit && canPickWave(wave.wave)" type="success" :loading="picking" @click="submitPick">提交拣货结果</el-button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Search, Connection, Refresh } from '@element-plus/icons-vue'
import {
  assignWave, batchCancelOutbound, cancelOutbound, cancelWave, createOutbound, getAllSkus, getCustomers, getLocations,
  getUserOptions, getWarehouses, getOutboundDetail, getOutboundOrders, getWaveDetail, getWaves, pickWave,
  reassignWave, revokeOutbound, shipOutbound
} from '@/api'
import { dateTime, int, money, pct, statusClass } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const statusOptions = ['待分配', '拣货中', '待出库', '已出库', '已取消']
const activeTab = ref('orders')
const loading = ref(false)
const waveLoading = ref(false)
const saving = ref(false)
const assigning = ref(false)
const picking = ref(false)
const orders = ref([])
const waves = ref([])
const total = ref(0)
const waveTotal = ref(0)
const selected = ref([])
const tableRef = ref()
const skus = ref([])
const locations = ref([])

const query = reactive({ page: 1, size: 10, kw: '', status: '', overdue: false, warehouseId: userStore.scopeWarehouseId })
const waveQuery = reactive({ page: 1, size: 10 })
const createVisible = ref(false)
const warehouses = ref([])
const form = reactive({ warehouseId: null, customer: '', remark: '', items: [] })
const customerOptions = ref([])
const assignVisible = ref(false)
const assignMode = ref('create')
const reassignTarget = ref(null)
const picker = ref('')
const pickerOptions = ref([])
const pickerLoading = ref(false)
const detailVisible = ref(false)
const detail = reactive({ order: null, items: [] })
const waveVisible = ref(false)
const waveEdit = ref(false)
const wave = reactive({ wave: null, orders: [], items: [] })

// 全局提交锁：防止出库确认/取消等操作在请求未完成时被重复点击
const submitting = ref(false)

// 与单行"取消"按钮的可取消状态保持一致，避免批量选择与单行操作错位
const selectable = (row) => ['待分配', '拣货中'].includes(row.status)

// 拣货员只能拣指派给自己的波次；仓库管理员、出库确认人与管理员可代拣
const canPickWave = (row) => {
  if (!row || !userStore.can('wave:pick')) return false
  if (row.pickerId == null || userStore.isAdmin) return true
  if (userStore.can('warehouse:manage') || userStore.can('outbound:ship')) return true
  return Number(row.pickerId) === Number(userStore.user?.id)
}

const onSelectionChange = (rows) => {
  selected.value = rows
}

const loadOrders = async () => {
  loading.value = true
  try {
    const data = await getOutboundOrders({ ...query, warehouseId: query.warehouseId || undefined })
    orders.value = data.records || []
    total.value = Number(data.total || 0)
    selected.value = []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.kw = ''
  query.status = ''
  query.overdue = false
  query.page = 1
  loadOrders()
}

const searchOrders = () => {
  query.page = 1
  loadOrders()
}

const loadWaves = async () => {
  waveLoading.value = true
  try {
    const data = await getWaves({ ...waveQuery, warehouseId: query.warehouseId || undefined })
    waves.value = data.records || []
    waveTotal.value = Number(data.total || 0)
  } finally {
    waveLoading.value = false
  }
}

const openCreate = async () => {
  form.warehouseId = query.warehouseId || null
  form.customer = ''
  form.remark = ''
  form.items = [{ skuId: null, locationId: null, qty: 1 }]
  createVisible.value = true
  await loadCreateLocations()
  await loadCustomers()
}

const loadCreateLocations = async () => {
  if (!userStore.isAdmin) return
  locations.value = form.warehouseId ? await getLocations({ warehouseId: form.warehouseId }) : []
}

const loadCustomers = async () => {
  customerOptions.value = await getCustomers({
    warehouseId: form.warehouseId || userStore.scopeWarehouseId || undefined
  })
}

const onCreateWarehouseChange = async () => {
  await loadCreateLocations()
  await loadCustomers()
}

const submitCreate = async () => {
  if (userStore.isAdmin && !form.warehouseId) return ElMessage.warning('请选择出库仓库')
  if (!form.customer.trim()) return ElMessage.warning('请输入客户名称')
  if (!form.items.length) return ElMessage.warning('请添加出库明细')
  for (const item of form.items) {
    if (!item.skuId || !item.locationId || !item.qty) return ElMessage.warning('请完善明细中的商品、库位与数量')
  }
  saving.value = true
  try {
    await createOutbound({ warehouseId: form.warehouseId || undefined, customer: form.customer, remark: form.remark, items: form.items })
    ElMessage.success('出库单创建成功，库存已锁定')
    createVisible.value = false
    query.page = 1
    loadOrders()
  } finally {
    saving.value = false
  }
}

const openAssign = async () => {
  if (!selected.value.length) {
    return ElMessage.warning('请先在列表中勾选状态为「待分配」的出库单')
  }
  const warehouseIds = new Set(selected.value.map((o) => o.warehouseId))
  if (warehouseIds.size > 1) {
    return ElMessage.warning('一个波次只能包含同一仓库的出库单，请按仓库分别生成')
  }
  assignMode.value = 'create'
  reassignTarget.value = null
  picker.value = ''
  pickerOptions.value = []
  assignVisible.value = true
  pickerLoading.value = true
  try {
    pickerOptions.value = await getUserOptions({ warehouseId: selected.value[0].warehouseId, perm: 'wave:pick', role: 'PICKER' })
  } finally {
    pickerLoading.value = false
  }
}

const openReassign = async (row) => {
  assignMode.value = 'reassign'
  reassignTarget.value = row
  picker.value = row.pickerId || ''
  pickerOptions.value = []
  assignVisible.value = true
  pickerLoading.value = true
  try {
    pickerOptions.value = await getUserOptions({ warehouseId: row.warehouseId, perm: 'wave:pick', role: 'PICKER' })
  } finally {
    pickerLoading.value = false
  }
}

const submitAssign = async () => {
  if (!picker.value) return ElMessage.warning('请选择拣货员')
  assigning.value = true
  try {
    if (assignMode.value === 'reassign') {
      await reassignWave(reassignTarget.value.id, picker.value)
      ElMessage.success('拣货员已改派')
    } else {
      await assignWave({ orderIds: selected.value.map((o) => o.id), pickerId: picker.value })
      ElMessage.success('波次生成成功，可前往波次管理拣货')
      activeTab.value = 'waves'
    }
    assignVisible.value = false
    loadOrders()
    loadWaves()
  } finally {
    assigning.value = false
  }
}

const doCancelWave = async (row) => {
  await ElMessageBox.confirm(
    `确定取消波次 ${row.waveNo}？波次内订单将回到「待分配」，已锁定库存保持不变。`,
    '取消波次', { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '返回' }
  ).catch(() => Promise.reject())
  await cancelWave(row.id)
  ElMessage.success('波次已取消，订单已回到待分配')
  loadWaves()
  loadOrders()
}

const openDetail = async (row) => {
  const data = await getOutboundDetail(row.id)
  detail.order = data.order
  detail.items = data.items || []
  detailVisible.value = true
}

const openWave = async (row, edit = false) => {
  const data = await getWaveDetail(row.id)
  wave.wave = data.wave
  wave.orders = data.orders || []
  wave.items = (data.items || []).map((item) => ({
    ...item,
    pickQty: Number(item.pickedQty) > 0 ? Number(item.pickedQty) : Number(item.qty)
  }))
  waveEdit.value = edit && data.wave.status === '待拣货'
  waveVisible.value = true
}

const submitPick = async () => {
  picking.value = true
  try {
    await pickWave({
      waveId: wave.wave.id,
      items: wave.items.map((item) => ({ itemId: item.id, pickedQty: item.pickQty }))
    })
    ElMessage.success('拣货结果已提交，订单进入待出库')
    waveVisible.value = false
    loadWaves()
    loadOrders()
  } finally {
    picking.value = false
  }
}

const ship = async (row, fromDetail = false) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(`确认出库单 ${row.orderNo} 已完成复核并发运？将扣减库存并生成结算单。`, '出库确认', {
      type: 'warning', confirmButtonText: '确认出库', cancelButtonText: '取消'
    }).catch(() => Promise.reject())
    await shipOutbound(row.id)
    ElMessage.success('出库完成，已生成结算单')
    if (fromDetail) detailVisible.value = false
    loadOrders()
    loadWaves()
  } finally {
    submitting.value = false
  }
}

const cancel = async (row) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(
      row.status === '拣货中'
        ? `出库单 ${row.orderNo} 处于拣货中，取消将视为缺货退单并释放锁定库存，是否继续？`
        : `确定取消出库单 ${row.orderNo} 吗？锁定库存将被释放。`,
      '取消出库单', { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '返回' }
    ).catch(() => Promise.reject())
    await cancelOutbound(row.id)
    ElMessage.success('出库单已取消，库存已释放')
    loadOrders()
    loadWaves()
  } finally {
    submitting.value = false
  }
}

const revoke = async (row, fromDetail = false) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(
      `确定撤销出库单 ${row.orderNo} 的拣货并取消该订单吗？已锁定库存将被释放。`,
      '撤销拣货', { type: 'warning', confirmButtonText: '确定撤销', cancelButtonText: '返回' }
    ).catch(() => Promise.reject())
    await revokeOutbound(row.id)
    ElMessage.success('已撤销拣货，订单已取消并释放库存')
    if (fromDetail) detailVisible.value = false
    loadOrders()
    loadWaves()
  } finally {
    submitting.value = false
  }
}

const batchCancel = async () => {
  if (submitting.value) return
  const ids = selected.value.map((o) => o.id)
  if (!ids.length) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(
      `确定批量取消选中的 ${ids.length} 张出库单吗？锁定库存将被释放。`,
      '批量取消', { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '返回' }
    ).catch(() => Promise.reject())
    const count = await batchCancelOutbound(ids)
    ElMessage.success(`已取消 ${count} 张出库单`)
    loadOrders()
    loadWaves()
  } finally {
    submitting.value = false
  }
}

const progressColor = (picked, totalQty) => {
  const percent = pct(picked, totalQty)
  if (percent >= 100) return '#12b76a'
  if (percent > 0) return '#2f6fed'
  return '#c0c8d6'
}

onMounted(async () => {
  loadOrders()
  loadWaves()
  const [k, l] = await Promise.all([getAllSkus(), getLocations()])
  skus.value = k
  locations.value = l
  if (userStore.isAdmin) {
    warehouses.value = await getWarehouses()
    query.warehouseId = userStore.scopeWarehouseId
  }
})
</script>

<style scoped>
.biz-tabs :deep(.el-tabs__header) {
  margin-bottom: 4px;
}

.biz-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: var(--line);
}

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.progress-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-wrap :deep(.el-progress) {
  flex: 1;
}

.progress-text {
  color: var(--muted);
  font-size: 12px;
  white-space: nowrap;
}

.items-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  margin: 6px 0 10px;
}

.items-head em {
  font-style: normal;
  font-weight: 400;
  font-size: 12px;
}

.items-total {
  text-align: right;
  margin-top: 10px;
  color: var(--muted);
  font-size: 13px;
}

.items-total b {
  color: var(--brand);
  font-size: 16px;
  margin: 0 4px;
}

.detail-head,
.wave-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 4px 0 18px;
}

.detail-no {
  font-size: 17px;
  font-weight: 650;
  margin-bottom: 4px;
}

.section-title {
  margin: 20px 0 10px;
  font-size: 14px;
}

.detail-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.pick-tip {
  margin: 0 0 12px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #fff8e8;
  border: 1px solid #fde3ae;
  color: #8a5a00;
  font-size: 12.5px;
  line-height: 1.7;
}

.assign-tip {
  margin: 0 0 16px;
  color: var(--ink-2);
  font-size: 13.5px;
}

.assign-tip b {
  color: var(--brand);
}

.small {
  font-size: 11.5px;
}
</style>
