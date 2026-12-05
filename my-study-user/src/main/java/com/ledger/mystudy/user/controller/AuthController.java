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
 */
@Tag(name = "认证", description = "登录、注册")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "登录", description = "校验用户名密码，成功返回 JWT")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        log.info("[AuthController] login username={}", req.username());
        return Result.success(userService.login(req));
    }

    @Operation(summary = "注册", description = "创建新用户，返回新用户 id")
    @PostMapping("/register")
    public Result<Map<String, Long>> register(@Valid @RequestBody RegisterRequest req) {
        log.info("[AuthController] register username={}", req.username());
        Long id = userService.register(req);
        return Result.success(Map.of("id", id));
    }
}
