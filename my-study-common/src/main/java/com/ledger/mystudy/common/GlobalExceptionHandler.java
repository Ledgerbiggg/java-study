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
 *
 * 【知识点】工作原理：
 *   - @RestControllerAdvice = @ControllerAdvice + @ResponseBody：对"所有 Controller"生效，且返回值直接写成 JSON
 *   - Controller 里抛出异常后，Spring 会按异常类型找带对应 @ExceptionHandler 的方法来处理，
 *     找不到更具体的就落到 Exception.class 那个兜底方法上
 *   - 所以 Controller / Service 里不用写 try-catch，只管 throw，统一在这里收口
 *
 * 前端因此永远收到 { code, msg, data } 这个固定结构，靠 code 判断成功还是失败。
 */
@RestControllerAdvice
// 只在 Servlet(MVC) 应用里生效（user / order）；网关是 WebFlux，没有 Controller 这一套
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：消息可直接展示给前端。
     * Controller / Service 里 throw new BusinessException(...) 之后就会进到这里。
     */
    @ExceptionHandler(BusinessException.class)  // 声明这个方法处理哪一种异常
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        // 记 warn 而不是 error：这是业务上预期内的异常（比如用户名已存在），不是程序 bug，但排查问题时又需要能搜到
        log.warn("[BusinessException] {}", e.getMessage());
        // HTTP 状态码用 200、靠 Result.code 表达失败：前端只需按一套规则解析 body。
        // Result<Void> 表示失败时不带数据，data 是 null
        return ResponseEntity.ok(Result.fail(e.getCode(), e.getMessage()));
    }

    /**
     * @Valid 校验失败时进来（比如 @RequestBody 上的对象里，字段标了 @NotBlank 却传了空）。
     * 例：TestController 的 POST /test/add，@Valid @RequestBody AddRequest req，name 传了空串就会走到这里。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValid(MethodArgumentNotValidException e) {
        // 把所有没通过的字段错误拼成一句话，比如 "用户名不能为空; 年龄不能小于 0"
        // getBindingResult() 里装着"参数绑定 + 校验"的全部结果，getFieldErrors() 只取"对象字段"上的错误
        String msg = e.getBindingResult().getFieldErrors().stream()
                // 每个错误只取提示语（就是注解里写的 message）
                .map(FieldError::getDefaultMessage)
                // 提示语可能是 null，先过滤掉，不然拼出来会出现 "null"
                .filter(Objects::nonNull)
                // 用 "; " 连接成一个字符串
                .collect(Collectors.joining("; "));
        log.warn("[Validation] {}", msg);
        // 业务码给 400：参数不合法是客户端的问题
        return ResponseEntity.ok(Result.fail(400, msg));
    }

    /**
     * 参数校验失败（另一种触发方式）时进来。
     * 和上面的区别：上面的方法需要对象字段上的 @Valid；这个是直接标在 Controller 方法的单个参数上
     * （类上加 @Validated、参数上加 @Min 之类）时抛的异常。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraint(ConstraintViolationException e) {
        // getPropertyPath() 是哪个参数 / 字段不合法（如 "page"），getMessage() 是提示语
        // getConstraintViolations()：拿到全部校验错误，每个叫 ConstraintViolation（一条 = 一个没通过的地方）
        // stream()：把它变成流，下面就能像上面 handleValid 那样链式写 map + collect
        String msg = e.getConstraintViolations().stream()
                // 把每条错误变成"字段名 + 空格 + 提示语"：v.getPropertyPath() 是出错的字段名（如 username），
                // v.getMessage() 是校验注解上写的提示文字（如 "不能为空"）→ "username 不能为空"
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                // Collectors.joining("; ")：把多个字符串用 "; " 拼成一条，如 "username 不能为空; age 必须大于 0"
                .collect(Collectors.joining("; "));
        // 把拼好的校验错误打成 warn 日志，方便在控制台看到到底是哪些参数不合法
        log.warn("[Validation] {}", msg);
        // 和上面 handleValid 一样：HTTP 200 + 业务码 400，msg 里带着具体哪些字段错了
        return ResponseEntity.ok(Result.fail(400, msg));
    }

    /** 请求体不是合法 JSON / 编码不对 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleUnreadable(HttpMessageNotReadableException e) {
        // getMostSpecificCause() 取最里层的根因（Spring 包了好几层异常，直接打 e.getMessage() 会是一大串包装信息）
        log.warn("[BadRequest] 请求体无法解析: {}", e.getMostSpecificCause().getMessage());
        // 不把原始报错返回给前端：里面可能带类名、字段名等信息，给它一句能看懂、能自查的提示就够了
        return ResponseEntity.ok(Result.fail(400, "请求体不是合法的 JSON（请确认 Content-Type 为 application/json 且使用 UTF-8 编码）"));
    }

    /** 缺少必填参数 / 参数类型不匹配 */
    // 大括号里可以写多个异常类型：两种情况的处理方式一样，就共用一个方法（参数按它们的共同父类 Exception 接）
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Result<Void>> handleBadParam(Exception e) {
        // MissingServletRequestParameterException：必填参数没传，如 ?id= 漏了
        // MethodArgumentTypeMismatchException：传了但类型转不了，如 id=abc 要转成 Long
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
        // getHeaderName() 是缺的那个请求头名字，打出来方便确认是哪个头没传
        log.warn("[Unauthorized] 缺少请求头 {}: {}", e.getHeaderName(), e.getMessage());
        // 这里和上面几个不一样：HTTP 状态码给 401（未登录），而不是 200。
        // 调用方（前端 / 其他服务）不解析 body 也能从状态码直接知道是"没登录"
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Result.fail(401, "未登录（请求未经过网关）"));
    }

    /** 兜底：未知异常只给前端通用提示，详细堆栈留在日志里 */
    @ExceptionHandler(Exception.class)  // Exception 是所有异常的父类，上面没匹配到的异常都会落到这里
    public ResponseEntity<Result<Void>> handleOther(Exception e) {
        // 记 error 且把异常对象 e 作为最后一个参数传出：日志框架会打印完整堆栈，排查 NPE 这类 bug 全靠它
        log.error("[UnhandledException]", e);
        // 走到这儿的都是没预料到的错误（空指针、SQL 挂了……），属于程序 bug，所以用 error 级别
        // 不把 e.getMessage() 返回给前端：可能泄漏表名 / SQL / 类名，统一只说"系统繁忙"
        return ResponseEntity.ok(Result.fail(500, "系统繁忙，请稍后重试"));
    }
}
