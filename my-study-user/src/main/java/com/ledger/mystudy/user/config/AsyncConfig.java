package com.ledger.mystudy.user.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 【知识点】线程池 + 异步 + 定时任务。
 *
 * ---- 线程池 ThreadPoolTaskExecutor ----
 * 为什么不用简单的新线程：每个任务开一个线程，来 1000 个请求就 1000 个线程，内存和上下文切换都扛不住。
 * 线程池 = 预先建好一批线程反复用 + 排队 + 拒绝策略。
 *
 * 四个核心参数（面试必问）：
 *   corePoolSize     常驻线程数
 *   maxPoolSize      线程最多开到多少（队列满了才会加，不是先加线程再排队）
 *   queueCapacity    等待队列大小
 *   rejectedExecutionHandler  队列满 + 线程也满了怎么办：
 *       AbortPolicy（默认，抛异常）/ CallerRunsPolicy（让调用者自己跑，起到"减速"作用）/
 *       DiscardPolicy（悄悄丢）/ DiscardOldestPolicy（丢最老的）
 *
 * 执行顺序：先 core -> 队列 -> 再加线程到 max -> 拒绝策略。
 *
 * ---- @Async ----
 * 方法上加 @Async 就会在线程池里跑，调用方不等它完成。适用：发邮件、写日志、同步数据这类"不用马上知道结果"的事。
 * 两个坑：
 *   1. 类上要有 @EnableAsync，而且必须是"从外面调"才生效（同类内部 this.method() 调用不走代理，异步失效）
 *   2. 默认用的是 SimpleAsyncTaskExecutor（每次新开线程，不是真线程池），所以一定要自己指定线程池
 *
 * ---- @Scheduled ----
 * 类上要有 @EnableScheduling。fixedRate 按固定频率，cron 按时间点。
 * 默认只有一个线程跑所有定时任务，一个任务卡住后面的都延后，所以也要指定线程池。
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

    /** 线程池 Bean 的名字。@Async("taskExecutor") 按这个名字引用；
     *  不写名字时 Spring Boot 默认也会找名为 taskExecutor 的 Executor，所以正好对上 */
    public static final String EXECUTOR_NAME = "taskExecutor";

    @Bean(EXECUTOR_NAME)
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // CPU 密集型任务 core ≈ 核数；IO 密集型（查库、调接口）可以设大一些，这里学习用给 4~8
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("ms-user-");     // 线程名，日志里能看出任务跑在哪个线程
        executor.setKeepAliveSeconds(60);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 给 @Scheduled 用的调度线程池：2 个线程，定时任务之间互不阻塞。
     * 这里直接返回 TaskScheduler（调度器），它和上面的执行器是两回事。
     */
    @Bean
    public org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler taskScheduler() {
        org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler scheduler =
                new org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler();
        scheduler.setPoolSize(2);
        scheduler.setThreadNamePrefix("ms-user-sched-");
        scheduler.initialize();
        return scheduler;
    }
}
