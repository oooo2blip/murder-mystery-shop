import request from '@/utils/request'

export function getStats() {
  return request({
    url: '/dashboard/stats',
    method: 'get'
  })
}

export function getRecentBookings() {
  return request({
    url: '/dashboard/recent-bookings',
    method: 'get'
  })
}

export function getIncomeTrend() {
  return request({
    url: '/dashboard/income-trend',
    method: 'get'
  })
}
