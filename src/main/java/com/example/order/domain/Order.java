package com.example.order.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 订单聚合根（Domain Entity）。
 *
 * <p>领域规则全部封装在此类中，不依赖任何 Spring Bean。
 * AI Agent 注意：业务规则修改必须同步更新对应的单元测试。
 */
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    /**
     * 创建新订单（工厂方法）。
     *
     * @param customerId 客户ID，不能为空
     * @return 状态为 PENDING 的新订单
     */
    public static Order create(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId 不能为空");
        }
        Order order = new Order();
        order.customerId = customerId;
        order.status = OrderStatus.PENDING;
        order.createdAt = LocalDateTime.now();
        return order;
    }

    /**
     * 添加商品到订单。
     *
     * <p>领域规则：只有 PENDING 状态的订单才能添加商品。
     *
     * @param productId 商品ID
     * @param quantity  数量（必须大于0）
     * @param price     单价（必须大于0）
     */
    public void addItem(String productId, int quantity, BigDecimal price) {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("只有 PENDING 状态的订单才能添加商品，当前状态: " + this.status);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("商品数量必须大于0");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("商品价格必须大于0");
        }
        this.items.add(new OrderItem(productId, quantity, price));
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 确认订单（PENDING → CONFIRMED）。
     *
     * <p>领域规则：订单必须有至少一个商品才能确认。
     */
    public void confirm() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("只有 PENDING 状态的订单才能确认，当前状态: " + this.status);
        }
        if (this.items.isEmpty()) {
            throw new IllegalStateException("订单中没有商品，无法确认");
        }
        this.status = OrderStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 取消订单。
     *
     * <p>领域规则：已发货（SHIPPED）的订单不能取消。
     */
    public void cancel() {
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("已发货或已完成的订单不能取消，当前状态: " + this.status);
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 计算订单总金额。
     *
     * @return 所有商品价格之和
     */
    public BigDecimal totalAmount() {
        return items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 返回不可修改的商品列表（防止外部绕过领域规则直接修改）。
     */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
