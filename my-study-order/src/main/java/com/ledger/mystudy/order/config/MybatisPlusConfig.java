package com.ledger.mystudy.order.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.extension.MybatisMapWrapperFactory;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 插件配置。
 *
 * 分页为什么需要它：Mapper 方法里的 IPage 参数只是一个"标记"，真正干活的是这个拦截器。
 * 它在 SQL 执行前介入，发现参数里有 IPage，就：
 *   1. 把原 SQL 改写成 SELECT COUNT(*) 先查总数
 *   2. 在原 SQL 末尾拼上 LIMIT ?, ? 只取当前页
 * 不注册的话，IPage 里的 total 永远是 0，而且会把全部数据查回来再在内存里截取，等于没分页。
 */
@Configuration
public class MybatisPlusConfig {

    // @Bean：方法返回值交给 Spring 容器管理，成为容器里的一个 Bean。MyBatis-Plus 启动时会来找这个拦截器 Bean
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        // 一个拦截器里可以挂多个"内部拦截器"（分页、乐观锁、防全表更新...），这里只用了分页
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 指定数据库类型，插件据此生成对应方言的分页语句（MySQL 用 LIMIT）
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /**
     * 让 resultType="map" 的查询结果也做"下划线转驼峰"。
     *
     * 背景：yml 里的 map-underscore-to-camel-case: true 只对"映射到 Java 对象"生效，
     * 查询结果如果是 Map（resultType="map"），默认 key 就是数据库原样的列名：order_no、product_name。
     * 注册这个 ObjectWrapperFactory 后，key 会变成 orderNo、productName，和实体类的属性名保持一致。
     *
     * 对照 OrderMapper.xml 里的 selectMapsByMap：注释掉这个 Bean，返回的 key 就会退回 order_no / product_name。
     */
    @Bean
    public ConfigurationCustomizer configurationCustomizer() {
        // 这里是一个 Lambda：Spring Boot 准备 MyBatis 配置时会回调它，参数 configuration 就是 MyBatis 的全局配置
        return configuration -> configuration.setObjectWrapperFactory(new MybatisMapWrapperFactory());
    }
}
