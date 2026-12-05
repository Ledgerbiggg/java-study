package com.ledger.mystudy.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 全局异常处理：把异常统一转成 Result JSON，避免直接抛 500 页面。
 */
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：消息可直接展示给前端 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        log.warn("[BusinessException] {}", e.getMessage());
        return ResponseEntity.ok(Result.fail(e.getCode(), e.getMessage()));
    }

    /** @Valid 校验失败 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
        log.warn("[Validation] {}", msg);
        return ResponseEntity.ok(Result.fail(400, msg));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraint(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .collect(Collectors.joining("; "));
        log.warn("[Validation] {}", msg);
        return ResponseEntity.ok(Result.fail(400, msg));
    }

    /** 请求体不是合法 JSON / 编码不对 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleUnreadable(HttpMessageNotReadableException e) {
        log.warn("[BadRequest] 请求体无法解析: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.ok(Result.fail(400, "请求体不是合法的 JSON（请确认 Content-Type 为 application/json 且使用 UTF-8 编码）"));
    }

    /** 缺少必填参数 / 参数类型不匹配 */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Result<Void>> handleBadParam(Exception e) {
        log.warn("[BadRequest] {}", e.getMessage());
        return ResponseEntity.ok(Result.fail(400, "请求参数错误: " + e.getMessage()));
    }

    /**
     * 缺少网关传入的身份头（如 X-User-Id）。
     * 正常请求都会先过网关，网关验完 JWT 后把用户 id 写进这个头；缺了它说明请求根本没经过网关
     * （有人直接访问了业务服务的端口）。按"未登录"处理，返回 401，而不是落进兜底变成 500 系统繁忙。
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Result<Void>> handleMissingAuthHeader(MissingRequestHeaderException e) {
        log.warn("[Unauthorized] 缺少请求头 {}: {}", e.getHeaderName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Result.fail(401, "未登录（请求未经过网关）"));
    }

    /** 兜底：未知异常只给前端通用提示，详细堆栈留在日志里 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception e) {
        log.error("[UnhandledException]", e);
        return ResponseEntity.ok(Result.fail(500, "系统繁忙，请稍后重试"));
    }
}
