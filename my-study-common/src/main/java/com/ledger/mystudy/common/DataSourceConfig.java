package com.ledger.mystudy.common;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 数据源配置：把 application.yml 里的 mysql.master.* 组装成 HikariCP 连接池。
 *
 * 只有配置了 mysql.master.address 的服务才会装配（@ConditionalOnProperty）。
 * 网关不连数据库、不写这个配置，就不会创建数据源。
 *
 * 【为什么它是"自动配置类"而不是普通 @Configuration】
 * MyBatis-Plus 的自动配置带有 @ConditionalOnSingleCandidate(DataSource.class)——"容器里恰好有一个 DataSource 才生效"。
 * 这个条件在处理自动配置类时才判定；被 @ComponentScan 扫进来的普通配置类虽然先注册，但这里保险起见
 * 把数据源也做成自动配置类，并用 @AutoConfigureBefore(name=...) 明确声明"我必须在 MyBatis-Plus 之前处理"，
 * 顺序由 Boot 的排序器保证，不靠运气。否则 MyBatis-Plus 发现没有 DataSource 就会整个跳过 → 没有 SqlSessionFactory
 * → Mapper 注册失败，报错 "Property 'sqlSessionFactory' or 'sqlSessionTemplate' are required"。
 *
 * 用 name 字符串而不是 .class：common 不必在编译期依赖 MyBatis-Plus（网关也依赖 common，但它不需要数据库）。
 *
 * MysqlProperties 是 record + @ConfigurationProperties，没有 @Component，不会被 @ComponentScan 扫到，
 * 所以这里用 @EnableConfigurationProperties 显式注册——它和本类同生共死：配了 mysql.master.address 才有它。
 *
 * 【为什么要排除 Boot 自带的 DataSourceAutoConfiguration】
 * 它只认 spring.datasource.*，不认识 mysql.master.*；但只要 classpath 有 JDBC 驱动它就会注册一个
 * 同样叫 dataSource 的空连接池，和下面的方法重名，启动报 BeanDefinitionOverrideException。
 * 所以连数据库的服务在 yml 里用 spring.autoconfigure.exclude 把它排除。
 */
@Configuration
@AutoConfigureBefore(name = "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration")
@ConditionalOnProperty(prefix = "mysql.master", name = "address")
@EnableConfigurationProperties(MysqlProperties.class)
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    @Bean
    public DataSource dataSource(MysqlProperties p) {
        // connectTimeout / socketTimeout 单位为 ms；useSSL、serverTimezone 等为驱动连接参数
        String url = "jdbc:mysql://%s:%d/%s?%s".formatted(
                p.address(), p.port(), p.database(),
                "useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8"
                        + "&connectTimeout=%d&socketTimeout=%d".formatted(
                                p.timeout().toMillis(), p.readTimeout().toMillis())
                        + "&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true"
        );

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(p.username());
        cfg.setPassword(p.password());
        cfg.setPoolName("mysql-master");
        cfg.setMaximumPoolSize(p.maxOpenConns());
        cfg.setMinimumIdle(p.maxIdleConns());
        cfg.setMaxLifetime(p.connMaxLifetime().toMillis());
        cfg.setKeepaliveTime(300_000L);
        cfg.setConnectionTimeout(p.timeout().toMillis());
        cfg.setIdleTimeout(p.connMaxIdleTime().toMillis());
        cfg.setValidationTimeout(3000);
        cfg.setConnectionInitSql("SELECT 1");

        log.info("[DataSource] 初始化连接池: {}:{}/{} minIdle={} maxPool={} connectionTimeout={}ms",
                p.address(), p.port(), p.database(), p.maxIdleConns(), p.maxOpenConns(),
                p.timeout().toMillis());

        return new HikariDataSource(cfg);
    }
}
