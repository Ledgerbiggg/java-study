package com.ledger.mystudy.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 启动完成后把常用地址打印到日志，方便直接从控制台复制。
 * 端口取的是实际监听的端口（随机端口时也能打印正确），文档路径取 springdoc 配置。
 */
@Component
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class StartupInfoLogger implements ApplicationListener<WebServerInitializedEvent> {

    private static final Logger log = LoggerFactory.getLogger(StartupInfoLogger.class);

    private final Environment env;

    public StartupInfoLogger(Environment env) {
        this.env = env;
    }

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        String appName = env.getProperty("spring.application.name", "application");
        String port = String.valueOf(event.getWebServer().getPort());
        String host = "http://localhost:" + port;
        String apiDocsPath = env.getProperty("springdoc.api-docs.path", "/v3/api-docs");
        String swaggerPath = env.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html");

        log.info("""

                ----------------------------------------------------------
                [{}] 启动完成
                服务地址:      {}
                Swagger UI:    {}{}
                OpenAPI JSON:  {}{}
                ----------------------------------------------------------""",
                appName, host, host, swaggerPath, host, apiDocsPath);
    }
}
