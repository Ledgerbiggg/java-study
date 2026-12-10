package com.ledger.mystudy.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档信息。user / order 各有一份文档，地址：
 *  - 直连服务：  http://localhost:8081/swagger-ui.html（user）、http://localhost:8082/swagger-ui.html（order）
 *  - 经网关：    http://localhost:8080/docs/user/swagger-ui/index.html、http://localhost:8080/docs/order/swagger-ui/index.html
 *    （网关自身不提供文档，这两条是 application.yml 里 user-docs / order-docs 路由转发过去的；
 *      直接访问 http://localhost:8080/swagger-ui.html 是 404，那是单体时期的老地址）
 *
 * 【知识点】springdoc（Swagger）会扫描所有 Controller 自动生成接口文档，不用自己写。
 * 这里只是提供了一个叫 openAPI 的 Bean，告诉 springdoc 文档标题页上显示什么。
 */
@Configuration
// 只在 Servlet(MVC) 应用里生效：网关是 WebFlux，且 pom 里排除了 springdoc 依赖，所以网关不会有文档
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class OpenApiConfig {

    /**
     * 启动时由 Spring 调用一次，返回值注册成 Bean，springdoc 发现容器里有 OpenAPI 类型的 Bean 就拿它当文档信息。
     * 标题、描述会显示在 Swagger 页面顶部；接口列表是 springdoc 扫 Controller 扫出来的，和这里无关。
     */
    @Bean
    public OpenAPI openAPI() {
        // new Info().title(..).description(..).version(..) 是链式写法：每个方法都返回 Info 自己，最后一口气设置完三项
        return new OpenAPI().info(new Info()
                .title("my-study API")
                .description("Spring Boot 学习项目接口文档")
                .version("1.0.0"));
    }
}
