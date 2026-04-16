export function getUserInfo() {
  return uni.getStorageSync('userInfo')
}

export function setUserInfo(userInfo) {
  uni.setStorageSync('userInfo', userInfo)
}

export function removeUserInfo() {
  uni.removeStorageSync('userInfo')
}

export function clearAuth() {
  uni.removeStorageSync('token')
  uni.removeStorageSync('userInfo')
}

export function isLoggedIn() {
  return !!uni.getStorageSync('token')
}
