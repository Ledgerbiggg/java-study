package com.ledger.mystudy.user.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * 【知识点】事件监听、定时任务、异步 —— 三个"让代码在 Controller 之外跑起来"的办法。
 *
 * ---- 事件监听 @EventListener ----
 * Spring 在启动和运行过程中会发布很多"事件"（ApplicationEvent 的子类），你可以监听感兴趣的。
 * 常见的：
 *   ApplicationReadyEvent      整个应用启动完成，所有 Bean 都就绪了。想"启动后做点什么"用它最合适
 *   ApplicationStartedEvent    上下文刷新完成，但还没到 Ready（顺序：Started -> Ready）
 *   RequestHandledEvent        每个 HTTP 请求处理完（Spring MVC 自动发布）
 *
 * 还能发自定义事件：applicationEventPublisher.publishEvent(new XxxEvent(...))，
 * 然后 @EventListener(XxxEvent.class) 监听。用途：解耦。比如"注册成功"后发邮件、加积分，
 * 注册逻辑不用知道有谁在听，以后加一个"送优惠券"只需新加一个监听器。
 *
 * 对比 common 里的 StartupInfoLogger：那个是实现 ApplicationListener<事件类型> 接口，
 * 这个是方法上写 @EventListener，效果一样，注解写法更简洁。
 *
 * ---- 定时任务 @Scheduled ----
 * fixedRate：上次【开始】时间 + n 毫秒后再次执行（任务耗时超过间隔就会紧接着执行）
 * fixedDelay：上次【结束】时间 + n 毫秒后再次执行
 * cron：按时间点，6 位（秒 分 时 日 月 周）
 *
 * ---- 异步 @Async ----
 * 见 AsyncConfig 的说明。注意方法必须是 public，且从别的 Bean 调用。
 */
@Component
public class DemoListener {

    private static final Logger log = LoggerFactory.getLogger(DemoListener.class);

    /** 应用启动完成后执行一次 */
    // 括号里写"要监听哪个事件"：Spring 启动完会发布 ApplicationReadyEvent，发布时自动调这个方法，不需要谁来调
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        // Thread.currentThread().getName()：把当前线程名打出来，证明这段代码跑在主线程上
        log.info("[Event] 应用启动完成（ApplicationReadyEvent），当前线程={}", Thread.currentThread().getName());
    }

    /**
     * 每 30 秒打一次。演示 fixedRate。
     * 看日志里的线程名是 ms-user-sched-1 或 -2，说明跑在 AsyncConfig 配的调度线程池里，而不是主线程。
     */
    // initialDelay = 第一次延迟多久再执行（10 秒），之后每 30 秒一次。数字里的下划线只是为了好读，等于 30000
    @Scheduled(fixedRate = 30_000, initialDelay = 10_000)
    public void heartbeat() {
        log.info("[Scheduled] 心跳 time={} thread={}", LocalDateTime.now(), Thread.currentThread().getName());
    }

    /** 演示 cron：每天 0 点执行。平时不会触发，只是写在这里给你看写法 */
    // cron 六位依次是 秒 分 时 日 月 周；"0 0 0 * * ?" = 0 秒 0 分 0 时，日/月任意，周不指定（?）
    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyJob() {
        log.info("[Scheduled] 每日任务");
    }

    /**
     * 异步方法：调用方不等它跑完就返回。返回 CompletableFuture 的话，调用方需要结果时可以 .get() 等待。
     * 看日志线程名是 ms-user-1/2/3...，说明跑在 taskExecutor 线程池里。
     */
    // 括号里的名字就是 AsyncConfig 里 @Bean("taskExecutor") 的 Bean 名：指定用哪个线程池跑
    @Async("taskExecutor")
    public CompletableFuture<String> asyncTask(String name) {
        log.info("[Async] 开始 name={} thread={}", name, Thread.currentThread().getName());
        try {
            Thread.sleep(2000);     // 模拟耗时操作，比如发邮件
        } catch (InterruptedException e) {
            // sleep 被别人打断时会进到这里。习惯做法是把"被打断"标记重新设回去，让外层的处理者知道发生过中断
            Thread.currentThread().interrupt();
        }
        log.info("[Async] 完成 name={}", name);
        // completedFuture：把结果包进一个"已经完成"的 CompletableFuture 返回，调用方 .get() 立刻就能拿到它
        return CompletableFuture.completedFuture("done:" + name);
    }
}
