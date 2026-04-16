# Frontend App Module

Feature Name: frontend-app
Updated: 2026-04-16

## Description

外卖小程序 C 端前端项目，基于 uni-app (Vue3) + Vant Weapp 开发，负责用户界面展示和交互。

## Technology Stack

| 技术 | 说明 |
|------|------|
| 框架 | uni-app (Vue3 语法) |
| UI 组件 | Vant Weapp |
| 状态管理 | Pinia |
| 请求库 | uni.request 封装 |
| CSS 预处理器 | SCSS |
| 构建工具 | Vite |

## Project Structure

```
frontend/
├── src/
│   ├── api/              # API接口定义
│   │   ├── user.js
│   │   └── address.js
│   ├── components/       # 公共组件
│   │   ├── NavBar.vue
│   │   └── AddressCard.vue
│   ├── pages/            # 页面
│   │   ├── user/
│   │   │   ├── login.vue
│   │   │   ├── profile.vue
│   │   │   └── address/
│   │   │       ├── list.vue
│   │   │       └── edit.vue
│   │   └── index/
│   │       └── index.vue
│   ├── static/          # 静态资源
│   ├── store/           # 状态管理
│   │   └── user.js
│   ├── styles/          # 全局样式
│   │   ├── variables.scss
│   │   └── common.scss
│   ├── utils/           # 工具函数
│   │   ├── request.js
│   │   └── storage.js
│   ├── App.vue
│   └── main.js
├── pages.json
├── manifest.json
└── package.json
```

## Pages

### 1. 登录页 /pages/user/login

- 微信登录按钮
- 手机号密码登录表单
- 注册链接

### 2. 个人中心页 /pages/user/profile

- 用户头像、昵称、会员等级
- 编辑个人信息入口
- 收货地址管理入口
- 退出登录按钮

### 3. 地址列表页 /pages/user/address/list

- 地址列表展示
- 默认地址标记
- 新增地址入口
- 编辑/删除地址

### 4. 地址编辑页 /pages/user/address/edit

- 新增/编辑地址表单
- 联系人、手机号、省市区、详细地址
- 设置默认地址开关

## Components

### NavBar

自定义导航栏组件

### AddressCard

地址卡片组件，展示单个地址信息

## API Integration

### 请求封装

```javascript
// utils/request.js
const baseURL = 'http://localhost:8080'

export function request(options) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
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

### User API

```javascript
// api/user.js
import { request } from '@/utils/request'

export function wechatLogin(code) {
  return request({
    url: '/api/user/login/wechat',
    method: 'POST',
    data: { code }
  })
}

export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'POST',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/api/user/info',
    method: 'GET'
  })
}
```

### Address API

```javascript
// api/address.js
import { request } from '@/utils/request'

export function getAddressList() {
  return request({
    url: '/api/address/list',
    method: 'GET'
  })
}

export function createAddress(data) {
  return request({
    url: '/api/address',
    method: 'POST',
    data
  })
}
```

## Style Guide

### 颜色变量

```scss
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
| 按钮 | 40rpx |
| 输入框 | 8rpx |
| 图片 | 12rpx |
