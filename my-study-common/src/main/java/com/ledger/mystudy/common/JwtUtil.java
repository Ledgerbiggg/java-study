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
 *
 * 谁在用：user 的 UserServiceImpl 调 createToken 签发；gateway 的 AuthGlobalFilter 调 parseToken 校验。
 * JwtUtil 本身不交给 Spring 扫描，由 JwtConfig 负责创建成 Bean。
 */
public class JwtUtil {

    // 签名用的密钥。SecretKey 是 javax.crypto 里的接口，不是字符串，所以只在构造时转一次，之后重复用
    private final SecretKey key;
    // token 有效期（分钟），来自配置 jwt.expire-minutes
    private final long expireMinutes;

    /**
     * 由 JwtConfig 在启动时调用一次。
     * @param secret        签名密钥的原始字符串（yml 里的 jwt.secret），至少 32 字节
     * @param expireMinutes token 有效期（分钟）
     */
    public JwtUtil(String secret, long expireMinutes) {
        // HS256 要求密钥至少 256 位（32 字节）
        // hmacShaKeyFor 把字符串的字节转成 SecretKey 对象，长度不够会在这里直接抛异常，启动就失败，比签出弱签名的 token 安全
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMinutes = expireMinutes;
    }

    /** token 有效期（秒），返回给前端让它知道什么时候该重新登录 */
    public long getExpireSeconds() {
        return expireMinutes * 60;
    }

    /** 登录成功后调用，生成 token */
    public String createToken(Long userId, String username) {
        // Instant 是带时区语义的时间点（UTC），这里取"现在"
        Instant now = Instant.now();
        // 过期时间 = 现在 + 有效期。expireMinutes * 60 是把分钟换算成秒
        Instant exp = now.plusSeconds(expireMinutes * 60);
        // Jwts.builder() 开始"链式"构建：每一步都返回自己，所以可以一行一行 .下去
        return Jwts.builder()
                // 所有 claim 一次性放进去。注意 .claims(Map) 会整体替换载荷，
                // 所以 subject 也写在这里，不要和 .subject() 混用（后调用的会覆盖前面的）
                // Map.of 里的 key 就是载荷里的字段名：网关校验后就是按 "sub" 和 "username" 这两个名字取值的
                .claims(Map.of(
                        "sub", String.valueOf(userId),             // sub：标准 claim，放用户 id
                        "username", username,
                        "iat", Date.from(now),                     // 签发时间
                        "exp", Date.from(exp)                      // 过期时间
                ))
                .signWith(key)                                    // 用密钥签名
                // compact() 才真正生成最终的 token 字符串（头部.载荷.签名 三段用 . 拼起来）
                .compact();
    }

    /**
     * 校验并解析 token。
     * @return 解析出的载荷；token 无效/过期/被篡改 返回 null
     */
    public Claims parseToken(String token) {
        try {
            // parser() 新建一个解析器，verifyWith 指定用哪个密钥验签（必须和签发时用的是同一个）
            return Jwts.parser()
                    .verifyWith(key)
                    // build() 把上面的设置固定下来，得到一个可用的解析器
                    .build()
                    // 真正干活的一步：验签 + 检查 exp 是否已过期，任何一项不过就抛异常，不会往下走
                    .parseSignedClaims(token)
                    // 验证通过后取出中间那一段载荷，调用方用 getSubject() / get("username") 取值
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            // 过期(ExpiredJwtException)、签名不对(SignatureException)、格式错 都是 JwtException 的子类
            // 返回 null 而不是抛异常：让调用方只需判空（claims == null 就当未登录），不用到处 try-catch
            return null;
        }
    }
}
