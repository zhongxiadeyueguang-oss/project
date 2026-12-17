<template>
  <div class="page dashboard">
    <div class="hero">
      <div>
        <h2 class="page-title">{{ greeting }}，{{ userStore.displayName }}</h2>
        <p class="page-desc">
          今天是 {{ today }}，{{ userStore.scopeName }}共 <b class="num">{{ int(overview.totalStock) }}</b> 件在库商品，
          有 <b class="num warn">{{ int(overview.lowStockRecords) }}</b> 条库存记录的可用库存低于安全库存（涉及 {{ overview.lowStockCount ?? 0 }} 个 SKU）。
        </p>
      </div>
      <div class="hero-actions">
        <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新数据</el-button>
        <el-button v-if="userStore.can('outbound:view')" type="primary" :icon="Upload" @click="router.push('/outbound')">去出库作业</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">今日入库单</div>
        <div class="value">{{ int(overview.todayInbound) }}<small>单</small></div>
        <div class="foot">
          <span :class="deltaClass(overview.todayInbound, overview.yestInbound)">
            {{ deltaText(overview.todayInbound, overview.yestInbound) }}
          </span>
          <span>较昨日</span>
        </div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #4f8dfd, #2f6fed)">
          <el-icon><Download /></el-icon>
        </div>
      </div>

      <div class="stat-card">
        <div class="label">今日出库单</div>
        <div class="value">{{ int(overview.todayOutbound) }}<small>单</small></div>
        <div class="foot">
          <span :class="deltaClass(overview.todayOutbound, overview.yestOutbound)">
            {{ deltaText(overview.todayOutbound, overview.yestOutbound) }}
          </span>
          <span>较昨日</span>
        </div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #31c48d, #0e9f6e)">
          <el-icon><Upload /></el-icon>
        </div>
      </div>

      <div class="stat-card">
        <div class="label">待处理出库</div>
        <div class="value">{{ int(overview.pendingOutbound) }}<small>单</small></div>
        <div class="foot">
          <span class="chip-soft">待拣波次 {{ overview.pendingWave ?? 0 }}</span>
        </div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #fdb022, #f79009)">
          <el-icon><Van /></el-icon>
        </div>
      </div>

      <div class="stat-card">
        <div class="label">库存预警</div>
        <div class="value">{{ int(overview.lowStockRecords) }}<small>条记录</small></div>
        <div class="foot">
          <span class="chip-danger">涉及 {{ overview.lowStockCount ?? 0 }} 个 SKU</span>
        </div>
        <div class="stat-icon" style="background: linear-gradient(140deg, #fd8a80, #f04438)">
          <el-icon><Warning /></el-icon>
        </div>
      </div>
    </div>

    <div class="chart-row">
      <div class="card">
        <div class="card-head">
          <div>
            <h3>近 7 日出入库趋势</h3>
            <span class="sub">按单据创建日期统计</span>
          </div>
          <div class="legend">
            <span><i style="background:#2f6fed"></i>入库单</span>
            <span><i style="background:#12b76a"></i>出库单</span>
          </div>
        </div>
        <div ref="lineRef" class="chart chart-line"></div>
      </div>

      <div class="card">
        <div class="card-head">
          <div>
            <h3>库存品类分布</h3>
            <span class="sub">按在库件数</span>
          </div>
        </div>
        <div ref="pieRef" class="chart chart-pie"></div>
      </div>
    </div>

    <div class="bottom-row" :class="{ single: !userStore.can('outbound:view') }">
      <div class="card">
        <div class="card-head">
          <div>
            <h3>库存预警</h3>
            <span class="sub">可用库存（实物 - 锁定）低于安全库存的记录</span>
          </div>
          <el-button link type="primary" @click="router.push('/inventory?warning=1')">查看全部</el-button>
        </div>
        <el-table :data="lowStock" size="large" height="300" empty-text="暂无预警记录">
          <el-table-column prop="skuCode" label="SKU" width="105">
            <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
          </el-table-column>
          <el-table-column prop="goodsName" label="商品" min-width="120" show-overflow-tooltip />
          <el-table-column label="库位" width="120">
            <template #default="{ row }">
              <span class="mono">{{ row.locationCode }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="userStore.isAdmin" prop="warehouseName" label="仓库" width="120" show-overflow-tooltip />
          <el-table-column label="当前库存" width="110" align="right">
            <template #default="{ row }">
              <span class="danger-text">{{ int(row.qty) }} {{ row.unit }}</span>
            </template>
          </el-table-column>
          <el-table-column label="安全库存" width="100" align="right">
            <template #default="{ row }">{{ int(row.safeStock) }}</template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="userStore.can('outbound:view')" class="card">
        <div class="card-head">
          <div>
            <h3>最新出库单</h3>
            <span class="sub">按创建时间倒序</span>
          </div>
          <el-button v-if="userStore.can('outbound:view')" link type="primary" @click="router.push('/outbound')">进入出库</el-button>
        </div>
        <el-table :data="recentOutbound" size="large" height="300" empty-text="暂无出库单">
          <el-table-column prop="orderNo" label="单号" width="165">
            <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
          </el-table-column>
          <el-table-column prop="customer" label="客户" min-width="120" show-overflow-tooltip />
          <el-table-column label="状态" width="95">
            <template #default="{ row }">
              <span class="tag" :class="statusClass(row.status)">{{ row.status }}</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="110" align="right">
            <template #default="{ row }">
              <span class="number">¥{{ money(row.amount) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { Refresh, Upload } from '@element-plus/icons-vue'
import { getOverview, getTrend } from '@/api'
import { useUserStore } from '@/store/user'
import { int, money, statusClass } from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const overview = ref({})
const lowStock = ref([])
const recentOutbound = ref([])
const lineRef = ref()
const pieRef = ref()
let lineChart = null
let pieChart = null

const today = dayjs().format('YYYY 年 MM 月 DD 日')
const greeting = computed(() => {
  const hour = dayjs().hour()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const deltaText = (todayValue, yestValue) => {
  const diff = Number(todayValue || 0) - Number(yestValue || 0)
  if (diff === 0) return '持平'
  return `${diff > 0 ? '+' : ''}${diff}`
}

const deltaClass = (todayValue, yestValue) => {
  const diff = Number(todayValue || 0) - Number(yestValue || 0)
  if (diff > 0) return 'delta up'
  if (diff < 0) return 'delta down'
  return 'delta flat'
}

const renderLine = (trend) => {
  if (!lineRef.value) return
  lineChart = lineChart || echarts.init(lineRef.value)
  lineChart.setOption({
    grid: { left: 40, right: 18, top: 30, bottom: 30 },
    tooltip: { trigger: 'axis', backgroundColor: '#1f2937', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 } },
    xAxis: {
      type: 'category',
      data: trend.days,
      axisLine: { lineStyle: { color: '#e8ecf3' } },
      axisTick: { show: false },
      axisLabel: { color: '#8a94a6', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#f1f4fa' } },
      axisLabel: { color: '#8a94a6', fontSize: 12 }
    },
    series: [
      {
        name: '入库单',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: trend.inbound,
        lineStyle: { width: 3, color: '#2f6fed' },
        itemStyle: { color: '#2f6fed' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(47,111,237,.26)' },
            { offset: 1, color: 'rgba(47,111,237,0)' }
          ])
        }
      },
      {
        name: '出库单',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: trend.outbound,
        lineStyle: { width: 3, color: '#12b76a' },
        itemStyle: { color: '#12b76a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(18,183,106,.22)' },
            { offset: 1, color: 'rgba(18,183,106,0)' }
          ])
        }
      }
    ]
  })
}

const renderPie = (categories) => {
  if (!pieRef.value) return
  pieChart = pieChart || echarts.init(pieRef.value)
  const palette = ['#2f6fed', '#12b76a', '#f79009', '#7c3aed', '#0ea5e9', '#94a3b8']
  pieChart.setOption({
    color: palette,
    tooltip: { trigger: 'item', backgroundColor: '#1f2937', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 } },
    legend: {
      orient: 'vertical',
      right: 4,
      top: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#475467', fontSize: 12 }
    },
    series: [
      {
        type: 'pie',
        radius: ['52%', '74%'],
        center: ['36%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
        label: { show: false },
        emphasis: { scale: true, scaleSize: 4 },
        data: categories.map((c) => ({ name: c.name, value: c.value }))
      }
    ]
  })
}

const loadAll = async () => {
  loading.value = true
  try {
    const params = { warehouseId: userStore.scopeWarehouseId || undefined }
    const [data, trend] = await Promise.all([getOverview(params), getTrend(params)])
    overview.value = data.overview || {}
    lowStock.value = data.lowStock || []
    recentOutbound.value = data.recentOutbound || []
    await nextTick()
    renderLine(trend)
    renderPie(data.categories || [])
  } finally {
    loading.value = false
  }
}

const onResize = () => {
  lineChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.num {
  color: var(--brand);
  font-size: 15px;
}

.num.warn {
  color: var(--danger);
}

.hero-actions {
  display: flex;
  gap: 10px;
}

.chip-soft {
  background: var(--brand-soft);
  color: var(--brand);
  border-radius: 6px;
  padding: 2px 8px;
}

.chip-danger {
  background: #feeceb;
  color: #d92d20;
  border-radius: 6px;
  padding: 2px 8px;
}

.delta {
  font-weight: 600;
}

.delta.up {
  color: var(--success);
}

.delta.down {
  color: var(--danger);
}

.delta.flat {
  color: var(--muted);
}

.chart-row {
  display: grid;
  grid-template-columns: minmax(0, 1.75fr) minmax(0, 1fr);
  gap: 16px;
  margin-top: 16px;
}

.chart {
  width: 100%;
}

.chart-line {
  height: 300px;
}

.chart-pie {
  height: 300px;
}

.legend {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--muted);
}

.legend i {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
}

.bottom-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.bottom-row.single {
  grid-template-columns: 1fr;
}

/* 同一行的卡片由 grid 控制间距，避免全局 .card + .card 的 margin-top 造成上下错位 */
.chart-row > .card,
.bottom-row > .card {
  margin-top: 0;
}

.danger-text {
  color: var(--danger);
  font-weight: 600;
}

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}

@media (max-width: 1180px) {
  .chart-row,
  .bottom-row {
    grid-template-columns: 1fr;
  }
}
</style>
