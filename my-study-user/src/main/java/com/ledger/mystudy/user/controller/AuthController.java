package com.ledger.mystudy.user.controller;

import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录 / 注册。这两个接口在网关的白名单里，不需要 token。
 *
 * 【知识点】几个注解各管什么：
 *   @RestController  = @Controller + @ResponseBody：方法返回的对象直接写成 JSON 放进响应体，不去找 html 页面
 *   @RequestMapping("/auth")  类上的前缀，和方法的 @PostMapping("/login") 拼成完整路径 /auth/login
 *   @Tag / @Operation  只给 Swagger 接口文档看的，对接口运行没有任何影响
 */
@Tag(name = "认证", description = "登录、注册")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    // 声明成依赖但不 new：Spring 启动时会把它注进来（下面构造器里完成）
    private final UserService userService;

    // 构造器注入：只有一个构造器时，Spring 自动用它创建 Bean，不用写 @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 登录：POST /auth/login。校验通过就返回 JWT 和用户信息，失败由全局异常处理器返回错误码。
     */
    @Operation(summary = "登录", description = "校验用户名密码，成功返回 JWT")
    @PostMapping("/login")
    // @Valid：检查 LoginRequest 字段上的校验注解，不通过就抛异常，不会进到方法体里
    // @RequestBody：把请求的 JSON 解析成 LoginRequest 对象
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        // 打 info：登录是关键操作，出了问题要能查到"谁在什么时候尝试登录"。只打用户名，不打密码
        log.info("[AuthController] login username={}", req.username());
        // 具体怎么校验、怎么签发 token 都在 service 里，Controller 只负责接请求、包结果
        // Result.success(...) 包成统一格式 {code:200, msg:"success", data:{...}}，前端按 code 判断成败
        return Result.success(userService.login(req));
    }

    /**
     * 注册：POST /auth/register。成功返回 {id: 新用户id}。
     */
    @Operation(summary = "注册", description = "创建新用户，返回新用户 id")
    @PostMapping("/register")
    // 返回 Map<String, Long>：只需要回一个 id，没必要专门建一个类，用 Map 装就行
    public Result<Map<String, Long>> register(@Valid @RequestBody RegisterRequest req) {
        // 和 login 一样只打用户名，不打密码
        log.info("[AuthController] register username={}", req.username());
        // 交给 service 查重、哈希密码、入库，返回新用户的 id
        Long id = userService.register(req);
        // Map.of：不可变 Map 的简写，序列化成 JSON 就是 {"id": 1}
        return Result.success(Map.of("id", id));
    }
}
