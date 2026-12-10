package com.ledger.mystudy.order.client;

import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.order.model.vo.UserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 用户服务的 Feign 客户端 —— 这是本项目的核心学习点。
 *
 * 对比旧项目（ledger-open-api）的做法：api_order 直接在 pom 里依赖 api_user，
 * 把 user 模块的代码拷一份进自己的 jar，然后用 import 直接调它的 Service。
 * 问题：两个服务其实共用一份代码、一个数据库，改 user 的代码 order 也得重新发布，不是真正的独立。
 *
 * 现在的做法：order 只声明"user 服务有哪些接口"，调用时 Feign 在背后发 HTTP 请求。
 *   name  = 服务名，对应 Nacos 上注册的名字（和 user 服务 application.yml 里的 spring.application.name 一致）
 *   path  = user 服务里 UserController 的 @RequestMapping 前缀
 * 运行时流程：ms-user 这个名字 -> 去 Nacos 查到实际地址(如 10.x.x.x:8081) -> 发 HTTP GET /user/{id}
 *
 * url 属性：默认空字符串 = 走 Nacos 服务发现（正常模式）。
 * 本地调试不想依赖 Nacos 时，可以传 --user-service.url=http://127.0.0.1:8081 直连某个 user 实例。
 */
// 这是一个纯接口，没有任何实现类。启动时 Feign 用"动态代理"生成实现并注册成 Bean，注入 UserClient 就能用
@FeignClient(name = "ms-user", path = "/user", url = "${user-service.url:}")
public interface UserClient {

    /** 看起来像调本地方法，实际是 HTTP 调用 ms-user 服务的 GET /user/{id} */
    // @GetMapping("/{id}")：方法上的路径要拼上 @FeignClient 的 path，最终请求 GET /user/{id}
    // @PathVariable("id")：把参数 id 填进路径的 {id} 占位符。这里的属性名不能省，接口参数名编译后可能拿不到
    @GetMapping("/{id}")
    Result<UserVO> getUserById(@PathVariable("id") Long id);

    /**
     * 批量查用户：GET /user/batch?ids=1&ids=2&ids=3
     * Spring MVC 会把同名多个参数收成一个 List，所以服务端用的是 @RequestParam List<Long> ids。
     * 一批订单要显示用户名时调这个，不要循环调上面的单查（那是 N+1 问题）。
     */
    // @RequestParam("ids")：这个参数放在 URL 问号后面。List 展开后是 ids=1&ids=2&ids=3（同名出现多次）
    @GetMapping("/batch")
    Result<List<UserVO>> listByIds(@RequestParam("ids") List<Long> ids);
}
