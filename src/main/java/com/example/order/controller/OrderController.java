package com.example.order.controller;

import com.example.order.domain.OrderStatus;
import com.example.order.service.OrderService;
import com.example.order.service.dto.AddItemRequest;
import com.example.order.service.dto.CreateOrderRequest;
import com.example.order.service.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单 REST API 控制器。
 *
 * <p>职责：处理 HTTP 请求/响应，参数校验，委托给 Service 执行业务逻辑。
 *
 * <p>AI Agent 注意：
 * - 禁止在此类中编写任何业务逻辑
 * - 禁止直接调用 Repository
 * - 新增端点必须更新 docs/api-contracts.md
 *
 * <p>API 文档参见: docs/api-contracts.md
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/v1/orders — 创建新订单。
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/orders/{id} — 查询订单详情。
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    /**
     * GET /api/v1/orders?customerId={customerId} — 查询客户订单列表。
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) OrderStatus status) {
        if (customerId != null) {
            return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
        }
        if (status != null) {
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * POST /api/v1/orders/{id}/items — 添加商品到订单。
     */
    @PostMapping("/{id}/items")
    public ResponseEntity<OrderResponse> addItem(
            @PathVariable Long id,
            @Valid @RequestBody AddItemRequest request) {
        return ResponseEntity.ok(orderService.addItem(id, request));
    }

    /**
     * POST /api/v1/orders/{id}/confirm — 确认订单。
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.confirmOrder(id));
    }

    /**
     * POST /api/v1/orders/{id}/cancel — 取消订单。
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }
}
