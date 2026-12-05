package com.ledger.mystudy.order.config;

import com.baomidou.mybatisplus.annotation.DbType;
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

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 指定数据库类型，插件据此生成对应方言的分页语句（MySQL 用 LIMIT）
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
