<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">库存查询</h2>
        <p class="page-desc">实时库存、锁定库存与批次追溯，按仓库 + SKU 识别可用库存低于安全库存的记录。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">在库总量</div>
        <div class="value">{{ int(summary.totalStock) }}<small>件</small></div>
        <div class="foot">覆盖 {{ summary.skuCount ?? 0 }} 个 SKU</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #4f8dfd, #2f6fed)">
          <el-icon><Box /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">锁定库存</div>
        <div class="value">{{ int(summary.totalLocked) }}<small>件</small></div>
        <div class="foot">出库单已占用</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #fdb022, #f79009)">
          <el-icon><Lock /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">库存预警</div>
        <div class="value danger">{{ int(warningTotal) }}<small>条记录</small></div>
        <div class="foot">涉及 {{ warningSku }} 个 SKU，可用库存低于安全库存</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #fd8a80, #f04438)">
          <el-icon><Warning /></el-icon>
        </div>
      </div>
      <div class="stat-card">
        <div class="label">覆盖库位</div>
        <div class="value">{{ summary.locationCount ?? 0 }}<small>个库位</small></div>
        <div class="foot">共 {{ summary.recordCount ?? 0 }} 条库存记录</div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #31c48d, #0e9f6e)">
          <el-icon><Grid /></el-icon>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="biz-tabs" style="margin-top: 16px">
      <el-tab-pane label="库存明细" name="stock">
        <div class="card">
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="搜索 SKU / 商品名称" clearable :prefix-icon="Search" @keyup.enter="search" />
        <el-select v-if="userStore.isAdmin" v-model="query.warehouseId" placeholder="全部仓库" clearable @change="loadAll">
          <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
        </el-select>
        <el-select v-model="query.category" placeholder="全部品类" clearable @change="search">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-checkbox v-model="query.warning" label="仅看预警" @change="search" />
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <span class="muted">共 {{ total }} 条库存记录</span>
      </div>

      <el-table v-loading="loading" :data="rows" size="large">
        <el-table-column prop="skuCode" label="SKU" width="110">
          <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="category" label="品类" width="110">
          <template #default="{ row }"><span class="cat-pill">{{ row.category }}</span></template>
        </el-table-column>
        <el-table-column prop="spec" label="规格" min-width="120" show-overflow-tooltip />
        <el-table-column label="库位" width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono">{{ row.locationCode }}</span>
            <span class="muted"> · {{ row.zone }} 区</span>
          </template>
        </el-table-column>
        <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="130" show-overflow-tooltip />
        <el-table-column label="在库" width="95" align="right">
          <template #default="{ row }">
            <span :class="row.warningFlag ? 'danger-text' : 'number'">
              {{ int(row.qty) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="锁定" width="80" align="right">
          <template #default="{ row }"><span class="muted number">{{ int(row.lockedQty) }}</span></template>
        </el-table-column>
        <el-table-column label="可用" width="80" align="right">
          <template #default="{ row }">
            <span class="number">{{ int(Number(row.qty) - Number(row.lockedQty)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="安全库存" width="95" align="right">
          <template #default="{ row }"><span class="muted">{{ int(row.safeStock) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <span v-if="row.warningFlag" class="tag tag-warn">低库存</span>
            <span v-else class="tag tag-done">正常</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openBatches(row)">批次</el-button>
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
      </el-tab-pane>

      <el-tab-pane label="库存流水" name="flows">
        <div class="card">
          <div class="toolbar">
            <el-input v-model="flowQuery.kw" placeholder="搜索 SKU / 商品 / 业务单号" clearable :prefix-icon="Search" @keyup.enter="searchFlows" />
            <el-select v-model="flowQuery.bizType" placeholder="变动类型" clearable @change="searchFlows">
              <el-option label="入库" value="入库" />
              <el-option label="出库" value="出库" />
              <el-option label="盘点调整" value="盘点调整" />
            </el-select>
            <el-date-picker
              v-model="flowRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 340px"
              @change="searchFlows"
            />
            <el-button type="primary" plain @click="searchFlows">查询</el-button>
            <span class="spacer"></span>
            <span class="muted">共 {{ flowTotal }} 条流水</span>
          </div>

          <el-table v-loading="flowLoading" :data="flows" size="large">
            <el-table-column label="时间" width="155">
              <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
            </el-table-column>
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                <span class="tag" :class="flowTagClass(row.bizType)">{{ row.bizType }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="bizNo" label="业务单号" min-width="165">
              <template #default="{ row }"><span class="mono">{{ row.bizNo || '-' }}</span></template>
            </el-table-column>
            <el-table-column prop="skuCode" label="SKU" width="105">
              <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
            </el-table-column>
            <el-table-column prop="goodsName" label="商品" min-width="130" show-overflow-tooltip />
            <el-table-column label="库位" width="100">
              <template #default="{ row }"><span class="mono">{{ row.locationCode }}</span></template>
            </el-table-column>
            <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="120" show-overflow-tooltip />
            <el-table-column label="变动" width="90" align="right">
              <template #default="{ row }">
                <span :class="Number(row.changeQty) >= 0 ? 'diff-plus' : 'diff-minus'">
                  {{ Number(row.changeQty) > 0 ? '+' : '' }}{{ row.changeQty }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="变动前 → 变动后" width="150" align="right">
              <template #default="{ row }">
                <span class="muted number">{{ int(row.beforeQty) }} → {{ int(row.afterQty) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="batchNo" label="批次" width="140">
              <template #default="{ row }"><span class="mono">{{ row.batchNo || '-' }}</span></template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          </el-table>

          <el-pagination
            v-model:current-page="flowQuery.page"
            v-model:page-size="flowQuery.size"
            :total="flowTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadFlows"
            @current-change="loadFlows"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-drawer v-model="batchVisible" title="批次库存" size="560px">
      <div v-if="batchSku" class="batch-head">
        <div class="detail-no">{{ batchSku.goodsName }}</div>
        <div class="muted">
          <span class="mono">{{ batchSku.skuCode }}</span> · 库位 {{ batchSku.locationCode }} · 在库 {{ int(batchSku.qty) }}
        </div>
      </div>
      <el-table :data="batches" size="default" border empty-text="该库位暂无批次记录">
        <el-table-column prop="batchNo" label="批次号" min-width="130">
          <template #default="{ row }"><span class="mono">{{ row.batchNo }}</span></template>
        </el-table-column>
        <el-table-column prop="productionDate" label="生产日期" width="110" />
        <el-table-column prop="expireDate" label="到期日期" width="110" />
        <el-table-column prop="qty" label="数量" width="80" align="right" />
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getBatches, getCategories, getInventory, getInventoryFlows, getInventorySummary, getWarehouses, getWarningCount } from '@/api'
import { dateTime, int } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const route = useRoute()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const summary = ref({})
const warningTotal = ref(0)
const warningSku = ref(0)
const warehouses = ref([])
const categories = ref([])
const query = reactive({ page: 1, size: 10, kw: '', category: '', warning: false, warehouseId: userStore.scopeWarehouseId })

const batchVisible = ref(false)
const batchSku = ref(null)
const batches = ref([])

const activeTab = ref('stock')
const flows = ref([])
const flowTotal = ref(0)
const flowLoading = ref(false)
const flowRange = ref([])
const flowQuery = reactive({ page: 1, size: 10, kw: '', bizType: '' })

const flowTagClass = (type) => (type === '入库' ? 'tag-done' : type === '出库' ? 'tag-warn' : 'tag-info')

const loadFlows = async () => {
  flowLoading.value = true
  try {
    const data = await getInventoryFlows({
      ...flowQuery,
      warehouseId: query.warehouseId || undefined,
      start: flowRange.value?.[0] || undefined,
      end: flowRange.value?.[1] || undefined
    })
    flows.value = data.records || []
    flowTotal.value = Number(data.total || 0)
  } finally {
    flowLoading.value = false
  }
}

const searchFlows = () => {
  flowQuery.page = 1
  loadFlows()
}

const load = async () => {
  loading.value = true
  try {
    const data = await getInventory({ ...query, warehouseId: query.warehouseId || undefined })
    rows.value = data.records || []
    total.value = Number(data.total || 0)
  } finally {
    loading.value = false
  }
}

const loadAll = async () => {
  const params = { warehouseId: query.warehouseId || undefined }
  const [sum, warningPage, warningSkuCount] = await Promise.all([
    getInventorySummary(params),
    getInventory({ page: 1, size: 1, warning: true, ...params }),
    getWarningCount(params)
  ])
  summary.value = sum || {}
  warningTotal.value = Number(warningPage.total || 0)
  warningSku.value = Number(warningSkuCount || 0)
  load()
}

const search = () => {
  query.page = 1
  load()
}

const reset = () => {
  query.kw = ''
  query.category = ''
  query.warning = false
  query.page = 1
  loadAll()
}

const openBatches = async (row) => {
  batchSku.value = row
  batches.value = await getBatches({ skuId: row.skuId, locationId: row.locationId })
  batchVisible.value = true
}

onMounted(async () => {
  if (route.query.warning === '1') query.warning = true
  loadAll()
  loadFlows()
  categories.value = await getCategories()
  if (userStore.isAdmin) warehouses.value = await getWarehouses()
})
</script>

<style scoped>
.danger {
  color: var(--danger);
}

.danger-text {
  color: var(--danger);
  font-weight: 600;
}

.cat-pill {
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

.batch-head {
  padding: 4px 0 16px;
}

.detail-no {
  font-size: 16px;
  font-weight: 650;
  margin-bottom: 6px;
}

.diff-plus {
  color: var(--success);
  font-weight: 600;
}

.diff-minus {
  color: var(--danger);
  font-weight: 600;
}
</style>
