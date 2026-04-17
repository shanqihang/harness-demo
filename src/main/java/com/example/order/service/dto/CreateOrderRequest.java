package com.example.order.service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建订单请求 DTO。
 *
 * <p>使用 Java Record 确保不可变性。
 */
public record CreateOrderRequest(
        @NotBlank(message = "customerId 不能为空")
        String customerId
) {}
