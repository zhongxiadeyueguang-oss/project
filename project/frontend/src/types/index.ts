export interface User {
  id: number
  username: string
  role: 'STUDENT' | 'EMPLOYER' | 'ADMIN'
  realName: string
  phone?: string
  avatar?: string
  creditScore?: number
  status?: number
  createdAt?: string
}

export interface PageResult<T> {
  total: number
  list: T[]
  unreadCount?: number
}

export interface Job {
  id: number
  employerId: number
  employerName: string
  title: string
  category: string
  salaryType: 'HOURLY' | 'DAILY' | 'MONTHLY'
  salaryAmount: number
  salaryUnit: string
  workTime: string
  location: string
  headcount: number
  description: string
  requirements: string
  urgent: boolean
  status: 'PENDING' | 'PUBLISHED' | 'REJECTED' | 'CLOSED'
  rejectReason?: string
  auditTime?: string
  createdAt: string
  applied?: boolean
  remaining?: number
  applicationCount?: number
  employerDescription?: string
}

export interface Application {
  id: number
  jobId: number
  jobTitle: string
  employerName?: string
  studentId?: number
  studentName?: string
  studentNo?: string
  major?: string
  grade?: string
  college?: string
  creditScore?: number
  coverLetter?: string
  reply?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'HIRED' | 'WITHDRAWN' | 'COMPLETED' | 'RESIGNED'
  createdAt: string
  handledAt?: string
}

export interface AttendanceRecord {
  id: number
  applicationId: number
  jobId: number
  jobTitle: string
  studentId?: number
  studentName?: string
  checkInTime: string
  checkOutTime?: string
  durationMinutes?: number
  status: 'CHECKED_IN' | 'FINISHED' | 'ABNORMAL'
  note?: string
}

export interface Employment {
  applicationId: number
  jobId: number
  jobTitle: string
  employerName: string
  totalHours: number
  paidAmount: number
}

export interface SalaryRecord {
  id: number
  applicationId: number
  jobId: number
  jobTitle: string
  studentId: number
  studentName: string
  period: string
  hours: number
  rate: number
  amount: number
  status: 'PENDING' | 'PAID'
  paidAt?: string
  createdAt: string
}

export interface Review {
  id: number
  applicationId: number
  jobId: number
  jobTitle: string
  reviewerId: number
  revieweeId: number
  reviewerRole: string
  targetName: string
  rating: number
  content: string
  createdAt: string
}

export interface Notice {
  id: number
  title: string
  content: string
  publisherName: string
  type: string
  createdAt: string
}

export interface Message {
  id: number
  title: string
  content: string
  type: string
  readFlag: boolean
  createdAt: string
}
