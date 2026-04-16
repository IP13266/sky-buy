# Requirements Document

## Introduction

本文档定义外卖小程序 C 端用户模块的功能需求，包括微信登录、注册登录、个人信息管理、地址管理等核心功能。

## Glossary

- **openid**: 微信用户唯一标识
- **JWT**: JSON Web Token，用于用户身份认证
- **收货地址**: 用户设置的配送地址信息
- **会员等级**: 用户成长值对应的等级体系

## Requirements

### Requirement 1: 微信登录

**User Story:** 作为微信小程序用户，我希望使用微信一键登录，以便快速进入应用

#### Acceptance Criteria

1. WHEN 用户打开小程序并点击"微信登录"按钮，系统 SHALL 调用 `wx.login()` 获取临时登录凭证 code
2. WHEN 用户授权后，系统 SHALL 将 code 发送至后端换取 openid 和 session_key
3. WHEN 后端成功获取 openid，系统 SHALL 创建或查询用户记录并生成 JWT token
4. WHEN JWT token 生成成功，系统 SHALL 返回 token 和用户基本信息给前端
5. WHILE 用户已登录状态，前端 SHALL 在每次请求中携带 JWT token 进行接口调用

### Requirement 2: 账号密码登录

**User Story:** 作为已有账号的用户，我希望使用手机号和密码登录，以便在微信环境外也能使用

#### Acceptance Criteria

1. WHEN 用户输入手机号和密码并提交登录，系统 SHALL 验证手机号格式和密码是否正确
2. WHEN 登录信息验证通过，系统 SHALL 返回 JWT token 和用户基本信息
3. IF 密码错误次数超过 5 次，系统 SHALL 锁定账号 30 分钟
4. IF 手机号未注册，系统 SHALL 返回"该手机号未注册"提示

### Requirement 3: 用户注册

**User Story:** 作为新用户，我希望完成注册，以便使用完整的用户功能

#### Acceptance Criteria

1. WHEN 用户输入手机号、验证码和密码并提交注册，系统 SHALL 验证手机号格式和密码强度
2. WHEN 验证码验证通过，系统 SHALL 创建用户记录并返回登录成功
3. IF 手机号已被注册，系统 SHALL 返回"该手机号已注册"提示
4. IF 验证码错误或过期，系统 SHALL 返回"验证码错误或已过期"提示

### Requirement 4: 个人信息管理

**User Story:** 作为登录用户，我希望管理我的个人信息，以便更新我的账号资料

#### Acceptance Criteria

1. WHEN 用户查看个人信息页面，系统 SHALL 显示头像、昵称、性别、手机号等信息
2. WHEN 用户修改昵称并保存，系统 SHALL 更新用户昵称并返回成功
3. WHEN 用户修改头像并上传图片，系统 SHALL 上传图片至 MinIO 并更新头像 URL
4. WHEN 用户修改性别并保存，系统 SHALL 更新用户性别并返回成功
5. IF 用户修改手机号，系统 SHALL 要求先验证原手机号或发送验证码

### Requirement 5: 收货地址管理

**User Story:** 作为下单用户，我希望管理我的收货地址，以便快速选择配送地址

#### Acceptance Criteria

1. WHEN 用户查看地址列表页面，系统 SHALL 显示所有收货地址（包括默认地址标记）
2. WHEN 用户新增收货地址并填写信息（联系人、手机号、详细地址），系统 SHALL 保存地址并返回地址 ID
3. WHEN 用户设置某地址为默认地址，系统 SHALL 更新该地址为默认并取消其他地址的默认状态
4. WHEN 用户编辑已有地址并保存，系统 SHALL 更新地址信息并返回成功
5. WHEN 用户删除某地址，系统 SHALL 执行软删除并返回成功
6. IF 删除默认地址，系统 SHALL 将最早创建的地址自动设为新的默认地址
7. IF 用户的收货地址超过 10 个，系统 SHALL 返回"收货地址数量已达上限"提示

### Requirement 6: JWT Token 管理

**User Story:** 作为系统，我需要管理用户登录状态，以确保用户身份安全和会话有效

#### Acceptance Criteria

1. WHEN 用户登录成功，系统 SHALL 生成有效期为 7 天的 JWT token 并存储至 Redis
2. WHEN 用户携带有效 token 访问受保护接口，系统 SHALL 验证 token 有效性并返回请求数据
3. WHEN token 过期，前端 SHALL 自动调用刷新接口获取新 token
4. WHEN 用户退出登录，系统 SHALL 删除 Redis 中的 token 并使前端 token 失效

### Requirement 7: 会员等级

**User Story:** 作为忠诚用户，我希望看到我的会员等级和成长值，以激励我继续使用

#### Acceptance Criteria

1. WHEN 用户查看会员页面，系统 SHALL 显示当前会员等级、成长值和下一等级进度
2. WHEN 用户完成订单（已支付），系统 SHALL 根据订单金额计算并增加成长值
3. WHEN 成长值达到阈值，系统 SHALL 自动升级会员等级并发送通知
4. WHEN 用户使用积分兑换礼品，系统 SHALL 扣除相应积分并记录兑换历史

## Data Models

### User Entity

| Field | Type | Description |
|-------|------|-------------|
| id | BIGINT | 用户ID，自增主键 |
| openid | VARCHAR(64) | 微信openid，唯一索引 |
| phone | VARCHAR(16) | 手机号 |
| password | VARCHAR(128) | 密码（BCrypt加密） |
| nickname | VARCHAR(32) | 昵称 |
| avatar | VARCHAR(255) | 头像URL |
| gender | TINYINT | 性别：0-未知 1-男 2-女 |
| grow_value | INT | 成长值 |
| member_level | TINYINT | 会员等级 |
| status | TINYINT | 状态：0-正常 1-禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除：0-未删除 1-已删除 |

### User Address Entity

| Field | Type | Description |
|-------|------|-------------|
| id | BIGINT | 地址ID，自增主键 |
| user_id | BIGINT | 用户ID |
| contact_name | VARCHAR(32) | 联系人姓名 |
| contact_phone | VARCHAR(16) | 联系人手机号 |
| province | VARCHAR(32) | 省份 |
| city | VARCHAR(32) | 城市 |
| district | VARCHAR(32) | 区/县 |
| detail_address | VARCHAR(255) | 详细地址 |
| is_default | TINYINT | 是否默认：0-否 1-是 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

## Security Requirements

1. 所有密码必须使用 BCrypt 加密存储
2. JWT secret 不得硬编码，必须从环境变量或配置中心获取
3. 敏感操作（密码修改、地址删除）需记录操作日志
4. 手机号在日志中必须脱敏显示（如 138****5678）
5. 用户身份校验必须验证资源归属（用户只能操作自己的数据）

## Performance Requirements

1. 微信登录接口响应时间不超过 500ms
2. 用户信息查询接口响应时间不超过 200ms
3. 地址列表查询支持索引优化，保证 10 个地址内无明显延迟
4. JWT token 验证使用 Redis 缓存，避免频繁查询数据库

## Compliance Requirements

1. 用户数据存储必须符合网络安全法要求
2. 不得在日志中打印用户完整身份证号、银行卡号等敏感信息
3. 用户注销后，数据保留期限不超过 30 天（法律法规另有规定的除外）
