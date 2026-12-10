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
// @Component：注册成 Bean，Spring Cloud Gateway 启动时会自动收集所有 GlobalFilter 并挂到过滤器链上
@Component
// GlobalFilter：全局过滤器，对"所有路由"的请求都生效（不用在每条路由上单独配）。
// Ordered：决定它在过滤器链里的执行顺序，顺序由下面的 getOrder() 给出
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(AuthGlobalFilter.class);

    /** 下游服务从这个头里取当前用户 id */
    public static final String HEADER_USER_ID = "X-User-Id";
    /** 下游服务从这个头里取当前用户名 */
    public static final String HEADER_USERNAME = "X-Username";

    // token 的固定前缀。请求头形如 "Bearer eyJhbGci..."，取 token 时要把这 7 个字符去掉
    private static final String BEARER = "Bearer ";

    private final JwtUtil jwtUtil;
    private final WhitelistProperties whitelist;

    // 构造器注入：jwtUtil 来自 common 模块，whitelist 是 yml 配置绑定出来的那个对象
    public AuthGlobalFilter(JwtUtil jwtUtil, WhitelistProperties whitelist) {
        this.jwtUtil = jwtUtil;
        this.whitelist = whitelist;
    }

    /**
     * 每个经过网关的请求都会进到这里。
     *
     * @param exchange 一次请求的"上下文"，能从中拿到请求和响应
     * @param chain    过滤器链，调用 chain.filter(...) 表示"放行，交给下一个过滤器 / 最终转发给下游服务"
     * @return Mono<Void> 响应式写法：不直接返回结果，而是返回"将来会完成的一个动作"，网关统一订阅它
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 拿到当前请求。getRequest() 只是取，不会修改它
        ServerHttpRequest request = exchange.getRequest();
        // getPath()：只取路径部分，如 /order/page（不含域名和问号后面的参数），白名单按它来匹配
        String path = request.getURI().getPath();
        // 请求方法名（GET / POST ...），只是打日志用。getMethod() 是枚举，name() 取它的字符串形式
        String method = request.getMethod().name();

        // 1. 白名单直接放行（登录、注册、接口文档）
        if (whitelist.matches(path)) {
            log.debug("[Auth] 白名单放行 {} {}", method, path);
            // 原样交给下一个过滤器，这个方法到此结束
            return chain.filter(exchange);
        }

        // 浏览器跨域时会先发一个 OPTIONS 预检请求"探路"，这个请求按规范不带 Authorization 头。
        // 如果在这里把它拦成 401，前端真正的请求根本发不出去。所以 OPTIONS 一律放行，交给 CORS 处理器响应。
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            log.debug("[Auth] 放行 CORS 预检请求 {}", path);
            return chain.filter(exchange);
        }

        // 2. 取 token
        // getFirst：同一个头名可能出现多次，取第一个
        String auth = request.getHeaders().getFirst("Authorization");
        // 没带这个头，或者带了但不是 "Bearer " 开头，都算没登录
        if (auth == null || !auth.startsWith(BEARER)) {
            log.warn("[Auth] 缺少 token {} {}", method, path);
            // 直接写 401 响应返回，不再往下走（没有调用 chain.filter）
            return unauthorized(exchange, "未登录，请先登录");
        }
        // 去掉前面的 "Bearer "，再 trim() 去掉首尾空格，剩下的才是真正的 token
        String token = auth.substring(BEARER.length()).trim();

        // 3. 验签。parseToken 内部处理了过期、签名不对、格式错，失败统一返回 null
        // Claims 就是 token 的"载荷"：里面放着签发时写进去的用户 id、用户名、过期时间这些键值对
        // parseToken 内部已经把各种异常（过期、签名不对、格式错）接住并返回 null，所以这里不用 try-catch
        Claims claims = jwtUtil.parseToken(token);
        // claims == null 等价于"token 不可信"：可能是伪造的、被改过的，或者已经过期
        if (claims == null) {
            // warn 级别：这是异常情况，要留痕方便排查（谁在用过期 token 访问什么接口）
            log.warn("[Auth] token 无效或已过期 {} {}", method, path);
            return unauthorized(exchange, "登录已过期，请重新登录");
        }

        // 4. 验证通过，把用户身份写进请求头再转发。
        //    必须先删再写：如果客户端自己伪造了一个 X-User-Id 头，不删的话会出现两个同名头，
        //    下游服务取到哪个就不确定了 —— 这是网关鉴权里最经典的绕过漏洞。
        Long userId;
        try {
            // getSubject() 取的是 token 里的 sub（签发时存的是用户 id 的字符串），转回 Long
            userId = Long.valueOf(claims.getSubject());
        } catch (NumberFormatException e) {
            // 转不成数字说明 token 内容不对劲（不是本项目签发的，或者被改过），按未登录处理
            log.warn("[Auth] token 里 sub 不是合法用户 id: {}", claims.getSubject());
            return unauthorized(exchange, "登录状态异常，请重新登录");
        }
        // 取载荷里自定义的 username。String.valueOf 把 null 也会变成字符串 "null"，不会抛空指针
        String username = String.valueOf(claims.get("username"));

        // 请求对象不能直接改（是不可变的），要用 mutate() "以它为模板造一个新的"
        ServerHttpRequest newRequest = request.mutate()
                // 对请求头做改动，h 就是这个新请求的头集合
                .headers(h -> {
                    h.remove(HEADER_USER_ID);       // 先清掉客户端可能伪造的
                    h.remove(HEADER_USERNAME);
                    // 写入网关"认证过"的身份，下游服务直接信任这两个头
                    h.set(HEADER_USER_ID, String.valueOf(userId));
                    h.set(HEADER_USERNAME, username);
                })
                .build();

        log.debug("[Auth] 鉴权通过 userId={} username={} -> {} {}", userId, username, method, path);
        // exchange 本身也不能改，同样 mutate() 换成"带着新请求的 exchange"再放行
        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    /** 统一返回 401，body 用和业务服务一致的 Result 结构，前端只需一套解析逻辑 */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        // HTTP 状态码设成 401（未登录）。注意业务服务返回业务错误时用的是 200 + code，这里不同：连身份都没有，直接给 401
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 告诉前端返回的是 JSON
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        // 手动拼 JSON 字符串（WebFlux 里不能像 MVC 那样直接 return 一个对象，只能写字符串/字节）
        String body = "{\"code\":401,\"msg\":\"" + msg + "\",\"data\":null}";
        // 把字符串按 UTF-8 转成字节，再包装成网关能写的 DataBuffer
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        // writeWith：把这段内容写进响应并返回 Mono<Void>，调用方 return 它，网关负责真正发出去
        return response.writeWith(Mono.just(buffer));
    }

    /** 数字越小越先执行。鉴权要在路由转发之前，所以给一个很小的值 */
    @Override
    public int getOrder() {
        return -100;
    }
}
