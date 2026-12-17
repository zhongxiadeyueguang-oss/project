<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h1 class="page-title">公告通知</h1>
        <p class="sub">平台重要通知、审核规则与运营公告</p>
      </div>
    </header>

    <div class="layout">
      <aside class="side">
        <div class="card cat-card">
          <div class="cat-head">公告分类</div>
          <div
            v-for="c in categories"
            :key="c.type"
            class="cat-item"
            :class="{ active: activeType === c.type }"
            @click="switchCategory(c.type)"
          >
            <span class="cat-label">{{ c.label }}</span>
            <el-icon class="cat-arrow"><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="card tip-card">
          <div class="tip-head">
            <el-icon><InfoFilled /></el-icon>
            <span>公告说明</span>
          </div>
          <p>平台公告与规则变更由勤工助学管理中心发布，重要内容会同步推送至消息中心，请留意查看。</p>
        </div>
      </aside>

      <main class="main-col" v-loading="loading">
        <div v-if="!loading && !notices.length" class="card empty-card">
          <el-empty description="暂无公告，请稍后再来看看" />
        </div>

        <template v-else>
          <div v-if="pinned" class="pinned">
            <div class="pinned-tags">
              <span class="pin-tag">最新</span>
              <span class="pin-tag">{{ typeLabel(pinned.type) }}</span>
            </div>
            <h2 class="pinned-title">{{ pinned.title }}</h2>
            <p class="pinned-sum">{{ summary(pinned.content) }}</p>
            <div class="pinned-foot">
              <span>{{ dateText(pinned.createdAt) }} · {{ pinned.publisherName || '勤工助学管理中心' }}</span>
              <el-button class="pinned-btn" size="small" @click="openDetail(pinned!)">查看详情</el-button>
            </div>
          </div>

          <div class="card list-card">
            <div class="list-head">
              <span class="section-title">公告列表</span>
              <span class="muted">共 {{ total }} 条公告</span>
            </div>

            <div v-if="listNotices.length" class="notice-list">
              <div
                v-for="n in listNotices"
                :key="n.id"
                class="notice-item"
                @click="openDetail(n)"
              >
                <div class="notice-icon" :class="iconClass(n.type)">
                  <el-icon><component :is="iconOf(n.type)" /></el-icon>
                </div>
                <div class="notice-main">
                  <div class="notice-title-row">
                    <span class="notice-title">{{ n.title }}</span>
                    <span class="tag-soft" :class="tagClass(n.type)">{{ typeLabel(n.type) }}</span>
                  </div>
                  <p class="notice-sum">{{ summary(n.content) }}</p>
                  <div class="notice-meta">
                    <span>{{ dateText(n.createdAt) }}</span>
                    <span class="divider">·</span>
                    <span>{{ n.publisherName || '勤工助学管理中心' }}</span>
                  </div>
                </div>
                <el-icon class="notice-arrow"><ArrowRight /></el-icon>
              </div>
            </div>

            <el-empty
              v-else-if="!loading"
              :image-size="70"
              description="该分类下暂无更多公告"
            />

            <div v-if="total > size" class="pager">
              <el-pagination
                v-model:current-page="page"
                :page-size="size"
                :total="total"
                background
                layout="prev, pager, next, jumper"
                @current-change="load"
              />
            </div>
          </div>
        </template>
      </main>
    </div>

    <el-dialog
      v-model="detailVisible"
      width="720px"
      :show-close="true"
      class="detail-dialog"
    >
      <template #header>
        <div class="dialog-head">
          <div class="dialog-tags">
            <span class="tag-soft" :class="tagClass(current?.type || '')">
              {{ typeLabel(current?.type || '') }}
            </span>
            <span class="muted dialog-date">{{ dateText(current?.createdAt) }}</span>
          </div>
          <h3 class="dialog-title">{{ current?.title }}</h3>
          <div class="dialog-meta">
            发布人：{{ current?.publisherName || '勤工助学管理中心' }}
          </div>
        </div>
      </template>

      <div v-loading="detailLoading" class="dialog-body">
        <p class="dialog-content">{{ current?.content }}</p>
      </div>

      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ArrowRight, Bell, InfoFilled } from '@element-plus/icons-vue'
import { noticeApi } from '@/api'
import type { Notice } from '@/types'

const categories = [
  { label: '全部公告', type: 'ALL' },
  { label: '平台公告', type: 'ANNOUNCEMENT' },
  { label: '系统通知', type: 'SYSTEM' }
]

const notices = ref<Notice[]>([])
const total = ref(0)
const page = ref(1)
const size = 12
const activeType = ref('ALL')
const loading = ref(false)

const detailVisible = ref(false)
const detailLoading = ref(false)
const current = ref<Notice | null>(null)

const pinned = computed(() =>
  page.value === 1 && activeType.value === 'ALL' && notices.value.length
    ? notices.value[0]
    : null
)

const listNotices = computed(() =>
  pinned.value ? notices.value.filter((n) => n.id !== pinned.value!.id) : notices.value
)

function typeLabel(type: string) {
  return type === 'SYSTEM' ? '系统通知' : '平台公告'
}

function tagClass(type: string) {
  return type === 'SYSTEM' ? 'tag-indigo' : 'tag-soft'
}

function iconClass(type: string) {
  return type === 'SYSTEM' ? 'notice-icon-indigo' : 'notice-icon-green'
}

function iconOf(type: string) {
  return type === 'SYSTEM' ? InfoFilled : Bell
}

function summary(text?: string) {
  if (!text) return '暂无摘要内容'
  const plain = text.replace(/\s+/g, ' ').trim()
  return plain.length > 90 ? plain.slice(0, 90) + '…' : plain
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

function switchCategory(type: string) {
  if (activeType.value === type) return
  activeType.value = type
  page.value = 1
  load()
}

async function load() {
  loading.value = true
  try {
    const params: any = { page: page.value, size }
    if (activeType.value !== 'ALL') params.type = activeType.value
    const res: any = await noticeApi.list(params)
    const list: Notice[] = res?.list || []
    notices.value =
      activeType.value === 'ALL' ? list : list.filter((n) => n.type === activeType.value)
    total.value = res?.total || 0
  } catch {
    notices.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function openDetail(notice: Notice) {
  current.value = notice
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res: any = await noticeApi.detail(notice.id)
    if (res) current.value = res
  } catch {
    // 详情加载失败时保留列表中的摘要信息
  } finally {
    detailLoading.value = false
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

.page-head h1 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.layout {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 80px;
}

.cat-card {
  padding: 12px;
}

.cat-head {
  font-size: 12px;
  font-weight: 600;
  color: var(--muted);
  padding: 8px 12px;
}

.cat-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-sub);
  font-size: 14px;
  transition: all 0.2s;
}

.cat-item:hover {
  background: var(--chip);
  color: var(--primary);
}

.cat-item.active {
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
}

.cat-arrow {
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.2s;
}

.cat-item.active .cat-arrow,
.cat-item:hover .cat-arrow {
  opacity: 1;
}

.tip-card {
  padding: 20px;
  background: var(--primary-soft);
  border-color: rgba(79, 70, 229, 0.12);
}

.tip-head {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--primary-brand);
  font-size: 15px;
  font-weight: 700;
}

.tip-card p {
  margin: 10px 0 0;
  font-size: 12px;
  line-height: 1.8;
  color: #6366f1;
}

.main-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.empty-card {
  padding: 20px;
}

.pinned {
  background: linear-gradient(135deg, #4f46e5 0%, #4338ca 100%);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: #fff;
}

.pinned-tags {
  display: flex;
  gap: 8px;
}

.pin-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.22);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
}

.pinned-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
}

.pinned-sum {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: #c7d2fe;
}

.pinned-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-top: 4px;
  font-size: 12px;
  color: #c7d2fe;
}

.pinned-btn {
  background: #fff;
  border-color: #fff;
  color: var(--primary);
  font-weight: 600;
}

.pinned-btn:hover {
  background: var(--primary-soft);
  border-color: var(--primary-soft);
  color: var(--primary-brand);
}

.list-card {
  padding: 20px;
}

.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.list-head .muted {
  font-size: 12px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 12px;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.notice-item:hover {
  background: #f8fafc;
}

.notice-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}

.notice-icon-indigo {
  background: var(--primary-soft);
  color: var(--primary);
}

.notice-icon-green {
  background: var(--success-soft);
  color: var(--success);
}

.notice-main {
  flex: 1;
  min-width: 0;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.notice-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
}

.notice-sum {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 12px;
  color: var(--muted);
}

.notice-arrow {
  color: #cbd5e1;
  font-size: 18px;
  align-self: center;
}

.pager {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.dialog-head {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dialog-tags {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dialog-date {
  font-size: 12px;
}

.dialog-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--text);
}

.dialog-meta {
  font-size: 12px;
  color: var(--muted);
}

.dialog-body {
  min-height: 120px;
}

.dialog-content {
  margin: 0;
  font-size: 14px;
  line-height: 1.9;
  color: var(--text-sub);
  white-space: pre-wrap;
  word-break: break-word;
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .side {
    position: static;
  }

  .cat-card {
    display: flex;
    gap: 4px;
    overflow-x: auto;
    align-items: center;
  }

  .cat-head {
    display: none;
  }

  .cat-item {
    white-space: nowrap;
  }

  .cat-arrow {
    display: none;
  }
}
</style>
