package com.ledger.mystudy.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 订单服务启动类。
 *
 * @EnableFeignClients：开启 OpenFeign，会扫描 client 包下带 @FeignClient 的接口，
 * 为每个接口生成一个"看起来像本地方法调用"的 HTTP 客户端实现。
 *
 * @MapperScan：告诉 MyBatis 去哪个包找 Mapper 接口（Mapper 是纯接口，不指定就注册不成 bean）。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.ledger.mystudy.order.mapper")
public class OrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }

}
