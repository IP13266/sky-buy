<template>
  <view class="address-card" @click="handleClick">
    <view class="card-content">
      <view class="contact-info">
        <text class="contact-name">{{ address.contactName }}</text>
        <text class="contact-phone">{{ address.contactPhone }}</text>
      </view>
      <view class="address-detail">
        {{ fullAddress }}
      </view>
      <view class="card-footer" v-if="showActions">
        <view class="default-tag" v-if="address.isDefault === 1">默认</view>
        <view class="actions" @click.stop>
          <text class="action-btn" @click="handleEdit">编辑</text>
          <text class="action-btn delete" @click="handleDelete">删除</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  address: {
    type: Object,
    required: true
  },
  showActions: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['click', 'edit', 'delete'])

const fullAddress = computed(() => {
  const { province, city, district, detailAddress } = props.address
  return `${province}${city}${district}${detailAddress}`
})

function handleClick() {
  emit('click', props.address)
}

function handleEdit() {
  emit('edit', props.address)
}

function handleDelete() {
  emit('delete', props.address)
}
</script>

<style lang="scss" scoped>
.address-card {
  background-color: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;

  .card-content {
    .contact-info {
      display: flex;
      align-items: center;
      margin-bottom: 16rpx;

      .contact-name {
        font-size: 32rpx;
        font-weight: 500;
        color: #333333;
        margin-right: 24rpx;
      }

      .contact-phone {
        font-size: 28rpx;
        color: #666666;
      }
    }

    .address-detail {
      font-size: 28rpx;
      color: #666666;
      line-height: 1.5;
      margin-bottom: 16rpx;
    }

    .card-footer {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding-top: 16rpx;
      border-top: 1rpx solid #eeeeee;

      .default-tag {
        background-color: #fff5e6;
        color: #ff6b00;
        font-size: 22rpx;
        padding: 4rpx 12rpx;
        border-radius: 8rpx;
      }

      .actions {
        display: flex;
        gap: 32rpx;

        .action-btn {
          font-size: 28rpx;
          color: #666666;

          &.delete {
            color: #ff4d4f;
          }
        }
      }
    }
  }
}
</style>
