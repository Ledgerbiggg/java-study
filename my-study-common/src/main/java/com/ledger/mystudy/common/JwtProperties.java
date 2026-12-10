package com.ledger.mystudy.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置，对应 application.yml 的 jwt.* 节点。
 * user 服务（签发）和 gateway（校验）必须用同一个 secret。
 *
 * yml 里的写法和字段的对应关系（宽松绑定：expire-minutes 自动对应 expireMinutes）：
 *   jwt:
 *     secret: xxx              -> secret
 *     expire-minutes: 120      -> expireMinutes
 *
 * 它没有 @Component，由 JwtConfig 上的 @EnableConfigurationProperties(JwtProperties.class) 注册成 Bean。
 */
@ConfigurationProperties(prefix = "jwt")  // 前缀：下面的字段对应 jwt.xxx
public record JwtProperties(
        String secret,       // 签名密钥，至少 32 字节，否则 JwtUtil 构造时会抛 WeakKeyException
        long expireMinutes   // token 有效期（分钟）
) {
}
