package com.ledger.mystudy.gateway.filter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 不需要登录就能访问的路径（白名单），对应 application.yml 的 gateway.whitelist.paths。
 *
 * 为什么不写死在代码里：以后加"忘记密码""验证码"这类接口，改配置就行，不用改代码重新编译。
 * 这和 Spring Cloud Gateway 自己的 security.ignore.url 属性是同一个思路。
 */
// prefix = "gateway.whitelist"：绑定 yml 里 gateway.whitelist 下面的配置。
// yml 里写 path-prefixes，绑定到 pathPrefixes 字段（松散绑定：中划线/驼峰/下划线写法都能对上）
@ConfigurationProperties(prefix = "gateway.whitelist")
public class WhitelistProperties {

    /** 精确匹配的路径，如 /auth/login */
    // 默认值给空 ArrayList 而不是 null：yml 里哪怕一段都没配，下面 matches() 遍历时也不会空指针
    private List<String> paths = new ArrayList<>();

    /** 前缀匹配的路径，如 /doc.html 、 /v3/api-docs —— 这些是接口文档，不该要求登录 */
    private List<String> pathPrefixes = new ArrayList<>();

    /**
     * 判断一个请求路径在不在白名单里（在就放行，不用登录）。
     * @param path 请求路径，如 /api/auth/login
     * @return true = 在白名单里
     */
    public boolean matches(String path) {
        // 精确匹配：paths 里只要有一项和 path 完全相等就命中
        if (paths.stream().anyMatch(p -> p.equals(path))) {
            return true;
        }
        // 前缀匹配：path 以 pathPrefixes 里任意一项开头就命中。
        // path::startsWith 是方法引用，等价于 prefix -> path.startsWith(prefix)
        return pathPrefixes.stream().anyMatch(path::startsWith);
    }

    // getter / setter 必须有：Spring Boot 绑定配置时是通过 setter 往字段里写值的（所以这个类没用 record）
    public List<String> getPaths() { return paths; }
    public void setPaths(List<String> paths) { this.paths = paths; }
    public List<String> getPathPrefixes() { return pathPrefixes; }
    public void setPathPrefixes(List<String> pathPrefixes) { this.pathPrefixes = pathPrefixes; }
}
