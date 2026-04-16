---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3045022100d747b17b75d976114d7bdea24ad21dd935a3230842319c7e976e0aaeba4bc34b02206c3cb422c7858027b9b273baf5de9b4c68885a6c3f82912f41fea976e19a65bd
    ReservedCode2: 3046022100b3a3303ccf65275a4b38f15f20d072ad6dc704731e16ec5e2ca442618715a773022100ec27591907b9ff8b19fc63ca8b431affe4b500919e2ce5b07fe1af8ba6a5dcf0
---

# 后端开发规范

本文档定义 Java 后端开发的编码规范和最佳实践。

## 1. 项目结构

```
backend/
├── src/main/java/com/example/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器层
│   ├── service/         # 服务层接口
│   │   └── impl/        # 服务实现
│   ├── mapper/          # MyBatis Mapper接口
│   ├── entity/         # 实体类
│   ├── dto/            # 数据传输对象
│   ├── vo/             # 视图对象
│   ├── common/         # 公共组件
│   │   ├── exception/  # 异常处理
│   │   ├── result/     # 统一响应
│   │   └── util/       # 工具类
│   └── Application.java
├── src/main/resources/
│   ├── mapper/         # MyBatis XML映射文件
│   ├── application.yml # 主配置文件
│   └── application-dev.yml  # 开发环境配置
└── pom.xml
```

## 2. 命名规范

### 类命名

| 类型 | 规范 | 示例 |
|------|------|------|
| Controller | `XxxController` | `UserController` |
| Service接口 | `XxxService` | `UserService` |
| Service实现 | `XxxServiceImpl` | `UserServiceImpl` |
| Mapper | `XxxMapper` | `UserMapper` |
| Entity | `XxxEntity` 或 `Xxx` | `UserEntity` |
| DTO | `XxxDTO` | `CreateUserDTO` |
| VO | `XxxVO` | `UserVO` |
| 配置类 | `XxxConfig` | `RedisConfig` |

### 方法命名

| 操作 | 规范 | 示例 |
|------|------|------|
| 插入 | `insert` / `save` | `insertUser` |
| 删除 | `delete` / `remove` | `deleteById` |
| 更新 | `update` | `updateUser` |
| 查询单个 | `get` / `find` | `getUserById` |
| 查询多个 | `list` / `findAll` | `listUsers` |
| 统计 | `count` | `countUsers` |
| 分页查询 | `page` | `pageUsers` |

## 3. 代码规范

### Controller层

```java
@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    @PostMapping
    public Result<Long> createUser(@Valid @RequestBody CreateUserDTO dto) {
        log.info("创建用户: {}", dto);
        Long userId = userService.createUser(dto);
        return Result.success(userId);
    }

    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<UserVO>> pageUsers(UserPageQuery query) {
        return Result.success(userService.pageUsers(query));
    }
}
```

### Service层

```java
public interface UserService {
    Long createUser(CreateUserDTO dto);
    UserVO getUserById(Long id);
    PageResult<UserVO> pageUsers(UserPageQuery query);
}

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createUser(CreateUserDTO dto) {
        // 业务逻辑
        UserEntity entity = BeanUtils.copyProperties(dto, UserEntity.class);
        userMapper.insert(entity);
        return entity.getId();
    }
}
```

### 统一响应格式

```java
public class Result<T> {
    private Integer code;      // 业务状态码
    private String message;    // 消息
    private T data;            // 数据

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }
}
```

## 4. 数据库规范

### 表设计原则

1. **表名**：小写字母 + 下划线，如 `sys_user`
2. **主键**：使用 `id` 字段，BIGINT 类型，自增
3. **时间字段**：创建时间 `create_time`，更新时间 `update_time`
4. **逻辑删除**：使用 `deleted` 字段，TINYINT(1) 类型
5. **索引**：对查询条件字段建立索引，避免全表扫描

### 字段命名

```sql
-- 反例
userName, orderTotalPrice, createTime

-- 正例
user_name, order_total_price, create_time
```

## 5. Git提交规范

### 提交信息格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Type 类型

| 类型 | 说明 |
|------|------|
| feat | 新功能 |
| fix | 修复bug |
| docs | 文档变更 |
| style | 代码格式（不影响功能） |
| refactor | 重构 |
| test | 测试相关 |
| chore | 构建/工具相关 |

### 示例

```
feat(user): 添加用户注册接口

- 实现短信验证码注册
- 添加密码强度校验
- 集成Redis缓存Token

Closes #123
```

## 6. 禁止事项

1. **严禁**在代码中硬编码敏感信息（密码、密钥等）
2. **严禁**使用 `SELECT *`，必须明确指定查询字段
3. **严禁**在循环中进行数据库操作，使用批量操作替代
4. **严禁**使用 `try-catch` 吞掉异常，必须记录日志
5. **严禁**未经参数校验直接操作数据库
6. **严禁**在生产环境开启 debug 日志级别
7. **严禁**使用 System.out.println 替代日志记录
8. **严禁**在事务中调用外部服务
