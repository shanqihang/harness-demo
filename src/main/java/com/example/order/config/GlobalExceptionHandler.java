package com.example.order.config;

import com.example.order.service.OrderException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器（统一错误响应格式）。
 *
 * <p>这是 Harness 的一个推理型传感器（Inferential Sensor）：
 * 将各种异常统一转换为规范的 HTTP 错误响应，
 * 同时记录结构化日志便于 AI Agent 分析问题根因。
 *
 * <p>AI Agent 注意：
 * - 新增业务异常类型时，在此处新增对应的 @ExceptionHandler
 * - 禁止直接在 Controller 中 try-catch，统一交由此处处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理订单业务异常（400 Bad Request）。
     */
    @ExceptionHandler(OrderException.class)
    public ProblemDetail handleOrderException(OrderException ex) {
        log.warn("订单业务异常: {}", ex.getMessage());
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setTitle("订单操作失败");
        return detail;
    }

    /**
     * 处理领域规则异常（422 Unprocessable Entity）。
     */
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(IllegalStateException ex) {
        log.warn("领域规则违反: {}", ex.getMessage());
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        detail.setTitle("业务规则错误");
        return detail;
    }

    /**
     * 处理参数校验异常（400 Bad Request），返回字段级错误详情。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        f -> f.getDefaultMessage() != null ? f.getDefaultMessage() : "无效值"
                ));
        log.warn("请求参数校验失败: {}", fieldErrors);
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "请求参数不合法");
        detail.setTitle("参数校验失败");
        detail.setProperty("fieldErrors", fieldErrors);
        return detail;
    }

    /**
     * 兜底处理未预期的异常（500 Internal Server Error）。
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception ex) {
        log.error("未预期的系统异常", ex);
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "系统内部错误，请稍后重试");
        detail.setTitle("系统错误");
        return detail;
    }
}
