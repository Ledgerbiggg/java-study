package com.ledger.mystudy.common;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

/**
 * 公共模块的自动装配入口。
 *
 * 为什么需要它：Spring Boot 默认只扫描"启动类所在包及子包"（如 com.ledger.mystudy.user），
 * 扫不到 com.ledger.mystudy.common 里的 Bean。旧做法是在每个启动类上手写
 *   @ComponentScan({"com.ledger.mystudy.user", "com.ledger.mystudy.common"})
 * 服务一多就容易漏写。
 *
 * 现在的做法：common 模块通过 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
 * 声明这个类，子服务只要依赖了 common，这些 Bean 就自动装配，启动类不用写任何额外注解。
 *
 * 注意：这里扫进来的类各自带条件注解（@ConditionalOnProperty / @ConditionalOnWebApplication），
 * 所以"引了 common"不等于"全部生效"——没配 jwt.secret 的服务不会建 JwtUtil，
 * 网关（REACTIVE）不会加载 MVC 相关的类。
 *
 * exclude = DataSourceConfig：它自己也登记在 imports 里、需要参与自动配置排序（必须排在 MyBatis-Plus 之前），
 * 所以这里把它从扫描中排除，避免同一个类被注册两次。
 *
 * 这个类里一行方法都没有，它唯一的作用就是带上下面这两个注解。
 */
@Configuration
// @ComponentScan：让 Spring 去 basePackages 指定的包（含子包）下找带 @Component / @Configuration 的类，全部注册成 Bean。
// 所以 common 里的 GlobalExceptionHandler、LoggingFilter、OpenApiConfig、JwtConfig 等就是这样被 user / order 加载的
@ComponentScan(basePackages = "com.ledger.mystudy.common",
        // excludeFilters：扫描时跳过谁。FilterType.ASSIGNABLE_TYPE 表示"按类型匹配"，后面的 classes 写哪个类就排除哪个类
        // （DataSourceConfig 不走扫描，而是作为自动配置类走 imports，原因见上面的类注释）
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = DataSourceConfig.class))
public class CommonAutoConfiguration {
}
