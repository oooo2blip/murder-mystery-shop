import request from '@/utils/request'

export function getSessionList(params) {
  return request({
    url: '/sessions',
    method: 'get',
    params
  })
}

export function getSessionById(id) {
  return request({
    url: `/sessions/${id}`,
    method: 'get'
  })
}

export function createSession(data) {
  return request({
    url: '/sessions',
    method: 'post',
    data
  })
}

export function updateSession(id, data) {
  return request({
    url: `/sessions/${id}`,
    method: 'put',
    data
  })
}

export function deleteSession(id) {
  return request({
    url: `/sessions/${id}`,
    method: 'delete'
  })
}

export function batchDeleteSessions(ids) {
  return request({
    url: '/sessions/batch',
    method: 'delete',
    data: ids
  })
}

export function updateSessionStatus(id, status) {
  return request({
    url: `/sessions/${id}/status`,
    method: 'put',
    params: { status }
  })
}
