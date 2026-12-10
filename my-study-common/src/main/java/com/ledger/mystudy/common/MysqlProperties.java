package com.ledger.mystudy.common;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * MySQL 配置项，对应 application.yml 中 mysql.master.* 节点。
 *
 * 【知识点】@ConfigurationProperties + record：把 yml 里的配置"绑定"到这个对象上。
 *   - yml 写 max-idle-conns: 10 就绑定到 maxIdleConns，这叫"宽松绑定"，短横线 / 驼峰 / 下划线写法互相认识
 *   - record 只有全参构造器，Boot 会按构造器参数名去找配置再传进来，所以不需要 setter
 *   - 带 @DefaultValue 的项在 yml 里没配时用默认值兜底，少写几项也不会启动失败
 *
 * 注意：它没有 @Component，不会被包扫描发现，而是在 DataSourceConfig 上用
 *   @EnableConfigurationProperties(MysqlProperties.class) 显式注册的。
 */
@ConfigurationProperties(prefix = "mysql.master")  // 前缀：下面每个字段对应 mysql.master.xxx
public record MysqlProperties(
        String address,                                // 数据库主机地址
        int port,                                      // 端口
        String username,                               // 登录用户名
        String password,                               // 登录密码
        String database,                               // 要连的数据库名
        // 下面是超时和连接池参数。Duration 类型在 yml 里可以写 5s、10m、1h 这种带单位的值
        @DefaultValue("5s") Duration timeout,          // 用在两处：拼进 URL 当 connectTimeout（建立连接的超时），也当连接池的 connectionTimeout（借连接最多等多久）
        @DefaultValue("5s") Duration readTimeout,      // 拼进 URL 当 socketTimeout：一条 SQL 发出去后等结果最多等多久
        @DefaultValue("5s") Duration writeTimeout,     // 只是绑定进来了，DataSourceConfig 里目前没用到它
        @DefaultValue("10") int maxIdleConns,          // 连接池最少保留多少个空闲连接
        @DefaultValue("100") int maxOpenConns,         // 连接池最多开多少个连接
        @DefaultValue("1h") Duration connMaxLifetime,  // 一个连接最多存活多久，到期关掉换新的
        @DefaultValue("10m") Duration connMaxIdleTime  // 一个连接空闲多久后会被回收
) {
}
