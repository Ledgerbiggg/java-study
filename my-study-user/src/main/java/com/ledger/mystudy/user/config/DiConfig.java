package com.ledger.mystudy.user.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;

/**
 * 【知识点】依赖注入的各种情况。
 *
 * "依赖注入"（DI，Dependency Injection）= 你不自己 new 对象，告诉 Spring "我需要一个 XxxService"，容器把它塞给你。
 * 被塞进来的那个对象叫"依赖"，它怎么创建、是单例还是多例、什么时候创建，都由容器管。
 *
 * 这个类演示 5 种常见情况，对应 /demo/di 接口：
 *   1. @Lazy 懒加载：Bean 默认在【启动时】就创建；加了 @Lazy 改成【第一次用到才创建】。
     *      【坑】@Bean 上和注入点上都要写，只写一处不生效
 *   2. @Primary：一个接口有多个实现时，默认注入标了 @Primary 的那个
 *   3. @Qualifier：不想用默认的，按名字精确指定要哪个实现
 *   4. prototype 多例：每次获取都是新对象（字段注入只注入一次，想每次新的要用 ObjectProvider）
 *   5. 字段 @Autowired 注入：对比 DemoController 用的构造器注入，见本类底部的 InjectService
 *
 * "单例 / 多例 / 懒加载"这三个词说的是 Bean 的【作用域】和【创建时机】，不是注入方式，别混了：
 *   作用域：singleton（默认，全局一个）/ prototype（每次新的）/ request / session
 *   创建时机：启动时就创建（默认）/ 第一次用才创建（@Lazy）
 */
@Configuration
public class DiConfig {

    private static final Logger log = LoggerFactory.getLogger(DiConfig.class);

    // ==================================================================
    // 1. 懒加载
    // ==================================================================

    /**
     * 不加 @Lazy：启动日志里会立刻出现 "[Bean] EagerBean 创建了"。
     * 对比下面那个 LazyBean，启动时【不会】打印，直到 /demo/di 第一次被调用才创建。
     *
     * 什么时候用 @Lazy：这个 Bean 初始化很重（比如启动时要连外部服务、读大文件），
     * 但不一定每次都会用到。先不创建，等真用了再说，启动更快。
     */
    @Bean
    public EagerBean eagerBean() {
        log.info("[Bean] EagerBean 创建了（启动时就创建，默认行为）");
        return new EagerBean();
    }

    /**
     * 加了 @Lazy：启动时【不】创建，直到第一次被用到才创建。
     * 注意光在这里写还不够——字段注入它的地方也要写 @Lazy，见 InjectService.lazyBean 的说明。
     *
     * 什么时候用 @Lazy：这个 Bean 初始化很重（比如启动时要连外部服务、读大文件），
     * 但不一定每次都会用到。先不创建，等真用了再说，启动更快。
     */
    @Bean
    @Lazy
    public LazyBean lazyBean() {
        log.info("[Bean] LazyBean 创建了（加了 @Lazy，第一次用到才创建）");
        return new LazyBean();
    }

    // ==================================================================
    // 2 & 3. 一个接口，多个实现，注入哪个？
    // ==================================================================

    /** 定义一个接口：发通知的方式 */
    public interface Notifier {
        String send(String msg);
    }

    /** 实现一：发邮件。@Primary = 有多个实现时，默认挑我 */
    @Bean
    @Primary
    public Notifier emailNotifier() {
        // 没有专门写一个 EmailNotifier 类，直接用 lambda 把 send 方法实现了。
        // Bean 的名字默认取方法名，所以这个 Bean 叫 emailNotifier
        return msg -> "邮件通知: " + msg;
    }

    /** 实现二：发短信。没有 @Primary，不指定的话不会选它 */
    @Bean
    public Notifier smsNotifier() {
        // 同一个 Notifier 类型的第二个 Bean，名字是 smsNotifier —— @Qualifier("smsNotifier") 按这个名字找它
        return msg -> "短信通知: " + msg;
    }

    // ==================================================================
    // 4. prototype 多例
    // ==================================================================

    /**
     * @Scope("prototype")：每次获取都是新对象。
     * 默认 singleton 全局一个；prototype 适合"带状态、每次都要干净的新对象"的场景。
     * 注意：Spring 只负责创建 prototype Bean，【不负责销毁】——它的 @PreDestroy 不会被调用，资源要自己释放。
     */
    @Bean
    @Scope("prototype")
    public PrototypeBean prototypeBean() {
        return new PrototypeBean();
    }

    // ==================================================================
    // 5. 注入方式对比：构造器注入 vs 字段注入
    // ==================================================================

    /**
     * InjectService 是个普通类，字段上的 @Autowired 让 Spring 直接把依赖塞进字段（见类定义）。
     * 这里只负责把它声明成 Bean，注入动作由 Spring 看 @Autowired 注解自己完成。
     */
    @Bean
    public InjectService injectService() {
        // 注意这里只是 new，字段上的 @Autowired 此时还没生效。
        // Spring 拿到这个对象后会做"属性注入"这一步（看字段上的注解把依赖塞进去），再放进容器
        return new InjectService();
    }

    public static class EagerBean {
        // 创建时间。public 字段能直接读是因为 EagerBean 没被代理（不是 @Lazy 也不是 request 作用域）
        public final String createdAt = java.time.LocalDateTime.now().toString();
    }

    /**
     * 【坑】状态必须通过【方法】暴露，不能是 public 字段。
     * 注入进 InjectService 的是一个代理对象，代理只拦截"方法调用"：
     *   调 getCreatedAt() -> 代理去创建真正的 LazyBean 再转发 -> 拿到真实时间
     *   直接读 createdAt  -> 不经过代理，读的是代理对象自己的字段 -> 永远是 null
     * 实测时踩过：第一次写的是 public 字段，接口返回 "LazyBean 创建于 null"。
     * （BeanLifecycleConfig.RequestScopedBean 是同一个坑，见那边的注释）
     */
    public static class LazyBean {
        private final String createdAt = java.time.LocalDateTime.now().toString();

        public String getCreatedAt() {
            return createdAt;
        }
    }

    public static class PrototypeBean {
        // 用 identityHashCode 当这个对象的"身份证号"：两个 id 相同 = 同一个对象
        public final String id = Integer.toHexString(System.identityHashCode(this));
    }

    /**
     * 字段注入的写法：字段上直接写 @Autowired，不需要构造器。
     *
     * 对比 DemoController 用的构造器注入（private final + 构造器参数）：
     *   字段注入   优点是短；缺点是字段不能 final，而且类必须交给 Spring 管理，new 出来的对象字段全是 null
     *   构造器注入 优点是依赖一目了然、字段能 final、不用 Spring 也能 new 出来做单元测试；缺点是参数多时构造器长
     * 新代码推荐构造器注入。字段注入在老项目里非常常见，要看得懂。
     */
    public static class InjectService {

        /** 不指定名字：Notifier 有两个实现，注入标了 @Primary 的那个（邮件） */
        @Autowired
        private Notifier defaultNotifier;

        /** @Qualifier 按名字精确指定：要短信那个。名字 = @Bean 方法的名字 */
        @Autowired
        @Qualifier("smsNotifier")
        private Notifier smsNotifier;

        /**
         * 懒加载 Bean 注入进来的是个"假对象"（代理），第一次调方法时才真正创建 LazyBean。
         *
         * 【坑】注入点上也要写 @Lazy！只在 @Bean 方法上写是不够的：
         *   @Bean 上的 @Lazy 只对"按类型匹配"的注入点生效；字段 @Autowired 注入它时，启动阶段还是会直接创建。
         *   实测：只在 @Bean 上写，启动日志里立刻出现 "[Bean] LazyBean 创建了"，懒加载形同虚设。
         * 加上这个 @Lazy 后，Spring 往字段里塞的是一个代理，第一次调 touchLazy() 才真正创建。
         */
        @Lazy
        @Autowired
        private LazyBean lazyBean;

        /** 每次"获取"都是新对象。但注意：字段注入只发生一次，所以这里拿到的那一个不会变。
         *  要看"每次都新的"效果，得每次从容器里取，见 getPrototype() */
        @Autowired
        private PrototypeBean prototypeBeanInField;

        /** 想每次拿新的 prototype：注入 ObjectProvider（一个"按需获取器"），调 getObject() 才创建 */
        @Autowired
        private ObjectProvider<PrototypeBean> prototypeProvider;

        /** 用默认实现发通知。对比下面 notifyBySms：同一个接口，字段不同，走到的实现就不同 */
        public String notifyByDefault(String msg) {
            return defaultNotifier.send(msg);
        }

        /** 用 @Qualifier 指定的那个实现发通知（短信） */
        public String notifyBySms(String msg) {
            return smsNotifier.send(msg);
        }

        /** 第一次调用这一行时，LazyBean 才被创建（看日志里 "[Bean] LazyBean 创建了" 什么时候出现） */
        // 必须调 getCreatedAt() 方法而不能直接读字段，原因见 LazyBean 类上的【坑】
        public String touchLazy() {
            return "LazyBean 创建于 " + lazyBean.getCreatedAt();
        }

        /** 字段里注入的 prototype：字段注入只发生一次，所以不管调多少次都是同一个 id */
        public String prototypeInFieldId() {
            return prototypeBeanInField.id;
        }

        /**
         * 每次调用都从容器里现取一个 prototype，所以每次的 id 都不一样。
         * 和上面 prototypeInFieldId() 对比着看：一个是"只注入一次"，一个是"每次都取"。
         */
        public String newPrototypeId() {
            // getObject()：此刻才真正创建（或获取）一个 PrototypeBean。这里直接读字段没问题，因为它没被代理
            return prototypeProvider.getObject().id;
        }
    }
}
