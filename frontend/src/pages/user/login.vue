<template>
  <view class="login-page">
    <view class="logo-section">
      <image class="logo" src="/static/logo.png" mode="aspectFit" />
      <text class="app-name">外卖小程序</text>
    </view>

    <view class="login-tabs">
      <view
        class="tab-item"
        :class="{ active: activeTab === 'wechat' }"
        @click="activeTab = 'wechat'"
      >
        微信登录
      </view>
      <view
        class="tab-item"
        :class="{ active: activeTab === 'password' }"
        @click="activeTab = 'password'"
      >
        账号登录
      </view>
    </view>

    <view class="login-form" v-if="activeTab === 'password'">
      <van-field
        v-model="loginForm.phone"
        label="手机号"
        placeholder="请输入手机号"
        :rules="[{ required: true, message: '请输入手机号' }]"
      />
      <van-field
        v-model="loginForm.password"
        type="password"
        label="密码"
        placeholder="请输入密码"
        :rules="[{ required: true, message: '请输入密码' }]"
      />
      <view class="form-actions">
        <text class="link" @click="goToRegister">注册账号</text>
      </view>
      <button class="btn-primary" @click="handlePasswordLogin" :loading="loading">
        登录
      </button>
    </view>

    <view class="wechat-login" v-else>
      <button class="btn-wechat" @click="handleWechatLogin" :loading="loading">
        <van-icon name="wechat" size="40rpx" />
        微信一键登录
      </button>
      <text class="tip">登录即表示同意《用户协议》和《隐私政策》</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/store/user'
import { login as loginApi, wechatLogin as wechatLoginApi } from '@/api/user'

const userStore = useUserStore()

const activeTab = ref('wechat')
const loading = ref(false)
const loginForm = ref({
  phone: '',
  password: ''
})

async function handleWechatLogin() {
  loading.value = true
  try {
    const { code } = await uni.login({ provider: 'weixin' })
    const result = await wechatLoginApi(code)
    handleLoginSuccess(result)
  } catch (e) {
    console.error('微信登录失败', e)
  } finally {
    loading.value = false
  }
}

async function handlePasswordLogin() {
  if (!loginForm.value.phone || !loginForm.value.password) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const result = await loginApi(loginForm.value)
    handleLoginSuccess(result)
  } catch (e) {
    console.error('密码登录失败', e)
  } finally {
    loading.value = false
  }
}

function handleLoginSuccess(result) {
  userStore.setToken(result.token)
  userStore.setUserInfo(result.userInfo)
  uni.showToast({ title: '登录成功', icon: 'success' })
  setTimeout(() => {
    uni.reLaunch({ url: '/pages/user/profile' })
  }, 1500)
}

function goToRegister() {
  uni.showToast({ title: '注册功能开发中', icon: 'none' })
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background-color: #ffffff;
  padding: 120rpx 48rpx 48rpx;

  .logo-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 80rpx;

    .logo {
      width: 160rpx;
      height: 160rpx;
      background-color: #f5f5f5;
      border-radius: 32rpx;
      margin-bottom: 24rpx;
    }

    .app-name {
      font-size: 40rpx;
      font-weight: bold;
      color: #333333;
    }
  }

  .login-tabs {
    display: flex;
    justify-content: center;
    margin-bottom: 60rpx;

    .tab-item {
      font-size: 32rpx;
      color: #999999;
      padding: 16rpx 32rpx;
      position: relative;

      &.active {
        color: #ff6b00;
        font-weight: 500;

        &::after {
          content: '';
          position: absolute;
          bottom: 0;
          left: 50%;
          transform: translateX(-50%);
          width: 48rpx;
          height: 6rpx;
          background-color: #ff6b00;
          border-radius: 3rpx;
        }
      }
    }
  }

  .login-form {
    .form-actions {
      display: flex;
      justify-content: flex-end;
      padding: 24rpx 0;

      .link {
        font-size: 28rpx;
        color: #ff6b00;
      }
    }

    .btn-primary {
      width: 100%;
      height: 88rpx;
      background-color: #ff6b00;
      color: #ffffff;
      border-radius: 44rpx;
      font-size: 32rpx;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }

  .wechat-login {
    display: flex;
    flex-direction: column;
    align-items: center;

    .btn-wechat {
      width: 600rpx;
      height: 96rpx;
      background-color: #07c160;
      color: #ffffff;
      border-radius: 48rpx;
      font-size: 32rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 16rpx;
      margin-bottom: 32rpx;
    }

    .tip {
      font-size: 24rpx;
      color: #999999;
      text-align: center;
    }
  }
}
</style>
