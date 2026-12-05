package com.ledger.mystudy.user.controller;

import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.user.model.vo.UserVO;
import com.ledger.mystudy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户查询接口。
 * 既给前端用，也给 ms-order 服务通过 Feign 调用（Feign 需要知道"是谁"时）。
 */
@Tag(name = "用户", description = "用户信息查询")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "按 id 查用户", description = "不带密码。order 服务通过 Feign 调的就是这个接口")
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        log.debug("[UserController] getById id={}", id);
        UserVO user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(4004, "用户不存在");
        }
        return Result.success(user);
    }

    @Operation(summary = "按 id 批量查用户", description = "给 order 服务查一批订单的用户名用，一次调用代替 N 次")
    @GetMapping("/batch")
    public Result<List<UserVO>> listByIds(@RequestParam List<Long> ids) {
        log.debug("[UserController] listByIds ids={}", ids);
        return Result.success(userService.listByIds(ids));
    }
}
