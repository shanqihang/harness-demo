package com.example.order.service;

import com.example.order.domain.OrderStatus;
import com.example.order.service.dto.AddItemRequest;
import com.example.order.service.dto.CreateOrderRequest;
import com.example.order.service.dto.OrderResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * 订单服务集成测试。
 *
 * <p>使用真实 Spring 容器 + H2 内存数据库，验证端到端流程。
 * 这是 Harness 的集成行为传感器（Integration Behavioral Sensor）。
 */
@SpringBootTest
@Transactional
@DisplayName("OrderService 集成测试")
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Test
    @DisplayName("完整订单生命周期：创建→添加商品→确认")
    void shouldCompleteFullOrderLifecycle() {
        // 1. 创建订单
        OrderResponse created = orderService.createOrder(new CreateOrderRequest("customer-IT-001"));
        assertThat(created.id()).isNotNull();
        assertThat(created.status()).isEqualTo(OrderStatus.PENDING);

        // 2. 添加商品
        Long orderId = created.id();
        OrderResponse withItem = orderService.addItem(orderId,
                new AddItemRequest("prod-X", 3, new BigDecimal("29.90")));
        assertThat(withItem.items()).hasSize(1);
        assertThat(withItem.totalAmount()).isEqualByComparingTo("89.70");

        // 3. 再添加一个商品
        orderService.addItem(orderId, new AddItemRequest("prod-Y", 1, new BigDecimal("15.00")));

        // 4. 确认订单
        OrderResponse confirmed = orderService.confirmOrder(orderId);
        assertThat(confirmed.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(confirmed.items()).hasSize(2);
        assertThat(confirmed.totalAmount()).isEqualByComparingTo("104.70");
    }

    @Test
    @DisplayName("取消订单：CONFIRMED 状态可以取消")
    void shouldCancelConfirmedOrder() {
        OrderResponse order = orderService.createOrder(new CreateOrderRequest("customer-IT-002"));
        orderService.addItem(order.id(), new AddItemRequest("prod-Z", 1, BigDecimal.TEN));
        orderService.confirmOrder(order.id());

        OrderResponse cancelled = orderService.cancelOrder(order.id());
        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("按客户ID查询订单：创建多个订单后能全部查到")
    void shouldFindAllOrdersForCustomer() {
        String customerId = "customer-IT-003";
        orderService.createOrder(new CreateOrderRequest(customerId));
        orderService.createOrder(new CreateOrderRequest(customerId));
        orderService.createOrder(new CreateOrderRequest(customerId));

        List<OrderResponse> orders = orderService.getOrdersByCustomer(customerId);
        assertThat(orders).hasSize(3);
        assertThat(orders).allMatch(o -> customerId.equals(o.customerId()));
    }

    @Test
    @DisplayName("已取消的订单无法再次确认")
    void shouldNotConfirmCancelledOrder() {
        OrderResponse order = orderService.createOrder(new CreateOrderRequest("customer-IT-004"));
        orderService.addItem(order.id(), new AddItemRequest("prod-A", 1, BigDecimal.TEN));
        orderService.cancelOrder(order.id());

        assertThatThrownBy(() -> orderService.confirmOrder(order.id()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CANCELLED");
    }
}
