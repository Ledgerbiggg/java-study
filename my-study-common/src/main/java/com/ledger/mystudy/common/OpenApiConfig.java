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
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("my-study API")
                .description("Spring Boot 学习项目接口文档")
                .version("1.0.0"));
    }
}
