<template>
  <div class="page">
    <header class="page-head">
      <div>
        <h2 class="page-title">用户管理</h2>
        <p class="sub">查询平台用户，冻结或解冻违规账号</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新数据</el-button>
    </header>

    <section class="card filter-card">
      <div class="filters">
        <el-select v-model="role" placeholder="全部角色" clearable class="role-select" @change="search">
          <el-option label="学生" value="STUDENT" />
          <el-option label="岗位负责人" value="EMPLOYER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-select v-model="status" placeholder="全部状态" clearable class="status-select" @change="search">
          <el-option label="正常" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>
        <el-input
          v-model="college"
          placeholder="学院"
          clearable
          class="college-input"
          @keyup.enter="search"
          @clear="search"
        />
        <el-input
          v-model="keyword"
          placeholder="搜索学号、用户名、姓名或手机号"
          clearable
          class="search-input"
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <span class="muted total-text">共 {{ total }} 位用户</span>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="users" style="width: 100%">
        <el-table-column label="用户名" width="170" class-name="username-column">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="avatar" :style="{ background: avatarBg(row.role), color: avatarColor(row.role) }">
                {{ (row.realName || row.username || '用').slice(0, 1) }}
              </span>
              <span class="username">@{{ row.username || '—' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="姓名" min-width="100">
          <template #default="{ row }">
            <span class="real-name">{{ row.realName || '未填写' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="学号 / 学院" min-width="180">
          <template #default="{ row }">
            <div class="sub">{{ row.studentNo || '—' }}</div>
            <div class="sub">{{ row.college || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <span :class="['tag-soft', 'role-nowrap', roleClass(row.role)]">{{ roleText(row.role) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="手机" width="120">
          <template #default="{ row }">
            <span class="sub">{{ row.phone || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="信用分" width="90" align="center">
          <template #default="{ row }">
            <span class="credit" :class="{ low: Number(row.creditScore) < 80 }">
              {{ row.creditScore ?? '—' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span :class="['tag-soft', isActive(row) ? 'tag-green' : '']">
              {{ isActive(row) ? '正常' : '已禁用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="120">
          <template #default="{ row }">
            <span class="sub">{{ dateText(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              size="small"
              :type="isActive(row) ? 'danger' : 'success'"
              :loading="updatingId === row.id"
              @click="toggleStatus(row)"
            >
              {{ isActive(row) ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="没有符合条件的用户" :image-size="90" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          background
          layout="total, prev, pager, next, jumper"
          @current-change="load"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { adminApi } from '@/api'

const users = ref<any[]>([])
const role = ref('')
const status = ref<number | ''>('')
const college = ref('')
const keyword = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(false)
const updatingId = ref<number | null>(null)

function roleText(value: string) {
  return ({ STUDENT: '学生', EMPLOYER: '岗位负责人', ADMIN: '管理员' } as any)[value] || value || '—'
}

function roleClass(value: string) {
  return ({ STUDENT: 'tag-indigo', EMPLOYER: 'tag-green', ADMIN: 'tag-yellow' } as any)[value] || ''
}

function avatarBg(value: string) {
  return ({ STUDENT: '#eef2ff', EMPLOYER: '#ecfdf5', ADMIN: '#fef3c7' } as any)[value] || '#f1f5f9'
}

function avatarColor(value: string) {
  return ({ STUDENT: '#4f46e5', EMPLOYER: '#059669', ADMIN: '#d97706' } as any)[value] || '#64748b'
}

function isActive(row: any) {
  const value = row?.status
  return value === 1 || value === '1' || value === 'ACTIVE' || value === true
}

function dateText(value?: string) {
  if (!value) return '—'
  return value.replace('T', ' ').slice(0, 10)
}

async function load() {
  loading.value = true
  try {
    const params: any = { page: page.value, size }
    if (role.value) params.role = role.value
    if (typeof status.value === 'number') params.status = status.value
    if (college.value.trim()) params.college = college.value.trim()
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res: any = await adminApi.users(params)
    users.value = Array.isArray(res) ? res : res?.list || []
    total.value = Number(res?.total ?? users.value.length)
  } catch (e: any) {
    users.value = []
    total.value = 0
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '用户数据加载失败')
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function reset() {
  role.value = ''
  status.value = ''
  college.value = ''
  keyword.value = ''
  page.value = 1
  load()
}

async function toggleStatus(row: any) {
  const active = isActive(row)
  if (active) {
    try {
      await ElMessageBox.confirm(
        `禁用后「${row.realName || row.username}」将无法登录平台，确认禁用该账号吗？`,
        '禁用账号',
        { type: 'warning', confirmButtonText: '确认禁用', cancelButtonText: '取消' }
      )
    } catch {
      return
    }
  }

  updatingId.value = row.id
  try {
    await adminApi.setUserStatus(row.id, active ? 0 : 1)
    ElMessage.success(active ? '账号已禁用' : '账号已启用')
    await load()
  } catch (e: any) {
    if (!e?.handled) ElMessage.error(e?.response?.data?.message || e?.message || '账号状态更新失败')
  } finally {
    updatingId.value = null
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

.page-head h2 {
  margin: 0 0 4px;
}

.page-head p {
  margin: 0;
}

.filter-card {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.filters {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.role-select {
  width: 140px;
}

.role-nowrap {
  white-space: nowrap;
}

.status-select {
  width: 120px;
}

.college-input {
  width: 160px;
}

.search-input {
  width: 260px;
}

.total-text {
  font-size: 12px;
  white-space: nowrap;
}

.table-card {
  padding: 20px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 999px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
}

.username {
  font-size: 13px;
  color: var(--text-sub);
  font-variant-numeric: tabular-nums;
}

.real-name {
  font-weight: 600;
  color: var(--text);
}

.credit {
  font-weight: 700;
  color: var(--text);
}

.credit.low {
  color: var(--danger);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 720px) {
  .role-select,
  .search-input {
    width: 100%;
  }

  .page-head {
    flex-wrap: wrap;
  }
}
</style>
