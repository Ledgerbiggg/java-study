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
 *
 * 【知识点】怎么在"启动完成"这个时机做点事：实现 ApplicationListener<WebServerInitializedEvent>。
 * Spring Boot 在内嵌服务器（Tomcat）启动完成后会发出 WebServerInitializedEvent 这个事件，
 * 监听了这个事件的 Bean 的 onApplicationEvent 方法就会被 Spring 自动调用。
 */
@Component
// 只在 Servlet(MVC) 类型的 Web 应用里创建（user / order）；网关是 REACTIVE(WebFlux)，不会创建这个类
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class StartupInfoLogger implements ApplicationListener<WebServerInitializedEvent> {

    private static final Logger log = LoggerFactory.getLogger(StartupInfoLogger.class);

    // Spring 的 Environment：读配置用的对象，yml、环境变量里的配置都能从它查
    private final Environment env;

    public StartupInfoLogger(Environment env) {
        this.env = env;
    }

    /**
     * WebServerInitializedEvent 事件发出时被 Spring 自动调用，不需要谁手动调它。
     * 干的事：读出应用名、端口、文档路径，拼成一段多行文本打一条日志。
     */
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        // getProperty(键, 默认值)：配置了 spring.application.name 就用它，没配就用 "application"
        String appName = env.getProperty("spring.application.name", "application");
        // 从事件里拿到内嵌服务器对象，再取它实际监听的端口号（int），拼字符串前先转成 String
        String port = String.valueOf(event.getWebServer().getPort());
        String host = "http://localhost:" + port;
        // 文档路径同样支持配置覆盖，没配就用 springdoc 的默认值
        String apiDocsPath = env.getProperty("springdoc.api-docs.path", "/v3/api-docs");
        String swaggerPath = env.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html");

        // """ ... """ 是文本块（Java 15+）：中间的换行原样保留，适合打多行日志。
        // 日志里的 {} 是占位符，按顺序填后面这 6 个参数：appName, host, host, swaggerPath, host, apiDocsPath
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
