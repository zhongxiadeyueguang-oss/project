<template>
  <div class="page">
    <header class="page-head">
      <div class="head-left">
        <h1 class="page-title">消息中心</h1>
        <span v-if="unreadCount > 0" class="unread-pill">{{ unreadCount }} 条未读</span>
      </div>
      <el-button
        link
        type="primary"
        :disabled="unreadCount === 0"
        :loading="markingAll"
        @click="readAll"
      >
        <el-icon style="margin-right: 4px"><Check /></el-icon>全部标为已读
      </el-button>
    </header>

    <div class="layout">
      <aside class="side">
        <el-input
          v-model="keyword"
          class="search"
          placeholder="搜索消息"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <div class="card cat-card">
          <div
            v-for="c in categories"
            :key="c.type"
            class="cat-item"
            :class="{ active: activeType === c.type }"
            @click="switchType(c.type)"
          >
            <div class="cat-left">
              <el-icon><component :is="c.icon" /></el-icon>
              <span>{{ c.label }}</span>
            </div>
            <span v-if="unreadOf(c.type) > 0" class="cat-count">{{ unreadOf(c.type) }}</span>
          </div>
        </div>
      </aside>

      <main class="main-col">
        <div class="list-card" v-loading="loading">
          <div class="list-head">
            <span class="section-title">{{ activeLabel }}</span>
            <span class="muted">共 {{ filtered.length }} 条消息</span>
          </div>

          <div v-if="filtered.length" class="msg-list">
            <div
              v-for="m in filtered"
              :key="m.id"
              class="msg-item"
              :class="{ unread: !m.readFlag }"
              @click="openDetail(m)"
            >
              <span v-if="!m.readFlag" class="dot" />
              <div class="msg-icon" :class="iconClass(m.type)">
                <el-icon><component :is="iconOf(m.type)" /></el-icon>
              </div>
              <div class="msg-body">
                <div class="msg-title-row">
                  <span class="msg-title" :class="{ read: m.readFlag }">{{ m.title }}</span>
                  <span class="msg-time">{{ relative(m.createdAt) }}</span>
                </div>
                <p class="msg-excerpt">{{ m.content }}</p>
                <div class="tag-row">
                  <span class="tag-soft" :class="tagClass(m.type)">{{ typeLabel(m.type) }}</span>
                </div>
              </div>
            </div>
          </div>

          <el-empty
            v-else-if="!loading"
            :description="keyword ? '没有匹配的消息，换个关键词试试' : '该分类下暂无消息'"
          />
        </div>
      </main>
    </div>

    <el-dialog v-model="detailVisible" width="600px" class="msg-dialog">
      <template #header>
        <div class="dialog-head">
          <div class="dialog-tags">
            <span class="tag-soft" :class="tagClass(current?.type || '')">
              {{ typeLabel(current?.type || '') }}
            </span>
            <span class="muted dialog-time">{{ relative(current?.createdAt) }}</span>
          </div>
          <h3 class="dialog-title">{{ current?.title }}</h3>
        </div>
      </template>

      <div v-loading="reading" class="dialog-body">
        <p class="dialog-content">{{ current?.content }}</p>
      </div>

      <template #footer>
        <el-button type="primary" @click="detailVisible = false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { Bell, Check, CircleCheck, Message, Money, Search, Tickets } from '@element-plus/icons-vue'
import { messageApi } from '@/api'
import type { Message as MsgItem } from '@/types'
import { useUserStore } from '@/store/user'

const store = useUserStore()

const categories = [
  { label: '全部消息', type: 'ALL', icon: Message },
  { label: '申请通知', type: 'APPLICATION', icon: Tickets },
  { label: '审核通知', type: 'AUDIT', icon: CircleCheck },
  { label: '薪资通知', type: 'SALARY', icon: Money },
  { label: '平台公告', type: 'SYSTEM', icon: Bell }
]

const messages = ref<MsgItem[]>([])
const unreadCount = ref(0)
const loading = ref(false)
const markingAll = ref(false)
const keyword = ref('')
const activeType = ref('ALL')

const detailVisible = ref(false)
const reading = ref(false)
const current = ref<MsgItem | null>(null)

const activeLabel = computed(
  () => categories.find((c) => c.type === activeType.value)?.label || '全部消息'
)

const filtered = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return messages.value.filter((m) => {
    if (activeType.value !== 'ALL' && m.type !== activeType.value) return false
    if (!kw) return true
    return `${m.title || ''} ${m.content || ''}`.toLowerCase().includes(kw)
  })
})

function unreadOf(type: string) {
  if (type === 'ALL') return unreadCount.value
  return messages.value.filter((m) => m.type === type && !m.readFlag).length
}

function typeLabel(type: string) {
  return (
    ({ APPLICATION: '申请通知', AUDIT: '审核通知', SALARY: '薪资通知', SYSTEM: '平台公告' } as any)[
      type
    ] || '系统消息'
  )
}

function tagClass(type: string) {
  return ({
    APPLICATION: 'tag-green',
    AUDIT: 'tag-soft',
    SALARY: 'tag-yellow',
    SYSTEM: 'tag-indigo'
  } as any)[type] || 'tag-soft'
}

function iconClass(type: string) {
  return ({
    APPLICATION: 'icon-application',
    AUDIT: 'icon-audit',
    SALARY: 'icon-salary',
    SYSTEM: 'icon-system'
  } as any)[type] || 'icon-audit'
}

function iconOf(type: string) {
  return (
    ({ APPLICATION: Tickets, AUDIT: CircleCheck, SALARY: Money, SYSTEM: Bell } as any)[type] ||
    Message
  )
}

function relative(value?: string) {
  if (!value) return '—'
  const d = dayjs(String(value).replace('T', ' ').replace(/-/g, '/'))
  if (!d.isValid()) return value
  const minutes = dayjs().diff(d, 'minute')
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} 小时前`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days} 天前`
  return d.format('YYYY-MM-DD')
}

function switchType(type: string) {
  activeType.value = type
}

async function load() {
  loading.value = true
  try {
    const res: any = await messageApi.list()
    messages.value = res?.list || []
    unreadCount.value =
      typeof res?.unreadCount === 'number'
        ? res.unreadCount
        : messages.value.filter((m) => !m.readFlag).length
    store.setUnread(unreadCount.value)
  } catch {
    messages.value = []
    unreadCount.value = 0
    store.setUnread(0)
  } finally {
    loading.value = false
  }
}

async function openDetail(m: MsgItem) {
  current.value = { ...m }
  detailVisible.value = true
  reading.value = true
  try {
    const res: any = await messageApi.read(m.id)
    if (res && typeof res === 'object' && (res.title || res.content)) {
      current.value = res
    }
    if (!m.readFlag) {
      m.readFlag = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      store.decreaseUnread()
    }
  } catch {
    // 已读状态更新失败时保留原状态，不影响详情查看
  } finally {
    reading.value = false
  }
}

async function readAll() {
  if (unreadCount.value === 0 || markingAll.value) return
  markingAll.value = true
  try {
    await messageApi.readAll()
    messages.value.forEach((m) => {
      m.readFlag = true
    })
    unreadCount.value = 0
    store.setUnread(0)
    ElMessage.success('已将全部消息标记为已读')
  } catch (e: any) {
    if (!e?.handled) ElMessage.error('操作失败，请稍后重试')
  } finally {
    markingAll.value = false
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
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.head-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-head h1 {
  margin: 0;
}

.unread-pill {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  background: #fee2e2;
  color: #dc2626;
  font-size: 11px;
  font-weight: 700;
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
  gap: 12px;
  position: sticky;
  top: 80px;
}

.search :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 2px 12px;
  box-shadow: none;
  border: 1px solid rgba(226, 232, 240, 0.7);
}

.search :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary) inset;
}

.cat-card {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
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
}

.cat-item.active {
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-weight: 600;
}

.cat-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cat-left .el-icon {
  font-size: 17px;
}

.cat-count {
  font-size: 12px;
  font-weight: 600;
  color: var(--primary);
}

.main-col {
  min-width: 0;
}

.list-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.7);
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  padding: 8px;
}

.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 12px 10px;
}

.list-head .muted {
  font-size: 12px;
}

.msg-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.msg-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.msg-item:hover {
  background: #f8fafc;
}

.msg-item.unread {
  background: var(--primary-soft);
}

.msg-item.unread:hover {
  background: #e0e7ff;
}

.dot {
  width: 9px;
  height: 9px;
  border-radius: 999px;
  background: var(--primary);
  margin-top: 16px;
  flex-shrink: 0;
}

.msg-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.icon-application {
  background: #dcfce7;
  color: var(--success);
}

.icon-audit {
  background: var(--chip);
  color: var(--text-sub);
}

.icon-salary {
  background: #fef9c3;
  color: var(--warning);
}

.icon-system {
  background: var(--primary-soft);
  color: var(--primary);
}

.msg-body {
  flex: 1;
  min-width: 0;
}

.msg-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.msg-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.msg-title.read {
  color: var(--text-sub);
  font-weight: 500;
}

.msg-time {
  font-size: 12px;
  color: var(--muted);
  flex-shrink: 0;
}

.msg-excerpt {
  margin: 5px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.msg-item.unread .msg-excerpt {
  color: var(--text-sub);
}

.msg-item:not(.unread) .msg-excerpt {
  color: var(--muted);
}

.tag-row {
  margin-top: 8px;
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

.dialog-time {
  font-size: 12px;
}

.dialog-title {
  margin: 0;
  font-size: 19px;
  font-weight: 700;
  color: var(--text);
}

.dialog-body {
  min-height: 100px;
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
    flex-direction: row;
    overflow-x: auto;
  }

  .cat-item {
    white-space: nowrap;
  }
}
</style>
