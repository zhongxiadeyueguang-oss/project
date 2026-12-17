import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import { useUserStore } from '@/store/user'

const routes: RouteRecordRaw[] = [
  { path: '/login', name: 'login', component: () => import('@/views/auth/Login.vue') },
  { path: '/register/student', name: 'register-student', component: () => import('@/views/auth/RegisterStudent.vue') },
  { path: '/register/employer', name: 'register-employer', component: () => import('@/views/auth/RegisterEmployer.vue') },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', redirect: '/jobs' },
      { path: 'jobs', name: 'job-list', component: () => import('@/views/student/JobList.vue'), meta: { role: 'STUDENT', title: '岗位大厅' } },
      { path: 'jobs/:id', name: 'job-detail', component: () => import('@/views/student/JobDetail.vue'), meta: { role: 'STUDENT', title: '岗位详情' } },
      { path: 'apply/:jobId', name: 'apply-form', component: () => import('@/views/student/ApplyForm.vue'), meta: { role: 'STUDENT', title: '岗位申请' } },
      { path: 'applications', name: 'my-applications', component: () => import('@/views/student/MyApplications.vue'), meta: { role: 'STUDENT', title: '我的申请' } },
      { path: 'checkin', name: 'checkin', component: () => import('@/views/student/CheckIn.vue'), meta: { role: 'STUDENT', title: '考勤打卡' } },
      { path: 'salary', name: 'salary', component: () => import('@/views/student/SalaryList.vue'), meta: { role: 'STUDENT', title: '薪资记录' } },
      { path: 'reviews', name: 'my-reviews', component: () => import('@/views/student/MyReviews.vue'), meta: { role: 'STUDENT', title: '我的评价' } },
      { path: 'notices', name: 'notice-center', component: () => import('@/views/student/NoticeCenter.vue'), meta: { title: '公告中心' } },
      { path: 'messages', name: 'message-center', component: () => import('@/views/student/MessageCenter.vue'), meta: { title: '消息中心' } },
      { path: 'profile', name: 'profile', component: () => import('@/views/student/Profile.vue'), meta: { title: '个人中心' } },
      { path: 'security', name: 'account-security', component: () => import('@/views/student/AccountSecurity.vue'), meta: { title: '账号安全' } },
      { path: 'employer/publish', name: 'employer-publish', component: () => import('@/views/employer/PublishJob.vue'), meta: { role: 'EMPLOYER', title: '发布岗位' } },
      { path: 'employer/jobs', name: 'employer-jobs', component: () => import('@/views/employer/MyJobs.vue'), meta: { role: 'EMPLOYER', title: '岗位管理' } },
      { path: 'employer/applications', name: 'employer-applications', component: () => import('@/views/employer/ApplicationManage.vue'), meta: { role: 'EMPLOYER', title: '申请审核' } },
      { path: 'employer/attendance', name: 'employer-attendance', component: () => import('@/views/employer/AttendanceManage.vue'), meta: { role: 'EMPLOYER', title: '录用确认与考勤管理' } },
      { path: 'employer/salary', name: 'employer-salary', component: () => import('@/views/employer/SalarySettle.vue'), meta: { role: 'EMPLOYER', title: '薪资结算' } },
      { path: 'employer/reviews', name: 'employer-reviews', component: () => import('@/views/employer/EmployerReviews.vue'), meta: { role: 'EMPLOYER', title: '评价管理' } },
      { path: 'employer/profile', name: 'employer-profile', component: () => import('@/views/student/Profile.vue'), meta: { role: 'EMPLOYER', title: '单位资料' } },
      { path: 'admin/dashboard', name: 'admin-dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { role: 'ADMIN', title: '数据看板' } },
      { path: 'admin/jobs', name: 'admin-jobs', component: () => import('@/views/admin/JobAudit.vue'), meta: { role: 'ADMIN', title: '岗位审核' } },
      { path: 'admin/users', name: 'admin-users', component: () => import('@/views/admin/UserManage.vue'), meta: { role: 'ADMIN', title: '用户管理' } },
      { path: 'admin/logs', name: 'admin-logs', component: () => import('@/views/admin/AuditLogs.vue'), meta: { role: 'ADMIN', title: '审核日志' } },
      { path: 'admin/notices', name: 'admin-notices', component: () => import('@/views/admin/AnnouncementManage.vue'), meta: { role: 'ADMIN', title: '公告管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export function homeOf(role: string) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'EMPLOYER') return '/employer/jobs'
  return '/jobs'
}

router.beforeEach((to, _from, next) => {
  const store = useUserStore()
  if (to.path === '/login' || to.path.startsWith('/register')) return next()
  if (!store.isLogin) return next('/login')
  const need = (to.meta as any)?.role
  if (need && store.role !== need) return next(homeOf(store.role))
  next()
})

export default router
