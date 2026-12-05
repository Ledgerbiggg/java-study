package com.ledger.mystudy.common;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 把 JwtUtil 注册成 Bean。只有配置了 jwt.secret 的服务才会创建
 * （user 签发 token、gateway 校验 token 都需要；order 不需要就不写这个配置）。
 */
@Configuration
@ConditionalOnProperty(prefix = "jwt", name = "secret")
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    @Bean
    public JwtUtil jwtUtil(JwtProperties props) {
        return new JwtUtil(props.secret(), props.expireMinutes());
    }
}
