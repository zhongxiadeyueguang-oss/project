<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">库位可视化</h2>
        <p class="page-desc">按仓库与库区查看库位占用情况，快速定位空闲库位与高饱和库位。</p>
      </div>
      <div class="head-tools">
        <span class="wh-chip">
          <el-icon><OfficeBuilding /></el-icon>
          {{ userStore.scopeName }}
        </span>
        <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="overview card">
      <div class="ov-item">
        <span class="ov-label">库位总数</span>
        <b>{{ locations.length }}</b>
      </div>
      <div class="ov-item">
        <span class="ov-label">已占用</span>
        <b>{{ occupiedCount }}</b>
      </div>
      <div class="ov-item">
        <span class="ov-label">空闲库位</span>
        <b>{{ emptyCount }}</b>
      </div>
      <div class="ov-item grow">
        <div class="ov-util">
          <span class="ov-label">整体利用率</span>
          <span class="ov-value">{{ overallRate }}%</span>
        </div>
        <el-progress :percentage="overallRate" :stroke-width="9" :show-text="false" color="#2f6fed" />
      </div>
    </div>

    <div class="card">
      <div class="zone-bar">
        <el-radio-group v-model="zone" @change="filterZones">
          <el-radio-button label="">全部库区</el-radio-button>
          <el-radio-button v-for="z in zones" :key="z" :label="z">{{ z }} 区</el-radio-button>
        </el-radio-group>
        <div class="legend">
          <span><i class="dot free"></i>空闲</span>
          <span><i class="dot normal"></i>正常</span>
          <span><i class="dot busy"></i>偏满</span>
          <span><i class="dot full"></i>饱和</span>
        </div>
      </div>

      <div v-loading="loading" class="location-groups">
        <div v-for="g in renderGroups" :key="g.key" class="wh-group">
          <div v-if="showGroupHead" class="wh-group-head">
            <div class="wh-title">
              <el-icon><OfficeBuilding /></el-icon>
              {{ g.warehouseName }}
            </div>
            <div class="wh-meta">{{ groupMeta(g.locations) }}</div>
          </div>
          <div class="location-grid">
            <div
              v-for="loc in g.locations"
              :key="loc.id"
              class="loc-card"
              :class="rateClass(loc)"
              @click="openLocation(loc)"
            >
              <div class="loc-top">
                <span class="loc-code">{{ loc.code }}</span>
                <span class="loc-type" :class="'type-' + loc.type">{{ loc.type }}</span>
              </div>
              <div class="loc-util">
                <span>{{ int(loc.qty) }} / {{ int(loc.capacity) }}</span>
                <b>{{ rate(loc) }}%</b>
              </div>
              <el-progress
                :percentage="rate(loc)"
                :stroke-width="7"
                :show-text="false"
                :color="barColor(loc)"
              />
              <div class="loc-foot">
                <span>{{ loc.skuCount || 0 }} 种 SKU</span>
                <span>{{ zoneLabel(loc.zone) }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-if="!loading && !filteredLocations.length" class="empty-block">
          当前条件下暂无库位数据
        </div>
      </div>
    </div>

    <el-drawer v-model="drawerVisible" :title="`库位 ${current?.code || ''} 库存明细`" size="580px">
      <div v-if="current" class="drawer-sum">
        <div class="drawer-stat">
          <span>库位类型</span><b>{{ current.type }}</b>
        </div>
        <div class="drawer-stat">
          <span>占用</span><b>{{ int(current.qty) }} / {{ int(current.capacity) }}</b>
        </div>
        <div class="drawer-stat">
          <span>利用率</span><b>{{ rate(current) }}%</b>
        </div>
      </div>
      <el-table v-loading="stockLoading" :data="stockRows" size="default" border empty-text="该库位暂无库存">
        <el-table-column prop="skuCode" label="SKU" width="105">
          <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品" min-width="130" show-overflow-tooltip />
        <el-table-column prop="qty" label="在库" width="75" align="right" />
        <el-table-column prop="lockedQty" label="锁定" width="75" align="right" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span v-if="Number(row.qty) < Number(row.safeStock)" class="tag tag-warn">低库存</span>
            <span v-else class="tag tag-done">正常</span>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getLocationMap, getLocationStock } from '@/api'
import { int } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const scopeId = computed(() => userStore.scopeWarehouseId)
const locations = ref([])
const filteredLocations = ref([])
const zone = ref('')
const zones = ref([])

const drawerVisible = ref(false)
const current = ref(null)
const stockRows = ref([])
const stockLoading = ref(false)

const rate = (loc) => {
  if (!loc.capacity) return 0
  return Math.min(100, Math.round((Number(loc.qty || 0) / Number(loc.capacity)) * 100))
}

const rateClass = (loc) => {
  const r = rate(loc)
  if (r === 0) return 'is-free'
  if (r < 60) return 'is-normal'
  if (r < 85) return 'is-busy'
  return 'is-full'
}

const barColor = (loc) => {
  const r = rate(loc)
  if (r < 60) return '#12b76a'
  if (r < 85) return '#f79009'
  return '#f04438'
}

const zoneLabel = (z) => `${z} 区`
const occupiedCount = computed(() => locations.value.filter((l) => Number(l.qty) > 0).length)
const emptyCount = computed(() => locations.value.filter((l) => Number(l.qty) === 0).length)
const overallRate = computed(() => {
  const totalCap = locations.value.reduce((s, l) => s + Number(l.capacity || 0), 0)
  const totalQty = locations.value.reduce((s, l) => s + Number(l.qty || 0), 0)
  if (!totalCap) return 0
  return Math.min(100, Math.round((totalQty / totalCap) * 100))
})

const filterZones = () => {
  filteredLocations.value = zone.value
    ? locations.value.filter((l) => l.zone === zone.value)
    : locations.value
}

// 管理员在“全部仓库”下按仓库分组展示，选择具体仓库时保持单仓网格
const showGroupHead = computed(() => userStore.isAdmin && !scopeId.value)
const renderGroups = computed(() => {
  if (!showGroupHead.value) {
    return [{ key: 'single', warehouseName: userStore.scopeName, locations: filteredLocations.value }]
  }
  const map = new Map()
  for (const loc of filteredLocations.value) {
    const key = loc.warehouseId ?? 'unknown'
    if (!map.has(key)) {
      map.set(key, { key, warehouseName: loc.warehouseName || '未命名仓库', locations: [] })
    }
    map.get(key).locations.push(loc)
  }
  return [...map.values()]
})

const groupMeta = (locs) => {
  const cap = locs.reduce((s, l) => s + Number(l.capacity || 0), 0)
  const qty = locs.reduce((s, l) => s + Number(l.qty || 0), 0)
  const occupied = locs.filter((l) => Number(l.qty) > 0).length
  const rateValue = cap ? Math.min(100, Math.round((qty / cap) * 100)) : 0
  return `${locs.length} 个库位 · 已占用 ${occupied} · 利用率 ${rateValue}%`
}

const load = async () => {
  loading.value = true
  try {
    locations.value = await getLocationMap({ warehouseId: scopeId.value || undefined })
    zones.value = [...new Set(locations.value.map((l) => l.zone))].sort()
    if (zone.value && !zones.value.includes(zone.value)) zone.value = ''
    filterZones()
  } finally {
    loading.value = false
  }
}

const openLocation = async (loc) => {
  current.value = loc
  drawerVisible.value = true
  stockLoading.value = true
  try {
    stockRows.value = await getLocationStock(loc.id)
  } finally {
    stockLoading.value = false
  }
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.head-tools {
  display: flex;
  gap: 10px;
  align-items: center;
}

.wh-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 999px;
  background: #eef3ff;
  color: var(--primary);
  font-size: 13px;
  font-weight: 600;
}

.overview {
  display: flex;
  gap: 36px;
  align-items: center;
  margin-bottom: 16px;
}

.ov-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.ov-item.grow {
  flex: 1;
  min-width: 220px;
}

.ov-label {
  color: var(--muted);
  font-size: 12.5px;
}

.ov-item b {
  font-size: 24px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.ov-util {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.ov-value {
  color: var(--brand);
  font-weight: 650;
  font-size: 14px;
}

.zone-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.legend {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--muted);
  align-items: center;
}

.dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
}

.dot.free {
  background: #cbd5e1;
}

.dot.normal {
  background: #12b76a;
}

.dot.busy {
  background: #f79009;
}

.dot.full {
  background: #f04438;
}

.location-groups {
  min-height: 120px;
}

.wh-group-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin: 20px 0 12px;
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--line);
}

.wh-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
}

.wh-title .el-icon {
  color: var(--primary);
}

.wh-meta {
  font-size: 12.5px;
  color: var(--muted);
  font-variant-numeric: tabular-nums;
}

.location-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(196px, 1fr));
  gap: 14px;
  min-height: 120px;
}

.loc-card {
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 14px 15px;
  background: #fff;
  cursor: pointer;
  transition: transform .18s ease, box-shadow .18s ease, border-color .18s ease;
  position: relative;
  overflow: hidden;
}

.loc-card::before {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
}

.loc-card.is-free::before {
  background: #cbd5e1;
}

.loc-card.is-normal::before {
  background: #12b76a;
}

.loc-card.is-busy::before {
  background: #f79009;
}

.loc-card.is-full::before {
  background: #f04438;
}

.loc-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: #c9d8f8;
}

.loc-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.loc-code {
  font-family: "JetBrains Mono", Consolas, monospace;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: .3px;
}

.loc-type {
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 5px;
  background: #f1f4fa;
  color: #5b6b82;
}

.type-拣货区 {
  background: #eaf1ff;
  color: #2f6fed;
}

.type-暂存区 {
  background: #fff5e6;
  color: #cf7a00;
}

.loc-util {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 6px;
}

.loc-util b {
  color: var(--ink);
  font-size: 13px;
}

.loc-foot {
  display: flex;
  justify-content: space-between;
  margin-top: 9px;
  font-size: 11.5px;
  color: var(--muted);
}

.drawer-sum {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.drawer-stat {
  flex: 1;
  background: #f8fafc;
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.drawer-stat span {
  color: var(--muted);
  font-size: 12px;
}

.drawer-stat b {
  font-size: 16px;
}

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}
</style>
