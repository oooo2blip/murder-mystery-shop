import request from '@/utils/request'

export function getMemberList(params) {
  return request({
    url: '/members',
    method: 'get',
    params
  })
}

export function getMemberById(id) {
  return request({
    url: `/members/${id}`,
    method: 'get'
  })
}

export function getMemberByPhone(phone) {
  return request({
    url: `/members/phone/${phone}`,
    method: 'get'
  })
}

export function createMember(data) {
  return request({
    url: '/members',
    method: 'post',
    data
  })
}

export function updateMember(id, data) {
  return request({
    url: `/members/${id}`,
    method: 'put',
    data
  })
}

export function deleteMember(id) {
  return request({
    url: `/members/${id}`,
    method: 'delete'
  })
}

export function batchDeleteMembers(ids) {
  return request({
    url: '/members/batch',
    method: 'delete',
    data: ids
  })
}

export function updateMemberStatus(id, status) {
  return request({
    url: `/members/${id}/status`,
    method: 'put',
    params: { status }
  })
}
