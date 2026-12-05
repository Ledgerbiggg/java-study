package com.ledger.mystudy.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 【知识点】过滤器 Filter —— 最外层的"门卫"。
 *
 * 它是 Servlet 规范的东西，比 Spring MVC 还靠外。一个请求的完整生命周期：
 *
 *   浏览器 -> Tomcat -> [Filter 链] -> DispatcherServlet -> [Interceptor preHandle] -> Controller
 *          -> Service -> Mapper -> 数据库
 *          -> [Interceptor postHandle] -> 渲染响应 -> [Interceptor afterCompletion]
 *          -> [Filter 的 chain.doFilter 之后] -> Tomcat -> 浏览器
 *
 * 特点：
 *   - 只能拿到"原始的"请求和响应（HttpServletRequest / Response），还不知道会交给哪个 Controller
 *   - 可以直接改请求头、响应头，甚至不往下走（比如鉴权失败直接写 401）
 *   - Spring Security、编码过滤器、跨域过滤器，都是 Filter
 *
 * 继承 OncePerRequestFilter 而不是直接实现 Filter：
 *   一次请求可能因为"转发 forward"被同一个 Filter 处理两次，OncePerRequestFilter 保证只执行一次。
 *
 * @Order(1)：数字越小越先执行。只是演示，一个 Filter 时写不写都行。
 */
@Component
@Order(1)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class LoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    /** 请求开始时间的属性名，放进 request 里，后面拦截器可以取出来对比 */
    public static final String ATTR_START_TIME = "requestStartTime";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        request.setAttribute(ATTR_START_TIME, start);
        String method = request.getMethod();
        String uri = request.getRequestURI();

        log.info("[Filter] 进来: {} {}", method, uri);

        try {
            // 必须调用 chain.doFilter，请求才会继续往下走；不调就等于在这里把请求拦下来了
            chain.doFilter(request, response);
        } finally {
            // finally：不管后面有没有抛异常，都会执行，所以这里能统计到真实耗时
            long cost = System.currentTimeMillis() - start;
            log.info("[Filter] 出去: {} {} status={} cost={}ms", method, uri, response.getStatus(), cost);
        }
    }
}
