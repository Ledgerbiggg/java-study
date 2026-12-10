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
 *
 * 这个过滤器干的事：每个请求进来时打一行日志、出去时再打一行（带状态码和耗时），看控制台就能知道请求有没有到后端、花了多久。
 */
@Component
@Order(1)
// 只在 Servlet(MVC) 应用里注册（user / order）。网关是 WebFlux，没有 Servlet Filter 这一套
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class LoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    /** 请求开始时间的属性名，放进 request 里，后面拦截器可以取出来对比 */
    public static final String ATTR_START_TIME = "requestStartTime";

    /**
     * 每个 HTTP 请求进来时被 Tomcat 自动调用一次（不需要谁手动调），本类的核心方法。
     * OncePerRequestFilter 已经把"只执行一次"的判断做好了，我们只管写过滤逻辑。
     *
     * @param request  本次请求，可以读请求头、路径、参数，也可以往里塞属性
     * @param response 本次响应，可以写响应头、状态码
     * @param chain    过滤器链：调用它的 doFilter 表示"放行，交给下一个 Filter 或后面的 Controller"
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // 记下进入时间（毫秒时间戳），出去时用它算耗时
        long start = System.currentTimeMillis();
        // 把开始时间挂到 request 上（一个请求内有效的小仓库），后面的拦截器想算自己那段耗时可以从这里取
        request.setAttribute(ATTR_START_TIME, start);
        // 请求方式：GET / POST / PUT / DELETE ...
        String method = request.getMethod();
        // 请求路径，如 /user/1。只有路径，不含域名和 ? 后面的查询串
        String uri = request.getRequestURI();

        log.info("[Filter] 进来: {} {}", method, uri);

        try {
            // 必须调用 chain.doFilter，请求才会继续往下走；不调就等于在这里把请求拦下来了
            // 这一行是"分界线"：它内部会走完后面所有 Filter -> Interceptor -> Controller 再回来，所以它返回时响应已经写好了
            chain.doFilter(request, response);
        } finally {
            // finally：不管后面有没有抛异常，都会执行，所以这里能统计到真实耗时
            long cost = System.currentTimeMillis() - start;
            // response.getStatus() 取最终的状态码：200 正常、404 没这个接口、500 出异常
            log.info("[Filter] 出去: {} {} status={} cost={}ms", method, uri, response.getStatus(), cost);
        }
    }
}
