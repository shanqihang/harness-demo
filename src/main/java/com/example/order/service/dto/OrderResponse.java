package com.example.order.service.dto;

import com.example.order.domain.Order;
import com.example.order.domain.OrderItem;
import com.example.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单响应 DTO。
 *
 * <p>AI Agent 注意：
 * - 使用 {@link #from(Order)} 工厂方法从 Domain 对象转换
 * - 禁止在 Controller 或 Service 中直接构造此对象的字段
 * - 新增字段时必须同时更新 from() 方法
 */
public record OrderResponse(
        Long id,
        String customerId,
        OrderStatus status,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    /**
     * 从 Domain 实体转换为响应 DTO（防腐层）。
     *
     * @param order 订单领域对象
     * @return 响应 DTO
     */
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.totalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    /**
     * 订单商品响应 DTO（嵌套）。
     */
    public record OrderItemResponse(
            Long id,
            String productId,
            int quantity,
            BigDecimal price,
            BigDecimal subtotal
    ) {
        public static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
                    item.getId(),
                    item.getProductId(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }
    }
}
