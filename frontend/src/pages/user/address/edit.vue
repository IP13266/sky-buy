<template>
  <view class="address-edit-page">
    <NavBar :title="isEdit ? '编辑地址' : '新增地址'" @back="handleBack" />

    <view class="form-content">
      <van-cell-group>
        <van-field
          v-model="formData.contactName"
          label="联系人"
          placeholder="请输入联系人姓名"
          :rules="[{ required: true, message: '请输入联系人姓名' }]"
        />
        <van-field
          v-model="formData.contactPhone"
          label="手机号"
          placeholder="请输入手机号"
          :rules="[{ required: true, message: '请输入手机号' }]"
        />
        <van-field
          v-model="formData.detailAddress"
          label="详细地址"
          placeholder="请输入详细地址"
          :rules="[{ required: true, message: '请输入详细地址' }]"
        />
      </van-cell-group>

      <view class="region-picker">
        <view class="picker-label">省市区</view>
        <picker
          mode="region"
          :value="region"
          @change="handleRegionChange"
        >
          <view class="picker-value">
            {{ regionDisplay || '请选择省市区' }}
            <van-icon name="arrow" size="32rpx" color="#cccccc" />
          </view>
        </picker>
      </view>

      <view class="default-switch">
        <view class="switch-label">设为默认地址</view>
        <van-switch
          v-model="formData.isDefault"
          active-color="#ff6b00"
          inactive-color="#eeeeee"
          size="36rpx"
        />
      </view>

      <view class="form-actions">
        <button
          class="btn-primary"
          @click="handleSave"
          :loading="loading"
        >
          保存
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onLoad } from 'vue'
import NavBar from '@/components/NavBar.vue'
import { createAddress, updateAddress, getAddressDetail } from '@/api/address'

const isEdit = computed(() => !!addressId.value)
const addressId = ref(null)
const loading = ref(false)
const region = ref([])

const formData = ref({
  contactName: '',
  contactPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: false
})

const regionDisplay = computed(() => {
  if (region.value.length === 3) {
    return region.value.join('')
  }
  return ''
})

onLoad((options) => {
  if (options.id) {
    addressId.value = options.id
    fetchAddressDetail(options.id)
  }
})

async function fetchAddressDetail(id) {
  try {
    const detail = await getAddressDetail(id)
    formData.value = {
      ...detail,
      isDefault: detail.isDefault === 1
    }
    region.value = [detail.province, detail.city, detail.district]
  } catch (e) {
    console.error('获取地址详情失败', e)
  }
}

function handleBack() {
  uni.navigateBack()
}

function handleRegionChange(e) {
  const values = e.detail.value
  region.value = values
  formData.value.province = values[0]
  formData.value.city = values[1]
  formData.value.district = values[2]
}

async function handleSave() {
  if (!validateForm()) {
    return
  }

  loading.value = true
  try {
    const data = {
      ...formData.value,
      isDefault: formData.value.isDefault ? 1 : 0
    }

    if (isEdit.value) {
      data.id = addressId.value
      await updateAddress(data)
    } else {
      await createAddress(data)
    }

    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e) {
    console.error('保存地址失败', e)
  } finally {
    loading.value = false
  }
}

function validateForm() {
  if (!formData.value.contactName) {
    uni.showToast({ title: '请输入联系人姓名', icon: 'none' })
    return false
  }
  if (!formData.value.contactPhone) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return false
  }
  if (!formData.value.province || !formData.value.city || !formData.value.district) {
    uni.showToast({ title: '请选择省市区', icon: 'none' })
    return false
  }
  if (!formData.value.detailAddress) {
    uni.showToast({ title: '请输入详细地址', icon: 'none' })
    return false
  }
  return true
}
</script>

<style lang="scss" scoped>
.address-edit-page {
  min-height: 100vh;
  background-color: #f5f5f5;

  .form-content {
    padding-top: 120rpx;

    .region-picker {
      background-color: #ffffff;
      padding: 24rpx 32rpx;
      margin-top: 24rpx;

      .picker-label {
        font-size: 28rpx;
        color: #333333;
        margin-bottom: 16rpx;
      }

      .picker-value {
        display: flex;
        align-items: center;
        justify-content: space-between;
        font-size: 28rpx;
        color: #666666;
      }
    }

    .default-switch {
      background-color: #ffffff;
      padding: 24rpx 32rpx;
      margin-top: 24rpx;
      display: flex;
      align-items: center;
      justify-content: space-between;

      .switch-label {
        font-size: 28rpx;
        color: #333333;
      }
    }

    .form-actions {
      padding: 48rpx 32rpx;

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
