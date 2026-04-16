---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3046022100a36e2128639ee0265834140ce96669650bdae8c13539f440f08351885eef37f4022100f7f98b7488ff8aa84580b5b7a5dcb25cabbd13fb9fba51c97b1771afe14d99ef
    ReservedCode2: 3045022071f28ea63ff69d4a829bcd59c6453d489e1f04d9d4336ed720ce7f47ec5766a5022100830d562f4c732406cdeacf8da78744dcbe132c776c784d9227c9b62f81b45df8
---

# 数据库设计规范

本文档定义数据库设计标准和命名规范。

## 1. 命名规范

### 表命名

| 规则 | 说明 |
|------|------|
| 统一小写 | 使用小写字母 |
| 使用下划线 | 单词间用 `_` 分隔 |
| 缩写规范 | 常用缩写：user→usr, order→ord |
| 前缀规则 | 可按模块添加前缀：`sys_`, `ord_` |

### 命名示例

```sql
-- 用户相关
sys_user          -- 用户表
sys_user_address  -- 用户地址表
sys_user_cart     -- 用户购物车

-- 订单相关
ord_order         -- 订单主表
ord_order_item    -- 订单明细表

-- 商品相关
prd_product       -- 商品表
prd_category      -- 商品分类表
```

### 字段命名

| 类型 | 规范 | 示例 |
|------|------|------|
| 主键 | `id` | `id BIGINT PK` |
| 外键 | `{表名}_id` | `user_id BIGINT` |
| 时间创建 | `create_time` | `create_time DATETIME` |
| 时间更新 | `update_time` | `update_time DATETIME` |
| 逻辑删除 | `deleted` | `deleted TINYINT` |
| 状态 | `status` | `status TINYINT` |
| 排序 | `sort` | `sort INT` |

## 2. 字段类型规范

### 常用字段类型

| 场景 | 推荐类型 | 说明 |
|------|----------|------|
| 主键ID | BIGINT | 自增主键 |
| 状态标识 | TINYINT | 0/1 表示状态 |
| 金额 | DECIMAL(10,2) | 精确小数 |
| 枚举值 | TINYINT | 1,2,3 表示类型 |
| 时间 | DATETIME | 精确到秒 |
| 短文本 | VARCHAR(255) | 名称、标题 |
| 长文本 | TEXT | 描述、备注 |
| JSON数据 | JSON | 扩展字段 |

### 避免使用的类型

- FLOAT / DOUBLE（精度问题）
- BLOB（大文件存储用OSS）
- YEAR / TIME（业务场景少用）

## 3. 索引规范

### 索引命名

```sql
-- 主键索引
PRIMARY KEY (`id`)

-- 普通索引
INDEX idx_user_id (`user_id`)

-- 唯一索引
UNIQUE INDEX uk_phone (`phone`)
```

### 索引创建原则

| 场景 | 建议 |
|------|------|
| WHERE条件 | 频繁查询的字段建索引 |
| ORDER BY | 排序字段建索引 |
| JOIN | 关联字段建索引 |
| 唯一查询 | 建唯一索引 |
| 组合索引 | 考虑最左前缀原则 |

### 组合索引示例

```sql
-- 查询：WHERE status = 1 AND create_time > '2024-01-01'
-- 建议索引
INDEX idx_status_time (`status`, `create_time`)
```

## 4. 表设计模板

```sql
CREATE TABLE `ord_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付 1-已支付 2-已完成 3-已取消',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_order_no` (`order_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

## 5. 禁止事项

1. **严禁**使用中文表名或字段名
2. **严禁**在数据库层面做计算（用应用层）
3. **严禁**字段超过20个（考虑拆分）
4. **严禁**使用外键约束（用应用层控制）
5. **严禁**不建索引直接上线
6. **严禁**SELECT * 查询
7. **严禁**在高峰期执行大批量更新
8. **严禁**不设置字符集为 utf8mb4
