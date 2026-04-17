package com.example.order.service;

import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import com.example.order.repository.OrderRepository;
import com.example.order.service.dto.AddItemRequest;
import com.example.order.service.dto.CreateOrderRequest;
import com.example.order.service.dto.OrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * OrderService 单元测试 —— Harness 的行为传感器（Behavioral Sensor）。
 *
 * <p>每个 Service 方法都有对应的测试，覆盖正常流程和异常流程。
 * AI Agent 在修改 Service 逻辑时，必须同步更新此文件。
 *
 * <p>测试采用 Mockito 隔离外部依赖，确保测试速度快且稳定。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService 单元测试")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order pendingOrder;

    @BeforeEach
    void setUp() {
        pendingOrder = Order.create("customer-001");
    }

    // ========== createOrder ==========

    @Nested
    @DisplayName("createOrder - 创建订单")
    class CreateOrderTests {

        @Test
        @DisplayName("正常创建订单，返回 PENDING 状态")
        void shouldCreateOrderSuccessfully() {
            when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);

            OrderResponse response = orderService.createOrder(new CreateOrderRequest("customer-001"));

            assertThat(response.customerId()).isEqualTo("customer-001");
            assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.items()).isEmpty();
            verify(orderRepository, times(1)).save(any(Order.class));
        }
    }

    // ========== addItem ==========

    @Nested
    @DisplayName("addItem - 添加商品")
    class AddItemTests {

        @Test
        @DisplayName("向 PENDING 订单添加商品成功")
        void shouldAddItemToPendingOrder() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            AddItemRequest request = new AddItemRequest("product-A", 2, new BigDecimal("99.90"));
            OrderResponse response = orderService.addItem(1L, request);

            assertThat(response.items()).hasSize(1);
            assertThat(response.items().get(0).productId()).isEqualTo("product-A");
            assertThat(response.items().get(0).quantity()).isEqualTo(2);
            assertThat(response.totalAmount()).isEqualByComparingTo("199.80");
        }

        @Test
        @DisplayName("订单不存在时，抛出 OrderException")
        void shouldThrowWhenOrderNotFound() {
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.addItem(999L,
                    new AddItemRequest("product-A", 1, new BigDecimal("10.00"))))
                    .isInstanceOf(OrderException.class)
                    .hasMessageContaining("999");
        }
    }

    // ========== confirmOrder ==========

    @Nested
    @DisplayName("confirmOrder - 确认订单")
    class ConfirmOrderTests {

        @Test
        @DisplayName("有商品的 PENDING 订单可以确认")
        void shouldConfirmOrderWithItems() {
            pendingOrder.addItem("product-A", 1, new BigDecimal("50.00"));
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            OrderResponse response = orderService.confirmOrder(1L);

            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("没有商品的订单确认时，抛出 IllegalStateException")
        void shouldThrowWhenConfirmingEmptyOrder() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            assertThatThrownBy(() -> orderService.confirmOrder(1L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("没有商品");
        }

        @Test
        @DisplayName("已取消的订单无法确认")
        void shouldThrowWhenConfirmingCancelledOrder() {
            pendingOrder.cancel();
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            assertThatThrownBy(() -> orderService.confirmOrder(1L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("CANCELLED");
        }
    }

    // ========== cancelOrder ==========

    @Nested
    @DisplayName("cancelOrder - 取消订单")
    class CancelOrderTests {

        @Test
        @DisplayName("PENDING 状态的订单可以取消")
        void shouldCancelPendingOrder() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            OrderResponse response = orderService.cancelOrder(1L);

            assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        @DisplayName("CONFIRMED 状态的订单可以取消")
        void shouldCancelConfirmedOrder() {
            pendingOrder.addItem("product-A", 1, new BigDecimal("10.00"));
            pendingOrder.confirm();
            when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

            OrderResponse response = orderService.cancelOrder(1L);

            assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        }
    }

    // ========== getOrdersByCustomer ==========

    @Nested
    @DisplayName("getOrdersByCustomer - 查询客户订单")
    class GetOrdersByCustomerTests {

        @Test
        @DisplayName("返回该客户的所有订单")
        void shouldReturnAllOrdersForCustomer() {
            Order order2 = Order.create("customer-001");
            when(orderRepository.findByCustomerId("customer-001"))
                    .thenReturn(List.of(pendingOrder, order2));

            List<OrderResponse> responses = orderService.getOrdersByCustomer("customer-001");

            assertThat(responses).hasSize(2);
            assertThat(responses).allMatch(r -> "customer-001".equals(r.customerId()));
        }

        @Test
        @DisplayName("客户没有订单时，返回空列表（不抛异常）")
        void shouldReturnEmptyListWhenNoOrders() {
            when(orderRepository.findByCustomerId("unknown-customer")).thenReturn(List.of());

            List<OrderResponse> responses = orderService.getOrdersByCustomer("unknown-customer");

            assertThat(responses).isEmpty();
        }
    }
}
