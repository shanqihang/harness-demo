package com.example.order.service;

/**
 * 订单业务异常。
 *
 * <p>所有订单相关的业务错误统一通过此异常抛出，
 * 由 GlobalExceptionHandler 统一转换为 HTTP 响应。
 */
public class OrderException extends RuntimeException {

    public OrderException(String message) {
        super(message);
    }

    public OrderException(String message, Throwable cause) {
        super(message, cause);
    }
}
