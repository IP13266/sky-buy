# 前端项目实施计划

## 项目结构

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

## 任务列表

- [x] 1. 初始化前端项目结构
  - 创建 frontend 目录和 package.json
  - 配置 uni-app + Vue3 依赖
  - 创建 pages.json 和 manifest.json
  - 创建 App.vue 和 main.js 入口文件

- [x] 2. 实现样式基础
  - [x] 2.1 创建 variables.scss 颜色变量
  - [x] 2.2 创建 common.scss 全局样式
  - [x] 2.3 配置全局样式

- [x] 3. 实现工具函数
  - [x] 3.1 创建 request.js 请求封装
  - [x] 3.2 创建 storage.js 本地存储工具

- [x] 4. 实现 Pinia Store
  - [x] 4.1 创建 user store
  - [x] 4.2 实现登录状态管理

- [x] 5. 实现 API 层
  - [x] 5.1 创建 user.js API
  - [x] 5.2 创建 address.js API

- [x] 6. 实现公共组件
  - [x] 6.1 创建 NavBar 导航栏组件
  - [x] 6.2 创建 AddressCard 地址卡片组件

- [x] 7. 实现登录页面
  - [x] 7.1 创建 login.vue 页面
  - [x] 7.2 实现微信登录按钮
  - [x] 7.3 实现账号密码登录表单

- [x] 8. 实现个人中心页面
  - [x] 8.1 创建 profile.vue 页面
  - [x] 8.2 实现用户信息展示
  - [x] 8.3 实现退出登录功能

- [x] 9. 实现地址列表页面
  - [x] 9.1 创建 address/list.vue 页面
  - [x] 9.2 实现地址列表展示
  - [x] 9.3 实现编辑/删除地址
  - [x] 9.4 实现新增地址入口

- [x] 10. 实现地址编辑页面
  - [x] 10.1 创建 address/edit.vue 页面
  - [x] 10.2 实现地址表单
  - [x] 10.3 实现省市区选择
  - [x] 10.4 实现保存功能

- [x] 11. 配置 Vite 代理
  - [x] 11.1 配置反向代理解决跨域
  - [x] 11.2 添加 allowedHosts 配置

- [x] 12. 检查点 - 确认前端项目完整
  - 确保所有文件已创建
  - 确保项目可编译运行
  - 如有问题请询问用户

- [ ]* 13. 页面功能测试（可选）
  - [ ]* 13.1 登录流程测试
  - [ ]* 13.2 地址管理测试
