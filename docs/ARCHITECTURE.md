---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3045022066dc479e691398bcaef4f93b4a30406e2e4434ea9a513fed6ab9caa5c74a6a20022100ae61d1f8504830bb8778037fcb6767f9f27923218bb8c7dcd6b1ca86150bd123
    ReservedCode2: 304502205c204b5826c6228d7c52c3281784a6adf98c269074f22578d20c3e3969e45af5022100cb9e33fac216c5cc4200cfe9397e1324a9dbffec49a3acf0cc494efcc8a528ff
---

# 系统架构设计

本文档定义项目的整体架构设计和技术决策。

## 1. 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                      微信小程序 (C端)                         │
│              uni-app/Vue3 + Vant Weapp                       │
└─────────────────────────────────────────────────────────────┘
                              │
                    HTTPS / WebSocket
                              │
┌─────────────────────────────────────────────────────────────┐
│                    网关层 (Gateway)                          │
│              Nginx + Spring Cloud Gateway                     │
│           限流 / 鉴权 / 路由 / 负载均衡                        │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                    后端服务 (Spring Boot)                     │
│  ┌─────────┐ ┌─────────┐ ┌────────┐ ┌─────────┐            │
│  │用户服务 │ │商品服务 │ │订单服务 │ │支付服务 │            │
│  └─────────┘ └─────────┘ └────────┘ └─────────┘            │
│  ┌─────────┐ ┌─────────┐ ┌────────┐ ┌─────────┐            │
│  │营销服务 │ │配送服务 │ │搜索服务 │ │通知服务 │            │
│  └─────────┘ └─────────┘ └────────┘ └─────────┘            │
└─────────────────────────────────────────────────────────────┘
           │              │              │
           ▼              ▼              ▼
    ┌──────────┐   ┌──────────┐   ┌──────────┐
    │  MySQL   │   │  Redis   │   │ RabbitMQ │
    │ (主库)   │   │  (缓存)  │   │  (消息)  │
    └──────────┘   └──────────┘   └──────────┘
           │
           ▼
    ┌──────────┐   ┌──────────┐
    │ Elasticsearch│ │  MinIO  │
    │  (搜索)  │   │ (文件)  │
    └──────────┘   └──────────┘
```

## 2. 核心模块

### 用户服务 (user-service)

| 功能 | 说明 |
|------|------|
| 微信登录 | wx.login → openid → JWT |
| 注册/登录 | 账号密码、手机号登录 |
| 个人信息 | 头像、昵称、性别 |
| 地址管理 | 增删改查收货地址 |
| 会员等级 | 成长值、会员权益 |

### 商品服务 (product-service)

| 功能 | 说明 |
|------|------|
| 分类管理 | 商品分类树 |
| 商品列表 | 分页、筛选、排序 |
| 商品详情 | 规格、价格、库存 |
| 搜索服务 | ES全文搜索 |

### 订单服务 (order-service)

| 功能 | 说明 |
|------|------|
| 创建订单 | 校验库存、计算价格 |
| 订单支付 | 调起微信支付 |
| 订单取消 | 用户取消 / 超时取消 |
| 订单完成 | 确认收货 |

### 支付服务 (pay-service)

| 功能 | 说明 |
|------|------|
| 统一下单 | 微信支付预下单 |
| 支付回调 | 异步通知处理 |
| 退款处理 | 申请退款、退款回调 |
| 对账服务 | 日对账、月对账 |

### 营销服务 (marketing-service)

| 功能 | 说明 |
|------|------|
| 优惠券 | 领取、使用、退回 |
| 满减活动 | 阶梯满减 |
| 限时折扣 | 促销价 |
| 积分系统 | 积分获取、消耗 |

### 配送服务 (delivery-service)

| 功能 | 说明 |
|------|------|
| 骑手调度 | 分配配送员 |
| 路径规划 | 配送路线优化 |
| 实时跟踪 | WebSocket推送位置 |
| 配送完成 | 更新订单状态 |

## 3. 数据流向

### 用户下单流程

```
1. 用户选择商品 → 加入购物车（Redis Hash）
2. 提交订单 → 校验库存（Redis分布式锁）
3. 发起支付 → 微信支付预下单
4. 支付成功 → 扣减库存、创建订单
5. 订单超时未支付 → 延时消息取消订单、释放库存
6. 商家接单 → 分配骑手
7. 骑手配送 → WebSocket推送位置
8. 配送完成 → 用户确认收货
```

### 消息队列使用

| 场景 | 队列名称 | 说明 |
|------|----------|------|
| 订单超时 | order.cancel.delay | 延时30分钟取消未支付订单 |
| 库存释放 | order.stock.release | 订单取消后释放库存 |
| 支付通知 | pay.notify | 支付结果异步通知 |
| 配送状态 | delivery.status | 配送状态变更推送 |
| 短信通知 | sms.send | 短信发送队列 |

## 4. 缓存策略

### 缓存场景

| 数据类型 | 缓存Key | TTL | 说明 |
|----------|---------|-----|------|
| 商品信息 | `product:{id}` | 1小时 | 商品详情缓存 |
| 商品列表 | `product:list:{categoryId}` | 5分钟 | 分类商品列表 |
| 热门商品 | `product:hot` | 10分钟 | 热销榜单 |
| 用户Token | `user:token:{userId}` | 7天 | 用户登录态 |
| 购物车 | `cart:{userId}` | 30天 | 用户购物车 |
| 库存锁 | `stock:lock:{productId}` | 5分钟 | 分布式锁 |

### 缓存穿透

```java
// 空值缓存，防止穿透
public ProductVO getProduct(Long id) {
    String key = "product:" + id;
    ProductVO product = redis.get(key);

    if (product == null) {
        // 从数据库查询
        product = productMapper.selectById(id);

        // 空值也缓存，短TTL
        if (product == null) {
            redis.set(key, "", Duration.ofMinutes(5));
        } else {
            redis.set(key, product, Duration.ofHours(1));
        }
    }

    return product;
}
```

### 缓存击穿

```java
// 互斥锁，防止击穿
public ProductVO getProduct(Long id) {
    String key = "product:" + id;
    String lockKey = "lock:product:" + id;

    // 尝试获取锁
    if (redisLock.tryLock(lockKey, 10, TimeUnit.SECONDS)) {
        try {
            // 双重检查
            ProductVO product = redis.get(key);
            if (product == null) {
                product = productMapper.selectById(id);
                redis.set(key, product, Duration.ofHours(1));
            }
            return product;
        } finally {
            redisLock.unlock(lockKey);
        }
    }

    // 等待后重试
    return getProduct(id);
}
```

## 5. 高可用设计

### 服务治理

| 机制 | 说明 |
|------|------|
| 服务注册发现 | Nacos / Consul |
| 负载均衡 | Ribbon / Spring Cloud LoadBalancer |
| 熔断降级 | Sentinel / Resilience4j |
| 限流 | Sentinel / Gateway限流 |
| 链路追踪 | SkyWalking / Zipkin |

### 数据库高可用

```yaml
# 主从复制配置
MySQL:
  master:
    host: 192.168.1.10
  slave:
    host: 192.168.1.11
  # 使用 ShardingSphere 分库分表
```

### Redis高可用

```yaml
Redis:
  mode: Cluster
  nodes:
    - 192.168.1.20:6379
    - 192.168.1.21:6379
    - 192.168.1.22:6379
```
