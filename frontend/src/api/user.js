import { request } from '@/utils/request'

export function wechatLogin(code) {
  return request({
    url: '/api/user/login/wechat',
    method: 'POST',
    data: { code }
  })
}

export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'POST',
    data
  })
}

export function register(data) {
  return request({
    url: '/api/user/register',
    method: 'POST',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/api/user/info',
    method: 'GET'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/api/user/info',
    method: 'PUT',
    data
  })
}

export function uploadAvatar(filePath) {
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: 'http://localhost:8080/api/user/avatar',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': `Bearer ${uni.getStorageSync('token')}`
      },
      success: (res) => {
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          resolve(data.data)
        } else {
          uni.showToast({ title: data.message, icon: 'none' })
          reject(data)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '上传失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

export function logout() {
  return request({
    url: '/api/user/logout',
    method: 'POST'
  })
}
