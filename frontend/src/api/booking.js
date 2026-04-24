import request from '@/utils/request'

export function getBookingList(params) {
  return request({
    url: '/bookings',
    method: 'get',
    params
  })
}

export function getBookingById(id) {
  return request({
    url: `/bookings/${id}`,
    method: 'get'
  })
}

export function createBooking(data) {
  return request({
    url: '/bookings',
    method: 'post',
    data
  })
}

export function updateBooking(id, data) {
  return request({
    url: `/bookings/${id}`,
    method: 'put',
    data
  })
}

export function deleteBooking(id) {
  return request({
    url: `/bookings/${id}`,
    method: 'delete'
  })
}

export function batchDeleteBookings(ids) {
  return request({
    url: '/bookings/batch',
    method: 'delete',
    data: ids
  })
}

export function updateBookingStatus(id, status) {
  return request({
    url: `/bookings/${id}/status`,
    method: 'put',
    params: { status }
  })
}
