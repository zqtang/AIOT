import request from '@/utils/request'

export function listDevices(params) {
  return request({
    url: '/api/device',
    method: 'get',
    params
  })
}

export function getDevice(id) {
  return request({
    url: `/api/device/${id}`,
    method: 'get'
  })
}

export function createDevice(data) {
  return request({
    url: '/api/device',
    method: 'post',
    data
  })
}

export function updateDevice(data) {
  return request({
    url: `/api/device/${data.id}`,
    method: 'put',
    data
  })
}

export function deleteDevice(id) {
  return request({
    url: `/api/device/${id}`,
    method: 'delete'
  })
}

export function batchDeleteDevices(ids) {
  return request({
    url: '/api/device/batch',
    method: 'delete',
    data: ids
  })
}

export function resetCredentials(id) {
  return request({
    url: `/api/device/${id}/credentials`,
    method: 'post'
  })
}

export function listDeviceGroups() {
  return request({
    url: '/api/device/group',
    method: 'get'
  })
}

export function createDeviceGroup(data) {
  return request({
    url: '/api/device/group',
    method: 'post',
    data
  })
}

export function updateDeviceGroup(data) {
  return request({
    url: `/api/device/group/${data.id}`,
    method: 'put',
    data
  })
}

export function deleteDeviceGroup(id) {
  return request({
    url: `/api/device/group/${id}`,
    method: 'delete'
  })
}

export function getDeviceData(id, params) {
  return request({
    url: `/api/device/${id}/data`,
    method: 'get',
    params
  })
}

export function getDeviceEvents(id, params) {
  return request({
    url: `/api/device/${id}/events`,
    method: 'get',
    params
  })
}

export function getDeviceLogs(id, params) {
  return request({
    url: `/api/device/${id}/logs`,
    method: 'get',
    params
  })
}

export function getDeviceStatistics() {
  return request({
    url: '/api/device/statistics',
    method: 'get'
  })
}

export function exportDevices(params) {
  return request({
    url: '/api/device/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
