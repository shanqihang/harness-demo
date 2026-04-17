# ADR-001: 采用六边形架构（Hexagonal Architecture）

**状态**: 已采纳  
**日期**: 2026-04-17  
**决策人**: 架构团队

---

## 背景

项目初期，所有代码混在一起（Controller 直接调 SQL、业务逻辑散落各处），导致：
- 测试困难（必须启动整个 Spring 容器）
- AI Agent 生成代码时频繁违反层级边界
- 新需求修改时影响范围难以评估

---

## 决策

采用六边形架构，强制分层：

```
controller（适配器）→ service（应用层）→ domain（核心）
                       repository（端口）↑
```

并配合 ArchUnit 自动执行架构约束（Harness Computational Sensor）。

---

## 后果

**正面影响**：
- Domain 层纯 Java，测试无需 Spring，毫秒级运行
- ArchUnit 在 CI 中自动拦截违规代码（包括 AI 生成的违规代码）
- AI Agent 有明确的边界约束，减少幻觉

**负面影响**：
- 简单功能需要更多文件（Request/Response DTO、Repository 接口）
- 学习曲线稍高

---

## AI Agent 注意事项

此决策已编码为 `ArchitectureTest.java` 中的自动检查规则。
违反此架构的代码将在测试阶段自动失败，无法合并。
