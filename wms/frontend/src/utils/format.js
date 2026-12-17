import dayjs from 'dayjs'

const STATUS_CLASS = {
  待入库: 'tag-pending',
  待分配: 'tag-pending',
  待拣货: 'tag-pending',
  待盘点: 'tag-pending',
  待结算: 'tag-pending',
  已入库: 'tag-doing',
  拣货中: 'tag-doing',
  待出库: 'tag-ready',
  已拣货: 'tag-ready',
  已出库: 'tag-done',
  已完成: 'tag-done',
  已盘点: 'tag-done',
  已结算: 'tag-done',
  已取消: 'tag-cancel'
}

export const statusClass = (status) => STATUS_CLASS[status] || 'tag-cancel'

/** 把任意输入安全转成有限数字，非数字/NaN/Infinity 统一回落 0，避免表格渲染 "NaN" */
const toNumber = (value) => {
  const n = Number(value)
  return Number.isFinite(n) ? n : 0
}

export const money = (value) =>
  toNumber(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export const int = (value) => toNumber(value).toLocaleString('zh-CN')

export const dateTime = (value) => (value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '-')

export const dateShort = (value) => (value ? dayjs(value).format('MM-DD HH:mm') : '-')

export const pct = (part, total) => {
  const t = Number(total)
  if (!Number.isFinite(t) || t === 0) return 0
  return Math.min(100, Math.max(0, Math.round((toNumber(part) / t) * 100)))
}
