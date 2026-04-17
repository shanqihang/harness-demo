package com.example.order.service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 添加商品到订单请求 DTO。
 */
public record AddItemRequest(
        @NotBlank(message = "productId 不能为空")
        String productId,

        @Min(value = 1, message = "数量必须大于0")
        int quantity,

        @NotNull(message = "价格不能为空")
        @DecimalMin(value = "0.01", message = "价格必须大于0")
        BigDecimal price
) {}
