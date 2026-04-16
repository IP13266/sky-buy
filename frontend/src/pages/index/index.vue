<template>
  <view class="index-page">
    <view class="header">
      <view class="location">
        <van-icon name="location-o" size="32rpx" />
        <text class="address-text">深圳市 南山区</text>
      </view>
    </view>

    <view class="search-bar">
      <van-search
        placeholder="搜索商家、商品"
        background="#ffffff"
        shape="round"
        disabled
        @click="handleSearchClick"
      />
    </view>

    <view class="content">
      <view class="banner-section">
        <swiper class="banner-swiper" indicator-dots autoplay circular>
          <swiper-item v-for="(banner, index) in banners" :key="index">
            <image class="banner-image" :src="banner" mode="aspectFill" />
          </swiper-item>
        </swiper>
      </view>

      <view class="category-section">
        <view class="category-grid">
          <view
            class="category-item"
            v-for="category in categories"
            :key="category.id"
            @click="handleCategoryClick(category)"
          >
            <image class="category-icon" :src="category.icon" mode="aspectFit" />
            <text class="category-name">{{ category.name }}</text>
          </view>
        </view>
      </view>

      <view class="recommend-section">
        <view class="section-header">
          <text class="section-title">推荐商家</text>
          <text class="section-more">查看更多</text>
        </view>
        <view class="shop-list">
          <view class="shop-item" v-for="shop in shops" :key="shop.id">
            <image class="shop-image" :src="shop.image" mode="aspectFill" />
            <view class="shop-info">
              <text class="shop-name">{{ shop.name }}</text>
              <text class="shop-desc">{{ shop.description }}</text>
              <view class="shop-meta">
                <text class="price">¥{{ shop.startPrice }}起送</text>
                <text class="distance">{{ shop.distance }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="tab-bar">
      <view class="tab-item active">
        <van-icon name="shop-o" size="48rpx" />
        <text class="tab-text">首页</text>
      </view>
      <view class="tab-item" @click="goToOrder">
        <van-icon name="orders-o" size="48rpx" />
        <text class="tab-text">订单</text>
      </view>
      <view class="tab-item" @click="goToProfile">
        <van-icon name="user-o" size="48rpx" />
        <text class="tab-text">我的</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { isLoggedIn } from '@/utils/storage'

const banners = ref([
  'https://picsum.photos/750/400?random=1',
  'https://picsum.photos/750/400?random=2',
  'https://picsum.photos/750/400?random=3'
])

const categories = ref([
  { id: 1, name: '美食', icon: '/static/category-food.png' },
  { id: 2, name: '甜点', icon: '/static/category-dessert.png' },
  { id: 3, name: '饮品', icon: '/static/category-drink.png' },
  { id: 4, name: '水果', icon: '/static/category-fruit.png' },
  { id: 5, name: '快餐', icon: '/static/category-fast.png' },
  { id: 6, name: '全部', icon: '/static/category-all.png' }
])

const shops = ref([
  {
    id: 1,
    name: '麦当劳',
    description: '麦乐送，送啥都快！',
    image: 'https://picsum.photos/200/200?random=10',
    startPrice: 20,
    distance: '1.2km'
  },
  {
    id: 2,
    name: '肯德基',
    description: '有家就有肯德基',
    image: 'https://picsum.photos/200/200?random=11',
    startPrice: 25,
    distance: '1.5km'
  }
])

function handleSearchClick() {
  uni.showToast({ title: '搜索功能开发中', icon: 'none' })
}

function handleCategoryClick(category) {
  uni.showToast({ title: `${category.name}分类开发中`, icon: 'none' })
}

function goToOrder() {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/user/login' })
    return
  }
  uni.showToast({ title: '订单功能开发中', icon: 'none' })
}

function goToProfile() {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/user/login' })
    return
  }
  uni.navigateTo({ url: '/pages/user/profile' })
}
</script>

<style lang="scss" scoped>
.index-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;

  .header {
    background-color: #ffffff;
    padding: 24rpx 32rpx;

    .location {
      display: flex;
      align-items: center;
      gap: 8rpx;

      .address-text {
        font-size: 28rpx;
        color: #333333;
      }
    }
  }

  .search-bar {
    background-color: #ffffff;
    padding: 0 24rpx 24rpx;
  }

  .content {
    .banner-section {
      .banner-swiper {
        height: 300rpx;

        .banner-image {
          width: 100%;
          height: 100%;
        }
      }
    }

    .category-section {
      background-color: #ffffff;
      padding: 32rpx 24rpx;

      .category-grid {
        display: grid;
        grid-template-columns: repeat(6, 1fr);
        gap: 24rpx;

        .category-item {
          display: flex;
          flex-direction: column;
          align-items: center;

          .category-icon {
            width: 80rpx;
            height: 80rpx;
            background-color: #f5f5f5;
            border-radius: 40rpx;
            margin-bottom: 12rpx;
          }

          .category-name {
            font-size: 24rpx;
            color: #666666;
          }
        }
      }
    }

    .recommend-section {
      margin-top: 24rpx;
      background-color: #ffffff;
      padding: 24rpx;

      .section-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 24rpx;

        .section-title {
          font-size: 32rpx;
          font-weight: bold;
          color: #333333;
        }

        .section-more {
          font-size: 24rpx;
          color: #999999;
        }
      }

      .shop-list {
        .shop-item {
          display: flex;
          padding: 24rpx 0;
          border-bottom: 1rpx solid #f5f5f5;

          &:last-child {
            border-bottom: none;
          }

          .shop-image {
            width: 160rpx;
            height: 160rpx;
            border-radius: 16rpx;
            background-color: #f5f5f5;
            margin-right: 24rpx;
          }

          .shop-info {
            flex: 1;
            display: flex;
            flex-direction: column;

            .shop-name {
              font-size: 30rpx;
              font-weight: 500;
              color: #333333;
              margin-bottom: 8rpx;
            }

            .shop-desc {
              font-size: 24rpx;
              color: #999999;
              margin-bottom: 12rpx;
            }

            .shop-meta {
              display: flex;
              align-items: center;
              gap: 24rpx;

              .price {
                font-size: 24rpx;
                color: #ff6b00;
              }

              .distance {
                font-size: 24rpx;
                color: #999999;
              }
            }
          }
        }
      }
    }
  }

  .tab-bar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 100rpx;
    background-color: #ffffff;
    display: flex;
    align-items: center;
    justify-content: space-around;
    border-top: 1rpx solid #f5f5f5;

    .tab-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      color: #999999;

      &.active {
        color: #ff6b00;
      }

      .tab-text {
        font-size: 22rpx;
        margin-top: 4rpx;
      }
    }
  }
}
</style>
