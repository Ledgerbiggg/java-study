package com.ledger.mystudy.gateway.filter;

import com.ledger.mystudy.common.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * JWT 统一鉴权过滤器：每个经过网关的请求都会走这里。
 *
 * 流程：
 *   1. 登录/注册等白名单路径 -> 直接放行
 *   2. 取请求头 Authorization: Bearer <token>，没有 -> 401
 *   3. 用密钥验签并解析 token，无效或过期 -> 401
 *   4. 验证通过：把用户 id 写进请求头 X-User-Id，再转发给下游服务
 *
 * 对比旧项目（ledger-open-api）的 AuthorizeFilter：里面的鉴权逻辑整个被注释掉了，
 * 等于网关不鉴权、所有接口裸奔，而且那个网关自己还连数据库查权限 —— 这里全部重做。
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(AuthGlobalFilter.class);

    /** 下游服务从这个头里取当前用户 id */
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USERNAME = "X-Username";

    private static final String BEARER = "Bearer ";

    private final JwtUtil jwtUtil;
    private final WhitelistProperties whitelist;

    public AuthGlobalFilter(JwtUtil jwtUtil, WhitelistProperties whitelist) {
        this.jwtUtil = jwtUtil;
        this.whitelist = whitelist;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        // 1. 白名单直接放行（登录、注册、接口文档）
        if (whitelist.matches(path)) {
            log.debug("[Auth] 白名单放行 {} {}", method, path);
            return chain.filter(exchange);
        }

        // 浏览器跨域时会先发一个 OPTIONS 预检请求"探路"，这个请求按规范不带 Authorization 头。
        // 如果在这里把它拦成 401，前端真正的请求根本发不出去。所以 OPTIONS 一律放行，交给 CORS 处理器响应。
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            log.debug("[Auth] 放行 CORS 预检请求 {}", path);
            return chain.filter(exchange);
        }

        // 2. 取 token
        String auth = request.getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith(BEARER)) {
            log.warn("[Auth] 缺少 token {} {}", method, path);
            return unauthorized(exchange, "未登录，请先登录");
        }
        String token = auth.substring(BEARER.length()).trim();

        // 3. 验签。parseToken 内部处理了过期、签名不对、格式错，失败统一返回 null
        Claims claims = jwtUtil.parseToken(token);
        if (claims == null) {
            log.warn("[Auth] token 无效或已过期 {} {}", method, path);
            return unauthorized(exchange, "登录已过期，请重新登录");
        }

        // 4. 验证通过，把用户身份写进请求头再转发。
        //    必须先删再写：如果客户端自己伪造了一个 X-User-Id 头，不删的话会出现两个同名头，
        //    下游服务取到哪个就不确定了 —— 这是网关鉴权里最经典的绕过漏洞。
        Long userId;
        try {
            userId = Long.valueOf(claims.getSubject());
        } catch (NumberFormatException e) {
            log.warn("[Auth] token 里 sub 不是合法用户 id: {}", claims.getSubject());
            return unauthorized(exchange, "登录状态异常，请重新登录");
        }
        String username = String.valueOf(claims.get("username"));

        ServerHttpRequest newRequest = request.mutate()
                .headers(h -> {
                    h.remove(HEADER_USER_ID);       // 先清掉客户端可能伪造的
                    h.remove(HEADER_USERNAME);
                    h.set(HEADER_USER_ID, String.valueOf(userId));
                    h.set(HEADER_USERNAME, username);
                })
                .build();

        log.debug("[Auth] 鉴权通过 userId={} username={} -> {} {}", userId, username, method, path);
        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    /** 统一返回 401，body 用和业务服务一致的 Result 结构，前端只需一套解析逻辑 */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":401,\"msg\":\"" + msg + "\",\"data\":null}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    /** 数字越小越先执行。鉴权要在路由转发之前，所以给一个很小的值 */
    @Override
    public int getOrder() {
        return -100;
    }
}
