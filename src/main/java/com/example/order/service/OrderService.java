package com.example.order.service;

import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import com.example.order.repository.OrderRepository;
import com.example.order.service.dto.AddItemRequest;
import com.example.order.service.dto.CreateOrderRequest;
import com.example.order.service.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 订单业务服务（Application Service）。
 *
 * <p>职责：
 * 1. 编排领域对象完成用例
 * 2. 处理事务边界
 * 3. 将 Domain 对象转换为 DTO 后返回给 Controller
 *
 * <p>AI Agent 注意：
 * - 每个 public 方法必须有对应的单元测试（见 OrderServiceTest）
 * - 禁止在此层直接返回 JPA Entity，必须调用 OrderResponse.from() 转换
 * - 业务异常统一使用 OrderException 抛出
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * 创建新订单。
     *
     * @param request 创建订单请求
     * @return 创建成功的订单信息
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("创建订单, customerId={}", request.customerId());
        Order order = Order.create(request.customerId());
        Order saved = orderRepository.save(order);
        log.info("订单创建成功, orderId={}", saved.getId());
        return OrderResponse.from(saved);
    }

    /**
     * 向订单中添加商品。
     *
     * @param orderId 订单ID
     * @param request 添加商品请求
     * @return 更新后的订单信息
     * @throws OrderException 当订单不存在或状态不允许添加商品时
     */
    @Transactional
    public OrderResponse addItem(Long orderId, AddItemRequest request) {
        log.info("添加商品到订单, orderId={}, productId={}", orderId, request.productId());
        Order order = findOrderOrThrow(orderId);
        order.addItem(request.productId(), request.quantity(), request.price());
        return OrderResponse.from(order);
    }

    /**
     * 确认订单。
     *
     * @param orderId 订单ID
     * @return 确认后的订单信息
     * @throws OrderException 当订单不存在或无法确认时
     */
    @Transactional
    public OrderResponse confirmOrder(Long orderId) {
        log.info("确认订单, orderId={}", orderId);
        Order order = findOrderOrThrow(orderId);
        order.confirm();
        log.info("订单已确认, orderId={}, totalAmount={}", orderId, order.totalAmount());
        return OrderResponse.from(order);
    }

    /**
     * 取消订单。
     *
     * @param orderId 订单ID
     * @return 取消后的订单信息
     * @throws OrderException 当订单不存在或无法取消时
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        log.info("取消订单, orderId={}", orderId);
        Order order = findOrderOrThrow(orderId);
        order.cancel();
        return OrderResponse.from(order);
    }

    /**
     * 查询订单详情。
     *
     * @param orderId 订单ID
     * @return 订单详情
     * @throws OrderException 当订单不存在时
     */
    public OrderResponse getOrder(Long orderId) {
        return OrderResponse.from(findOrderOrThrow(orderId));
    }

    /**
     * 查询客户的所有订单。
     *
     * @param customerId 客户ID
     * @return 该客户的订单列表
     */
    public List<OrderResponse> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    /**
     * 查询指定状态的所有订单。
     *
     * @param status 订单状态
     * @return 指定状态的订单列表
     */
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    // ========== 私有辅助方法 ==========

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderException("订单不存在: " + orderId));
    }
}
