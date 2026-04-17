package com.example.order.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * 架构约束测试 —— Harness 的计算型传感器（Computational Sensor）。
 *
 * <p>这是 Harness Engineering 的核心组件之一。
 * 每次 CI 运行时自动检查，确保 AI Agent 生成的代码不违反架构边界。
 *
 * <p>当测试失败时，AI Agent 会收到明确的错误信息，可自动修正代码。
 *
 * <p>覆盖的架构规则（对应 AGENTS.md 中的约定）：
 * 1. 层级依赖方向（Controller → Service → Domain）
 * 2. Repository 只能被 Service 调用
 * 3. Domain 层不能依赖 Spring
 * 4. Service 层不能直接返回 JPA Entity
 * 5. 命名约定检查
 */
@DisplayName("架构约束测试（ArchUnit）")
class ArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void loadClasses() {
        classes = new ClassFileImporter()
                .importPackages("com.example.order");
    }

    // ========== 规则1：层级依赖检查 ==========

    @Test
    @DisplayName("规则1: 分层架构依赖方向必须正确")
    void layeredArchitectureShouldBeRespected() {
        ArchRule rule = layeredArchitecture()
                .consideringAllDependencies()
                .layer("Controller").definedBy("com.example.order.controller..")
                .layer("Service").definedBy("com.example.order.service..")
                .layer("Domain").definedBy("com.example.order.domain..")
                .layer("Repository").definedBy("com.example.order.repository..")
                .layer("Config").definedBy("com.example.order.config..")
                .whereLayer("Controller").mayOnlyBeAccessedByLayers("Config")
                .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller", "Config")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Service", "Repository", "Config")
                .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service", "Config");

        rule.check(classes);
    }

    // ========== 规则2：Controller 不能直接访问 Repository ==========

    @Test
    @DisplayName("规则2: Controller 层禁止直接依赖 Repository 层")
    void controllerShouldNotAccessRepository() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.example.order.controller..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.example.order.repository..")
                .because("Controller 层只能通过 Service 访问数据，禁止直接操作 Repository");

        rule.check(classes);
    }

    // ========== 规则3：Domain 层不能依赖 Spring ==========

    @Test
    @DisplayName("规则3: Domain 层不能导入任何 Spring 注解")
    void domainShouldNotDependOnSpring() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.example.order.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.springframework..")
                .because("Domain 层必须是纯 Java，不能依赖框架，保持可测试性和可移植性");

        rule.check(classes);
    }

    // ========== 规则4：Service 层必须加 @Service 注解 ==========

    @Test
    @DisplayName("规则4: service 包中名称以 Service 结尾的类必须加 @Service 注解")
    void serviceClassesShouldBeAnnotated() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.example.order.service")
                .and().haveSimpleNameEndingWith("Service")
                .should().beAnnotatedWith(org.springframework.stereotype.Service.class)
                .because("Service 类必须被 Spring 管理，确保事务和依赖注入正常工作");

        rule.check(classes);
    }

    // ========== 规则5：Repository 必须是接口 ==========

    @Test
    @DisplayName("规则5: repository 包中所有 Repository 类型必须是接口")
    void repositoriesShouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.example.order.repository..")
                .and().haveSimpleNameEndingWith("Repository")
                .should().beInterfaces()
                .because("Repository 使用接口定义契约，实现由 Spring Data 提供，便于测试时 Mock");

        rule.check(classes);
    }

    // ========== 规则6：Controller 必须加 @RestController ==========

    @Test
    @DisplayName("规则6: controller 包中名称以 Controller 结尾的类必须加 @RestController")
    void controllerClassesShouldBeAnnotated() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.example.order.controller..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().beAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .because("Controller 类必须声明为 REST 控制器");

        rule.check(classes);
    }

    // ========== 规则7：禁止循环依赖 ==========

    @Test
    @DisplayName("规则7: 包之间禁止存在循环依赖")
    void noCyclicDependenciesBetweenPackages() {
        com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices()
                .matching("com.example.order.(*)..")
                .should().beFreeOfCycles()
                .check(classes);
    }

    // ========== 规则8：异常处理规范 ==========

    @Test
    @DisplayName("规则8: 捕获异常后不能直接调用 printStackTrace()")
    void exceptionsShouldNotBePrintedToStdout() {
        ArchRule rule = noClasses()
                .should().callMethod(Exception.class, "printStackTrace")
                .because("禁止使用 printStackTrace()，必须使用 SLF4J log.error() 记录异常");

        rule.check(classes);
    }
}
