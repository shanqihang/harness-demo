# Order Service — Harness Engineering Demo

这是一个演示 **Harness Engineering** 在 Java/Spring Boot 项目中完整落地的示例。

---

## Harness 结构一览

```
harness-demo/
│
├── AGENTS.md                          ← 🧭 核心引导文档（AI Agent 必读）
├── .cursor/rules/java-harness.mdc     ← 🤖 IDE AI 工具规则（Cursor/Copilot）
│
├── docs/
│   ├── api-contracts.md               ← 📋 API 合约（端点变更时同步更新）
│   ├── how-to/add-new-feature.md      ← 📖 新功能操作手册
│   └── adr/ADR-001-*.md               ← 🏛  架构决策记录
│
├── scripts/
│   └── pre-commit.sh                  ← 🔒 Git 提交前自动检查脚本
│
└── src/
    ├── main/java/com/example/order/
    │   ├── domain/        ← 领域层（纯 Java，无 Spring 依赖）
    │   ├── service/       ← 业务层（事务边界，DTO 转换）
    │   ├── controller/    ← HTTP 适配层
    │   ├── repository/    ← 数据访问接口
    │   └── config/        ← 全局异常处理等配置
    │
    └── test/java/com/example/order/
        ├── architecture/
        │   └── ArchitectureTest.java  ← 🏗  架构约束传感器（ArchUnit）
        └── service/
            ├── OrderDomainTest.java   ← 🧪 领域规则测试
            ├── OrderServiceTest.java  ← 🧪 业务逻辑单元测试
            └── OrderServiceIntegrationTest.java ← 🔗 集成测试
```

---

## Harness 组件说明

| 组件 | 类型 | 作用 |
|------|------|------|
| `AGENTS.md` | 前馈引导（Feedforward Guide） | 告诉 AI Agent 架构规则和编码约定 |
| `.cursor/rules/` | 前馈引导 | 约束 IDE 中 AI 生成代码的默认行为 |
| `docs/how-to/` | 前馈引导 | 标准化操作步骤，减少 AI 猜测 |
| `ArchitectureTest.java` | 计算型传感器（Computational Sensor） | 自动检查层级边界、命名规范、循环依赖 |
| `OrderServiceTest.java` | 行为传感器（Behavioral Sensor） | 验证业务逻辑正确性 |
| `pre-commit.sh` | 传感器门禁 | 提交前自动运行所有检查 |
| `GlobalExceptionHandler` | 统一防腐层 | 规范化错误输出，便于 AI 分析错误 |
| JaCoCo 覆盖率检查 | 计算型传感器 | 确保 Service 层 ≥ 80% 覆盖率 |

---

## 快速开始

### 1. 安装 Pre-commit Hook

```bash
cp scripts/pre-commit.sh .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

### 2. 运行所有测试

```bash
mvn test
```

### 3. 启动服务

```bash
mvn spring-boot:run
```

### 4. 测试 API

```bash
# 创建订单
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": "customer-001"}'

# 添加商品（替换 {id} 为返回的订单ID）
curl -X POST http://localhost:8080/api/v1/orders/{id}/items \
  -H "Content-Type: application/json" \
  -d '{"productId": "prod-A", "quantity": 2, "price": 99.90}'

# 确认订单
curl -X POST http://localhost:8080/api/v1/orders/{id}/confirm

# 查询订单
curl http://localhost:8080/api/v1/orders/{id}
```

---

## AI Agent 使用指南

在使用 Claude Code / Cursor / GitHub Copilot 开发时：

1. **开始任务前**：让 AI 先阅读 `AGENTS.md`
2. **新增功能时**：让 AI 参考 `docs/how-to/add-new-feature.md`
3. **生成代码后**：运行 `mvn test` 让 Harness 传感器自动校验
4. **出现错误时**：将 ArchUnit / JaCoCo 的错误信息反馈给 AI，让其自动修正

---

## Harness Engineering 核心原则

> 每次 AI Agent 犯错，不要只是希望它下次做得更好。
> 要工程化这个环境，使其无法再以同样的方式犯同样的错误。
>
> — Mitchell Hashimoto, 2026
