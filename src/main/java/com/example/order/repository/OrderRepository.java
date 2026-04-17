package com.example.order.repository;

import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 订单数据访问接口（Repository Port）。
 *
 * <p>AI Agent 注意：
 * - 此接口只能被 Service 层调用（ArchUnit 会自动检查违规）
 * - 新增查询方法必须遵循 Spring Data 命名规范
 * - 复杂查询使用 @Query 注解并附上注释说明
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根据客户ID查询所有订单。
     *
     * @param customerId 客户ID
     * @return 该客户的所有订单列表
     */
    List<Order> findByCustomerId(String customerId);

    /**
     * 根据订单状态查询订单。
     *
     * @param status 订单状态
     * @return 指定状态的订单列表
     */
    List<Order> findByStatus(OrderStatus status);
}
