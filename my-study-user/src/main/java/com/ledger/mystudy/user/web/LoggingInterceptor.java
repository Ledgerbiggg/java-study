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

    /**
     * 请求进入 Controller 之前被调用。这里记下"开始时间"存在请求对象里，afterCompletion 再取出来算耗时。
     * @return true 继续往下走（去执行拦截器链的下一个 / Controller）；false 请求到此为止
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long now = System.currentTimeMillis();
        // setAttribute：往"这一次请求"里塞一个值，同一个请求后面的 preHandle / postHandle / afterCompletion 都能取到。
        // 为什么不存成员变量：拦截器是单例，所有请求共用同一个实例，存成员变量会互相覆盖
        request.setAttribute(ATTR_INTERCEPTOR_TIME, now);

        // handler 就是"将要处理这个请求的东西"，通常是 HandlerMethod（Controller 的某个方法）
        // instanceof HandlerMethod hm 是"模式匹配"：判断类型的同时定义一个变量 hm，成立时才能用
        // getBeanType() 是 Controller 类，getMethod().getName() 是方法名，拼出来像 UserController#getById
        String handlerName = (handler instanceof org.springframework.web.method.HandlerMethod hm)
                ? hm.getBeanType().getSimpleName() + "#" + hm.getMethod().getName()
                : String.valueOf(handler);

        // request.getMethod() 是 GET/POST 这种请求方式，getRequestURI() 是路径（不含问号后面的参数）
        log.info("[Interceptor] preHandle  -> {} {}", request.getMethod(), request.getRequestURI());
        log.info("[Interceptor] 将交给: {}", handlerName);

        // return false 请求到此为止（比如没登录就直接 response 写 401 然后 return false）
        return true;
    }

    /**
     * Controller 执行完、响应还没写完时被调用。本类只打一行日志，没改任何东西。
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           org.springframework.web.servlet.ModelAndView modelAndView) {
        // @RestController 返回的对象已经被 HttpMessageConverter 写进响应体了，modelAndView 通常是 null
        log.info("[Interceptor] postHandle <- {}", request.getRequestURI());
    }

    /**
     * 整个请求彻底结束（响应已经发出去）后被调用，一定执行，适合算耗时、清理资源。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        // 取出 preHandle 存的开始时间。getAttribute 返回 Object，所以下面要判断它是不是 Long
        Object start = request.getAttribute(ATTR_INTERCEPTOR_TIME);
        // instanceof Long t：是 Long 就相减得到耗时；不是（说明没存上）就给 -1 表示"算不出来"
        long cost = (start instanceof Long t) ? System.currentTimeMillis() - t : -1;
        // ex 是 Controller 抛出的、没被处理的异常；被 @ExceptionHandler / 全局异常处理掉的话这里是 null
        log.info("[Interceptor] afterCompletion cost={}ms ex={}", cost,
                ex == null ? "无" : ex.getClass().getSimpleName());
    }
}
