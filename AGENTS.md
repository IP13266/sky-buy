---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: 8e6d9a0e65e91d6783011bad2a37d297
    PropagateID: 8e6d9a0e65e91d6783011bad2a37d297
    ReservedCode1: 304502205d0de7f1e14f3d00f7c636789ff54710a585991d9662f51f76354f1d2006510902210085f5efcf1295c6a17f3b035b289ea94be1a95b2ffbf760bedece5ac7742b7bcc
    ReservedCode2: 3046022100c56bd4ec44c264db9e150ba31ab98bcd0031d545693d6aaef77dab24e7b7102102210086a91b946bf9c29a00afc179837bb90a9700a4751b3337549c2541d6900a8990
---

# AI 开发助手规则手册

> 本项目是一个类似苍穹外卖的微信小程序（C端）全栈项目，采用 Java + Vue 技术栈。

---

## 项目概览

| 属性 | 说明 |
|------|------|
| 项目名称 | 外卖小程序 C 端 |
| 技术栈 | Java (Spring Boot) + Vue3 (uni-app) |
| 团队规模 | 3-5 人协作开发 |

---

## 技术栈概览

本项目使用以下核心技术栈：

| 层级 | 技术 | 详细说明 |
|------|------|----------|
| 后端核心 | Spring Boot 3.x | 单体应用框架 |
| ORM | MyBatis+MyBatis-Plus | 数据访问层 |
| 数据库 | MySQL8+ | 主数据存储 |
| 缓存 | Redis | 热点数据、分布式锁 |
| 消息队列 | RabbitMQ | 异步处理、订单超时 |
| 搜索引擎 | Elasticsearch | 商品/餐厅搜索 |
| 支付 | 微信支付 SDK | 小程序支付集成 |
| 地图服务 | 腾讯地图 API | 定位、距离计算 |
| 文件存储 | MinIO | 图片、文件存储 |
| 安全 | JWT / Spring Security | 认证授权 |
| API 文档 | Knife4j | 接口文档 |
| 前端框架 | uni-app (Vue3) | 跨端框架 |
| UI 组件 | Vant Weapp | 小程序 UI 库 |

> **详细技术栈信息**：请查看 [docs/TECH_STACK.md](docs/TECH_STACK.md)

---

## 文档目录索引

### 📋 开发规范

| 文档 | 说明 |
|------|------|
| [docs/BACKEND.md](docs/BACKEND.md) | **后端开发规范** - 项目结构、命名规范、代码示例、Git 提交规范 |
| [docs/FRONTEND.md](docs/FRONTEND.md) | **前端开发规范** - 组件规范、API 调用、样式规范、微信登录 |
| [docs/GIT.md](docs/GIT.md) | **Git 工作流程** - 分支策略、提交规范、代码审查、版本发布 |

### 🔐 安全相关

| 文档 | 说明 |
|------|------|
| [docs/SECURITY.md](docs/SECURITY.md) | **安全开发规范** - 认证授权、接口安全、数据脱敏、支付安全 |

### 🗄️ 数据库

| 文档 | 说明 |
|------|------|
| [docs/DATABASE.md](docs/DATABASE.md) | **数据库设计规范** - 命名规范、字段类型、索引设计 |

### 🏗️ 架构设计

| 文档 | 说明 |
|------|------|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | **系统架构设计** - 整体架构、核心模块、数据流向、缓存策略 |

---

## 快速索引

### 按任务类型查询

| 任务类型 | 查看文档 |
|----------|----------|
| 写后端代码 | [docs/BACKEND.md](docs/BACKEND.md) |
| 写前端代码 | [docs/FRONTEND.md](docs/FRONTEND.md) |
| 数据库操作 | [docs/DATABASE.md](docs/DATABASE.md) |
| 安全相关 | [docs/SECURITY.md](docs/SECURITY.md) |
| Git 操作 | [docs/GIT.md](docs/GIT.md) |
| 架构问题 | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| 技术选型 | [docs/TECH_STACK.md](docs/TECH_STACK.md) |

---

## 代码规范摘要

### 后端命名规范

```
类命名：XxxController, XxxService, XxxMapper, XxxEntity
方法命名：insert/get/list/page/delete/update
表命名：小写下划线，如 sys_user, ord_order
字段命名：小写下划线，如 user_name, create_time
```

### 前端命名规范

```
组件：PascalCase，如 ProductCard.vue
工具函数：camelCase，如 request.js
样式类：BEM 规范，如 .product-card__title--active
页面路径：小写斜杠，如 pages/user/profile
```

### Git 提交格式

```
<type>(<scope>): <subject>
type: feat | fix | docs | style | refactor | test | chore
示例：feat(user): 添加用户注册接口
```

---

## 禁止事项

1. **严禁**硬编码敏感信息（密码、密钥）
2. **严禁**使用 SELECT * 查询
3. **严禁**在循环中进行数据库操作
4. **严禁**客户端存储密钥
5. **严禁**跳过签名验证处理支付回调
6. **严禁**不校验参数直接操作数据库
7. **严禁**在 URL 中传递敏感参数
8. **严禁**使用 HTTP 协议传输数据
9. **严禁**组件中直接修改 props
10. **严禁**不建索引直接上线

> 更多禁止事项请查看各详细文档。

---

## 核心功能模块

| 功能 | 优先级 | 关键技术 |
|------|--------|----------|
| 微信登录 | 高 | wx.login → openid → JWT |
| 商品展示 | 高 | 分类查询、Redis 缓存热门商品 |
| 购物车 | 高 | Redis Hash 存储 |
| 下单 | 高 | 分布式锁防超卖、事务一致性 |
| 订单状态流转 | 高 | 状态机 + 延时消息超时取消 |
| 支付 | 低 | 微信支付统一下单 API |
| 实时配送 | 低 | WebSocket 推送骑手位置 |

---

## 小程序 UI 规范

| 元素 | 规范 |
|------|------|
| 主色调 | 食欲橙 + 白色，刺激下单 |
| 卡片圆角 | 24rpx |
| 按钮圆角 | 40rpx（胶囊感） |
| 价格字体 | DIN 加粗字体 |

---

## 环境配置

| 环境 | 用途 |
|------|------|
| dev | 本地开发 |
| test | 测试环境 |
| pre | 预发布环境 |
| prod | 生产环境 |

---

## 版本要求

| 组件 | 最低版本 | 推荐版本 |
|------|----------|----------|
| JDK | 17 | 21 |
| Node.js | 18 | 20 LTS |
| MySQL | 8.0 | 8.0.35+ |
| Redis | 6.0 | 7.2+ |
| RabbitMQ | 3.11 | 3.12+ |
| ES | 8.0 | 8.11+ |

---

## 协作要求

1. **分支管理**：使用 feature/xxx 分支开发，合并前必须 code review
2. **提交规范**：遵循 Git 提交格式，关联 Issue
3. **代码审查**：检查功能、代码规范、性能、安全
4. **测试要求**：功能必须测试通过后再合并

---

## 更新日志

| 版本 | 日期 | 说明 |
|------|------|------|
| v1.0.0 | - | 初始版本，定义基础规范 |

---

> 本文档为目录索引，详细规范请查看 docs/ 目录下的对应文档。
> 如有疑问，请联系项目负责人。
