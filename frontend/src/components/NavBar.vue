<template>
  <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="navbar-content">
      <view class="navbar-left" v-if="showLeft" @click="handleBack">
        <van-icon name="arrow-left" size="20" />
      </view>
      <view class="navbar-title">{{ title }}</view>
      <view class="navbar-right" v-if="showRight">
        <slot name="right"></slot>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  showLeft: {
    type: Boolean,
    default: true
  },
  showRight: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['back'])

const statusBarHeight = ref(0)

onMounted(() => {
  const systemInfo = uni.getSystemInfoSync()
  statusBarHeight.value = systemInfo.statusBarHeight || 0
})

function handleBack() {
  emit('back')
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.navbar {
  background-color: #ffffff;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;

  .navbar-content {
    display: flex;
    align-items: center;
    height: 88rpx;
    padding: 0 24rpx;

    .navbar-left {
      width: 60rpx;
      height: 88rpx;
      display: flex;
      align-items: center;
    }

    .navbar-title {
      flex: 1;
      text-align: center;
      font-size: 32rpx;
      font-weight: 500;
      color: #333333;
    }

    .navbar-right {
      width: 60rpx;
      height: 88rpx;
      display: flex;
      align-items: center;
      justify-content: flex-end;
    }
  }
}
</style>
