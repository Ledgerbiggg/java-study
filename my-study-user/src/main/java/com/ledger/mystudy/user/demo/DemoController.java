package com.ledger.mystudy.user.demo;

import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.user.config.AppProperties;
import com.ledger.mystudy.user.config.BeanLifecycleConfig;
import com.ledger.mystudy.user.config.DiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 知识点演示接口。每个接口对应一两个知识点，调一下看返回值 + 看控制台日志。
 *
 * 不是业务功能，纯粹为了"能动手试"。不需要 token（在网关白名单里），方便随时调。
 * 经网关访问：http://localhost:8080/api/demo/xxx  （网关去掉 /api 转给 ms-user 的 /demo/xxx）
 */
@Tag(name = "Demo", description = "知识点演示：过滤器 / 拦截器 / AOP / 配置读取 / Bean 作用域 / 依赖注入 / 异步")
@RestController
@RequestMapping("/demo")
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    // ---- 三种读取配置的方式，都注入进来对比 ----
    /** 方式一：@Value 读单个值 */
    // ${app.name:default-name}：读 app.name，冒号后面是"没配置时的默认值"。字段注入写法，不用写进构造器
    @Value("${app.name:default-name}")
    private String appNameByValue;

    /** 方式二：一组配置绑成对象 */
    private final AppProperties appProperties;

    /** 方式三：编程式读取 */
    private final Environment env;

    // ---- Bean 作用域演示 ----
    private final BeanLifecycleConfig.SingletonCounter singletonCounter;
    /** 注入进来的是代理，每次调用时才去"当前请求"里找真正的实例 */
    private final BeanLifecycleConfig.RequestScopedBean requestScopedBean;

    private final DemoListener demoListener;

    /** 依赖注入演示：字段上用了 @Autowired / @Qualifier 的类，见 DiConfig.InjectService */
    private final DiConfig.InjectService injectService;

    // 构造器注入：6 个依赖全部通过构造器参数进来。字段声明成 final，创建后不会再被改
    public DemoController(AppProperties appProperties,
                          Environment env,
                          BeanLifecycleConfig.SingletonCounter singletonCounter,
                          BeanLifecycleConfig.RequestScopedBean requestScopedBean,
                          DemoListener demoListener,
                          DiConfig.InjectService injectService) {
        this.appProperties = appProperties;
        this.env = env;
        this.singletonCounter = singletonCounter;
        this.requestScopedBean = requestScopedBean;
        this.demoListener = demoListener;
        this.injectService = injectService;
    }

    /**
     * 什么都不做，只打一行日志。用来对比 Filter、Interceptor、Controller 三者的打印先后。
     */
    @Operation(summary = "看过滤器和拦截器的执行顺序",
            description = "调完后看控制台：先是 [Filter] 进来，再 [Interceptor] preHandle，然后才进 Controller")
    @GetMapping("/order")
    public Result<Map<String, Object>> order() {
        log.info("[Controller] /demo/order 执行");
        // Map.of 快速拼一个 {"msg": "..."} 返回
        return Result.success(Map.of("msg", "看控制台日志，顺序是 Filter -> Interceptor -> Controller"));
    }

    /**
     * 把三种方式读到的同一个配置 app.name 放在一起返回，对比着看结果一样。
     */
    @Operation(summary = "三种读取配置的方式", description = "对比 @Value、@ConfigurationProperties、Environment")
    @GetMapping("/config")
    public Result<Map<String, Object>> config() {
        // 用 LinkedHashMap 而不是 Map.of：它保持插入顺序，JSON 里字段的顺序和这里 put 的顺序一致，看着舒服
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@Value", appNameByValue);
        // 直接放整个对象，转成 JSON 时会把 record 的每个字段都展开
        data.put("@ConfigurationProperties", appProperties);
        // env.getProperty：运行时按 key 现查，查不到返回 null
        data.put("Environment", env.getProperty("app.name"));
        return Result.success(data);
    }

    /**
     * 对比 singleton 和 request 两种作用域：多刷几次，singleton 的计数一直涨，request 的 id 每次都变。
     */
    @Operation(summary = "Bean 作用域：singleton vs request",
            description = "多刷几次：singleton 计数一直累加；request 每次都是新对象（id 不同）")
    @GetMapping("/scope")
    public Result<Map<String, Object>> scope() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("singleton第几次调用", singletonCounter.next());
        // 注意这里必须调 getter 方法：requestScopedBean 是代理，直接读字段拿不到值（见 BeanLifecycleConfig 的说明）
        data.put("request对象的id", requestScopedBean.getId());
        data.put("request对象创建于", requestScopedBean.getCreatedAt().toString());
        return Result.success(data);
    }

    /**
     * 发起一个异步任务但不等它：接口立刻返回，任务在后台线程池里跑。
     */
    @Operation(summary = "异步：接口立刻返回，任务在后台线程池里跑",
            description = "接口不等任务完成就返回。看日志：Controller 在 http-nio 线程，任务在 ms-user-1 线程")
    @GetMapping("/async")
    public Result<Map<String, Object>> async() {
        log.info("[Controller] 发起异步任务 thread={}", Thread.currentThread().getName());
        // 因为 asyncTask 是 @Async 方法，这一行是"把任务丢进线程池"就立刻返回，不会卡 2 秒。
        // 返回的 future 是"以后取结果的凭证"，此刻任务大概率还在跑
        CompletableFuture<String> future = demoListener.asyncTask("sendMail");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("msg", "任务已提交，没有等它完成");
        // isDone()：任务完成了没有。任务里 sleep 2 秒，所以这里基本是 false
        data.put("此刻是否完成", future.isDone());
        return Result.success(data);
    }

    /**
     * 发起异步任务并等它做完：演示 future.get() 会阻塞。
     */
    @Operation(summary = "异步：等任务完成再返回", description = "future.get() 会阻塞等到结果")
    // throws Exception：get() 会抛"等待中被打断"等受检异常，这里直接往外抛，交给全局异常处理器
    @GetMapping("/async-wait")
    public Result<Map<String, Object>> asyncWait() throws Exception {
        long start = System.currentTimeMillis();
        CompletableFuture<String> future = demoListener.asyncTask("export");
        // get() 返回的是任务的结果（asyncTask 里 completedFuture 包的那个字符串）
        String result = future.get();        // 阻塞，最多等 2 秒
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("result", result);
        data.put("耗时ms", System.currentTimeMillis() - start);
        return Result.success(data);
    }

    /**
     * 演示依赖注入的几种情况：@Primary 默认选谁、@Qualifier 指定谁、@Lazy 何时创建、prototype 是不是新对象。
     * 具体逻辑都在 DiConfig.InjectService 里，这里只是把每一项的结果摆出来。
     */
    @Operation(summary = "依赖注入：@Primary / @Qualifier / @Lazy / prototype",
            description = "一个接口多个实现时注入哪个；懒加载什么时候创建；多例每次是否新对象")
    @GetMapping("/di")
    public Result<Map<String, Object>> di() {
        var service = injectService;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("默认注入(@Primary)", service.notifyByDefault("hello"));
        data.put("指定名字(@Qualifier)", service.notifyBySms("hello"));
        data.put("懒加载Bean创建于", service.touchLazy());
        // 字段里注入的 prototype 只注入一次：多刷几次这个 id 不变。用 ObjectProvider 每次取才是新对象
        data.put("字段里的prototype-id", service.prototypeInFieldId());
        // 下面两个各取一次，所以两个 id 不一样
        data.put("每次新取的prototype-id-1", service.newPrototypeId());
        data.put("每次新取的prototype-id-2", service.newPrototypeId());
        data.put("说明", "新取的两个 id 每次都不同；'字段里的'多刷几次接口也不变 -> 字段注入只发生一次");
        return Result.success(data);
    }

    /**
     * 路径变量的例子：GET /demo/users/5 返回 {"id": 5}。
     */
    @Operation(summary = "路径变量 + 参数校验", description = "id 必须是数字，否则走全局异常处理返回 400")
    @GetMapping("/users/{id}")
    // 路径里的 {id} 会被转成 Long。传 /demo/users/abc 转不了，抛 MethodArgumentTypeMismatchException，
    // GlobalExceptionHandler 把它接住，返回 {code:400, msg:"请求参数错误..."}
    public Result<Map<String, Object>> user(@PathVariable Long id) {
        return Result.success(Map.of("id", id));
    }

    /**
     * 故意抛异常：GET /demo/error/business 抛业务异常，其它值抛未知异常。用来试全局异常处理器的两种分支。
     */
    @Operation(summary = "故意抛异常", description = "演示全局异常处理：BusinessException 和未知异常")
    @GetMapping("/error/{type}")
    // 返回 Result<Void>：这个接口永远不会正常返回，一定是抛异常，所以没有 data
    public Result<Void> error(@PathVariable String type) {
        if ("business".equals(type)) {
            // 业务异常：消息是给用户看的，处理器会把 msg 原样返回给前端
            throw new com.ledger.mystudy.common.BusinessException(4001, "这是业务异常，消息可以直接给前端看");
        }
        // 未知异常：落进兜底的 handleOther，前端只看到"系统繁忙"，完整堆栈打在服务端日志里
        throw new IllegalStateException("这是没预料到的异常，前端只会看到'系统繁忙'，堆栈在日志里");
    }
}
