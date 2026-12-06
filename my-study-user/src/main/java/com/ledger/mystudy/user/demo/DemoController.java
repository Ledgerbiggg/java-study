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

    @Operation(summary = "看过滤器和拦截器的执行顺序",
            description = "调完后看控制台：先是 [Filter] 进来，再 [Interceptor] preHandle，然后才进 Controller")
    @GetMapping("/order")
    public Result<Map<String, Object>> order() {
        log.info("[Controller] /demo/order 执行");
        return Result.success(Map.of("msg", "看控制台日志，顺序是 Filter -> Interceptor -> Controller"));
    }

    @Operation(summary = "三种读取配置的方式", description = "对比 @Value、@ConfigurationProperties、Environment")
    @GetMapping("/config")
    public Result<Map<String, Object>> config() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@Value", appNameByValue);
        data.put("@ConfigurationProperties", appProperties);
        data.put("Environment", env.getProperty("app.name"));
        return Result.success(data);
    }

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

    @Operation(summary = "异步：接口立刻返回，任务在后台线程池里跑",
            description = "接口不等任务完成就返回。看日志：Controller 在 http-nio 线程，任务在 ms-user-1 线程")
    @GetMapping("/async")
    public Result<Map<String, Object>> async() {
        log.info("[Controller] 发起异步任务 thread={}", Thread.currentThread().getName());
        CompletableFuture<String> future = demoListener.asyncTask("sendMail");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("msg", "任务已提交，没有等它完成");
        data.put("此刻是否完成", future.isDone());
        return Result.success(data);
    }

    @Operation(summary = "异步：等任务完成再返回", description = "future.get() 会阻塞等到结果")
    @GetMapping("/async-wait")
    public Result<Map<String, Object>> asyncWait() throws Exception {
        long start = System.currentTimeMillis();
        CompletableFuture<String> future = demoListener.asyncTask("export");
        String result = future.get();        // 阻塞，最多等 2 秒
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("result", result);
        data.put("耗时ms", System.currentTimeMillis() - start);
        return Result.success(data);
    }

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
        data.put("每次新取的prototype-id-1", service.newPrototypeId());
        data.put("每次新取的prototype-id-2", service.newPrototypeId());
        data.put("说明", "新取的两个 id 每次都不同；'字段里的'多刷几次接口也不变 -> 字段注入只发生一次");
        return Result.success(data);
    }

    @Operation(summary = "路径变量 + 参数校验", description = "id 必须是数字，否则走全局异常处理返回 400")
    @GetMapping("/users/{id}")
    public Result<Map<String, Object>> user(@PathVariable Long id) {
        return Result.success(Map.of("id", id));
    }

    @Operation(summary = "故意抛异常", description = "演示全局异常处理：BusinessException 和未知异常")
    @GetMapping("/error/{type}")
    public Result<Void> error(@PathVariable String type) {
        if ("business".equals(type)) {
            throw new com.ledger.mystudy.common.BusinessException(4001, "这是业务异常，消息可以直接给前端看");
        }
        throw new IllegalStateException("这是没预料到的异常，前端只会看到'系统繁忙'，堆栈在日志里");
    }
}
