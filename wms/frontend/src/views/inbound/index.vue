<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">入库管理</h2>
        <p class="page-desc">入库单创建与确认入库，确认后自动增加实时库存并写入批次库存。</p>
      </div>
      <el-button v-if="userStore.can('inbound:create')" type="primary" :icon="Plus" @click="openCreate">新建入库单</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="搜索单号 / 供应商" clearable :prefix-icon="Search" @keyup.enter="load" />
        <el-select v-if="userStore.isAdmin" v-model="query.warehouseId" placeholder="全部仓库" clearable @change="load">
          <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="单据状态" clearable>
          <el-option label="待入库" value="待入库" />
          <el-option label="已入库" value="已入库" />
          <el-option label="已取消" value="已取消" />
        </el-select>
        <el-select v-model="query.type" placeholder="入库类型" clearable>
          <el-option label="采购入库" value="采购入库" />
          <el-option label="退货入库" value="退货入库" />
        </el-select>
        <el-button type="primary" plain @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <span class="muted">共 {{ total }} 条入库单</span>
      </div>

      <el-table v-loading="loading" :data="rows" size="large">
        <el-table-column prop="orderNo" label="入库单号" min-width="175" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }"><span class="type-pill">{{ row.type }}</span></template>
        </el-table-column>
        <el-table-column label="入库件数" width="105" align="right">
          <template #default="{ row }"><span class="number">{{ int(row.totalQty) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === '待入库' && userStore.can('inbound:confirm')" link type="success" @click="confirmOrder(row)">确认入库</el-button>
            <el-button v-if="row.status === '待入库' && userStore.can('inbound:cancel')" link type="danger" @click="cancelOrder(row)">取消</el-button>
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

    <!-- 新建入库单 -->
    <el-dialog v-model="createVisible" title="新建入库单" width="1020px" destroy-on-close>
      <el-form ref="createFormRef" :model="form" label-width="86px">
        <el-form-item v-if="userStore.isAdmin" label="入库仓库" required>
          <el-select v-model="form.warehouseId" placeholder="请选择入库仓库" style="width: 100%" @change="loadCreateLocations">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商" required>
              <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库类型">
              <el-radio-group v-model="form.type">
                <el-radio-button label="采购入库" />
                <el-radio-button label="退货入库" />
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="选填，如到货批次说明" />
        </el-form-item>

        <div class="items-head">
          <span>入库明细</span>
          <el-button link type="primary" :icon="Plus" @click="addItem">添加明细</el-button>
        </div>
        <el-table :data="form.items" size="small" border class="items-table">
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <el-select v-model="row.skuId" placeholder="选择商品" filterable style="width: 100%" @change="onSkuChange(row)">
                <el-option v-for="sku in skus" :key="sku.id" :label="`${sku.skuCode} · ${sku.goodsName}`" :value="sku.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="入库库位" min-width="160">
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
          <el-table-column label="批次号" width="130">
            <template #default="{ row }">
              <el-input v-model="row.batchNo" placeholder="选填" />
            </template>
          </el-table-column>
          <el-table-column label="生产日期" width="150">
            <template #default="{ row }">
              <el-date-picker
                v-model="row.productionDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选填"
                style="width: 100%"
              />
            </template>
          </el-table-column>
          <el-table-column label="到期日期" width="150">
            <template #default="{ row }">
              <el-date-picker
                v-model="row.expireDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选填"
                style="width: 100%"
              />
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
        </div>
      </el-form>

      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitCreate">提交入库单</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-drawer v-model="detailVisible" title="入库单详情" size="640px">
      <div v-if="detail.order" class="detail">
        <div class="detail-head">
          <div>
            <div class="detail-no mono">{{ detail.order.orderNo }}</div>
            <div class="muted">{{ detail.order.type }} · {{ detail.supplierName }}</div>
          </div>
          <span class="tag" :class="statusClass(detail.order.status)">{{ detail.order.status }}</span>
        </div>

        <el-descriptions :column="2" border class="desc">
          <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
          <el-descriptions-item label="入库件数">{{ int(detail.order.totalQty) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ dateTime(detail.order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ dateTime(detail.order.finishedAt) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detail.order.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="section-title">入库明细</h4>
        <el-table :data="detail.items" size="default" border>
          <el-table-column prop="skuCode" label="SKU" width="105">
            <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
          </el-table-column>
          <el-table-column prop="goodsName" label="商品" min-width="130" show-overflow-tooltip />
          <el-table-column prop="locationCode" label="库位" width="95" />
          <el-table-column prop="batchNo" label="批次" width="105" />
          <el-table-column label="生产日期" width="105">
            <template #default="{ row }">{{ row.productionDate || '-' }}</template>
          </el-table-column>
          <el-table-column label="到期日期" width="105">
            <template #default="{ row }">{{ row.expireDate || '-' }}</template>
          </el-table-column>
          <el-table-column prop="qty" label="数量" width="75" align="right" />
        </el-table>

        <div v-if="detail.order.status === '待入库'" class="detail-actions">
          <el-button v-if="userStore.can('inbound:confirm')" type="success" @click="confirmOrder(detail.order, true)">确认入库</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Search } from '@element-plus/icons-vue'
import {
  getAllSkus, getInboundDetail, getInboundOrders, getLocations, getSuppliers, getWarehouses,
  createInbound, confirmInbound, cancelInbound
} from '@/api'
import { dateTime, int, statusClass } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const suppliers = ref([])
const skus = ref([])
const locations = ref([])
const query = reactive({ page: 1, size: 10, kw: '', status: '', type: '', warehouseId: userStore.scopeWarehouseId })

const createVisible = ref(false)
const warehouses = ref([])
const form = reactive({ warehouseId: null, supplierId: null, type: '采购入库', remark: '', items: [] })

const detailVisible = ref(false)
const detail = reactive({ order: null, supplierName: '', items: [] })

const load = async () => {
  loading.value = true
  try {
    const data = await getInboundOrders({ ...query, warehouseId: query.warehouseId || undefined })
    rows.value = data.records || []
    total.value = Number(data.total || 0)
  } finally {
    loading.value = false
  }
}

const reset = () => {
  query.kw = ''
  query.status = ''
  query.type = ''
  query.page = 1
  load()
}

const openCreate = async () => {
  form.warehouseId = query.warehouseId || null
  form.supplierId = suppliers.value[0]?.id || null
  form.type = '采购入库'
  form.remark = ''
  form.items = [emptyItem()]
  createVisible.value = true
  await loadCreateLocations()
}

const loadCreateLocations = async () => {
  if (!userStore.isAdmin) return
  locations.value = form.warehouseId ? await getLocations({ warehouseId: form.warehouseId }) : []
}

const emptyItem = () => ({ skuId: null, locationId: null, qty: 1, batchNo: '', productionDate: '', expireDate: '' })

const addItem = () => form.items.push(emptyItem())

const onSkuChange = (row) => {
  const sku = skus.value.find((s) => s.id === row.skuId)
  if (sku && !row.batchNo) {
    row.batchNo = 'B' + new Date().toISOString().slice(0, 10).replace(/-/g, '') + String(Math.floor(Math.random() * 90 + 10))
  }
}

const submitCreate = async () => {
  if (userStore.isAdmin && !form.warehouseId) return ElMessage.warning('请选择入库仓库')
  if (!form.supplierId) return ElMessage.warning('请选择供应商')
  if (!form.items.length) return ElMessage.warning('请添加入库明细')
  for (const item of form.items) {
    if (!item.skuId || !item.locationId || !item.qty) return ElMessage.warning('请完善明细中的商品、库位与数量')
    if (Number(item.qty) < 1) return ElMessage.warning('入库数量必须大于 0')
    if (item.productionDate && item.expireDate && item.expireDate < item.productionDate) {
      return ElMessage.warning('到期日不能早于生产日期')
    }
  }
  saving.value = true
  try {
    await createInbound({
      warehouseId: form.warehouseId || undefined,
      supplierId: form.supplierId,
      type: form.type,
      remark: form.remark,
      items: form.items.map((i) => ({
        skuId: i.skuId,
        locationId: i.locationId,
        qty: i.qty,
        batchNo: i.batchNo,
        productionDate: i.productionDate || null,
        expireDate: i.expireDate || null
      }))
    })
    ElMessage.success('入库单创建成功，等待确认入库')
    createVisible.value = false
    query.page = 1
    load()
  } finally {
    saving.value = false
  }
}

const openDetail = async (row) => {
  const data = await getInboundDetail(row.id)
  detail.order = data.order
  detail.supplierName = data.supplierName
  detail.items = data.items || []
  detailVisible.value = true
}

// 防止确认/取消等操作在请求未完成时被重复点击
const submitting = ref(false)

const confirmOrder = async (row, fromDetail = false) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(`确认入库单 ${row.orderNo} 已到货并上架？确认后将增加实时库存。`, '入库确认', {
      type: 'warning', confirmButtonText: '确认入库', cancelButtonText: '再想想'
    }).catch(() => Promise.reject())
    await confirmInbound(row.id)
    ElMessage.success('入库确认完成，库存已更新')
    if (fromDetail) detailVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const cancelOrder = async (row) => {
  if (submitting.value) return
  submitting.value = true
  try {
    await ElMessageBox.confirm(`确定取消入库单 ${row.orderNo} 吗？`, '取消入库单', {
      type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '返回'
    }).catch(() => Promise.reject())
    await cancelInbound(row.id)
    ElMessage.success('入库单已取消')
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  load()
  const [s, k, l] = await Promise.all([getSuppliers(), getAllSkus(), getLocations()])
  suppliers.value = s
  skus.value = k
  locations.value = l
  if (userStore.isAdmin) {
    warehouses.value = await getWarehouses()
    query.warehouseId = userStore.scopeWarehouseId
  }
})
</script>

<style scoped>
.type-pill {
  display: inline-block;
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

.items-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: var(--ink);
  margin: 6px 0 10px;
}

.items-table {
  border-radius: 10px;
  overflow: hidden;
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

.detail-head {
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

.desc {
  margin-bottom: 20px;
}

.section-title {
  margin: 0 0 10px;
  font-size: 14px;
}

.detail-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
