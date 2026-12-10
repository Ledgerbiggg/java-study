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
 *
 * 【知识点】DataSource 是什么：就是"连接池"的接口。Mapper 执行 SQL 时不自己连数据库，
 * 而是找 Spring 要 DataSource，从池里借一个现成的连接用，用完还回去（省掉了每次 TCP 握手 + 登录的开销）。
 * 这个 Bean 是 MyBatis-Plus 和事务(@Transactional)能工作的前提。
 *
 * 执行时机：启动时调用一次 dataSource(...)，MyBatis-Plus 的自动配置随后才处理，所以它拿得到这个 Bean。
 */
@Configuration
// 自动配置类排序：声明"本类要排在 MyBatis-Plus 自动配置之前处理"（原因见上面类注释）
@AutoConfigureBefore(name = "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration")
// 条件：配置里存在 mysql.master.address 才创建本类里的 Bean。网关不配，这一整块就跳过
@ConditionalOnProperty(prefix = "mysql.master", name = "address")
// 把 MysqlProperties 注册成 Bean（内容从 yml 的 mysql.master.* 绑定而来），下面方法的参数才注入得到
@EnableConfigurationProperties(MysqlProperties.class)
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    /**
     * 创建连接池并放进 Spring 容器，启动时调用一次。
     * 干的事：把配置拼成 JDBC URL、填进 HikariCP 的各项参数，最后创建出连接池。
     * @return 连接池，之后 Mapper 执行 SQL 时借连接都找它
     */
    @Bean  // 方法返回值交给 Spring 管理，Bean 名字默认是方法名 dataSource，按类型 DataSource 就能注入到别处
    public DataSource dataSource(MysqlProperties p) {  // p 是上面注册的配置 Bean，由 Spring 自动注入
        // connectTimeout / socketTimeout 单位为 ms；useSSL、serverTimezone 等为驱动连接参数
        // JDBC URL 的格式：jdbc:mysql://主机:端口/数据库?参数1=值1&参数2=值2。%s/%d 是占位符，按顺序填后面的参数
        String url = "jdbc:mysql://%s:%d/%s?%s".formatted(
                // 前三个占位符依次填：主机地址、端口、数据库名 → jdbc:mysql://127.0.0.1:3306/study?...
                p.address(), p.port(), p.database(),
                // 第四个 %s 填"连接参数"这一整串。多个参数用 & 连接，含义逐个说：
                //   useSSL=false              不走 SSL 加密连接（本地 / 内网连 MySQL 用明文，省掉证书配置和握手开销）
                //   serverTimezone=Asia/Shanghai 告诉驱动服务器在哪个时区，避免读出来的时间差 8 小时
                //   characterEncoding=utf8    连接用 UTF-8，中文才不会变乱码
                "useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8"
                        // connectTimeout：建立连接（TCP + 握手）最多等多久，超时算连接失败
                        // socketTimeout：连接建好后，一条 SQL 发出去等返回结果最多等多久，超时抛异常（防止请求被慢 SQL 永远挂住）
                        // 这两个值来自 yml 配置（Duration 如 5s），驱动只认毫秒，所以 toMillis() 转成数字再填进 %d
                        + "&connectTimeout=%d&socketTimeout=%d".formatted(
                                p.timeout().toMillis(), p.readTimeout().toMillis())
                        // allowPublicKeyRetrieval=true：允许客户端向 MySQL 取公钥。
                        //   MySQL 8 默认用 caching_sha2_password 认证，首次握手不走 SSL 时驱动需要公钥来加密密码，不允许取就会报
                        //   "Public Key Retrieval is not allowed"
                        // rewriteBatchedStatements=true：驱动把多条批量语句改写后一次发给 MySQL，
                        //   mybatis-plus 的 saveBatch 这种批量插入能快很多（默认是一条一条发）
                        + "&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true"
        );

        // HikariConfig 是连接池的"配置单"：先一项项设好，再交给 new HikariDataSource(cfg) 真正创建连接池
        HikariConfig cfg = new HikariConfig();
        // 把上面拼好的连接地址、账号、密码填进"配置单"
        cfg.setJdbcUrl(url);
        cfg.setUsername(p.username());
        cfg.setPassword(p.password());
        // 给连接池起个名字，日志 / 监控里看到 "mysql-master" 就知道是它
        cfg.setPoolName("mysql-master");
        // 连接池最多开多少个连接；100 个都在忙时，新来的请求要排队等（最多等 connectionTimeout）
        cfg.setMaximumPoolSize(p.maxOpenConns());
        // 池里最少保留多少个空闲连接，来请求时不用临时现建
        cfg.setMinimumIdle(p.maxIdleConns());
        // 一个连接最多存活多久，到期后关掉重建（避免长连接被数据库或网络设备悄悄断掉）
        cfg.setMaxLifetime(p.connMaxLifetime().toMillis());
        // 每 300 秒（5 分钟）给空闲连接发一次心跳，防止长时间空闲被防火墙 / MySQL 断开
        cfg.setKeepaliveTime(300_000L);
        // 向池子借连接时最多等多久（ms），超时抛 SQLTransientConnectionException
        cfg.setConnectionTimeout(p.timeout().toMillis());
        // 空闲连接闲置多久后被回收（收缩回 minimumIdle）
        cfg.setIdleTimeout(p.connMaxIdleTime().toMillis());
        // 校验一个连接是否可用时最多等多久（ms），超过就算这个连接坏了
        cfg.setValidationTimeout(3000);
        // 每个新连接建立成功后先执行这条 SQL，执行失败说明连接有问题，不会放进池里
        cfg.setConnectionInitSql("SELECT 1");

        // 把关键参数打出来（不打密码）：以后连不上数据库时，先看这行确认服务读到的地址 / 账号 / 超时对不对
        log.info("[DataSource] 初始化连接池: {}:{}/{} minIdle={} maxPool={} connectionTimeout={}ms",
                p.address(), p.port(), p.database(), p.maxIdleConns(), p.maxOpenConns(),
                p.timeout().toMillis());

        // 真正创建连接池：构造时会同步连一次数据库，地址 / 账号 / 密码错了在这里就会启动失败
        return new HikariDataSource(cfg);
    }
}
