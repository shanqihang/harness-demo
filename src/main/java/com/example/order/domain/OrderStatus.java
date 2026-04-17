package com.example.order.domain;

/**
 * 订单状态枚举。
 *
 * <p>合法的状态流转：
 * PENDING → CONFIRMED → SHIPPED → DELIVERED
 * PENDING → CANCELLED
 * CONFIRMED → CANCELLED
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
