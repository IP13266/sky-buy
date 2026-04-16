# User Authentication Module

Feature Name: user-authentication
Updated: 2026-04-16

## Description

用户认证模块是外卖小程序的基础模块，负责用户的注册登录、个人信息管理、收货地址管理等功能。该模块为其他所有业务模块提供用户身份认证服务。

## Architecture

### System Context

```mermaid
graph LR
    A["微信小程序前端"] --> B["用户服务 User Service"]
    B --> C["MySQL 数据库"]
    B --> D["Redis 缓存"]
    E["微信服务器"] --> A
    E --> B
```

### Module Architecture

```mermaid
graph TD
    subgraph "Controller Layer"
        UC["UserController<br/>用户控制器"]
        AC["AddressController<br/>地址控制器"]
    end
    
    subgraph "Service Layer"
        US["UserService<br/>用户服务"]
        AS["AddressService<br/>地址服务"]
        JWTS["JwtService<br/>JWT服务"]
    end
    
    subgraph "Repository Layer"
        UM["UserMapper<br/>用户Mapper"]
        AM["AddressMapper<br/>地址Mapper"]
    end
    
    subgraph "Infrastructure"
        Redis["Redis<br/>缓存/Token存储"]
        MinIO["MinIO<br/>文件存储"]
    end
    
    UC --> US
    AC --> AS
    US --> UM
    AS --> AM
    US --> JWTS
    JWTS --> Redis
    US --> MinIO
```

### API Endpoints

```mermaid
graph LR
    subgraph "Public APIs (无需认证)"
        L1["POST /api/user/login/wechat<br/>微信登录"]
        L2["POST /api/user/login<br/>账号密码登录"]
        L3["POST /api/user/register<br/>用户注册"]
    end
    
    subgraph "Protected APIs (需要认证)"
        P1["GET /api/user/info<br/>获取用户信息"]
        P2["PUT /api/user/info<br/>更新用户信息"]
        P2A["POST /api/user/avatar<br/>上传头像"]
        A1["GET /api/address/list<br/>地址列表"]
        A2["POST /api/address<br/>新增地址"]
        A3["PUT /api/address<br/>更新地址"]
        A4["DELETE /api/address/{id}<br/>删除地址"]
        A5["PUT /api/address/default/{id}<br/>设置默认地址"]
    end
```

## Components and Interfaces

### 1. UserController

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | /api/user/login/wechat | 微信登录 | No |
| POST | /api/user/login | 账号密码登录 | No |
| POST | /api/user/register | 用户注册 | No |
| GET | /api/user/info | 获取用户信息 | Yes |
| PUT | /api/user/info | 更新用户信息 | Yes |
| POST | /api/user/avatar | 上传头像 | Yes |
| POST | /api/user/logout | 退出登录 | Yes |

### 2. AddressController

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | /api/address/list | 地址列表 | Yes |
| GET | /api/address/{id} | 地址详情 | Yes |
| POST | /api/address | 新增地址 | Yes |
| PUT | /api/address | 更新地址 | Yes |
| DELETE | /api/address/{id} | 删除地址 | Yes |
| PUT | /api/address/default/{id} | 设置默认地址 | Yes |

### 3. JwtService

```java
public interface JwtService {
    // 生成 Token
    String generateToken(Long userId, String openid);
    
    // 验证 Token
    Claims validateToken(String token);
    
    // 从 Token 获取用户 ID
    Long getUserIdFromToken(String token);
    
    // 刷新 Token
    String refreshToken(String token);
    
    // 移除 Token（退出登录）
    void removeToken(String token);
}
```

### 4. WeChatService

```java
public interface WeChatService {
    // 微信登录凭证校验，获取 openid
    String getOpenid(String code);
    
    // 校验 AccessToken 有效性
    boolean validateAccessToken(String accessToken, String openid);
}
```

## Data Models

### 1. UserEntity

```java
@TableName("sys_user")
public class UserEntity {
    private Long id;              // 用户ID
    private String openid;        // 微信openid
    private String phone;         // 手机号
    private String password;      // 密码（BCrypt加密）
    private String nickname;      // 昵称
    private String avatar;        // 头像URL
    private Integer gender;       // 性别：0-未知 1-男 2-女
    private Integer growValue;    // 成长值
    private Integer memberLevel;  // 会员等级
    private Integer status;       // 状态：0-正常 1-禁用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;      // 逻辑删除
}
```

### 2. UserAddressEntity

```java
@TableName("sys_user_address")
public class UserAddressEntity {
    private Long id;              // 地址ID
    private Long userId;          // 用户ID
    private String contactName;   // 联系人姓名
    private String contactPhone;  // 联系人手机号
    private String province;       // 省份
    private String city;           // 城市
    private String district;       // 区/县
    private String detailAddress;  // 详细地址
    private Integer isDefault;     // 是否默认：0-否 1-是
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;       // 逻辑删除
}
```

### 3. DTO/VO Objects

```java
// 微信登录请求
public class WechatLoginDTO {
    private String code;  // 微信登录凭证
}

// 账号登录请求
public class LoginDTO {
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @NotBlank(message = "密码不能为空")
    private String password;
}

// 注册请求
public class RegisterDTO {
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @NotBlank(message = "验证码不能为空")
    private String code;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度6-20位")
    private String password;
}

// 用户信息更新请求
public class UpdateUserInfoDTO {
    private String nickname;
    private Integer gender;
}

// 地址请求
public class AddressDTO {
    private Long id;  // 编辑时传入
    
    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;
    
    @NotBlank(message = "联系人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;
    
    @NotBlank(message = "省份不能为空")
    private String province;
    
    @NotBlank(message = "城市不能为空")
    private String city;
    
    @NotBlank(message = "区/县不能为空")
    private String district;
    
    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;
    
    private Integer isDefault;
}

// 统一响应
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
}
```

## Correctness Properties

### 1. Token 安全属性

- JWT token 必须包含 userId 和 exp（过期时间）声明
- Token 过期时间统一设置为 7 天
- Token 验证失败时返回 401 状态码

### 2. 密码安全属性

- 用户密码必须使用 BCrypt 加密存储
- 密码验证时使用 BCrypt 的 matches 方法校验
- 登录失败超过 5 次，锁定账号 30 分钟

### 3. 数据完整性属性

- 用户 openid 必须唯一
- 用户地址 userId + deleted 组合必须唯一（软删除不冲突）
- 每个用户只能有一个默认地址（is_default = 1）

### 4. 业务规则属性

- 用户收货地址上限为 10 个
- 删除默认地址后，系统自动将最早创建的地址设为新默认地址
- 会员等级根据成长值自动计算更新

## Error Handling

### 统一异常处理

| Exception | HTTP Status | Error Code | Message |
|-----------|-------------|------------|---------|
| BizException | 400 | 4xxx | 业务异常信息 |
| ValidationException | 400 | 4000 | 参数校验失败 |
| NotLoginException | 401 | 4001 | 未登录或登录已过期 |
| AccessDeniedException | 403 | 4003 | 无权限访问 |
| ResourceNotFoundException | 404 | 4004 | 资源不存在 |
| RateLimitException | 429 | 4029 | 请求过于频繁 |
| ServerException | 500 | 5000 | 服务器内部错误 |

### 业务异常码

| Error Code | Message | 说明 |
|------------|---------|------|
| 4001 | Token无效或已过期 | JWT 验证失败 |
| 4002 | 用户不存在 | 根据 ID 或 openid 查询用户为空 |
| 4003 | 手机号已注册 | 注册时手机号重复 |
| 4004 | 验证码错误或已过期 | 验证码校验失败 |
| 4005 | 密码错误，剩余X次机会 | 密码错误 |
| 4006 | 账号已被锁定 | 登录失败次数超限 |
| 4007 | 收货地址数量已达上限 | 地址数量超过 10 个 |
| 4008 | 收货地址不存在 | 地址 ID 不存在或不属于当前用户 |

## Database Schema

### sys_user 表

```sql
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
    `phone` VARCHAR(16) DEFAULT NULL COMMENT '手机号',
    `password` VARCHAR(128) DEFAULT NULL COMMENT '密码',
    `nickname` VARCHAR(32) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    `grow_value` INT DEFAULT 0 COMMENT '成长值',
    `member_level` TINYINT DEFAULT 1 COMMENT '会员等级',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_openid` (`openid`),
    UNIQUE INDEX `uk_phone` (`phone`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

### sys_user_address 表

```sql
CREATE TABLE `sys_user_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `contact_name` VARCHAR(32) NOT NULL COMMENT '联系人姓名',
    `contact_phone` VARCHAR(16) NOT NULL COMMENT '联系人手机号',
    `province` VARCHAR(32) NOT NULL COMMENT '省份',
    `city` VARCHAR(32) NOT NULL COMMENT '城市',
    `district` VARCHAR(32) NOT NULL COMMENT '区/县',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0-否 1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_user_default` (`user_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';
```

### login_log 表（用于记录登录历史和失败次数）

```sql
CREATE TABLE `sys_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `phone` VARCHAR(16) DEFAULT NULL COMMENT '手机号',
    `login_type` TINYINT NOT NULL COMMENT '登录类型：1-微信 2-密码',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(255) DEFAULT NULL COMMENT 'UserAgent',
    `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败 1-成功',
    `fail_reason` VARCHAR(128) DEFAULT NULL COMMENT '失败原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_phone_time` (`phone`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';
```

## Redis Key Design

| Key Pattern | Type | TTL | Description |
|-------------|------|-----|-------------|
| `user:token:{userId}` | String | 7天 | 用户 JWT token |
| `user:login:fail:{phone}` | String | 30分钟 | 登录失败次数计数器 |
| `user:login:lock:{phone}` | String | 30分钟 | 账号锁定标记 |
| `user:info:{userId}` | Hash | 1小时 | 用户信息缓存 |

## Test Strategy

### 单元测试覆盖

1. **JwtService 测试**
   - Token 生成格式验证
   - Token 验证通过场景
   - Token 过期场景
   - Token 被篡改场景

2. **UserService 测试**
   - 微信登录 - 新用户创建流程
   - 微信登录 - 老用户登录流程
   - 账号密码登录 - 成功场景
   - 账号密码登录 - 密码错误场景
   - 账号密码登录 - 账号锁定场景
   - 注册 - 手机号重复场景

3. **AddressService 测试**
   - 新增地址 - 默认地址设置逻辑
   - 删除地址 - 默认地址转移逻辑
   - 地址数量上限校验

### 集成测试覆盖

1. 微信登录完整流程测试
2. 登录认证拦截测试
3. 文件上传功能测试
