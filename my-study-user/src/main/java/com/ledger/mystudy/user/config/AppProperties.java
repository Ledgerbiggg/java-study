package com.ledger.mystudy.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 【知识点】读取配置的三种方式。
 *
 * yml 里对应的配置（见 application.yml 的 app: 一节）：
 *   app:
 *     name: ms-user-demo
 *     page-size: 20
 *     features: [register, login]
 *
 * 方式一：@Value("${app.name}")             最简单，读单个值，到处都能写
 * 方式二：@ConfigurationProperties          把一组配置整个绑到一个对象上，配置多的时候用这个
 * 方式三：Environment.getProperty("app.name")  编程式读取，平时用得少
 *
 * 推荐用方式二：@Value 散落在几十个类里，改配置名要全文搜；绑成对象只有一个地方写字符串。
 *
 * 【坑】record 做配置类，【不能】加 @Component。record 没有 setter，只能通过构造器绑定；
 * 如果加了 @Component，Spring 会把它当普通组件、用构造器【注入】的方式创建，
 * 于是把参数 String name 当成"要找一个 String 类型的 Bean"，启动直接失败：
 *   AppProperties is annotated with @ConstructorBinding but it is defined as a regular bean
 * 正确做法：不加 @Component，在启动类上写 @ConfigurationPropertiesScan（见 UserApplication）。
 * 如果是普通 class + setter 的写法，则可以加 @Component，两种写法别混。
 */
@ConfigurationProperties(prefix = "app")
// prefix = "app"：只管 yml 里 app. 开头的配置。下面的字段名就是 app. 后面那一截，
// 中划线自动转驼峰：page-size -> pageSize，login-max-retry -> loginMaxRetry
// record 没有构造器之外的 setter，所以 Spring 走"构造器绑定"：按参数名去 yml 里找值，找到就传进构造器
public record AppProperties(
        /** 应用显示名 */
        String name,
        /** 分页默认大小 */
        @DefaultValue("10") int pageSize,
        /** 开启的功能列表 */
        // @DefaultValue：yml 里没配 app.features 时用的默认值
        @DefaultValue({"register", "login"}) java.util.List<String> features,
        /** 嵌套对象：app.security.login-max-retry */
        // 写成另一个 record，Spring 会按 security. 前缀去绑定它里面的字段
        Security security
) {
    /** 嵌套的配置组 */
    // 对应 yml 里 app.security 这一节，调用方式：appProperties.security().loginMaxRetry()
    public record Security(
            // yml 里没配 login-max-retry 时这里是 5。int 是基本类型，所以必须给默认值，否则没配时会报绑定失败
            @DefaultValue("5") int loginMaxRetry
    ) {
    }
}
