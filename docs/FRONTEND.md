---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 30460221008757c5b7204778f1c35a9b36d1301575f9de9d41090503fe23882626f667e0d802210095a5b40d97ee7064367673732d688a0475f9151f281e193a13a1df20c4685ef9
    ReservedCode2: 3046022100c301247131940f669c3996c67d5b7693ac73b86b57845d1636cda7ecd99931b9022100ab8154fd9495deed23f021bdccd0c5b73849ba73647a9072f4e3dc486cce3dff
---

# 前端开发规范

本文档定义小程序/前端开发的编码规范和最佳实践。

## 1. 技术选型

| 技术 | 说明 |
|------|------|
| 框架 | uni-app (Vue3语法) |
| UI组件 | Vant Weapp |
| 状态管理 | Pinia |
| 请求库 | uView/axios |
| 构建工具 | Vite |
| CSS预处理器 | SCSS |

## 2. 项目结构

```
frontend/
├── src/
│   ├── api/              # API接口定义
│   │   ├── user.js
│   │   ├── order.js
│   │   └── product.js
│   ├── components/       # 公共组件
│   │   ├── MyHeader.vue
│   │   └── ListItem.vue
│   ├── pages/            # 页面
│   │   ├── index/
│   │   │   └── index.vue
│   │   ├── user/
│   │   │   └── profile.vue
│   │   └── order/
│   │       └── detail.vue
│   ├── static/          # 静态资源
│   ├── store/           # 状态管理
│   │   └── user.js
│   ├── styles/          # 全局样式
│   │   ├── variables.scss
│   │   └── common.scss
│   ├── utils/           # 工具函数
│   │   ├── request.js   # 请求封装
│   │   └── storage.js   # 本地存储
│   ├── App.vue
│   └── main.js
├── pages.json
├── manifest.json
└── package.json
```

## 3. 组件规范

### 组件命名

- 业务组件：`XxxCard.vue`、`XxxList.vue`
- 基础组件：`BaseButton.vue`、`BaseInput.vue`
- 页面组件：`PageHeader.vue`

### 组件结构

```vue
<template>
  <view class="product-card">
    <image class="image" :src="product.image" mode="aspectFill" />
    <view class="content">
      <text class="title">{{ product.name }}</text>
      <text class="price">¥{{ product.price }}</text>
    </view>
  </view>
</template>

<script setup>
/**
 * 商品卡片组件
 * @displayName ProductCard
 */
defineProps({
  product: {
    type: Object,
    required: true
  }
})
</script>

<style lang="scss" scoped>
.product-card {
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;

  .image {
    width: 100%;
    height: 300rpx;
  }

  .content {
    padding: 20rpx;

    .title {
      font-size: 28rpx;
      color: #333;
    }

    .price {
      font-size: 32rpx;
      color: #ff6b00;
      font-weight: bold;
    }
  }
}
</style>
```

## 4. API调用规范

### 请求封装

```javascript
// utils/request.js
import { getToken } from './storage'

const baseURL = 'https://api.example.com'

export function request(options) {
  return new Promise((resolve, reject) => {
    const token = getToken()

    uni.request({
      url: baseURL + options.url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.data.code === 200) {
          resolve(res.data.data)
        } else {
          uni.showToast({ title: res.data.message, icon: 'none' })
          reject(res.data)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络请求失败', icon: 'none' })
        reject(err)
      }
    })
  })
}
```

### API定义

```javascript
// api/user.js
import { request } from '@/utils/request'

/**
 * 获取用户信息
 */
export function getUserInfo() {
  return request({
    url: '/api/user/info',
    method: 'GET'
  })
}

/**
 * 用户登录
 * @param {Object} data - { code: string }
 */
export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'POST',
    data
  })
}
```

## 5. 样式规范

### 类名命名（采用BEM）

```scss
// Block
.product-card { }

// Element
.product-card__image { }
.product-card__content { }
.product-card__title { }

// Modifier
.product-card--disabled { }
.product-card__image--large { }
```

### 颜色变量

```scss
// styles/variables.scss
$primary-color: #ff6b00;      // 主色调（食欲橙）
$secondary-color: #ffc300;   // 辅助色
$text-primary: #333333;      // 主要文字
$text-secondary: #666666;    // 次要文字
$text-light: #999999;        // 浅色文字
$border-color: #eeeeee;      // 边框色
$bg-color: #f5f5f5;          // 背景色
```

### 圆角规范

| 元素 | 圆角大小 |
|------|----------|
| 卡片 | 24rpx |
| 按钮 | 40rpx（胶囊感） |
| 输入框 | 8rpx |
| 图片 | 12rpx |

### 字体规范

- 价格/优惠数字使用 **DIN** 加粗字体
- 标题：32rpx，加粗
- 正文：28rpx
- 辅助文字：24rpx

## 6. 微信小程序特定规范

### 登录流程

```javascript
async function wxLogin() {
  // 1. 获取微信登录code
  const { code } = await uni.login({ provider: 'weixin' })

  // 2. 发送到后端换取openid和Token
  const { token, userInfo } = await login({ code })

  // 3. 存储Token
  uni.setStorageSync('token', token)
  uni.setStorageSync('userInfo', userInfo)

  return userInfo
}
```

### 页面路径配置

- 页面文件放在 `pages/` 目录下
- 在 `pages.json` 中注册页面
- 路径使用小写字母和斜杠

## 7. 禁止事项

1. **严禁**在组件中直接修改 props
2. **严禁**在模板中使用复杂计算，优先使用 computed
3. **严禁**在页面 onLoad 后直接操作 UI
4. **严禁**使用行内样式替代 scoped style
5. **严禁**忽略请求错误处理
6. **严禁**在生产环境开启 vconsole
7. **严禁**硬编码 API 地址，使用环境变量
8. **严禁**存储敏感信息到本地（Token除外）
