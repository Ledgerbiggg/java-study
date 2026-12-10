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
 *
 * 完整路径是 /user/...：前端经网关访问要加前缀，写成 /api/user/1；
 * Feign 调用直接打 user 服务的端口（8081），不带 /api（见 order 服务的 UserClient）。
 */
@Tag(name = "用户", description = "用户信息查询")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    // 构造器注入，和 AuthController 一样
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 按 id 查一个用户：GET /user/1。用户不存在时抛业务异常（code 4004）。
     */
    @Operation(summary = "按 id 查用户", description = "不带密码。order 服务通过 Feign 调的就是这个接口")
    @GetMapping("/{id}")
    // @PathVariable：把路径里的 {id} 那一段取出来，转成 Long 传给参数。
    // 路径上写的不是数字（比如 /user/abc）时类型转换失败，走全局异常处理返回 400
    public Result<UserVO> getById(@PathVariable Long id) {
        // debug 级别：查询接口调得多，平时不想刷屏；application.yml 里把自己的包开成了 debug 所以能看到
        log.debug("[UserController] getById id={}", id);
        // 查不到时 service 返回 null（不抛异常），所以下一行要自己判断
        UserVO user = userService.getById(id);
        // service 查不到返回 null，不抛异常；在这里转成业务异常，前端拿到的是 {code:4004, msg:"用户不存在"}
        //（如果不判断直接返回，前端收到的是 data:null，分不清是"没有这个人"还是"出错了"）
        if (user == null) {
            throw new BusinessException(4004, "用户不存在");
        }
        // 走到这里 user 一定不是 null，包成 {code:200, data:用户信息} 返回
        return Result.success(user);
    }

    /**
     * 按 id 批量查用户：GET /user/batch?ids=1&ids=2&ids=3。一次调用代替 N 次单查。
     */
    @Operation(summary = "按 id 批量查用户", description = "给 order 服务查一批订单的用户名用，一次调用代替 N 次")
    @GetMapping("/batch")
    // @RequestParam：取 URL 问号后面的参数。同名参数出现多次，Spring MVC 自动收成一个 List
    public Result<List<UserVO>> listByIds(@RequestParam List<Long> ids) {
        // 查询接口调得多，用 debug 级别，不刷屏
        log.debug("[UserController] listByIds ids={}", ids);
        // service 返回的已经是 List<UserVO>，直接包进 Result
        return Result.success(userService.listByIds(ids));
    }
}
