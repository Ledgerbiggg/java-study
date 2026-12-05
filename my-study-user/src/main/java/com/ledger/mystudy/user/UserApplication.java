package com.ledger.mystudy.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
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
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.ledger.mystudy.user.mapper")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }

}
