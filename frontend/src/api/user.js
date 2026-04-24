import request from '@/utils/request'

export function getUserList(params) {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

export function batchDeleteUsers(ids) {
  return request({
    url: '/users/batch',
    method: 'delete',
    data: ids
  })
}

export function assignRoles(id, roleIds) {
  return request({
    url: `/users/${id}/roles`,
    method: 'post',
    data: roleIds
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/users/${id}/reset-password`,
    method: 'post',
    data: { newPassword }
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/users/${id}/status`,
    method: 'put',
    data: { status }
  })
}

export function getAllRoles() {
  return request({
    url: '/users/roles/all',
    method: 'get'
  })
}
