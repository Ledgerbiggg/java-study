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

    // @Bean(名字)：把这个方法的返回值注册成 Bean，名字就是括号里的 taskExecutor。
    // Spring 启动时会调用一次这个方法，把返回的 executor 存进容器，之后谁要用就注入同一个
    @Bean(EXECUTOR_NAME)
    // 方法体：new 一个线程池，把参数一项项设好再返回。注意最后必须调 initialize()，否则线程池没真正初始化
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // CPU 密集型任务 core ≈ 核数；IO 密集型（查库、调接口）可以设大一些，这里学习用给 4~8
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        // 等待队列能排 100 个任务。8 个线程都忙、队列也满了，再来任务才触发下面的拒绝策略
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("ms-user-");     // 线程名，日志里能看出任务跑在哪个线程
        // 线程数超过 core 时，多出来的线程空闲 60 秒就回收，省资源
        executor.setKeepAliveSeconds(60);
        // 拒绝策略选 CallerRunsPolicy：池子满了不让提交者干等或报错，而是让"提交任务的线程"自己执行这个任务。
        // 副作用是提交者被占住了、没法继续提交，相当于自动减速，不会把任务悄悄丢掉
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // initialize()：参数都设完了，调它才真正把线程池建好。Spring 的 XxxTaskExecutor 都是这规矩，忘了调等于没创建
        executor.initialize();
        // 把建好的线程池交给 Spring 容器。@Async("taskExecutor") 用到的就是它
        return executor;
    }

    /**
     * 给 @Scheduled 用的调度线程池：2 个线程，定时任务之间互不阻塞。
     * 这里直接返回 TaskScheduler（调度器），它和上面的执行器是两回事。
     */
    // Bean 的名字默认 = 方法名 taskScheduler。@Scheduled 的定时任务默认就是找这个名字的调度器
    @Bean
    // 返回类型前写了全限定类名：上面没有 import ThreadPoolTaskScheduler，所以把"包名.类名"整个写出来。
    // 效果和 import 后直接写类名完全一样，只是没再占一行 import
    public org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler taskScheduler() {
        // ThreadPoolTaskScheduler：Spring 提供的"调度线程池"，@Scheduled 定时任务就跑在它上面。
        // 它和上面的 ThreadPoolTaskExecutor 都是线程池，区别是它会"到点了再执行"（按 cron / 固定间隔触发），
        // 不指定的话定时任务默认跑在单线程上，一个任务卡住，后面的全得排队
        org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler scheduler =
                new org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler();
        // 池里 2 个线程：同一时刻最多同时跑 2 个定时任务，其它的排队等空闲线程
        scheduler.setPoolSize(2);
        // 线程名前缀：线程会叫 ms-user-sched-1、ms-user-sched-2。打日志 / 看线程 dump 时一眼认出是定时任务的线程
        scheduler.setThreadNamePrefix("ms-user-sched-");
        // 和上面 taskExecutor 一样：参数设完必须调 initialize()，线程池才真正建好
        scheduler.initialize();
        return scheduler;
    }
}
