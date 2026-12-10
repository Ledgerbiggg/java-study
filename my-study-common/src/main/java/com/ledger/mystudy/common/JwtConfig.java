package com.ledger.mystudy.common;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 把 JwtUtil 注册成 Bean。只有配置了 jwt.secret 的服务才会创建
 * （user 签发 token、gateway 校验 token 都需要；order 不需要就不写这个配置）。
 *
 * 为什么要多这一个类：JwtUtil 类上没有 @Component，不会被包扫描扫到，所以在这里手动 new 出来交给 Spring 管理。
 */
@Configuration
// 条件：配置里存在 jwt.secret 才创建本类里的 Bean。order 服务故意不配它，这个类里的东西就全都不创建
@ConditionalOnProperty(prefix = "jwt", name = "secret")
// 把 JwtProperties 注册成 Bean（内容从 yml 的 jwt.* 绑定而来），下面方法的参数才注入得到
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    /**
     * 创建 JwtUtil 并放进 Spring 容器，启动时调用一次。
     * 之后哪里要用，在构造器参数里写 JwtUtil jwtUtil 就能拿到（user 的登录、gateway 的鉴权过滤器都这么用）。
     */
    @Bean  // 方法的返回值交给 Spring 管理，Bean 的名字默认就是方法名 jwtUtil
    public JwtUtil jwtUtil(JwtProperties props) {  // props 是上面注册的配置 Bean，由 Spring 自动注入
        // secret()、expireMinutes() 是 record 自动生成的访问器（相当于 getter）
        return new JwtUtil(props.secret(), props.expireMinutes());
    }
}
