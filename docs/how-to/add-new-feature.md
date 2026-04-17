# 如何新增一个功能（How-to Guide）

本文档是 Harness 的前馈引导文档（Feedforward Guide）。
AI Agent 在新增功能前必须阅读此文档，按步骤执行。

---

## 标准流程（必须按顺序执行）

### Step 1：确认需求范围

在开始编码前，先用代码符号分析确认影响范围：

```bash
# 查找与功能相关的现有类
grep -r "关键词" src/main/java --include="*.java" -l

# 查看现有的领域模型
ls src/main/java/com/example/order/domain/
```

**AI Agent 检查点**：能回答以下问题才继续：
- 需要修改哪些现有类？
- 需要新增哪些类？
- 是否影响已有的 API 合约？

---

### Step 2：从 Domain 层开始

**原则**：先定义业务规则，再考虑技术实现。

```java
// 在 domain 包下新增或修改实体
// 示例：新增退款功能
public class Order {
    // 1. 新增状态
    // 2. 新增业务方法（含规则校验）
    // 3. 禁止引入任何 Spring 依赖
}
```

**检查**：Domain 类不能 import 任何 `org.springframework.*`

---

### Step 3：新增 Repository 方法（如需要）

```java
// 在 OrderRepository 接口中新增查询方法
// 遵循 Spring Data 命名规范
List<Order> findByCustomerIdAndStatus(String customerId, OrderStatus status);
```

---

### Step 4：在 Service 层实现用例

```java
// 在 OrderService 中新增方法
@Transactional
public OrderResponse newFeature(Long orderId, NewFeatureRequest request) {
    // 1. 查找实体（用 findOrderOrThrow）
    // 2. 调用领域方法
    // 3. 返回 OrderResponse.from(entity)  ← 禁止直接返回 Entity
}
```

---

### Step 5：编写单元测试（必须在 Controller 之前）

```java
// 在 OrderServiceTest 中新增测试方法
@Test
@DisplayName("正常流程描述")
void shouldXxxSuccessfully() { ... }

@Test
@DisplayName("异常流程：XXX 时抛出 YYY")
void shouldThrowWhenXxx() { ... }
```

**覆盖率要求**：新增的 Service 方法必须有正常 + 至少一个异常场景测试。

---

### Step 6：在 Controller 层暴露端点

```java
// 新增端点，遵循 REST 规范
@PostMapping("/{id}/new-action")
public ResponseEntity<OrderResponse> newAction(
        @PathVariable Long id,
        @Valid @RequestBody NewActionRequest request) {
    return ResponseEntity.ok(orderService.newFeature(id, request));
}
```

---

### Step 7：运行 Harness 检查（必须全部通过）

```bash
# 运行所有测试（包含架构测试 + 单元测试 + 覆盖率检查）
mvn test

# 如果需要检查覆盖率报告
mvn verify
open target/site/jacoco/index.html
```

**AI Agent 注意**：如果 `ArchitectureTest` 失败，说明代码违反了架构约束，
必须修复代码，而不是修改测试。

---

### Step 8：更新文档

- [ ] 更新 `docs/api-contracts.md`（新增端点）
- [ ] 如有重大架构决策，新增 `docs/adr/ADR-XXX-title.md`

---

## 常见错误与修复（AI Agent 自校正指南）

| 错误信息 | 原因 | 修复方法 |
|---------|------|---------|
| `ArchUnit: Controller should not access Repository` | Controller 直接注入了 Repository | 改为注入 Service |
| `ArchUnit: Domain should not depend on Spring` | Domain 类用了 @Component 等注解 | 移除 Spring 注解 |
| `JaCoCo: Coverage ratio below 80%` | Service 方法缺少测试 | 补充单元测试 |
| `IllegalStateException: 只有 PENDING 状态...` | 状态流转违规 | 检查订单当前状态 |
| `MethodArgumentNotValidException` | 请求参数校验失败 | 检查 @Valid 注解和约束条件 |
