import type { Listing } from './types'
export function price(listing: Listing) {
  const rental = listing.type === '出租房'
  const number = rental ? listing.rentPrice : listing.salePrice
  return number == null ? '价格待定' : Number(number).toLocaleString('zh-CN', { maximumFractionDigits: 2 }) + (rental ? ' 元/月' : ' 万元')
}
export function dateLabel(value: string | number | null) {
  if (value == null) return '—'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '—' : date.toLocaleString('zh-CN', { dateStyle: 'medium', timeStyle: 'short' })
}
export function tone(status: string) {
  if (['未成交', '同意'].includes(status)) return 'positive'
  if (['申请', '委托审核'].includes(status)) return 'pending'
  if (['不同意', '已取消', '已下架'].includes(status)) return 'muted'
  return 'neutral'
}
