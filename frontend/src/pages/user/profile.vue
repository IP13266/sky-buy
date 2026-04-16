<template>
  <view class="profile-page">
    <view class="profile-header">
      <view class="avatar-section" @click="handleAvatarClick">
        <image
          class="avatar"
          :src="userInfo?.avatar || '/static/default-avatar.png'"
          mode="aspectFill"
        />
        <view class="user-info">
          <text class="nickname">{{ userInfo?.nickname || '未登录' }}</text>
          <view class="member-badge" v-if="userInfo?.memberLevel">
            <text class="level">V{{ userInfo.memberLevel }}</text>
            <text class="grow-value">成长值: {{ userInfo.growValue }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item" @click="goToAddressList">
        <van-icon name="location-o" size="44rpx" color="#ff6b00" />
        <text class="menu-text">收货地址</text>
        <van-icon name="arrow" size="32rpx" color="#cccccc" />
      </view>
      <view class="menu-item" @click="goToOrderList">
        <van-icon name="orders-o" size="44rpx" color="#ff6b00" />
        <text class="menu-text">我的订单</text>
        <van-icon name="arrow" size="32rpx" color="#cccccc" />
      </view>
    </view>

    <view class="logout-section" v-if="userStore.isLoggedIn">
      <button class="btn-logout" @click="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script setup>
import { onShow } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserInfo as getUserInfoApi, logout as logoutApi } from '@/api/user'

const userStore = useUserStore()

const userInfo = userStore.userInfo

onShow(() => {
  if (userStore.isLoggedIn) {
    fetchUserInfo()
  }
})

async function fetchUserInfo() {
  try {
    const info = await getUserInfoApi()
    userStore.setUserInfo(info)
  } catch (e) {
    console.error('获取用户信息失败', e)
  }
}

function handleAvatarClick() {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/user/login' })
  }
}

function goToAddressList() {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/user/login' })
    return
  }
  uni.navigateTo({ url: '/pages/user/address/list' })
}

function goToOrderList() {
  uni.showToast({ title: '订单功能开发中', icon: 'none' })
}

async function handleLogout() {
  try {
    await logoutApi()
  } catch (e) {
    console.error('退出登录失败', e)
  }
  userStore.logout()
  uni.showToast({ title: '已退出登录', icon: 'success' })
  setTimeout(() => {
    uni.reLaunch({ url: '/pages/index/index' })
  }, 1500)
}
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  background-color: #f5f5f5;

  .profile-header {
    background-color: #ffffff;
    padding: 48rpx 32rpx;

    .avatar-section {
      display: flex;
      align-items: center;

      .avatar {
        width: 120rpx;
        height: 120rpx;
        border-radius: 60rpx;
        background-color: #f5f5f5;
        margin-right: 24rpx;
      }

      .user-info {
        .nickname {
          font-size: 36rpx;
          font-weight: 500;
          color: #333333;
          margin-bottom: 12rpx;
        }

        .member-badge {
          display: flex;
          align-items: center;
          gap: 12rpx;

          .level {
            background-color: #ff6b00;
            color: #ffffff;
            font-size: 20rpx;
            padding: 4rpx 12rpx;
            border-radius: 8rpx;
          }

          .grow-value {
            font-size: 24rpx;
            color: #999999;
          }
        }
      }
    }
  }

  .menu-section {
    margin-top: 24rpx;
    background-color: #ffffff;

    .menu-item {
      display: flex;
      align-items: center;
      padding: 32rpx;
      border-bottom: 1rpx solid #f5f5f5;

      .menu-text {
        flex: 1;
        font-size: 30rpx;
        color: #333333;
        margin-left: 24rpx;
      }
    }
  }

  .logout-section {
    margin-top: 48rpx;
    padding: 0 32rpx;

    .btn-logout {
      width: 100%;
      height: 88rpx;
      background-color: #ffffff;
      color: #666666;
      border-radius: 44rpx;
      font-size: 30rpx;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>
