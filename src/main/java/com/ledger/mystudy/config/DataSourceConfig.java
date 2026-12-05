package com.ledger.mystudy.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 数据源配置：把 application.yml 里的 mysql.master.* 组装成 HikariCP 连接池。
 */
@Configuration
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
