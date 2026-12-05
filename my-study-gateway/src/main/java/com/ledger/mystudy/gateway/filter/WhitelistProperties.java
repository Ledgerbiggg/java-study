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
@ConfigurationProperties(prefix = "gateway.whitelist")
public class WhitelistProperties {

    /** 精确匹配的路径，如 /auth/login */
    private List<String> paths = new ArrayList<>();

    /** 前缀匹配的路径，如 /doc.html 、 /v3/api-docs —— 这些是接口文档，不该要求登录 */
    private List<String> pathPrefixes = new ArrayList<>();

    public boolean matches(String path) {
        if (paths.stream().anyMatch(p -> p.equals(path))) {
            return true;
        }
        return pathPrefixes.stream().anyMatch(path::startsWith);
    }

    public List<String> getPaths() { return paths; }
    public void setPaths(List<String> paths) { this.paths = paths; }
    public List<String> getPathPrefixes() { return pathPrefixes; }
    public void setPathPrefixes(List<String> pathPrefixes) { this.pathPrefixes = pathPrefixes; }
}
