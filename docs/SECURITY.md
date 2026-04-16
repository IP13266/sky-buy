---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3044022034850c0573050107fb35ab1989f376f57256f2c0bacc0c430d22c2433fb1c7e6022010c0252e1063513410c96eb9dfea5f3b364576145739c746f0faaa5b3ae5744f
    ReservedCode2: 3046022100e56f475c72e5514a5b11a299b32b65e47a22b205ac296fc7335ff41579be2b95022100d29273d62562e3278338c87d5cd3bce6a2b98685deb5382643e00de4d955fb35
---

# 安全开发规范

本文档定义项目安全相关的开发标准和注意事项。

## 1. 认证授权

### JWT Token规范

```java
// Token结构
public class JwtPayload {
    private Long userId;      // 用户ID
    private String openid;    // 微信openid
    private Long exp;         // 过期时间
    private Long iat;        // 签发时间
}

// Token配置
- 有效期：7天（移动端）/ 2小时（Web端）
- 刷新机制：使用RefreshToken续期
- 存储：Redis + 客户端Cookie/Header
```

### 权限校验

```java
@PreAuthorize("hasRole('USER')")
@PreAuthorize("hasAuthority('ORDER_CREATE')")
```

### 微信登录流程

```
1. wx.login() 获取 code
2. 发送 code 到后端
3. 后端调用微信 API 换取 openid
4. 创建/查询用户，生成 JWT
5. 返回 token 给前端
6. 前端存储 token，后续请求携带
```

## 2. 接口安全

### 必检项

| 检查项 | 说明 |
|--------|------|
| 参数校验 | 使用 @Valid + @NotNull/@NotBlank/@Size 等注解 |
| SQL注入 | 使用预编译SQL，禁止拼接SQL |
| XSS | 转义用户输入，过滤HTML标签 |
| CSRF | 校验 Referer / 使用Token |
| 越权访问 | 校验资源归属（用户只能操作自己的数据） |

### 参数校验示例

```java
@Data
public class CreateOrderDTO {
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量最少为1")
    private Integer quantity;

    @NotBlank(message = "收货地址不能为空")
    private String addressId;
}
```

## 3. 数据安全

### 敏感数据处理

| 数据类型 | 处理方式 |
|----------|----------|
| 密码 | BCrypt加密存储 |
| 手机号 | 脱敏显示（138****5678） |
| 身份证 | 仅显示后4位 |
| 银行卡 | 加密存储，展示时脱敏 |
| Token | 仅服务端存储，传输时加密 |

### 日志脱敏

```java
// 禁止在日志中打印敏感信息
log.info("用户登录成功, userId={}, phone={}", userId, phone); // 错误
log.info("用户登录成功, userId={}", userId); // 正确
```

## 4. 支付安全

### 微信支付流程

```
1. 创建订单（预下单）
2. 返回支付参数（prepay_id）
3. 前端调起微信支付
4. 微信异步回调通知
5. 验证签名，处理订单
```

### 回调验签

```java
@PostMapping("/pay/callback")
public void handlePayCallback(HttpServletRequest request) {
    // 1. 获取微信回调参数
    String xmlData = readRequestBody(request);

    // 2. 转换为Map
    Map<String, String> params = XmlUtils.parse(xmlData);

    // 3. 验证签名
    if (!verifySign(params)) {
        throw new BizException("签名验证失败");
    }

    // 4. 处理业务逻辑
    // ...

    // 5. 返回成功
    return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
}
```

### 防止重复支付

```java
// 使用Redis分布式锁
public void handlePayCallback(String orderId) {
    String lockKey = "pay:callback:" + orderId;

    if (!redisLock.tryLock(lockKey, 30, TimeUnit.SECONDS)) {
        log.warn("重复回调，orderId={}", orderId);
        return;
    }

    try {
        // 业务处理
    } finally {
        redisLock.unlock(lockKey);
    }
}
```

## 5. 小程序安全

### 敏感信息不得暴露

```javascript
// 错误示例
const APP_SECRET = 'your_secret_key';  // 禁止

// 正确做法
// 所有微信密钥存放在后端，前端只调用API
```

### 风险控制

| 风险点 | 应对措施 |
|--------|----------|
| 恶意刷单 | 限流 + 行为检测 |
| 盗刷优惠券 | 绑定用户ID + 活动规则校验 |
| 模拟定位 | 后端距离校验 |
| 中间人攻击 | HTTPS + 证书校验 |

## 6. 禁止事项

1. **严禁**在客户端存储密钥、Secret
2. **严禁**跳过签名验证处理支付回调
3. **严禁**在URL中传递敏感参数（使用POST body）
4. **严禁**使用弱密码或默认密码
5. **严禁**将数据库密码提交到Git仓库
6. **严禁**在生产环境开启调试接口
7. **严禁**未经校验直接展示用户输入
8. **严禁**使用HTTP协议传输数据
