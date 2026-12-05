package com.ledger.mystudy.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具：签发 token 和校验 token。
 *
 * JWT 是什么：一段自包含的"通行证"，形如 xxxxx.yyyyy.zzzzz，三段用 . 分隔：
 *   头部(header).载荷(claims).签名(signature)
 * - 载荷里放着用户 id、用户名、过期时间等，任何人都能解码看到，所以不能放密码
 * - 签名是用密钥对前两段做 HMAC-SHA256 算出来的，改了载荷一个字签名就对不上
 *
 * 为什么微服务用它：用户在 user 服务登录拿到 token，之后请求带着 token 过来，
 * 网关只要用同一个密钥本地验一下签名就能确认身份，不用去问 user 服务"这个 token 是真的吗"。
 */
public class JwtUtil {

    private final SecretKey key;
    private final long expireMinutes;

    public JwtUtil(String secret, long expireMinutes) {
        // HS256 要求密钥至少 256 位（32 字节）
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMinutes = expireMinutes;
    }

    /** token 有效期（秒），返回给前端让它知道什么时候该重新登录 */
    public long getExpireSeconds() {
        return expireMinutes * 60;
    }

    /** 登录成功后调用，生成 token */
    public String createToken(Long userId, String username) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expireMinutes * 60);
        return Jwts.builder()
                // 所有 claim 一次性放进去。注意 .claims(Map) 会整体替换载荷，
                // 所以 subject 也写在这里，不要和 .subject() 混用（后调用的会覆盖前面的）
                .claims(Map.of(
                        "sub", String.valueOf(userId),             // sub：标准 claim，放用户 id
                        "username", username,
                        "iat", Date.from(now),                     // 签发时间
                        "exp", Date.from(exp)                      // 过期时间
                ))
                .signWith(key)                                    // 用密钥签名
                .compact();
    }

    /**
     * 校验并解析 token。
     * @return 解析出的载荷；token 无效/过期/被篡改 返回 null
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            // 过期(ExpiredJwtException)、签名不对(SignatureException)、格式错 都是 JwtException 的子类
            return null;
        }
    }
}
