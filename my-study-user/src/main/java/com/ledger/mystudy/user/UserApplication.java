package com.ledger.mystudy.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 用户服务启动类。
 *
 * @EnableDiscoveryClient 可省略（classpath 有 Nacos 依赖时自动注册），写出来是为了学习时一眼看清。
 * 不需要 @ComponentScan common 包：common 模块通过自动装配（AutoConfiguration.imports）挂进来。
 *
 * @MapperScan：告诉 MyBatis 去哪个包找 Mapper 接口。Mapper 是接口、没有 @Repository 之类的注解，
 * 不指定的话 Spring 不知道要为它创建 bean，启动时报 "required a bean of type 'UserMapper' that could not be found"。
 *
 * @ConfigurationPropertiesScan：扫描带 @ConfigurationProperties 的类并把它们注册成 Bean。
 * 没有它的话 record 写法的配置类（AppProperties）不会被注册，注入时报找不到 Bean。
 * 这是 @ComponentScan 之外的另一套扫描，因为配置属性类是靠"绑定 yml"创建的，不走普通组件扫描。
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.ledger.mystudy.user.mapper")
@ConfigurationPropertiesScan("com.ledger.mystudy.user.config")
public class UserApplication {

    public static void main(String[] args) {
        // 整个服务的入口。run 做的事：创建 Spring 容器 -> 扫描并创建 Bean -> 启动内嵌 Tomcat（端口见 application.yml 的 server.port）
        // -> 注册到 Nacos。控制台打印出端口、启动完成之前，接口都还访问不了。
        // UserApplication.class：告诉 Spring "从启动类所在的包开始扫描"，也就是 com.ledger.mystudy.user 及其子包
        SpringApplication.run(UserApplication.class, args);
    }

}
