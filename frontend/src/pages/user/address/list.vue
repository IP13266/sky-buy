<template>
  <view class="address-list-page">
    <NavBar title="收货地址" @back="handleBack" />

    <view class="address-content">
      <view class="address-list" v-if="addressList.length > 0">
        <AddressCard
          v-for="address in addressList"
          :key="address.id"
          :address="address"
          @edit="handleEdit"
          @delete="handleDelete"
        />
      </view>

      <view class="empty-state" v-else>
        <van-empty description="暂无收货地址" />
      </view>

      <view class="bottom-actions">
        <button class="btn-primary" @click="handleAdd">新增收货地址</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onShow } from 'vue'
import NavBar from '@/components/NavBar.vue'
import AddressCard from '@/components/AddressCard.vue'
import { getAddressList, deleteAddress } from '@/api/address'

const addressList = ref([])

onShow(() => {
  fetchAddressList()
})

async function fetchAddressList() {
  try {
    const list = await getAddressList()
    addressList.value = list || []
  } catch (e) {
    console.error('获取地址列表失败', e)
  }
}

function handleBack() {
  uni.navigateBack()
}

function handleAdd() {
  uni.navigateTo({ url: '/pages/user/address/edit' })
}

function handleEdit(address) {
  uni.navigateTo({
    url: `/pages/user/address/edit?id=${address.id}`
  })
}

function handleDelete(address) {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除该地址吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteAddress(address.id)
          uni.showToast({ title: '删除成功', icon: 'success' })
          fetchAddressList()
        } catch (e) {
          console.error('删除地址失败', e)
        }
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.address-list-page {
  min-height: 100vh;
  background-color: #f5f5f5;

  .address-content {
    padding-top: 120rpx;
    padding-bottom: 160rpx;

    .address-list {
      padding: 24rpx;
    }

    .empty-state {
      padding-top: 200rpx;
    }

    .bottom-actions {
      position: fixed;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 24rpx;
      background-color: #ffffff;
      box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);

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
  }
}
</style>
