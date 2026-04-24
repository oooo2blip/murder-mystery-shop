import request from '@/utils/request'

export function getScriptList(params) {
  return request({
    url: '/scripts',
    method: 'get',
    params
  })
}

export function getAllScripts() {
  return request({
    url: '/scripts/all',
    method: 'get'
  })
}

export function getScriptById(id) {
  return request({
    url: `/scripts/${id}`,
    method: 'get'
  })
}

export function createScript(data) {
  return request({
    url: '/scripts',
    method: 'post',
    data
  })
}

export function updateScript(id, data) {
  return request({
    url: `/scripts/${id}`,
    method: 'put',
    data
  })
}

export function deleteScript(id) {
  return request({
    url: `/scripts/${id}`,
    method: 'delete'
  })
}

export function batchDeleteScripts(ids) {
  return request({
    url: '/scripts/batch',
    method: 'delete',
    data: ids
  })
}

export function updateScriptStatus(id, status) {
  return request({
    url: `/scripts/${id}/status`,
    method: 'put',
    params: { status }
  })
}
