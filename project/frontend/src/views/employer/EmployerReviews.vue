<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">评价管理</h2>
        <p class="sub">为在聘学生的工作表现打分，沉淀真实可信的用工评价</p>
      </div>
      <el-button :icon="Refresh" @click="reloadAll">刷新数据</el-button>
    </header>

    <section class="stat-grid">
      <div class="card stat-card">
        <div class="stat-label">平均评分</div>
        <div class="stat-score">
          <span class="score-value">{{ avgText }}</span>
          <el-rate
            :model-value="avgValue"
            disabled
            allow-half
            :colors="starColors"
            void-color="#e2e8f0"
            disabled-void-color="#e2e8f0"
          />
        </div>
        <div class="stat-foot">来自 {{ received.length }} 条学生评价</div>
      </div>
      <div class="card stat-card">
        <div class="stat-label">评价数量</div>
        <div class="stat-value">{{ received.length }}<small>条</small></div>
        <div class="stat-foot">学生对本单位的累计评价</div>
      </div>
      <div class="card stat-card">
        <div class="stat-label">好评率</div>
        <div class="stat-value success">{{ positiveRate }}</div>
        <div class="stat-foot">4 星及以上评价占比</div>
      </div>
    </section>

    <section class="card block" v-loading="pendingLoading">
      <div class="block-head">
        <span class="bar"></span>
        <h3 class="section-title">待评价学生</h3>
        <span v-if="pending.length" class="tag-soft tag-yellow">{{ pending.length }} 位待评价</span>
      </div>

      <div v-if="pending.length" class="pending-grid">
        <article v-for="(item, index) in pending" :key="keyOf(item, index)" class="pending-item">
          <div class="student-row">
            <span class="avatar">{{ nameOf(item).slice(0, 1) }}</span>
            <div class="student-info">
              <div class="student-name">{{ nameOf(item) }}</div>
              <div class="student-sub">{{ jobOf(item) }}</div>
            </div>
            <span class="tag-soft tag-green">已录用</span>
          </div>
          <div class="pending-meta">
            <span v-if="item.studentNo" class="chip">{{ item.studentNo }}</span>
            <span v-if="item.major" class="chip">{{ item.major }}</span>
            <span class="muted">{{ dateText(item.createdAt) }}</span>
          </div>
          <el-button type="primary" plain size="small" @click="openReview(item)">
            去评价
          </el-button>
        </article>
      </div>

      <el-empty
        v-else-if="!pendingLoading"
        description="暂无待评价的学生，工作结束或学生辞职后可评价"
        :image-size="90"
      />
    </section>

    <section class="card block" v-loading="mineLoading">
      <div class="block-head">
        <span class="bar"></span>
        <h3 class="section-title">已发出评价</h3>
        <span class="muted">共 {{ sent.length }} 条</span>
      </div>

      <el-table :data="sent" style="width: 100%">
        <el-table-column label="学生" min-width="140">
          <template #default="{ row }">
            <span class="target-name">{{ row.targetName || row.studentName || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="岗位" min-width="180">
          <template #default="{ row }">
            <span class="sub">{{ row.jobTitle || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate
              :model-value="Number(row.rating) || 0"
              disabled
              :colors="starColors"
              void-color="#e2e8f0"
              disabled-void-color="#e2e8f0"
            />
          </template>
        </el-table-column>
        <el-table-column label="评价内容" min-width="260">
          <template #default="{ row }">
            <span class="review-text">{{ row.content || '未填写评价内容' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="120">
          <template #default="{ row }">
            <span class="muted">{{ dateText(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="你还没有发出过评价" :image-size="90" />
        </template>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="评价学生" width="520px" @closed="resetForm">
      <div class="dialog-body">
        <div class="target-card">
          <span class="avatar large">{{ current ? nameOf(current).slice(0, 1) : '评' }}</span>
          <div class="student-info">
            <div class="student-name">{{ current ? nameOf(current) : '—' }}</div>
            <div class="student-sub">{{ current ? jobOf(current) : '—' }}</div>
          </div>
        </div>

        <div class="rate-row">
          <span class="rate-label">综合评分</span>
          <div class="rate-control">
            <el-rate v-model="form.rating" :colors="starColors" />
            <span class="rate-note">{{ rateText(form.rating) }}</span>
          </div>
        </div>

        <div class="field">
          <div class="field-head">
            <span class="field-label">评价内容</span>
            <span class="muted">选填，最多 300 字</span>
          </div>
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="可从工作态度、完成质量、守时情况等方面进行评价"
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { reviewApi } from '@/api'
import { useUserStore } from '@/store/user'

const store = useUserStore()

const pending = ref<any[]>([])
const sent = ref<any[]>([])
const received = ref<any[]>([])
const pendingLoading = ref(false)
const mineLoading = ref(false)
const submitting = ref(false)

const dialogVisible = ref(false)
const current = ref<any>(null)
const form = reactive({ rating: 5, content: '' })

const starColors: [string, string, string] = ['#fbbf24', '#f59e0b', '#d97706']
const rateTexts = ['很差', '一般', '满意', '不错', '非常满意']

const avgValue = computed(() => {
  if (!received.value.length) return 0
  return received.value.reduce((sum, item) => sum + (Number(item.rating) || 0), 0) / received.value.length
})

const avgText = computed(() => (received.value.length ? avgValue.value.toFixed(1) : '—'))

const positiveRate = computed(() => {
  if (!received.value.length) return '—'
  const good = received.value.filter((item) => Number(item.rating) >= 4).length
  return `${Math.round((good / received.value.length) * 100)}%`
})

function keyOf(row: any, index: number) {
  return String(row?.applicationId ?? row?.id ?? index)
}

function nameOf(row: any) {
  return row?.studentName || row?.realName || row?.student?.realName || row?.targetName || '学生'
}

function jobOf(row: any) {
  return row?.jobTitle || row?.jobName || '岗位'
}

function rateText(rating: number) {
  return rating ? rateTexts[Math.max(0, Math.min(4, rating - 1))] : '未评分'
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function loadPending() {
  pendingLoading.value = true
  try {
    const data: any = await reviewApi.pending()
    pending.value = Array.isArray(data) ? data : data?.list || []
  } catch (e: any) {
    pending.value = []
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '待评价列表加载失败')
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

    if (Array.isArray(rawSent) || Array.isArray(rawReceived)) {
      sent.value = Array.isArray(rawSent) ? rawSent : []
      received.value = Array.isArray(rawReceived) ? rawReceived : []
    } else {
      const list: any[] = Array.isArray(data) ? data : data?.list || []
      const myId = store.user?.id
      sent.value = list.filter((item) =>
        myId ? item.reviewerId === myId : item.reviewerRole === 'EMPLOYER'
      )
      received.value = list.filter((item) =>
        myId ? item.reviewerId !== myId : item.reviewerRole !== 'EMPLOYER'
      )
    }
  } catch (e: any) {
    sent.value = []
    received.value = []
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '评价记录加载失败')
  } finally {
    mineLoading.value = false
  }
}

function reloadAll() {
  loadPending()
  loadMine()
}

function openReview(item: any) {
  current.value = item
  form.rating = 5
  form.content = ''
  dialogVisible.value = true
}

function resetForm() {
  form.rating = 5
  form.content = ''
}

async function submitReview() {
  if (!form.rating) {
    ElMessage.warning('请先选择评分')
    return
  }
  const applicationId = Number(current.value?.applicationId ?? current.value?.id)
  if (!applicationId) {
    ElMessage.error('缺少录用关系信息，无法提交评价')
    return
  }

  submitting.value = true
  try {
    await reviewApi.create({
      applicationId,
      rating: form.rating,
      content: form.content.trim()
    })
    ElMessage.success('评价提交成功')
    dialogVisible.value = false
    await Promise.all([loadPending(), loadMine()])
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '评价提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(reloadAll)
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

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-sub);
}

.stat-score {
  display: flex;
  align-items: center;
  gap: 10px;
}

.score-value {
  font-size: 26px;
  font-weight: 800;
  color: var(--primary);
  line-height: 1.2;
}

.stat-value {
  font-size: 26px;
  font-weight: 800;
  color: var(--text);
  line-height: 1.2;
}

.stat-value small {
  margin-left: 2px;
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
}

.stat-value.success {
  color: var(--success);
}

.stat-foot {
  padding-top: 8px;
  border-top: 1px dashed var(--border);
  font-size: 12px;
  color: var(--muted);
}

.block {
  padding: 22px 24px;
}

.block-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.block-head h3 {
  margin: 0;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
}

.pending-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 14px;
}

.pending-item {
  padding: 16px;
  border-radius: 12px;
  background: var(--bg);
  border: 1px solid rgba(226, 232, 240, 0.7);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.student-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
  font-size: 13px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.avatar.large {
  width: 44px;
  height: 44px;
  font-size: 16px;
}

.student-info {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.student-name {
  font-weight: 600;
  color: var(--text);
}

.student-sub {
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pending-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 11px;
}

.target-name {
  font-weight: 600;
  color: var(--text);
}

.review-text {
  font-size: 13px;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.target-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  background: var(--bg);
}

.rate-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 18px;
  border-radius: 12px;
  background: var(--primary-soft);
}

.rate-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary-brand);
}

.rate-control {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rate-note {
  font-size: 13px;
  font-weight: 600;
  color: var(--warning);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.field-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

@media (max-width: 900px) {
  .stat-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .page-head {
    flex-wrap: wrap;
  }
}
</style>
