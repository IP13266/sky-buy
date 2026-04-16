import { request } from '@/utils/request'

export function getAddressList() {
  return request({
    url: '/api/address/list',
    method: 'GET'
  })
}

export function getAddressDetail(id) {
  return request({
    url: `/api/address/${id}`,
    method: 'GET'
  })
}

export function createAddress(data) {
  return request({
    url: '/api/address',
    method: 'POST',
    data
  })
}

export function updateAddress(data) {
  return request({
    url: '/api/address',
    method: 'PUT',
    data
  })
}

export function deleteAddress(id) {
  return request({
    url: `/api/address/${id}`,
    method: 'DELETE'
  })
}

export function setDefaultAddress(id) {
  return request({
    url: `/api/address/default/${id}`,
    method: 'PUT'
  })
}
