package com.ledger.mystudy.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置，对应 application.yml 的 jwt.* 节点。
 * user 服务（签发）和 gateway（校验）必须用同一个 secret。
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long expireMinutes
) {
}
