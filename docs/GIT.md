---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3046022100c00c5212d8aae39a97c8d74893ffa9187856ef08509e76dbbc492fd10f1b7c3f022100a7275b4757778f2265a38a4dad6a8c396f83a623eb024e1c86a063c42c32f3d4
    ReservedCode2: 3046022100cd58f0210db2e9321ec46d23fb4ae3d8c8bd92ba3237de88850e1220e1f1a0f5022100e9dfb9b0ecdd476ecba9f15d532472f3ae1bf72090bc5a615107a32439a72c95
---

# Git 工作流程

本文档定义项目的 Git 分支管理和协作规范。

## 1. 分支策略

### 分支命名规范

| 分支类型 | 命名格式 | 示例 |
|----------|----------|------|
| 主分支 | `main` | 生产环境代码 |
| 开发分支 | `develop` | 开发基准分支 |
| 功能分支 | `feature/xxx` | 新功能开发 |
| 修复分支 | `fix/xxx` | Bug修复 |
| 发布分支 | `release/xxx` | 版本发布准备 |

### 分支流程

```
main (生产)
  ↑
  │  合并
  │
release/v1.0.0
  ↑
  │  合并
  │
develop (开发)
  ↑    ↓
  │    │ 合并
  │    │
feature/xxx  feature/yyy
```

## 2. 提交规范

### Commit Message 格式

```
<type>(<scope>): <subject>

[optional body]

[optional footer]
```

### Type 类型

| 类型 | 说明 | 示例 |
|------|------|------|
| feat | 新功能 | `feat(order): 添加订单超时取消` |
| fix | 修复Bug | `fix(user): 修复登录失败问题` |
| docs | 文档变更 | `docs: 更新API文档` |
| style | 代码格式 | `style: 格式化代码` |
| refactor | 重构 | `refactor: 简化查询逻辑` |
| perf | 性能优化 | `perf: 优化缓存策略` |
| test | 测试相关 | `test: 添加单元测试` |
| chore | 构建/工具 | `chore: 升级依赖版本` |

### 提交示例

```bash
# 格式
git commit -m "feat(user): 添加用户注册接口

- 实现短信验证码注册
- 添加密码强度校验
- 集成Redis缓存Token

Closes #123"

# 快速提交
git commit -m "fix: 修复列表分页问题"
```

## 3. 代码审查

### Merge Request 规范

1. **标题**：`[feat/fix/docs] 简短描述`
2. **描述**：
   - 改动内容
   - 改动原因
   - 测试结果
3. **关联Issue**：关联对应的需求/Bug单

### 审查要点

| 类别 | 检查项 |
|------|--------|
| 功能 | 是否满足需求、逻辑是否正确 |
| 代码 | 命名规范、无硬编码、安全隐患 |
| 性能 | 是否有性能问题 |
| 测试 | 是否有遗漏的测试用例 |

## 4. 版本发布

### 发布流程

```bash
# 1. 合并到 release 分支
git checkout release/v1.0.0
git merge develop

# 2. 打标签
git tag -a v1.0.0 -m "版本 1.0.0 发布"

# 3. 推送到远程
git push origin release/v1.0.0
git push origin v1.0.0

# 4. 合并到 main
git checkout main
git merge release/v1.0.0
git push origin main
```

### 标签命名

```
v{major}.{minor}.{patch}
- major: 不兼容的重大改动
- minor: 向后兼容的功能
- patch: 向后兼容的修复
```
