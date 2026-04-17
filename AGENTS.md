# AGENTS.md — AI Agent 操作手册

本文件是 Harness 的核心引导文档（Feedforward Guide）。
所有 AI 编码工具（Claude Code、Cursor、GitHub Copilot）在开始任务前必须读取本文件。

---

## 项目概述

这是一个 Spring Boot 订单服务（Order Service），采用六边形架构（Hexagonal Architecture）。

- **Java 版本**: 17
- **框架**: Spring Boot 3.x
- **构建工具**: Maven
- **数据库**: PostgreSQL（测试使用 H2）

---

## 架构原则（Architecture Rules）

### 1. 模块边界（严格执行，由 ArchUnit 自动检查）

```
controller  →  service  →  domain
repository  →  domain
controller  ×→ repository  (禁止直接访问)
domain      ×→ service     (禁止反向依赖)
```

### 2. 包结构约定

| 包名 | 职责 | 允许依赖 |
|------|------|---------|
| `domain` | 实体、值对象、领域规则 | 无外部依赖 |
| `service` | 业务逻辑、用例 | domain, repository接口 |
| `controller` | HTTP 入口、请求/响应映射 | service |
| `repository` | 数据持久化实现 | domain |
| `config` | Spring 配置 | 任意 |

### 3. 命名规范

- **Repository 接口**: `{Entity}Repository`（必须是接口）
- **Service 类**: `{Entity}Service`（必须加 `@Service`）
- **Controller 类**: `{Entity}Controller`（必须加 `@RestController`）
- **DTO 类**: `{Entity}Request` / `{Entity}Response`

---

## 编码约定（Coding Conventions）

### 禁止事项 ❌

- 禁止在 Controller 层直接操作数据库
- 禁止在 Domain 类中注入 Spring Bean
- 禁止使用原始类型 `null`，应使用 `Optional<T>`
- 禁止 catch 后直接 `e.printStackTrace()`，必须使用 `log.error()`
- 禁止在 Service 层直接返回 JPA Entity，必须转换为 DTO

### 必须遵守 ✅

- 所有公共方法必须有 Javadoc
- 所有 Service 方法必须有对应的单元测试
- 新增 API 端点必须更新 `docs/api-contracts.md`
- 异常必须使用 `GlobalExceptionHandler` 统一处理

---

## 测试约定

```
单元测试:     src/test/java/**/*Test.java        (使用 Mockito)
集成测试:     src/test/java/**/*IntegrationTest  (使用 @SpringBootTest)
架构测试:     src/test/java/**/ArchitectureTest  (使用 ArchUnit，必须运行)
```

**测试覆盖率要求**: Service 层 ≥ 80%

---

## 如何新增一个功能（How-to）

参考: `docs/how-to/add-new-feature.md`

1. 先在 `domain` 包定义实体和业务规则
2. 在 `repository` 包新增接口
3. 在 `service` 包实现业务逻辑并编写单元测试
4. 在 `controller` 包暴露 HTTP 端点
5. 运行 `mvn test` 确保架构测试通过

---

## MCP 工具使用说明

当 AI Agent 使用以下 MCP 工具时，需遵守：

- **文件读写**: 仅操作 `src/` 目录下的文件
- **命令执行**: 只允许 `mvn test`, `mvn compile`
- **禁止**: 修改 `pom.xml` 的依赖版本，修改前必须询问人工确认
