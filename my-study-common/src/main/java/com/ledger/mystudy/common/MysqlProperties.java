package com.ledger.mystudy.common;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * MySQL 配置项，对应 application.yml 中 mysql.master.* 节点。
 */
@ConfigurationProperties(prefix = "mysql.master")
public record MysqlProperties(
        String address,
        int port,
        String username,
        String password,
        String database,
        @DefaultValue("5s") Duration timeout,
        @DefaultValue("5s") Duration readTimeout,
        @DefaultValue("5s") Duration writeTimeout,
        @DefaultValue("10") int maxIdleConns,
        @DefaultValue("100") int maxOpenConns,
        @DefaultValue("1h") Duration connMaxLifetime,
        @DefaultValue("10m") Duration connMaxIdleTime
) {
}
