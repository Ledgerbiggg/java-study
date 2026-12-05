package com.ledger.mystudy.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档信息。接口文档地址：
 *  - Swagger UI:  http://localhost:8080/swagger-ui.html
 *  - OpenAPI JSON: http://localhost:8080/v3/api-docs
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
