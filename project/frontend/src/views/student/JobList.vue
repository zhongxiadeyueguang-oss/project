<template>
  <div class="page">
    <section class="banner">
      <div class="banner-copy">
        <h2 class="banner-title">{{ greeting }}</h2>
        <p class="banner-sub">
          目前有 {{ stats.publishedCount }} 个已审核岗位正在招募，找一份适合你的校园工作吧
        </p>
      </div>
      <div class="banner-stats">
        <div class="banner-stat">
          <span class="stat-num">{{ stats.publishedCount }}</span>
          <span class="stat-label">在架岗位</span>
        </div>
        <span class="stat-divider"></span>
        <div class="banner-stat">
          <span class="stat-num">{{ stats.hiredCount }}</span>
          <span class="stat-label">累计录用</span>
        </div>
        <span class="stat-divider"></span>
        <div class="banner-stat">
          <span class="stat-num">{{ stats.studentCount }}</span>
          <span class="stat-label">在校学生</span>
        </div>
      </div>
    </section>

    <div class="layout">
      <aside class="side">
        <div class="card side-card">
          <div class="side-head">
            <span>岗位分类</span>
            <el-icon class="muted"><Folder /></el-icon>
          </div>
          <div class="category-list">
            <button v-for="item in categories" :key="item.name" class="category-item"
              :class="{ active: isCategoryActive(item.name) }" @click="selectCategory(item.name)">
              <span class="category-left">
                <el-icon><Folder /></el-icon>
                <span>{{ item.name }}</span>
              </span>
              <span class="category-count">{{ item.count }}</span>
            </button>
            <el-empty v-if="!categories.length && !loadingCategories" description="暂无分类" :image-size="60" />
          </div>
        </div>

        <div class="card side-card">
          <div class="side-head">
            <span>计薪方式</span>
          </div>
          <div class="salary-options">
            <button v-for="opt in salaryOptions" :key="opt.label" class="radio-item"
              :class="{ active: salaryType === opt.value }" @click="selectSalaryType(opt.value)">
              <span class="radio-dot"><span v-if="salaryType === opt.value" class="radio-dot-inner"></span></span>
              <span>{{ opt.label }}</span>
            </button>
          </div>
        </div>

        <div class="card side-card">
          <div class="side-head notice-head">
            <el-icon><Bell /></el-icon>
            <span>平台公告</span>
          </div>
          <div class="notice-list">
            <button v-for="notice in notices" :key="notice.id" class="notice-item" @click="router.push('/notices')">
              <span class="notice-title">{{ notice.title }}</span>
              <span class="notice-date">{{ noticeDate(notice.createdAt) }}</span>
            </button>
            <span v-if="!notices.length && !loadingNotices" class="muted notice-empty">暂无公告</span>
          </div>
        </div>
      </aside>

      <section class="main-col">
        <div class="card toolbar">
          <div class="toolbar-left">
            <el-input v-model="keyword" class="search-input" placeholder="搜索岗位关键词" clearable
              @keyup.enter="onSearch" @clear="onSearch">
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <span class="result-text">
              为你找到 <b>{{ total }}</b> 个岗位<span v-if="keyword">（关键词：{{ keyword }}）</span>
            </span>
          </div>
          <div class="sorts">
            <button v-for="opt in sortOptions" :key="opt.value" class="sort-item"
              :class="{ active: sort === opt.value }" @click="selectSort(opt.value)">
              {{ opt.label }}
            </button>
          </div>
        </div>

        <div class="job-list" v-loading="loading">
          <article v-for="(row, index) in jobs" :key="row.id" class="card job-card">
            <div class="job-head">
              <div class="job-head-left">
                <div :class="['job-icon', iconTone(index)]">
                  <el-icon><Suitcase /></el-icon>
                </div>
                <div class="job-info">
                  <div class="job-title-row">
                    <h3 class="job-title">{{ row.title }}</h3>
                    <span v-if="row.urgent" class="tag-soft tag-red urgent">急招</span>
                  </div>
                  <div class="job-dept">
                    <el-icon><OfficeBuilding /></el-icon>
                    <span>{{ row.employerName }} · {{ row.category }}</span>
                  </div>
                </div>
              </div>
              <div class="job-salary">
                <span class="salary-amount">￥{{ row.salaryAmount }}</span>
                <span class="salary-unit">/ {{ salaryUnit(row) }}</span>
              </div>
            </div>

            <div class="job-tags">
              <span class="tag-soft">{{ row.location }}</span>
              <span class="tag-soft">{{ row.workTime }}</span>
              <span class="tag-soft">招 {{ row.headcount }} 人</span>
              <span v-if="row.remaining !== undefined && row.remaining !== null"
                :class="['tag-soft', row.remaining > 0 ? 'tag-green' : 'tag-yellow']">
                {{ hiredText(row) }}
              </span>
            </div>

            <div class="job-desc">{{ row.description }}</div>

            <div class="job-foot">
              <span class="job-time">
                <el-icon><Clock /></el-icon>
                {{ publishText(row.createdAt) }}
              </span>
              <div class="job-actions">
                <el-button size="small" @click="router.push(`/jobs/${row.id}`)">查看详情</el-button>
                <el-button v-if="row.applied" size="small" disabled>已投递</el-button>
                <el-button v-else-if="row.remaining !== undefined && row.remaining !== null && row.remaining <= 0"
                  size="small" disabled>已招满</el-button>
                <el-button v-else type="primary" size="small" @click="router.push(`/apply/${row.id}`)">
                  立即申请
                </el-button>
              </div>
            </div>
          </article>

          <el-empty v-if="!loading && !jobs.length" description="没有找到符合条件的岗位，试试更换关键词或筛选条件" />
        </div>

        <div v-if="total > size" class="pagination">
          <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
            :current-page="page" :pager-count="5" @current-change="onPageChange" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, Clock, Folder, OfficeBuilding, Search, Suitcase } from '@element-plus/icons-vue'
import { jobApi, noticeApi } from '@/api'
import type { Job, Notice } from '@/types'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const stats = ref({ publishedCount: 0, hiredCount: 0, studentCount: 0 })
const categories = ref<{ name: string; count: number }[]>([])
const notices = ref<Notice[]>([])
const jobs = ref<Job[]>([])
const total = ref(0)
const page = ref(1)
const size = 6
const sort = ref('latest')
const keyword = ref('')
const selectedCategory = ref('')
const salaryType = ref('')

const loading = ref(false)
const loadingCategories = ref(false)
const loadingNotices = ref(false)

const salaryOptions = [
  { label: '不限', value: '' },
  { label: '时薪', value: 'HOURLY' },
  { label: '日薪', value: 'DAILY' },
  { label: '月薪', value: 'MONTHLY' }
]

const sortOptions = [
  { label: '最新发布', value: 'latest' },
  { label: '薪资最高', value: 'salary' },
  { label: '工时最少', value: 'hours' }
]

const greeting = computed(() => {
  const hour = new Date().getHours()
  const prefix = hour < 6 ? '凌晨好' : hour < 12 ? '上午好' : hour < 14 ? '中午好' : hour < 18 ? '下午好' : '晚上好'
  return `${prefix}，${store.user?.realName || '同学'}`
})

function isCategoryActive(name: string) {
  if (name === '全部' || name === '全部岗位') return selectedCategory.value === ''
  return selectedCategory.value === name
}

function salaryUnit(row: Job) {
  if (row.salaryUnit) return row.salaryUnit
  if (row.salaryType === 'DAILY') return '天'
  if (row.salaryType === 'MONTHLY') return '月'
  return '小时'
}

function hiredText(row: Job) {
  if (row.remaining === undefined || row.remaining === null) return ''
  if (row.remaining <= 0) return '已招满'
  const hired = Math.max((row.headcount || 0) - row.remaining, 0)
  return `已录用 ${hired}/${row.headcount}`
}

function iconTone(index: number) {
  const tones = ['tone-indigo', 'tone-green', 'tone-rose', 'tone-amber', 'tone-sky']
  return tones[index % tones.length]
}

function relativeTime(value?: string) {
  if (!value) return '—'
  const time = new Date(String(value).replace(' ', 'T')).getTime()
  if (Number.isNaN(time)) return String(value).slice(0, 10)
  const minutes = Math.floor((Date.now() - time) / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} 小时前`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days} 天前`
  return String(value).replace('T', ' ').slice(0, 10)
}

function publishText(value?: string) {
  return `发布于 ${relativeTime(value)}`
}

function noticeDate(value?: string) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(5, 10)
}

async function loadStats() {
  try {
    const data: any = await jobApi.stats()
    stats.value = {
      publishedCount: data?.publishedCount ?? 0,
      hiredCount: data?.hiredCount ?? 0,
      studentCount: data?.studentCount ?? 0
    }
  } catch {
    stats.value = { publishedCount: 0, hiredCount: 0, studentCount: 0 }
  }
}

async function loadCategories() {
  loadingCategories.value = true
  try {
    const data: any = await jobApi.categories()
    categories.value = Array.isArray(data) ? data : data?.list || []
  } catch {
    categories.value = []
  } finally {
    loadingCategories.value = false
  }
}

async function loadNotices() {
  loadingNotices.value = true
  try {
    const data: any = await noticeApi.list({ page: 1, size: 2 })
    const list: Notice[] = Array.isArray(data) ? data : data?.list || []
    notices.value = list.slice(0, 2)
  } catch {
    notices.value = []
  } finally {
    loadingNotices.value = false
  }
}

async function loadJobs() {
  loading.value = true
  try {
    const res: any = await jobApi.list({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      category: selectedCategory.value || undefined,
      salaryType: salaryType.value || undefined,
      sort: sort.value
    })
    jobs.value = res?.list || []
    total.value = res?.total || 0
  } catch {
    jobs.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function selectCategory(name: string) {
  selectedCategory.value = name === '全部' || name === '全部岗位' ? '' : name
  page.value = 1
  loadJobs()
}

function selectSalaryType(value: string) {
  salaryType.value = value
  page.value = 1
  loadJobs()
}

function selectSort(value: string) {
  sort.value = value
  page.value = 1
  loadJobs()
}

function onPageChange(value: number) {
  page.value = value
  loadJobs()
}

function onSearch() {
  const next = keyword.value.trim()
  keyword.value = next
  const current = ((route.query.keyword as string) || '').trim()
  if (next === current) {
    page.value = 1
    loadJobs()
    return
  }
  router.push({ path: '/jobs', query: next ? { keyword: next } : {} })
}

watch(
  () => route.query.keyword,
  (value) => {
    const next = ((value as string) || '').trim()
    keyword.value = next
    page.value = 1
    loadJobs()
  }
)

onMounted(() => {
  keyword.value = ((route.query.keyword as string) || '').trim()
  loadStats()
  loadCategories()
  loadNotices()
  loadJobs()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 32px;
  border-radius: 18px;
  background: #4f46e5;
  color: #fff;
  box-shadow: 0 12px 28px rgba(79, 70, 229, 0.22);
}

.banner-copy {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.banner-title {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #fff;
}

.banner-sub {
  margin: 0;
  font-size: 14px;
  color: #c7d2fe;
}

.banner-stats {
  display: flex;
  align-items: center;
  gap: 32px;
  flex-shrink: 0;
}

.banner-stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-num {
  font-size: 26px;
  font-weight: 800;
  line-height: 1.2;
  color: #fff;
}

.stat-label {
  font-size: 12px;
  color: #c7d2fe;
}

.stat-divider {
  width: 2px;
  height: 40px;
  background: rgba(255, 255, 255, 0.25);
}

.layout {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 88px;
}

.side-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.notice-head {
  justify-content: flex-start;
  gap: 8px;
  color: var(--primary);
}

.notice-head span {
  color: var(--text);
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 12px;
  border: none;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  font-size: 14px;
  color: #475569;
  text-align: left;
  transition: all 0.2s;
}

.category-item:hover {
  background: var(--bg);
  color: var(--primary);
}

.category-item.active {
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-weight: 600;
}

.category-item.active .category-count {
  color: var(--primary-brand);
}

.category-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.category-left .el-icon {
  color: var(--muted);
}

.category-item.active .category-left .el-icon {
  color: var(--primary);
}

.category-count {
  font-size: 12px;
  color: var(--muted);
}

.salary-options {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.radio-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: none;
  background: transparent;
  padding: 2px 0;
  font-size: 14px;
  color: #475569;
  cursor: pointer;
}

.radio-dot {
  width: 16px;
  height: 16px;
  border-radius: 999px;
  border: 1px solid #cbd5e1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.radio-item.active {
  color: #334155;
  font-weight: 600;
}

.radio-item.active .radio-dot {
  border-color: var(--primary);
}

.radio-dot-inner {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: var(--primary);
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.notice-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 0;
  border: none;
  background: transparent;
  cursor: pointer;
  text-align: left;
}

.notice-item:hover .notice-title {
  color: var(--primary);
}

.notice-title {
  flex: 1;
  min-width: 0;
  font-size: 13px;
  color: #334155;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.notice-date {
  font-size: 12px;
  color: var(--muted);
  flex-shrink: 0;
}

.notice-empty {
  font-size: 12px;
  padding: 8px 0;
}

.main-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 12px 20px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  min-width: 0;
}

.search-input {
  width: 220px;
}

.result-text {
  font-size: 14px;
  color: var(--text-sub);
}

.result-text b {
  color: var(--primary);
  font-weight: 700;
}

.sorts {
  display: flex;
  align-items: center;
  gap: 4px;
}

.sort-item {
  border: none;
  background: transparent;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-sub);
  cursor: pointer;
  transition: all 0.2s;
}

.sort-item:hover {
  color: var(--primary);
}

.sort-item.active {
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-weight: 600;
}

.job-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 240px;
}

.job-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  transition: box-shadow 0.2s, transform 0.2s;
}

.job-card:hover {
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.job-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.job-head-left {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  min-width: 0;
}

.job-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.job-icon .el-icon {
  font-size: 24px;
}

.tone-indigo {
  background: #eef2ff;
  color: #4f46e5;
}

.tone-green {
  background: #ecfdf5;
  color: #059669;
}

.tone-rose {
  background: #fef2f2;
  color: #f43f5e;
}

.tone-amber {
  background: #fffbeb;
  color: #d97706;
}

.tone-sky {
  background: #f0f9ff;
  color: #0284c7;
}

.job-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.job-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.job-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
}

.urgent {
  font-size: 11px;
  padding: 2px 8px;
}

.job-dept {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-sub);
}

.job-dept .el-icon {
  color: var(--muted);
  font-size: 14px;
}

.job-salary {
  display: flex;
  align-items: baseline;
  gap: 4px;
  flex-shrink: 0;
}

.salary-amount {
  font-size: 20px;
  font-weight: 800;
  color: var(--primary);
}

.salary-unit {
  font-size: 12px;
  color: var(--muted);
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.job-desc {
  padding: 12px 16px;
  border-radius: 10px;
  background: var(--bg);
  font-size: 13px;
  line-height: 20px;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.job-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.job-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}

.job-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  padding: 12px 0;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 200px minmax(0, 1fr);
  }

  .search-input {
    width: 180px;
  }
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .side {
    position: static;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .side > .side-card:last-child {
    grid-column: span 2;
  }
}

@media (max-width: 720px) {
  .banner {
    flex-direction: column;
    align-items: flex-start;
    padding: 24px;
  }

  .banner-stats {
    gap: 20px;
  }

  .side {
    grid-template-columns: minmax(0, 1fr);
  }

  .side > .side-card:last-child {
    grid-column: span 1;
  }

  .job-head {
    flex-direction: column;
  }

  .job-salary {
    align-self: flex-end;
  }
}
</style>
