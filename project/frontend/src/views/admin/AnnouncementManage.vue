<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">公告管理</h2>
        <p class="sub">发布全员可见的平台通知与运营公告</p>
      </div>
    </header>

    <div class="content-grid">
      <section class="card form-card">
        <div class="card-head">
          <span class="bar"></span>
          <h3 class="section-title">新建公告</h3>
        </div>

        <el-form label-position="top" :model="form" class="notice-form">
          <el-form-item label="公告标题">
            <el-input
              v-model="form.title"
              maxlength="80"
              show-word-limit
              placeholder="如：勤工助学岗位审核规则更新说明"
            />
          </el-form-item>

          <el-form-item label="公告类型">
            <el-select v-model="form.type" style="width: 100%">
              <el-option label="公告" value="ANNOUNCEMENT" />
              <el-option label="系统通知" value="SYSTEM" />
            </el-select>
          </el-form-item>

          <el-form-item label="公告内容">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              maxlength="2000"
              show-word-limit
              placeholder="填写公告正文，建议说明生效时间、影响范围与注意事项"
            />
          </el-form-item>

          <div class="form-actions">
            <span class="form-hint">
              <el-icon><InfoFilled /></el-icon>
              发布后将同步通知全体用户
            </span>
            <div>
              <el-button @click="resetForm">清空</el-button>
              <el-button type="primary" :loading="submitting" @click="submit">
                <el-icon style="margin-right: 6px"><Promotion /></el-icon>
                立即发布
              </el-button>
            </div>
          </div>
        </el-form>
      </section>

      <aside class="card list-card">
        <div class="list-head">
          <div>
            <h3 class="section-title">已发布公告</h3>
            <p class="muted list-sub">共 {{ total }} 条公告</p>
          </div>
          <el-button link type="primary" :icon="Refresh" @click="loadNotices">刷新</el-button>
        </div>

        <div v-loading="loading" class="notice-list">
          <article v-for="item in notices" :key="item.id" class="notice-item">
            <div class="notice-top">
              <span :class="['tag-soft', item.type === 'SYSTEM' ? 'tag-indigo' : 'tag-green']">
                {{ typeText(item.type) }}
              </span>
              <span class="notice-date">{{ dateText(item.createdAt) }}</span>
            </div>
            <h4 class="notice-title">{{ item.title || '未命名公告' }}</h4>
            <p class="notice-content">{{ item.content || '暂无公告内容' }}</p>
            <div class="notice-foot">
              <span class="muted">{{ item.publisherName || '平台管理员' }}</span>
            </div>
          </article>

          <el-empty
            v-if="!notices.length && !loading"
            description="还没有发布任何公告"
            :image-size="90"
          />
        </div>

        <div class="pager">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            background
            layout="prev, pager, next"
            @current-change="loadNotices"
          />
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, Promotion, Refresh } from '@element-plus/icons-vue'
import { noticeApi } from '@/api'

const form = reactive({
  title: '',
  type: 'ANNOUNCEMENT',
  content: ''
})

const notices = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const submitting = ref(false)

function typeText(value: string) {
  return ({ ANNOUNCEMENT: '公告', SYSTEM: '系统通知' } as any)[value] || '公告'
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function loadNotices() {
  loading.value = true
  try {
    const res: any = await noticeApi.list({ page: page.value, size })
    notices.value = Array.isArray(res) ? res : res?.list || []
    total.value = Number(res?.total ?? notices.value.length)
  } catch (e: any) {
    notices.value = []
    total.value = 0
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '公告列表加载失败')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.title = ''
  form.type = 'ANNOUNCEMENT'
  form.content = ''
}

async function submit() {
  const title = form.title.trim()
  const content = form.content.trim()
  if (!title) {
    ElMessage.warning('请填写公告标题')
    return
  }
  if (!content) {
    ElMessage.warning('请填写公告内容')
    return
  }

  submitting.value = true
  try {
    await noticeApi.create({ title, content, type: form.type })
    ElMessage.success('公告发布成功，已同步通知全体用户')
    resetForm()
    await loadNotices()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '公告发布失败')
  } finally {
    submitting.value = false
  }
}

onMounted(loadNotices)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 380px;
  gap: 20px;
  align-items: start;
}

.form-card {
  padding: 24px;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.bar {
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: var(--primary);
}

.card-head h3 {
  margin: 0;
}

.notice-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--text);
}

.form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.form-hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}

.pager {
  display: flex;
  justify-content: center;
  padding-top: 12px;
}

.list-card {
  padding: 20px;
  position: sticky;
  top: 20px;
}

.list-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.list-head h3 {
  margin: 0 0 2px;
}

.list-sub {
  margin: 0;
  font-size: 12px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: calc(100vh - 220px);
  overflow-y: auto;
  padding-right: 4px;
}

.notice-item {
  padding: 16px;
  border-radius: 12px;
  background: var(--bg);
  border: 1px solid rgba(226, 232, 240, 0.7);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notice-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.notice-date {
  font-size: 11px;
  color: var(--muted);
}

.notice-title {
  margin: 0;
  font-size: 14px;
  font-weight: 700;
  color: var(--text);
  line-height: 1.5;
}

.notice-content {
  margin: 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-foot {
  padding-top: 4px;
  border-top: 1px dashed var(--border);
  font-size: 11px;
}

@media (max-width: 1080px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .list-card {
    position: static;
  }

  .notice-list {
    max-height: none;
  }
}
</style>
