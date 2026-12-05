package com.ledger.mystudy.user.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 【知识点】拦截器 Interceptor —— Spring MVC 自己的"关卡"。
 *
 * 和过滤器（见 common 的 LoggingFilter）是同一类东西，但归属和位置不同：
 *
 *                      Filter                    Interceptor
 *   ---------------------------------------------------------------
 *   属于            Servlet 规范               Spring MVC
 *   位置            DispatcherServlet 之前      DispatcherServlet 之后
 *   知不知道        不知道                      知道（能拿到 HandlerMethod）
 *     是哪个接口
 *   能拿到          HttpServletRequest          同左，还能拿到 Handler（哪个 Controller 的哪个方法）
 *   典型用途        编码、跨域、Security         登录校验、权限、接口耗时
 *
 * 三个方法的执行时机：
 *   preHandle         Controller 之前。return false 就中断，后面都不执行
 *   postHandle        Controller 之后、渲染响应之前。此时可以改 ModelAndView / 响应头
 *   afterCompletion   整个请求结束后。preHandle 返回 true 就一定会调，适合清理资源
 *
 * 拦截器写完【必须注册】才生效（见 WebMvcConfig），光加 @Component 是没用的。
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    /** 只打日志，不改变请求 */
    public static final String ATTR_INTERCEPTOR_TIME = "interceptorTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long now = System.currentTimeMillis();
        request.setAttribute(ATTR_INTERCEPTOR_TIME, now);

        // handler 就是"将要处理这个请求的东西"，通常是 HandlerMethod（Controller 的某个方法）
        String handlerName = (handler instanceof org.springframework.web.method.HandlerMethod hm)
                ? hm.getBeanType().getSimpleName() + "#" + hm.getMethod().getName()
                : String.valueOf(handler);

        log.info("[Interceptor] preHandle  -> {} {}", request.getMethod(), request.getRequestURI());
        log.info("[Interceptor] 将交给: {}", handlerName);

        // return false 请求到此为止（比如没登录就直接 response 写 401 然后 return false）
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           org.springframework.web.servlet.ModelAndView modelAndView) {
        // @RestController 返回的对象已经被 HttpMessageConverter 写进响应体了，modelAndView 通常是 null
        log.info("[Interceptor] postHandle <- {}", request.getRequestURI());
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        Object start = request.getAttribute(ATTR_INTERCEPTOR_TIME);
        long cost = (start instanceof Long t) ? System.currentTimeMillis() - t : -1;
        // ex 是 Controller 抛出的、没被处理的异常；被 @ExceptionHandler / 全局异常处理掉的话这里是 null
        log.info("[Interceptor] afterCompletion cost={}ms ex={}", cost,
                ex == null ? "无" : ex.getClass().getSimpleName());
    }
}
