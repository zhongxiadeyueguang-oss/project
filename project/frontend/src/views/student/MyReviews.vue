<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">我的评价</h2>
        <p class="sub">查看你发出与收到的评价，围绕真实录用关系沉淀</p>
      </div>

      <div class="score-card">
        <div class="score-value">{{ avgText }}</div>
        <div class="score-stars">
          <el-rate
            :model-value="avgValue"
            disabled
            allow-half
            :colors="starColors"
            void-color="#e2e8f0"
            disabled-void-color="#e2e8f0"
          />
          <span class="score-label">他人对我的评分</span>
        </div>
        <div class="score-divider"></div>
        <div class="score-side">
          <div class="score-side-label">收到的评价</div>
          <div class="score-side-note">来自 {{ received.length }} 次真实评价</div>
        </div>
      </div>
    </div>

    <section class="card block" v-loading="pendingLoading">
      <div class="block-head">
        <span class="bar"></span>
        <span class="section-title">待评价</span>
        <span v-if="pendingItems.length" class="tag-soft tag-yellow">
          {{ pendingItems.length }} 条待处理
        </span>
      </div>

      <div v-if="pendingItems.length" class="pending-list">
        <div v-for="item in pendingItems" :key="item.key" class="pending-item">
          <div class="pending-meta">
            <div class="pending-job">{{ item.row.jobTitle || '岗位' }}</div>
            <div class="pending-sub">
              对方：{{ targetOf(item.row) }}
              <span v-if="item.row.createdAt" class="muted"> · {{ dateText(item.row.createdAt) }}</span>
            </div>
          </div>

          <div class="pending-form">
            <div class="rate-line">
              <el-rate v-model="item.rating" :colors="starColors" />
              <span class="rate-note">{{ rateText(item.rating) }}</span>
            </div>
            <el-input
              v-model="item.content"
              type="textarea"
              :rows="2"
              maxlength="200"
              show-word-limit
              placeholder="补充你的工作体验（选填）"
            />
            <div class="pending-actions">
              <el-button
                type="primary"
                size="small"
                :loading="submittingKey === item.key"
                @click="submit(item)"
              >
                提交评价
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <el-empty
        v-else-if="!pendingLoading"
        description="暂无待评价记录，工作结束或学生辞职后可评价"
        :image-size="80"
      />
    </section>

    <div class="card tabs-card">
      <div class="tabs">
        <button
          class="tab"
          :class="{ active: activeTab === 'received' }"
          @click="activeTab = 'received'"
        >
          我收到的评价 ({{ received.length }})
        </button>
        <button
          class="tab"
          :class="{ active: activeTab === 'sent' }"
          @click="activeTab = 'sent'"
        >
          我发出的评价 ({{ sent.length }})
        </button>
      </div>
    </div>

    <div class="review-list" v-loading="mineLoading">
      <template v-if="currentList.length">
        <article v-for="row in currentList" :key="row.id" class="card review-item">
          <div class="review-head">
            <div class="review-who">
              <div class="review-avatar">{{ avatarOf(row) }}</div>
              <div class="review-info">
                <div class="review-name">
                  {{ displayName(row) }}
                  <span :class="['tag-soft', roleTagClass(row.reviewerRole)]">{{ roleText(row.reviewerRole) }}</span>
                </div>
                <div class="review-job">
                  <template v-if="activeTab === 'sent'">
                    对「{{ row.jobTitle || '岗位' }}」岗位的评价
                  </template>
                  <template v-else>
                    「{{ row.jobTitle || '岗位' }}」岗位 · 来自{{ roleText(row.reviewerRole) }}的评价
                  </template>
                </div>
              </div>
            </div>

            <div class="review-meta">
              <el-rate
                :model-value="row.rating"
                disabled
                :colors="starColors"
                void-color="#e2e8f0"
                disabled-void-color="#e2e8f0"
              />
              <span class="review-date">{{ dateText(row.createdAt) }}</span>
            </div>
          </div>

          <div class="review-content">
            {{ row.content || '对方未填写评价内容' }}
          </div>
        </article>
      </template>

      <div v-else-if="!mineLoading" class="card empty-card">
        <el-empty
          :description="activeTab === 'received' ? '还没有收到评价' : '你还没有发出过评价'"
          :image-size="88"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { reviewApi } from '@/api'
import type { Review } from '@/types'
import { useUserStore } from '@/store/user'

interface PendingItem {
  key: string
  applicationId: number
  row: any
  rating: number
  content: string
}

const store = useUserStore()

const pendingItems = ref<PendingItem[]>([])
const sent = ref<Review[]>([])
const received = ref<Review[]>([])
const activeTab = ref<'received' | 'sent'>('received')

const pendingLoading = ref(false)
const mineLoading = ref(false)
const submittingKey = ref<string | null>(null)

const starColors: [string, string, string] = ['#fbbf24', '#f59e0b', '#d97706']
const rateTexts = ['很差', '一般', '满意', '不错', '非常满意']

const avgValue = computed(() => {
  if (!received.value.length) return 0
  const total = received.value.reduce((sum, item) => sum + (Number(item.rating) || 0), 0)
  return total / received.value.length
})

const avgText = computed(() => (received.value.length ? avgValue.value.toFixed(1) : '—'))

const currentList = computed(() => (activeTab.value === 'sent' ? sent.value : received.value))

function keyOf(row: any) {
  return String(row?.applicationId ?? row?.id ?? '')
}

function targetOf(row: any) {
  return row?.employerName || row?.studentName || row?.targetName || '对方'
}

function rateText(rating: number) {
  return rateTexts[Math.max(0, Math.min(4, rating - 1))] || '未评分'
}

function roleText(role?: string) {
  if (role === 'EMPLOYER') return '岗位负责人'
  if (role === 'STUDENT') return '学生'
  return '用户'
}

function roleTagClass(role?: string) {
  return role === 'EMPLOYER' ? 'tag-indigo' : 'tag-green'
}

function displayName(row: any) {
  if (activeTab.value === 'received') {
    return row.fromName || row.fromUserName || (row.reviewerRole === 'EMPLOYER' ? '用工单位' : '同学')
  }
  return row.targetName || '对方'
}

function avatarOf(row: any) {
  if (activeTab.value === 'received') {
    return roleText(row.reviewerRole).slice(0, 1)
  }
  return (row.targetName || '评').slice(0, 1)
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function loadPending() {
  pendingLoading.value = true
  try {
    const data: any = await reviewApi.pending()
    const list: any[] = Array.isArray(data) ? data : data?.list || []
    pendingItems.value = list.map((row) => ({
      key: keyOf(row),
      applicationId: Number(row?.applicationId ?? row?.id),
      row,
      rating: 5,
      content: ''
    }))
  } catch (e: any) {
    pendingItems.value = []
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '待评价记录加载失败')
  } finally {
    pendingLoading.value = false
  }
}

async function loadMine() {
  mineLoading.value = true
  try {
    const data: any = await reviewApi.mine()
    const rawSent = data?.sent ?? data?.sentReviews ?? data?.sentList
    const rawReceived = data?.received ?? data?.receivedReviews ?? data?.receivedList
    sent.value = Array.isArray(rawSent) ? rawSent : []
    received.value = Array.isArray(rawReceived) ? rawReceived : []

    if (!sent.value.length && !received.value.length) {
      const list: any[] = Array.isArray(data) ? data : data?.list || []
      if (list.length) {
        const myId = store.user?.id
        if (myId) {
          sent.value = list.filter((item) => item.reviewerId === myId)
          received.value = list.filter((item) => item.reviewerId !== myId)
        } else {
          received.value = list
        }
      }
    }
  } catch (e: any) {
    sent.value = []
    received.value = []
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '评价记录加载失败')
  } finally {
    mineLoading.value = false
  }
}

async function submit(item: PendingItem) {
  if (!item.rating) {
    ElMessage.warning('请先选择评分')
    return
  }

  submittingKey.value = item.key
  try {
    await reviewApi.create({
      applicationId: item.applicationId,
      rating: item.rating,
      content: item.content.trim()
    })
    ElMessage.success('评价提交成功')
    await Promise.all([loadPending(), loadMine()])
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || '评价提交失败，请稍后重试')
  } finally {
    submittingKey.value = null
  }
}

onMounted(() => {
  loadPending()
  loadMine()
})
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

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.score-card {
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.7);
  border-radius: var(--radius-card);
  padding: 12px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;
}

.score-value {
  font-size: 30px;
  font-weight: 800;
  color: var(--primary);
  line-height: 1.1;
}

.score-stars {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.score-label {
  font-size: 12px;
  color: var(--muted);
}

.score-divider {
  width: 1px;
  height: 44px;
  background: var(--border);
}

.score-side {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.score-side-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.score-side-note {
  font-size: 12px;
  color: var(--muted);
}

.block {
  padding: 24px;
}

.block-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
}

.pending-list {
  display: flex;
  flex-direction: column;
}

.pending-item {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: 24px;
  padding: 18px 0;
  border-bottom: 1px dashed var(--border);
}

.pending-item:last-child {
  border-bottom: none;
  padding-bottom: 4px;
}

.pending-item:first-child {
  padding-top: 16px;
}

.pending-job {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  line-height: 1.5;
}

.pending-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-sub);
}

.pending-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.rate-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rate-note {
  font-size: 13px;
  font-weight: 600;
  color: var(--warning);
}

.pending-form :deep(.el-textarea__inner) {
  border-radius: 10px;
  padding: 8px 12px;
  line-height: 1.7;
}

.pending-actions {
  display: flex;
  justify-content: flex-end;
}

.tabs-card {
  padding: 10px 16px;
}

.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.tab {
  border: none;
  background: transparent;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-sub);
  cursor: pointer;
  transition: all 0.2s;
}

.tab:hover {
  color: var(--primary);
}

.tab.active {
  background: var(--primary-soft);
  color: var(--primary-brand);
  font-weight: 600;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 120px;
}

.review-item {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.review-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.review-who {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.review-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 18px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.review-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.review-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.review-job {
  font-size: 12px;
  color: var(--muted);
}

.review-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}

.review-date {
  font-size: 12px;
  color: var(--muted);
}

.review-content {
  padding: 12px 16px;
  border-radius: 10px;
  background: var(--bg);
  font-size: 13px;
  line-height: 1.8;
  color: #475569;
  white-space: pre-line;
}

.empty-card {
  padding: 32px;
}

@media (max-width: 960px) {
  .page-head {
    flex-direction: column;
  }

  .score-card {
    align-self: stretch;
    justify-content: space-between;
  }

  .pending-item {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}

@media (max-width: 620px) {
  .review-head {
    flex-direction: column;
  }

  .review-meta {
    align-items: flex-start;
    padding-left: 60px;
  }
}
</style>
