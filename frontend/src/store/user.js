import { defineStore } from 'pinia'
import { clearAuth, getUserInfo as getStoredUserInfo, setUserInfo } from '@/utils/storage'
import { getToken, setToken } from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: getStoredUserInfo() || null,
    token: getToken() || null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    getUserInfo: (state) => state.userInfo,
    getUserId: (state) => state.userInfo?.id
  },

  actions: {
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      setUserInfo(userInfo)
    },

    setToken(token) {
      this.token = token
      setToken(token)
    },

    logout() {
      this.userInfo = null
      this.token = null
      clearAuth()
    },

    updateUserInfo(partialInfo) {
      if (this.userInfo) {
        this.userInfo = { ...this.userInfo, ...partialInfo }
        setUserInfo(this.userInfo)
      }
    }
  }
})
