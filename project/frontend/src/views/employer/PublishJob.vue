<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">{{ editingId ? '编辑岗位' : '发布岗位' }}</h2>
        <p class="sub">{{ editingId ? '修改后岗位将重新进入审核队列，审核通过后重新上架' : '填写岗位信息，提交后需经学校管理员审核通过方可上架' }}</p>
      </div>
    </div>

    <div class="layout">
      <div class="form-col">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
          <div class="card block">
            <div class="block-head">
              <span class="bar"></span>
              <span class="block-title">基本信息</span>
            </div>
            <el-form-item label="岗位名称" prop="title">
              <el-input v-model="form.title" maxlength="40" show-word-limit placeholder="如：图书馆自习室管理与辅导助理" />
            </el-form-item>
            <div class="row-2">
              <el-form-item label="岗位分类" prop="category">
                <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                  <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
                </el-select>
              </el-form-item>
              <el-form-item label="工作地点" prop="location">
                <el-input v-model="form.location" placeholder="如：东区图书馆 3 楼" />
              </el-form-item>
            </div>
            <el-form-item label="岗位描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit
                placeholder="详细描述工作内容、工作环境与团队情况……" />
            </el-form-item>
          </div>

          <div class="card block">
            <div class="block-head">
              <span class="bar"></span>
              <span class="block-title">计薪与招聘</span>
            </div>
            <el-form-item label="计薪方式" prop="salaryType">
              <el-radio-group v-model="form.salaryType">
                <el-radio-button label="HOURLY">时薪</el-radio-button>
                <el-radio-button label="DAILY">日薪</el-radio-button>
                <el-radio-button label="MONTHLY">月薪</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <div class="row-3">
              <el-form-item label="薪资数值（元）" prop="salaryAmount">
                <el-input-number v-model="form.salaryAmount" :min="1" :max="100000" :precision="2" :controls="false"
                  placeholder="如：35" style="width: 100%" />
              </el-form-item>
              <el-form-item label="招聘人数" prop="headcount">
                <el-input-number v-model="form.headcount" :min="1" :max="100" :controls="false" placeholder="如：3"
                  style="width: 100%" />
              </el-form-item>
              <el-form-item label="是否急招">
                <div class="urgent-switch">
                  <el-switch v-model="form.urgent" />
                  <span class="muted">急招岗位会在列表优先展示</span>
                </div>
              </el-form-item>
            </div>
            <el-form-item label="工作时间" prop="workTime">
              <el-input v-model="form.workTime" maxlength="60" placeholder="如：每周 12 小时，周一至周五 18:00-21:00" />
            </el-form-item>
          </div>

          <div class="card block">
            <div class="block-head">
              <span class="bar"></span>
              <span class="block-title">任职要求</span>
            </div>
            <el-form-item prop="requirements" label-width="0">
              <el-input v-model="form.requirements" type="textarea" :rows="4" maxlength="300" show-word-limit
                placeholder="填写岗位的任职要求，如学历、经验、技能、时间等要求……" />
            </el-form-item>
          </div>

          <div class="card actions">
            <el-button @click="goBack">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="submit">
              <el-icon style="margin-right: 6px"><Select /></el-icon>{{ editingId ? '重新提交审核' : '提交审核' }}
            </el-button>
          </div>
        </el-form>
      </div>

      <aside class="aside">
        <div class="preview-label">
          <el-icon><View /></el-icon>
          <span>学生端预览</span>
        </div>
        <div class="card preview">
          <div class="preview-head">
            <div class="preview-icon"><el-icon><Suitcase /></el-icon></div>
            <div class="preview-info">
              <div class="preview-title">{{ form.title || '岗位名称预览' }}</div>
              <div class="preview-sub">{{ form.category || '岗位分类' }} · {{ employerName }}</div>
            </div>
          </div>
          <div class="preview-tags">
            <span class="chip">{{ form.workTime || '工作时间待填写' }}</span>
            <span class="chip">招 {{ form.headcount || '--' }} 人</span>
            <span v-if="form.urgent" class="tag-soft tag-red">急招</span>
          </div>
          <div class="preview-desc">{{ form.description || '岗位描述将在这里预览显示……' }}</div>
          <div class="preview-salary">
            <span class="muted">计薪：{{ salaryTypeLabel }}</span>
            <span class="preview-amount">￥{{ form.salaryAmount || '--' }}<small>/{{ unitShort }}</small></span>
          </div>
        </div>

        <div class="card notice">
          <div class="notice-head">
            <el-icon><WarningFilled /></el-icon>
            <span>发布须知</span>
          </div>
          <ul class="notice-list">
            <li>岗位提交后进入审核队列，管理员审核通过后自动上架</li>
            <li>请确保岗位信息真实，薪资、工时与工作内容描述清晰</li>
            <li>严禁发布与勤工俭学无关或违反校规的内容</li>
            <li>录用学生后请按考勤记录及时完成薪资结算</li>
          </ul>
          <div class="tip">
            清晰完整的岗位描述与任职要求能提升审核通过率，也让更多合适的同学愿意投递。
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { Select, View, Suitcase, WarningFilled } from '@element-plus/icons-vue'
import { jobApi } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const editingId = ref<number | null>(null)

const categories = ['图书馆', '助教', '行政', '实验室', '餐饮', '文创', '活动', '技术']

const form = reactive({
  title: '',
  category: '',
  location: '',
  description: '',
  salaryType: 'HOURLY',
  salaryAmount: undefined as number | undefined,
  headcount: 1 as number | undefined,
  workTime: '',
  requirements: '',
  urgent: false
})

const rules = {
  title: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择岗位分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  description: [{ required: true, message: '请填写岗位描述', trigger: 'blur' }],
  salaryType: [{ required: true, message: '请选择计薪方式', trigger: 'change' }],
  salaryAmount: [{ required: true, message: '请输入薪资数值', trigger: 'change' }],
  headcount: [{ required: true, message: '请填写招聘人数', trigger: 'change' }],
  workTime: [{ required: true, message: '请填写工作时间', trigger: 'blur' }],
  requirements: [{ required: true, message: '请填写任职要求', trigger: 'blur' }]
}

const employerName = computed(() => store.user?.realName || '用工部门')

const salaryTypeLabel = computed(() => {
  if (form.salaryType === 'DAILY') return '日薪'
  if (form.salaryType === 'MONTHLY') return '月薪'
  return '时薪'
})

const unitShort = computed(() => {
  if (form.salaryType === 'DAILY') return '天'
  if (form.salaryType === 'MONTHLY') return '月'
  return '时'
})

function goBack() {
  router.push('/employer/jobs')
}

async function submit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      category: form.category,
      salaryType: form.salaryType,
      salaryAmount: Number(form.salaryAmount),
      workTime: form.workTime.trim(),
      location: form.location.trim(),
      headcount: Number(form.headcount),
      description: form.description.trim(),
      requirements: form.requirements.trim(),
      urgent: form.urgent
    }
    if (editingId.value) {
      await jobApi.update(editingId.value, payload)
      ElMessage.success('已提交，等待管理员重新审核')
    } else {
      await jobApi.create(payload)
      ElMessage.success('已提交，等待管理员审核')
    }
    router.push('/employer/jobs')
  } finally {
    submitting.value = false
  }
}

async function loadJob(id: number) {
  const job: any = await jobApi.detail(id)
  editingId.value = id
  form.title = job.title || ''
  form.category = job.category || ''
  form.location = job.location || ''
  form.description = job.description || ''
  form.salaryType = job.salaryType || 'HOURLY'
  form.salaryAmount = job.salaryAmount == null ? undefined : Number(job.salaryAmount)
  form.headcount = job.headcount ?? 1
  form.workTime = job.workTime || ''
  form.requirements = job.requirements || ''
  form.urgent = !!job.urgent
}

onMounted(() => {
  const id = Number(route.query.id)
  if (id) loadJob(id)
})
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
  font-size: 14px;
}

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 24px;
  align-items: start;
}

.form-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.block {
  padding: 24px;
}

.block-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
}

.bar {
  width: 5px;
  height: 16px;
  border-radius: 9999px;
  background: var(--primary);
}

.block-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.row-2 {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.row-3 {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
  padding-bottom: 8px;
}

.form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.form :deep(.el-input__wrapper),
.form :deep(.el-textarea__inner) {
  border-radius: 10px;
}

.urgent-switch {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 32px;
  font-size: 12px;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
}

.aside {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 88px;
}

.preview-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.preview {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.preview-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.preview-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: var(--primary-soft);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.preview-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.preview-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.preview-sub {
  font-size: 12px;
  color: var(--muted);
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.preview-desc {
  min-height: 60px;
  padding: 8px 12px;
  border-radius: 10px;
  background: var(--bg);
  font-size: 12px;
  line-height: 20px;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.preview-salary {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.preview-salary .muted {
  font-size: 12px;
}

.preview-amount {
  font-size: 18px;
  font-weight: 800;
  color: var(--primary);
}

.preview-amount small {
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
}

.notice {
  padding: 16px;
  border-radius: 12px;
  background: #fffbeb;
  border-color: rgba(217, 119, 6, 0.2);
}

.notice-head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #b45309;
}

.notice-list {
  margin: 10px 0 0;
  padding-left: 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 12px;
  line-height: 20px;
  color: #b45309;
}

.tip {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed rgba(217, 119, 6, 0.25);
  font-size: 12px;
  line-height: 20px;
  color: #b45309;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .aside {
    position: static;
  }
}

@media (max-width: 720px) {
  .row-2,
  .row-3 {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
