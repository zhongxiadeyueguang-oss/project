import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({ baseURL: '/api', timeout: 15000 })

let lastErrorText = ''
let lastErrorAt = 0

// 统一错误提示：相同内容 3 秒内只弹一次，避免页面 catch 重复提示
function notifyError(message: string) {
  const now = Date.now()
  if (message === lastErrorText && now - lastErrorAt < 3000) return
  lastErrorText = message
  lastErrorAt = now
  ElMessage.error(message)
}

http.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('ws_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

http.interceptors.response.use(
  (resp) => {
    const body = resp.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code !== 0) {
        const message = body.message || '请求失败'
        notifyError(message)
        const err: any = new Error(message)
        err.handled = true
        return Promise.reject(err)
      }
      return body.data
    }
    return body
  },
  (error) => {
    const status = error?.response?.status
    const msg = error?.response?.data?.message || error.message || '网络异常'
    error.handled = true
    if (status === 401) {
      if (!location.pathname.startsWith('/login')) {
        sessionStorage.removeItem('ws_token')
        sessionStorage.removeItem('ws_user')
        location.href = '/login'
      }
    } else {
      notifyError(msg)
    }
    return Promise.reject(error)
  }
)

export default http

export const authApi = {
  login: (data: { username: string; password: string }) => http.post('/auth/login', data),
  registerStudent: (data: any) => http.post('/auth/register/student', data),
  registerEmployer: (data: any) => http.post('/auth/register/employer', data),
  me: () => http.get('/auth/me')
}

export const jobApi = {
  list: (params: any) => http.get('/jobs', { params }),
  stats: () => http.get('/jobs/stats'),
  categories: () => http.get('/jobs/categories'),
  detail: (id: number | string) => http.get(`/jobs/${id}`),
  create: (data: any) => http.post('/jobs', data),
  update: (id: number, data: any) => http.put(`/jobs/${id}`, data),
  mine: () => http.get('/jobs/mine'),
  close: (id: number) => http.post(`/jobs/${id}/close`)
}

export const applicationApi = {
  apply: (data: { jobId: number; coverLetter: string }) => http.post('/applications', data),
  mine: () => http.get('/applications/mine'),
  byJob: (jobId: number | string) => http.get(`/applications/job/${jobId}`),
  approve: (id: number) => http.post(`/applications/${id}/approve`),
  reject: (id: number, reply: string) => http.post(`/applications/${id}/reject`, { reply }),
  hire: (id: number) => http.post(`/applications/${id}/hire`),
  complete: (id: number) => http.post(`/applications/${id}/complete`),
  resign: (id: number) => http.post(`/applications/${id}/resign`),
  withdraw: (id: number) => http.post(`/applications/${id}/withdraw`)
}

export const attendanceApi = {
  checkin: (applicationId: number) => http.post('/attendance/checkin', { applicationId }),
  checkout: (applicationId: number) => http.post('/attendance/checkout', { applicationId }),
  mine: () => http.get('/attendance/mine'),
  byJob: (jobId: number | string) => http.get(`/attendance/job/${jobId}`),
  register: (data: { applicationId: number; workDate: string; startTime: string; endTime: string; note?: string }) =>
    http.post('/attendance/register', data),
  employments: () => http.get('/attendance/employments')
}

export const salaryApi = {
  mine: () => http.get('/salary/mine'),
  byJob: (jobId: number | string) => http.get(`/salary/job/${jobId}`),
  generate: (jobId: number, period: string) => http.post(`/salary/job/${jobId}/generate`, { period }),
  pay: (id: number) => http.post(`/salary/${id}/pay`)
}

export const reviewApi = {
  pending: () => http.get('/reviews/pending'),
  create: (data: { applicationId: number; rating: number; content: string }) => http.post('/reviews', data),
  mine: () => http.get('/reviews/mine'),
  byJob: (jobId: number | string) => http.get(`/reviews/job/${jobId}`)
}

export const noticeApi = {
  list: (params?: any) => http.get('/notices', { params }),
  detail: (id: number) => http.get(`/notices/${id}`),
  create: (data: { title: string; content: string; type?: string }) => http.post('/notices', data)
}

export const messageApi = {
  list: () => http.get('/messages'),
  read: (id: number) => http.post(`/messages/${id}/read`),
  readAll: () => http.post('/messages/read-all')
}

export const profileApi = {
  get: () => http.get('/profile'),
  update: (data: any) => http.put('/profile', data),
  verify: (data: { studentNo: string; idCard: string }) => http.post('/profile/verify', data),
  password: (data: { oldPassword: string; newPassword: string }) => http.put('/profile/password', data)
}

export const adminApi = {
  dashboard: () => http.get('/admin/dashboard'),
  users: (params: any) => http.get('/admin/users', { params }),
  setUserStatus: (id: number, status: number) => http.put(`/admin/users/${id}/status`, { status }),
  jobs: (params: any) => http.get('/admin/jobs', { params }),
  audit: (id: number, approve: boolean, reason: string) =>
    http.post(`/admin/jobs/${id}/audit`, { approve, reason }),
  logs: (params: any) => http.get('/admin/logs', { params })
}
