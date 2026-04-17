#!/bin/bash
# =============================================================================
# Harness Pre-commit Hook — 计算型传感器（Computational Sensor）
#
# 在每次 git commit 之前自动运行，拦截不合格的代码。
# 安装方式：cp scripts/pre-commit.sh .git/hooks/pre-commit && chmod +x .git/hooks/pre-commit
#
# AI Agent 注意：
# - 此脚本会在你提交代码时自动运行
# - 所有检查必须通过才能提交
# - 如果失败，请根据错误信息修复代码，而不是绕过此钩子
# =============================================================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}🔍 Harness Pre-commit Sensor 启动...${NC}"
echo "================================================"

FAILED=0

# ---- 检查1：编译 ----
echo -e "\n${YELLOW}[1/4] 编译检查...${NC}"
if mvn compile -q 2>&1; then
    echo -e "${GREEN}✓ 编译通过${NC}"
else
    echo -e "${RED}✗ 编译失败，请修复编译错误后再提交${NC}"
    FAILED=1
fi

# ---- 检查2：架构约束（ArchUnit）----
echo -e "\n${YELLOW}[2/4] 架构约束检查（ArchUnit）...${NC}"
if mvn test -pl . -Dtest=ArchitectureTest -q 2>&1; then
    echo -e "${GREEN}✓ 架构约束通过（无层级违规、无循环依赖）${NC}"
else
    echo -e "${RED}✗ 架构约束违反！${NC}"
    echo -e "${RED}  请检查：Controller 是否直接访问 Repository？Domain 是否引入了 Spring？${NC}"
    echo -e "${RED}  参考 AGENTS.md 中的架构规则${NC}"
    FAILED=1
fi

# ---- 检查3：单元测试 ----
echo -e "\n${YELLOW}[3/4] 单元测试...${NC}"
if mvn test -pl . -Dtest="OrderServiceTest,OrderDomainTest" -q 2>&1; then
    echo -e "${GREEN}✓ 单元测试全部通过${NC}"
else
    echo -e "${RED}✗ 单元测试失败，请修复后再提交${NC}"
    FAILED=1
fi

# ---- 检查4：代码规范（检查 printStackTrace 等禁用模式）----
echo -e "\n${YELLOW}[4/4] 代码规范检查...${NC}"
VIOLATIONS=0

# 检查 printStackTrace
if grep -r "printStackTrace" src/main/java --include="*.java" -l 2>/dev/null | grep -q .; then
    echo -e "${RED}  ✗ 发现 printStackTrace() 调用，必须改用 log.error()${NC}"
    grep -r "printStackTrace" src/main/java --include="*.java" -n
    VIOLATIONS=1
fi

# 检查 System.out.println
if grep -r "System\.out\.println" src/main/java --include="*.java" -l 2>/dev/null | grep -q .; then
    echo -e "${RED}  ✗ 发现 System.out.println()，必须改用 log.info() 或 log.debug()${NC}"
    VIOLATIONS=1
fi

# 检查 TODO（警告，不阻止提交）
TODO_COUNT=$(grep -r "TODO" src/main/java --include="*.java" | wc -l)
if [ "$TODO_COUNT" -gt 0 ]; then
    echo -e "${YELLOW}  ⚠ 发现 ${TODO_COUNT} 个 TODO，建议提交前处理${NC}"
fi

if [ "$VIOLATIONS" -eq 0 ]; then
    echo -e "${GREEN}✓ 代码规范检查通过${NC}"
else
    FAILED=1
fi

# ---- 结果汇总 ----
echo ""
echo "================================================"
if [ "$FAILED" -eq 0 ]; then
    echo -e "${GREEN}✅ Harness 全部检查通过，允许提交${NC}"
    exit 0
else
    echo -e "${RED}❌ Harness 检查未通过，提交已阻止${NC}"
    echo -e "${RED}   请修复上述问题后重新提交${NC}"
    echo -e "${YELLOW}   参考 AGENTS.md 和 docs/how-to/add-new-feature.md${NC}"
    exit 1
fi
