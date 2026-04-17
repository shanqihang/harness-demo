package com.example.order.service;

import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * 订单领域对象单元测试 —— 验证领域规则（Domain Rules Sensor）。
 *
 * <p>领域层是纯 Java，测试无需 Spring，极快运行。
 * AI Agent 每次修改 Order 类的业务规则后必须运行此测试。
 */
@DisplayName("Order 领域规则测试")
class OrderDomainTest {

    @Test
    @DisplayName("创建订单：customerId 为空时抛出异常")
    void shouldThrowWhenCustomerIdIsBlank() {
        assertThatThrownBy(() -> Order.create(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("customerId 不能为空");

        assertThatThrownBy(() -> Order.create(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("新创建的订单状态为 PENDING，商品列表为空")
    void newOrderShouldBePendingWithNoItems() {
        Order order = Order.create("cust-1");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getItems()).isEmpty();
        assertThat(order.totalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("添加商品：只有 PENDING 状态可以添加")
    void shouldOnlyAddItemsToPendingOrder() {
        Order order = Order.create("cust-1");
        order.addItem("prod-1", 2, new BigDecimal("10.00"));

        assertThat(order.getItems()).hasSize(1);
        assertThat(order.totalAmount()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("添加商品：数量为0或负数时抛出异常")
    void shouldThrowWhenQuantityIsInvalid() {
        Order order = Order.create("cust-1");

        assertThatThrownBy(() -> order.addItem("prod-1", 0, new BigDecimal("10.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("数量");

        assertThatThrownBy(() -> order.addItem("prod-1", -1, new BigDecimal("10.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("确认订单：空订单无法确认")
    void shouldNotConfirmOrderWithoutItems() {
        Order order = Order.create("cust-1");

        assertThatThrownBy(order::confirm)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("没有商品");
    }

    @Test
    @DisplayName("确认订单：有商品后可以确认，状态变为 CONFIRMED")
    void shouldConfirmOrderWithItems() {
        Order order = Order.create("cust-1");
        order.addItem("prod-1", 1, new BigDecimal("50.00"));
        order.confirm();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("取消订单：PENDING 和 CONFIRMED 状态可以取消")
    void shouldCancelPendingAndConfirmedOrders() {
        Order pending = Order.create("cust-1");
        pending.cancel();
        assertThat(pending.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        Order confirmed = Order.create("cust-2");
        confirmed.addItem("prod-1", 1, BigDecimal.TEN);
        confirmed.confirm();
        confirmed.cancel();
        assertThat(confirmed.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("getItems() 返回不可修改列表，防止绕过领域规则")
    void itemsListShouldBeUnmodifiable() {
        Order order = Order.create("cust-1");

        assertThatThrownBy(() -> order.getItems().add(null))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("总金额计算：多个商品求和正确")
    void shouldCalculateTotalAmountCorrectly() {
        Order order = Order.create("cust-1");
        order.addItem("prod-1", 3, new BigDecimal("10.00")); // 30.00
        order.addItem("prod-2", 2, new BigDecimal("25.50")); // 51.00

        assertThat(order.totalAmount()).isEqualByComparingTo("81.00");
    }
}
