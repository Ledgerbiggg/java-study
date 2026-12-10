package com.ledger.mystudy.order.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求拦截器：服务间调用时，把当前请求的 Authorization 头原样带给下游服务。
 *
 * 场景：用户带 token 请求 -> 网关验签转发 -> order 服务 -> (Feign) -> user 服务
 * 没有它的话，order 调 user 时 Authorization 头会丢，user 就不知道"是谁"在调它。
 *
 * 注意：X-User-Id 不往下传。网关写给 order 的 X-User-Id 只对这一跳有效，
 * order 再调 user 时应该让 user 自己根据 Authorization 重新判断身份，避免头被层层转发放大信任范围。
 */
// @Component：注册成 Spring Bean。Feign 会收集容器里所有的 RequestInterceptor，每次发请求前挨个调用 apply
@Component
public class FeignTokenRelayInterceptor implements RequestInterceptor {

    /**
     * Feign 每次要发 HTTP 请求之前都会调用这个方法，template 就是"即将发出去的那个请求"，可以往上面加头。
     */
    @Override
    public void apply(RequestTemplate template) {
        // 从当前线程绑定的请求上下文里拿到原始请求；没有就是定时任务等非 HTTP 场景，直接跳过
        // instanceof ... servlet 是"模式匹配"：判断类型的同时定义一个局部变量，成立才进 if，比先 instanceof 再强转简洁
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes servlet) {
            HttpServletRequest request = servlet.getRequest();
            // 取原始请求的 Authorization 头（网关转发过来的 Bearer token）
            String auth = request.getHeader("Authorization");
            // 非 null 且不是空串才转发。没有 Authorization 头（比如没带 token 的请求）就什么都不加，保持原样发出去
            if (auth != null && !auth.isEmpty()) {
                // 把 token 原样加到即将发给 user 服务的请求上，user 服务就知道是谁在调它
                template.header("Authorization", auth);
            }
        }
    }
}
