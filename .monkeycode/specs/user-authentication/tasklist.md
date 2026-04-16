# 用户模块实施计划

## 项目结构

本次实施将创建完整的外卖小程序后端项目结构，包含用户模块的完整实现。

```
backend/
├── src/main/java/com/example/
│   ├── config/          # 配置类
│   │   ├── RedisConfig.java
│   │   ├── SecurityConfig.java
│   │   └── WebConfig.java
│   ├── controller/      # 控制器层
│   │   ├── UserController.java
│   │   └── AddressController.java
│   ├── service/         # 服务层接口
│   │   ├── UserService.java
│   │   ├── AddressService.java
│   │   ├── JwtService.java
│   │   └── impl/
│   │       ├── UserServiceImpl.java
│   │       ├── AddressServiceImpl.java
│   │       └── JwtServiceImpl.java
│   ├── mapper/          # MyBatis Mapper接口
│   │   ├── UserMapper.java
│   │   ├── AddressMapper.java
│   │   └── LoginLogMapper.java
│   ├── entity/         # 实体类
│   │   ├── UserEntity.java
│   │   ├── UserAddressEntity.java
│   │   └── LoginLogEntity.java
│   ├── dto/            # 数据传输对象
│   │   ├── WechatLoginDTO.java
│   │   ├── LoginDTO.java
│   │   ├── RegisterDTO.java
│   │   ├── UpdateUserInfoDTO.java
│   │   └── AddressDTO.java
│   ├── vo/             # 视图对象
│   │   ├── UserVO.java
│   │   ├── AddressVO.java
│   │   └── LoginVO.java
│   ├── common/         # 公共组件
│   │   ├── exception/
│   │   │   ├── BizException.java
│   │   │   ├── NotLoginException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── result/
│   │   │   └── Result.java
│   │   └── util/
│   │       ├── StringUtils.java
│   │       └── SensitiveUtils.java
│   ├── interceptor/     # 拦截器
│   │   └── AuthInterceptor.java
│   └── Application.java
├── src/main/resources/
│   ├── mapper/         # MyBatis XML映射文件
│   │   ├── UserMapper.xml
│   │   ├── AddressMapper.xml
│   │   └── LoginLogMapper.xml
│   ├── application.yml # 主配置文件
│   └── application-dev.yml  # 开发环境配置
└── pom.xml
```

## 任务列表

- [x] 1. 初始化后端项目结构
  - 创建 backend 目录和 Maven pom.xml
  - 配置 Spring Boot 3.x 依赖（web, mybatis-plus, redis, jwt, knife4j 等）
  - 创建主 Application.java 启动类
  - 配置 application.yml 和 application-dev.yml

- [x] 2. 实现基础设施层
  - [x] 2.1 配置 Redis 连接和序列化方式
  - [x] 2.2 实现统一响应 Result 类
  - [x] 2.3 实现业务异常 BizException 和全局异常处理器
  - [x] 2.4 实现敏感信息脱敏工具类 SensitiveUtils
  - [x] 2.5 配置 CORS 跨域和 WebMvcConfig

- [x] 3. 实现用户实体和 Mapper 层
  - [x] 3.1 创建 UserEntity 实体类
  - [x] 3.2 创建 UserMapper 接口
  - [x] 3.3 创建 UserMapper.xml 映射文件
  - [x] 3.4 创建 LoginLogEntity 和 LoginLogMapper

- [x] 4. 实现地址实体和 Mapper 层
  - [x] 4.1 创建 UserAddressEntity 实体类
  - [x] 4.2 创建 AddressMapper 接口
  - [x] 4.3 创建 AddressMapper.xml 映射文件

- [x] 5. 实现 DTO 和 VO 层
  - [x] 5.1 创建登录相关 DTO（WechatLoginDTO, LoginDTO, RegisterDTO）
  - [x] 5.2 创建用户信息更新 DTO（UpdateUserInfoDTO）
  - [x] 5.3 创建地址 DTO（AddressDTO）
  - [x] 5.4 创建用户和地址 VO（UserVO, AddressVO, LoginVO）

- [x] 6. 实现 JWT 服务
  - [x] 6.1 创建 JwtService 接口
  - [x] 6.2 实现 JwtServiceImpl（生成、验证、刷新、移除 Token）
  - [x] 6.3 配置 JWT 密钥和过期时间

- [x] 7. 实现用户服务
  - [x] 7.1 创建 UserService 接口
  - [x] 7.2 实现 UserServiceImpl
     - 微信登录逻辑（code 换 openid、创建/查询用户、生成 Token）
     - 账号密码登录逻辑（BCrypt 验证、失败次数限制）
     - 用户注册逻辑（验证码校验、手机号唯一性）
     - 个人信息更新逻辑
     - 头像上传逻辑（集成 MinIO）
     - 退出登录逻辑

- [x] 8. 实现地址服务
  - [x] 8.1 创建 AddressService 接口
  - [x] 8.2 实现 AddressServiceImpl
     - 地址列表查询
     - 新增地址（默认地址设置逻辑）
     - 更新地址
     - 删除地址（软删除、默认地址转移逻辑）
     - 设置默认地址

- [x] 9. 实现认证拦截器
  - [x] 9.1 创建 AuthInterceptor 拦截器
  - [x] 9.2 实现 Token 验证和用户上下文设置
  - [x] 9.3 配置拦截路径和放行路径

- [x] 10. 实现用户控制器
  - [x] 10.1 实现 UserController
    - POST /api/user/login/wechat 微信登录
    - POST /api/user/login 账号密码登录
    - POST /api/user/register 用户注册
    - GET /api/user/info 获取用户信息
    - PUT /api/user/info 更新用户信息
    - POST /api/user/avatar 上传头像
    - POST /api/user/logout 退出登录

- [x] 11. 实现地址控制器
  - [x] 11.1 实现 AddressController
    - GET /api/address/list 地址列表
    - GET /api/address/{id} 地址详情
    - POST /api/address 新增地址
    - PUT /api/address 更新地址
    - DELETE /api/address/{id} 删除地址
    - PUT /api/address/default/{id} 设置默认地址

- [x] 12. 配置 API 文档
  - [x] 12.1 集成 Knife4j 配置
  - [x] 12.2 为 Controller 添加分组和描述注解

- [x] 13. 编写数据库 SQL 脚本
  - [x] 13.1 编写 sys_user 建表 SQL
  - [x] 13.2 编写 sys_user_address 建表 SQL
  - [x] 13.3 编写 sys_login_log 建表 SQL

- [x] 14. 检查点 - 确认后端项目结构完整
  - 确保所有文件已创建
  - 确保项目可编译运行
  - 如有问题请询问用户

- [ ]* 15. 单元测试（可选）
  - [ ]* 15.1 JwtService 单元测试
  - [ ]* 15.2 UserService 单元测试
  - [ ]* 15.3 AddressService 单元测试

## 技术说明

### JWT Token 设计

- Payload 包含：userId, openid, iat, exp
- 签名算法：HS256
- 过期时间：7 天
- 存储：Redis，key 为 `user:token:{userId}`

### 登录失败锁定机制

- 登录失败时在 Redis 记录：`user:login:fail:{phone}` +1
- 失败次数超过 5 次时，设置 `user:login:lock:{phone}` 标记
- 锁定时间：30 分钟

### 头像上传

- 使用 MinIO 存储
- 文件路径格式：`avatar/{userId}/{timestamp}.jpg`
- 返回访问 URL

## 实施顺序

1. 先完成项目基础结构和配置（任务 1-2）
2. 再完成数据层（任务 3-5）
3. 然后完成核心业务逻辑（任务 6-8）
4. 最后完成 Web 层和 API 文档（任务 9-13）
5. 完成后检查点确认（任务 14）
6. 如需测试，执行可选任务 15
