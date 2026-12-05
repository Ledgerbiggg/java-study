package com.ledger.mystudy.user.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.web.context.annotation.RequestScope;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【知识点】Bean 的生命周期 和 作用域。
 *
 * 一个 Bean 从生到死：
 *   1. 实例化（调构造方法）
 *   2. 属性注入（@Autowired / 构造器参数，填充字段）
 *   3. Aware 回调（BeanNameAware、ApplicationContextAware ...）
 *   4. BeanPostProcessor.postProcessBeforeInitialization
 *   5. 初始化（@PostConstruct 方法 -> InitializingBean.afterPropertiesSet -> init-method）
 *   6. BeanPostProcessor.postProcessAfterInitialization   <- AOP 代理就是在这里生成的
 *   7. 使用中
 *   8. 销毁（@PreDestroy -> DisposableBean.destroy -> destroy-method），容器关闭时调
 *
 * @PostConstruct 的用处：依赖都注入完了才执行的初始化。构造方法里 @Autowired 的字段还是 null，放这里就安全了。
 *
 * 作用域（@Scope）：
 *   singleton（默认）  整个容器只有一个实例，所有请求共用。所以【不要把请求相关的状态存成成员变量】，会有并发问题
 *   prototype         每次 getBean 都新建一个
 *   request           每个 HTTP 请求一个，请求结束就销毁
 *   session           每个会话一个
 */
@Configuration
public class BeanLifecycleConfig {

    private static final Logger log = LoggerFactory.getLogger(BeanLifecycleConfig.class);

    /** 演示用：统计这个 singleton 一共被"用"了多少次，用来证明所有请求共用同一个实例 */
    private final AtomicInteger requestCount = new AtomicInteger();

    /**
     * 用 @Bean 方法手写一个 Bean（和 @Component 效果一样，只是适合"需要写逻辑才能创建"的对象）。
     * initMethod / destroyMethod 指向 Bean 自己的方法名，等价于 @PostConstruct / @PreDestroy。
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public DemoLifecycleBean demoLifecycleBean() {
        return new DemoLifecycleBean();
    }

    /**
     * request 作用域：每个 HTTP 请求拿到的是不同的实例。
     * proxyMode = TARGETCLASS：因为要把它注入到 singleton 的 Controller 里，
     * singleton 只创建一次，不可能每次都注入一个新的 request Bean，所以注入的其实是一个"代理"，
     * 每次调方法时代理再去当前请求里找真正的对象。不加这个启动会报错。
     */
    @Bean
    @RequestScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
    public RequestScopedBean requestScopedBean() {
        return new RequestScopedBean();
    }

    /** singleton：所有请求共用，计数器会一直累加 */
    @Bean
    public SingletonCounter singletonCounter() {
        return new SingletonCounter();
    }

    /** 靠 @PostConstruct / @PreDestroy 管理生命周期 */
    public static class DemoLifecycleBean {

        private static final Logger log = LoggerFactory.getLogger(DemoLifecycleBean.class);

        @PostConstruct
        public void onCreated() {
            log.info("[Bean] DemoLifecycleBean 初始化完成（@PostConstruct）");
        }

        public void start() {
            log.info("[Bean] DemoLifecycleBean start()（init-method）");
        }

        @PreDestroy
        public void onClosing() {
            log.info("[Bean] DemoLifecycleBean 即将销毁（@PreDestroy）");
        }

        public void stop() {
            log.info("[Bean] DemoLifecycleBean stop()（destroy-method）");
        }
    }

    /**
     * 每个请求一个实例。
     *
     * 【坑】属性必须通过【方法】访问，不能是 public 字段。原因：注入到 singleton 里的其实是一个代理对象，
     * 代理只拦截"方法调用"，调方法时它才去当前请求里找真正的实例；直接读字段不经过代理，
     * 读到的是代理对象自己的字段，永远是 null。刚才直接访问 createdAt 字段就报了
     *   NullPointerException: this.requestScopedBean.createdAt is null
     * 这也是"Bean 的状态要靠 getter 暴露"的原因之一。
     */
    public static class RequestScopedBean {
        private final LocalDateTime createdAt = LocalDateTime.now();
        private final String id = Integer.toHexString(System.identityHashCode(this));

        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getId() { return id; }
    }

    /** 全局一个实例 */
    public static class SingletonCounter {
        private final AtomicInteger count = new AtomicInteger();

        public int next() {
            return count.incrementAndGet();
        }
    }
}
