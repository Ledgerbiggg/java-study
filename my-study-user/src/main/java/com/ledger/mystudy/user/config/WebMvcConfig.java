package com.ledger.mystudy.user.config;

import com.ledger.mystudy.user.web.LoggingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 【知识点】WebMvcConfigurer —— 定制 Spring MVC 的"官方入口"。
 *
 * Spring Boot 已经把 Spring MVC 配好了，想改其中某一项（加拦截器、跨域、参数转换器、消息转换器、静态资源映射）
 * 不是去改它的配置，而是自己写一个类实现 WebMvcConfigurer，覆盖对应的方法。Boot 会把所有 WebMvcConfigurer 合并起来。
 *
 * 不要用 WebMvcConfigurationSupport：那个会【完全接管】MVC 配置，Boot 的默认配置（Jackson 的 JSON 设置、
 * 静态资源映射等）全部失效。要用就用 WebMvcConfigurer。
 *
 * 拦截器必须在这里 addInterceptor 才生效 —— 这是初学者最常见的"拦截器没反应"的原因。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoggingInterceptor loggingInterceptor;

    // 构造器注入：Spring 会把上面那个 @Component 的拦截器传进来
    public WebMvcConfig(LoggingInterceptor loggingInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
    }

    /**
     * 注册拦截器。Spring 启动时会自动调用这个方法（覆盖的是 WebMvcConfigurer 接口里的默认空实现）。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // addInterceptor(拦截器实例)：注册；后面两句用"."链着写，都是对这个拦截器的补充设置
        registry.addInterceptor(loggingInterceptor)
                .addPathPatterns("/**")                 // 拦哪些路径。/** 表示所有
                .excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**", "/actuator/**");  // 这些不拦
                // 多个拦截器按 add 的顺序执行；也可以用 .order(n) 指定
    }

    /*
     * 跨域也可以在这里配（本项目的跨域统一配在网关，所以这里不启用）：
     *
     * @Override
     * public void addCorsMappings(CorsRegistry registry) {
     *     registry.addMapping("/**")
     *             .allowedOriginPatterns("*")
     *             .allowedMethods("*")
     *             .allowCredentials(true);
     * }
     */
}
