package com.ledger.mystudy.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关启动类。
 *
 * 网关是 WebFlux（响应式）栈，不是 Spring MVC：
 *   - 没有 @RestController / @RequestMapping 那一套，路由写在 application.yml 里
 *   - 方法返回 Mono<Void> / Mono<T>，"响应式"可以先理解成"这个操作将来会完成，先返回一个凭据"
 *   - 好处：网关的工作是"收请求 -> 转发 -> 等响应 -> 发回去"，几乎不占计算，
 *     用少量线程就能扛住大量并发连接（一个线程不用干等一个响应）
 *
 * @ConfigurationPropertiesScan：把带 @ConfigurationProperties 的类（WhitelistProperties）注册成 Bean
 */
@SpringBootApplication
// 注册到 Nacos。网关注册后，主要是让别的服务能"看见"它；真正对外的是网关自己的端口
@EnableDiscoveryClient
// 扫描并注册带 @ConfigurationProperties 的类（本项目的 WhitelistProperties），并把 yml 里对应的配置绑上去
@ConfigurationPropertiesScan
public class GatewayApplication {

    public static void main(String[] args) {
        // 启动网关：创建容器、加载 yml 里的路由规则、启动 Netty 监听 8080
        SpringApplication.run(GatewayApplication.class, args);
    }

}
