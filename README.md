# my-study

Spring Cloud 微服务学习项目。1 个公共模块 + 网关 + 用户服务 + 订单服务，注册中心用 Nacos。

这份 README 是**学习文档**，不是业务说明。项目里没有真实业务，用户 / 订单只是为了把知识点串起来造的最小场景。

- 技术栈：Spring Boot 3.5.16 + Spring Cloud 2025.0.3 + Spring Cloud Alibaba 2025.0.0.0 + MyBatis-Plus 3.5.19 + JDK 25 + Maven 多模块
- 包名：`com.ledger.mystudy.<模块名>`

## 能学到什么

先看这张表，想学哪个点就跳到对应小节。每个知识点都写了「代码在哪」和「怎么动手验证」，建议边看代码边调接口。

### Java / Spring 基础（第 1 组）

| # | 知识点 | 一句话 | 代码在哪 | 动手验证 |
|---|---|---|---|---|
| 1 | 一个请求的完整路径 | Filter → Interceptor → Controller → AOP → Service → Mapper | — | `GET /api/demo/order` 看日志顺序 |
| 2 | Filter vs Interceptor | 都是"请求进来前做点什么"，但位置和能力不同 | `common/web/LoggingFilter`、`user/web/LoggingInterceptor` | `GET /api/demo/order` |
| 3 | AOP 切面 | 把打日志、记耗时这种"每个方法都要做的事"抽出来写一处 | `common/aop/ServiceLogAspect` | `POST /api/auth/login` 看日志里的 `[AOP]` |
| 4 | 读取配置的三种方式 | `@Value` / `@ConfigurationProperties` / `Environment` | `user/config/AppProperties` | `GET /api/demo/config` |
| 5 | Bean 生命周期和作用域 | Bean 怎么被创建、销毁；singleton 为什么不能存请求状态 | `user/config/BeanLifecycleConfig` | `GET /api/demo/scope` 多刷几次 |
| 6 | 线程池、`@Async`、`@Scheduled` | 异步任务怎么跑在线程池里；定时任务两种写法 | `user/config/AsyncConfig`、`user/demo/DemoListener` | `GET /api/demo/async`、`/api/demo/async-wait` |
| 7 | 事件监听 | 启动完成后做点什么；自定义事件解耦 | `user/demo/DemoListener`、`common/StartupInfoLogger` | 看启动日志 |
| 8 | 统一返回 + 全局异常处理 | 业务代码只管 `throw`，不用每个接口 try/catch | `common/GlobalExceptionHandler`、`common/Result` | `GET /api/demo/error/business`、`/api/demo/error/boom` |
| 9 | 参数校验 `@Valid` | `@NotBlank`、`@Min` 这些注解怎么用 | `user/controller/TestController`、`model/dto/RegisterRequest` | `POST /api/auth/register` 传空用户名 |
| 10 | HTTP 接口常用注解 | `@RestController`、`@RequestBody`、`@PathVariable`... | 各 Controller | — |
| 11 | 事务 `@Transactional` | 多条 SQL 要么全成功要么全回滚；什么时候会失效 | `UserServiceImpl.register`、`OrderServiceImpl.create` | — |
| 12 | 依赖注入的三种写法 | 构造器注入 / 字段注入 / setter 注入 | `user/demo/DemoController` | — |

### 微服务（第 2 组）

| # | 知识点 | 一句话 | 代码在哪 | 动手验证 |
|---|---|---|---|---|
| 13 | 服务注册与发现 | 服务启动时把自己的地址登记到 Nacos，别人按名字找过来 | 各服务 yml 的 `spring.cloud.nacos.discovery.*` | 看 Nacos 控制台的服务列表 |
| 14 | 网关：路由转发 | 所有请求先进网关，按路径决定转给哪个服务 | `gateway/application.yml` 的 `routes` | 调任意 `/api/**` 接口 |
| 15 | 网关：统一鉴权 | 验 JWT 只在网关做一次，业务服务不重复验 | `gateway/filter/AuthGlobalFilter` | 不带 token 调接口，返回 401 |
| 16 | JWT 无状态登录 | 登录发 token，之后请求带 token，服务端不存会话 | `common/JwtUtil`、`AuthController` | `POST /api/auth/login` 拿 token |
| 17 | OpenFeign 服务间调用 | 写个接口加注解就能调另一个服务，像调本地方法 | `order/client/UserClient` | `GET /api/order/my` 看 order 的日志 |
| 18 | 调用失败降级 | 被调服务挂了，调用方不能跟着挂 | `OrderServiceImpl.fetchUsernameSafely` | 停掉 user 服务再调 `/api/order/my` |
| 19 | N+1 问题 | 100 条数据循环调 100 次远程接口 → 改成批量调 1 次 | `OrderServiceImpl.loadUsernames` | — |
| 20 | 数据库随服务拆分 | 每个服务只读自己的表，不跨服务 JOIN | `sql/ms_tables.sql` | — |
| 21 | 跨域 CORS | 浏览器跨域的预检请求为什么不能拦 | `gateway/application.yml` 的 `globalcors` | — |

### MyBatis-Plus / SQL（第 3 组）

| # | 知识点 | 一句话 | 代码在哪 | 动手验证 |
|---|---|---|---|---|
| 22 | 写 SQL 的三种方式 | `BaseMapper` 自带 / 注解 / XML，各适合什么场景 | `user/mapper/UserMapper`、`order/mapper/OrderMapper` | — |
| 23 | 动态 SQL | `<where>` + `<if>` 按传没传条件拼 SQL | `OrderMapper.xml` 的 `selectByCondition` | `GET /api/order/search?status=0` |
| 24 | 分页 | 方法第一个参数传 `IPage`，插件自动加 `COUNT` + `LIMIT` | `OrderMapper.xml` 的 `selectPageByCondition` | `GET /api/order/page?current=1&size=2` |
| 25 | `<foreach>` 拼 `IN` | 批量查询怎么写 | `OrderMapper.xml` 的 `selectByOrderNos` | — |
| 26 | 聚合查询 + 结果映射 | `GROUP BY` 的结果映射到专门的类 | `OrderMapper.xml` 的 `selectUserOrderStats` | `GET /api/order/stats` |
| 27 | Map 传参 | 条件装在 `Map` 里传给 XML，不建查询类 | `OrderMapper.xml` 的 `selectByConditionMap` | `GET /api/order/search-map?statusList=0,1` |
| 28 | Map 接结果 | `resultType="map"`，每行是一个 Map | `OrderMapper.xml` 的 `selectMapsByMap` | `GET /api/order/search-maps?limit=2` |
| 29 | 带条件的 UPDATE | 用受影响行数判断成功与否，防并发重复操作 | `OrderMapper.xml` 的 `updateStatusByOrderNo` | `POST /api/order/{orderNo}/pay` 调两次 |
| 30 | 逻辑删除 | `deleted` 字段，删除变更新，查询自动过滤 | 各实体类的 `deleted` 字段、yml 的 `logic-delete-field` | — |
| 31 | `#{}` vs `${}` | 预编译防注入 vs 字符串拼接 | `OrderMapper.xml` | — |
| 32 | ORM 层的包结构 | entity / dto / vo / query 各放什么 | `order/model/` | — |

### 还没做的（以后可以补）

下面这些都是面试和实战里的高频点，目前项目里**完全没有**。按「做起来要不要装新东西」分了两组，建议先做第一组。

**第一组：不用装任何中间件，加个类就能演示**

| 知识点 | 学什么 | 大概怎么做 |
|---|---|---|
| 日志链路追踪 MDC | 一个请求的所有日志带同一个 traceId，排查问题时按 id 一串全出来 | 在现有的 `LoggingFilter` 里往 MDC 放一个 id，日志格式加 `%X{traceId}` |
| Jackson 注解 | 日期怎么序列化、哪些字段不返回给前端、空值要不要输出 | `@JsonFormat`、`@JsonIgnore`、`@JsonInclude`，加在现有 VO 上对比效果 |
| Actuator 健康检查 | `/actuator/health`、`/actuator/info` 是什么，K8s 探针怎么用它 | 依赖已经引了，只需在 yml 里暴露端点 |
| `@Profile` 与多环境 | dev / test / prod 用不同配置 | 加 `application-dev.yml`、`application-prod.yml`，用 `spring.profiles.active` 切 |
| `@ConditionalOnXxx` 条件装配 | 「有某个类才生效」「配了某个值才生效」，starter 都靠它 | 现有 `DataSourceConfig` 上已经用了 `@ConditionalOnProperty`，可以补一个 `@ConditionalOnBean` 的例子 |
| 统一接口日志 + 耗时统计 | 现有 Filter 只统计了总耗时，可以细化到「每个接口的平均耗时 / 调用次数」 | 在 `LoggingInterceptor` 里按接口聚合 |
| `CompletableFuture` | 两个远程调用并行发、都回来再合并（比串行快一倍） | 订单详情同时查用户和商品，用 `allOf` 等齐 |
| Java 并发工具 | `ConcurrentHashMap`、`AtomicInteger`、`ThreadLocal` 各适合什么 | 做一个「接口调用次数统计」的小 demo |
| `Optional` | 怎么优雅地处理 null，别再 `if (x != null)` | Mapper 返回值用 `Optional` 包装 |
| 单元测试 + MockMvc | 不启动服务也能测 Controller；Mock 掉 Mapper | `@WebMvcTest` 测一个现有接口，`@MockBean` 掉 Service |

**第二组：要装新东西**

| 知识点 | 需要装 |
|---|---|
| 缓存 Spring Cache + Redis，缓存穿透 / 击穿 / 雪崩 | Redis |
| 限流、熔断、重试（Sentinel / Resilience4j） | Sentinel 控制台，或只引 Resilience4j |
| 消息队列（RocketMQ / Kafka） | 对应的 MQ |
| 分布式事务（Seata / 消息最终一致） | Seata 或 MQ |
| Docker 部署、CI/CD | Docker，GitHub Actions |
| Nacos 配置中心 | 已有 Nacos，只需加 `nacos-config` 依赖——**不用装新东西**，可以提前做 |

---

# 第一组：Java / Spring 基础

按"一个请求从进来到出去"的顺序排。

## 1. 一个请求的完整路径

```
浏览器
  │
  ▼
Tomcat（Servlet 容器）
  │
  ▼
① Filter（过滤器）              common/web/LoggingFilter
  ▼
DispatcherServlet（Spring MVC 的入口，一个 Servlet）
  │
  ▼
② Interceptor.preHandle        user/web/LoggingInterceptor
  ▼
③ 参数解析 + 校验 @Valid
  ▼
④ Controller                   接口方法
  ▼
⑤ AOP 环绕                     common/aop/ServiceLogAspect
  ▼
⑥ Service（@Transactional 在这里生效）
  ▼
⑦ Mapper → SQL → MySQL
  ▼
原路返回：⑥ → ⑤ → ④ → ② Interceptor.postHandle → 渲染 JSON
        → ② Interceptor.afterCompletion → ① Filter → Tomcat → 浏览器
```

调 `GET /api/demo/order`，日志就是这个顺序：

```
[Filter] 进来: GET /demo/order
[Interceptor] preHandle  -> GET /demo/order
[Interceptor] 将交给: DemoController#order
[Controller] /demo/order 执行
[Interceptor] postHandle <- /demo/order
[Interceptor] afterCompletion cost=49ms ex=无
[Filter] 出去: GET /demo/order status=200 cost=68ms
```

## 2. Filter vs Interceptor

| | Filter 过滤器 | Interceptor 拦截器 |
|---|---|---|
| 属于 | Servlet 规范，Java Web 自带的 | Spring MVC 自己的 |
| 位置 | `DispatcherServlet` **之前** | `DispatcherServlet` **之后** |
| 知不知道会交给哪个接口 | 不知道 | 知道（`preHandle` 的 `handler` 参数就是 `HandlerMethod`） |
| 典型用途 | 编码、跨域、Spring Security、统计耗时 | 登录校验、权限、接口耗时 |
| 怎么生效 | 加 `@Component` | **必须在 `WebMvcConfigurer.addInterceptors` 里注册** |

拦截器的三个方法：

| 方法 | 时机 | 能不能中断请求 |
|---|---|---|
| `preHandle` | Controller 之前 | 能，`return false` 就到此为止 |
| `postHandle` | Controller 之后、渲染之前 | 不能 |
| `afterCompletion` | 整个请求结束 | 不能，适合清理资源 |

**最常见的坑**：写了拦截器类、加了 `@Component`，但忘了在 `WebMvcConfig` 里 `addInterceptor`，结果没反应。

**`WebMvcConfigurer`**：想定制 Spring MVC（加拦截器、跨域、参数转换器）就实现这个接口。不要用 `WebMvcConfigurationSupport`，那个会完全接管配置，Jackson、静态资源等默认配置全部失效。

## 3. AOP 切面

代码：`my-study-common/.../common/aop/ServiceLogAspect.java`

| 术语 | 意思 |
|---|---|
| 切点 Pointcut | 切在哪里。`execution(* com.ledger.mystudy..service..*ServiceImpl.*(..))` |
| 通知 Advice | 什么时候干。`@Before` 前 / `@After` 后 / `@Around` 环绕（最强，能决定要不要执行原方法） |
| 切面 Aspect | 切点 + 通知，就是那个类 |

`@Around` 的固定写法：返回 `Object`，参数 `ProceedingJoinPoint`，抛 `Throwable`，中间 `pjp.proceed()` 是"执行原方法"。

- `@Transactional`、`@Async` 都是用 AOP 实现的：Spring 给类生成一个代理对象，方法前后包上额外逻辑
- 所以同一个类里 `this.methodA()` 调用带 `@Transactional` / `@Async` 的方法**不生效**，因为绕过了代理
- 需要 `spring-boot-starter-aop` 依赖

调 `POST /api/auth/login`，日志里会出现：

```
[AOP] 调用 UserServiceImpl.login(..) args=[LoginRequest[password=******]]
```

业务方法本身一行没改。密码显示成 `******` 是切面里特意脱敏的——日志会被采集归档，明文密码绝不能进日志。

## 4. 读取配置的三种方式

代码：`my-study-user/.../user/config/AppProperties.java`

| 方式 | 写法 | 适合 |
|---|---|---|
| `@Value` | `@Value("${app.name:默认值}") private String name;` | 读单个值 |
| `@ConfigurationProperties` | 一个类绑定一组配置，支持列表、嵌套对象 | 配置多的时候，**推荐** |
| `Environment` | `env.getProperty("app.name")` | 编程式读取，少用 |

调 `GET /api/demo/config` 能看到三种方式的结果一样。

**坑**：record 写的配置类**不能加 `@Component`**。record 没有 setter，只能通过构造器绑定；加了 `@Component`，Spring 会把构造器参数当成"要注入的 Bean"去找，启动失败。正确做法：不加 `@Component`，在启动类上加 `@ConfigurationPropertiesScan("包名")`。

`${NACOS_ADDR:10.244.0.1:8848}` 这种写法是"环境变量优先，没有就用冒号后的默认值"。

## 5. Bean 的生命周期和作用域

代码：`my-study-user/.../user/config/BeanLifecycleConfig.java`

```
实例化（构造方法）
 → 属性注入（@Autowired / 构造器参数）
 → @PostConstruct
 → InitializingBean.afterPropertiesSet / init-method
 → BeanPostProcessor.postProcessAfterInitialization   ← AOP 代理在这里生成
 → 使用中 ……
 → @PreDestroy
 → DisposableBean.destroy / destroy-method            ← 容器关闭时
```

- `@PostConstruct`：依赖都注入完了才执行。构造方法里 `@Autowired` 的字段还是 null，初始化逻辑放这里
- 启动日志能看到顺序：`[Bean] DemoLifecycleBean 初始化完成（@PostConstruct）` 在 `start()（init-method）` 之前

| 作用域 | 含义 |
|---|---|
| `singleton`（默认） | 整个容器一个实例，**所有请求共用** |
| `prototype` | 每次 `getBean` 新建 |
| `request` | 每个 HTTP 请求一个 |
| `session` | 每个会话一个 |

因为是 singleton，**不要把请求相关的状态存成成员变量**，会有并发问题。

调 `GET /api/demo/scope` 多刷几次：singleton 的计数 `1 → 2 → 3`，request 对象的 id 每次都不一样。

**坑**：request 作用域的 Bean 注入到 singleton 里时，注入的其实是**代理**。代理只拦截方法调用，所以状态必须通过 getter 访问，直接读字段拿到的是代理自己的字段，永远是 null（启动不报错，一调就 NPE）。

## 6. 线程池、异步、定时任务

代码：`my-study-user/.../user/config/AsyncConfig.java`、`user/demo/DemoListener.java`

| 参数 | 含义 |
|---|---|
| `corePoolSize` | 常驻线程数 |
| `maxPoolSize` | 线程最多开到多少 |
| `queueCapacity` | 等待队列大小 |
| 拒绝策略 | 队列满 + 线程也满了怎么办：`AbortPolicy`（默认，抛异常）/ `CallerRunsPolicy`（调用者自己跑，起到减速作用）/ `DiscardPolicy`（悄悄丢） |

执行顺序：**先 core → 再排队 → 队列满了才加线程到 max → 还不够走拒绝策略**。不是先加线程再排队。

**`@Async`**：方法在线程池里跑，调用方不等。适合发邮件、写日志这类不用马上知道结果的事。

- 要开启异步支持：`@EnableAsync`（本项目写在 `AsyncConfig` 类上，写在启动类上也行）
- 必须从别的 Bean 调用才生效（同类内部 `this.method()` 不走代理）
- 不指定线程池时默认是 `SimpleAsyncTaskExecutor`（每次新开线程，不是真线程池），所以要指定：`@Async("taskExecutor")`

调 `GET /api/demo/async`，日志里：

```
[Controller] 发起异步任务 thread=http-nio-8081-exec-9
[Async] 开始 name=sendMail thread=ms-user-1
```

Controller 在 Tomcat 的请求线程，任务在自己配的线程池里。

**`@Scheduled`**：要用 `@EnableScheduling` 开启（本项目和 `@EnableAsync` 一起写在 `AsyncConfig` 上）。

| 写法 | 含义 |
|---|---|
| `fixedRate = 30000` | 上次**开始**后 30 秒再跑 |
| `fixedDelay = 30000` | 上次**结束**后 30 秒再跑 |
| `cron = "0 0 0 * * ?"` | 6 位：秒 分 时 日 月 周。这个是每天 0 点 |

默认只有一个线程跑所有定时任务，一个卡住后面全延后，所以 `AsyncConfig` 里配了 `ThreadPoolTaskScheduler`。

## 7. 事件监听

代码：`my-study-user/.../user/demo/DemoListener.java`

| 事件 | 时机 |
|---|---|
| `ApplicationReadyEvent` | 应用完全启动好，所有 Bean 就绪。"启动后做点什么"用它 |
| `ApplicationStartedEvent` | 上下文刷新完成，比 Ready 早一点 |

两种写法，效果一样：

- 实现接口：`implements ApplicationListener<WebServerInitializedEvent>`（`common/StartupInfoLogger`）
- 注解：方法上写 `@EventListener(ApplicationReadyEvent.class)`（`DemoListener`）

也能发自定义事件：`applicationEventPublisher.publishEvent(new XxxEvent(...))`，然后 `@EventListener` 监听。用途是解耦：注册成功后发邮件、加积分，注册逻辑不用知道有谁在听。

## 8. 统一返回 + 全局异常处理

代码：`my-study-common/.../common/GlobalExceptionHandler.java`

所有接口都返回 `Result`：

```json
{ "code": 200, "msg": "success", "data": { "id": 1, "username": "admin" } }
```

`@RestControllerAdvice` + `@ExceptionHandler(异常类型)`：Controller 抛出的异常按类型匹配到对应方法，统一转成 `Result`。业务代码只管 `throw new BusinessException(4001, "...")`，不用每个接口都 try/catch。

| 情况 | HTTP | code |
|---|---|---|
| 成功 | 200 | 200 |
| 业务异常 `BusinessException` | 200 | 自定义，如 `4001` |
| `@Valid` 校验失败 / 参数类型不对 / JSON 不合法 | 200 | 400 |
| 缺少网关身份头 / 网关鉴权失败 | **401** | 401 |
| 其他未知异常 | 200 | 500 |

> 除 401 外 HTTP 状态码统一返回 200，成功失败靠 `code` 区分。401 单独用真实状态码，方便前端拦截器统一跳登录。

调 `/api/demo/error/business` 和 `/api/demo/error/boom` 对比：

| 抛的异常 | 前端看到 | 日志 |
|---|---|---|
| `BusinessException` | `code=4001` + 具体消息 | warn |
| 未知异常 | `code=500` "系统繁忙" | error + 完整堆栈 |

原则：业务异常的消息可以给前端看；未知异常的堆栈绝不返回给前端（会泄漏内部实现），只打日志。

## 9. 参数校验 `@Valid`

代码：`my-study-user/.../user/controller/TestController.java`、`model/dto/RegisterRequest.java`

- 请求体上加 `@Valid`，字段上写 `@NotBlank`、`@NotNull`、`@Min`、`@Size`、`@Email` 等
- 校验失败抛 `MethodArgumentNotValidException`，被全局异常处理器接住，返回所有不通过的原因拼成一句

| 注解 | 含义 |
|---|---|
| `@NotNull` / `@NotBlank` / `@NotEmpty` | 非 null / 字符串非空且非空白 / 集合非空 |
| `@Min` / `@Max` / `@Positive` | 数值范围 |
| `@Size(min, max)` | 字符串长度或集合大小 |
| `@Email` / `@Pattern` | 格式 |

`GET /api/demo/users/abc` 演示的是另一种：参数类型转不过来（`abc` 转不成 `Long`），抛 `MethodArgumentTypeMismatchException`。

## 10. HTTP 接口常用注解

| 注解 | 用在哪 | 含义 |
|---|---|---|
| `@RestController` | 类 | `@Controller` + `@ResponseBody`，返回值直接写成 JSON |
| `@RequestMapping("/order")` | 类 | 路径前缀 |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | 方法 | 请求方式 + 路径 |
| `@RequestBody` | 参数 | 整个请求体 JSON 反序列化成对象 |
| `@RequestParam` | 参数 | `?name=x&page=1` 查询参数 |
| `@PathVariable` | 参数 | `/users/{id}` 路径里的变量 |
| `@RequestHeader` | 参数 | 请求头，本项目用它拿网关传来的 `X-User-Id` |
| `@Valid` | 参数 | 触发参数校验 |

## 11. 事务 `@Transactional`

加在 service 方法上，方法内多条 SQL 要么全成功要么全回滚。

- 默认只对 `RuntimeException` 回滚，受检异常（如 `IOException`）不回滚。想都要：`@Transactional(rollbackFor = Exception.class)`
- **失效场景**：同一个类里 `this.a()` 调带注解的 `b()`（绕过代理）；方法不是 public；异常被自己 catch 掉没抛出去
- 传播行为常见两种：`REQUIRED`（默认，有事务就加入，没有就新建）、`REQUIRES_NEW`（挂起当前事务，自己新开一个）
- 本项目 `UserServiceImpl.register` / `OrderServiceImpl.create` 上有 `@Transactional`

## 12. 依赖注入的三种写法

代码：`my-study-user/.../user/demo/DemoController.java` 里都有

| 写法 | 例子 | 评价 |
|---|---|---|
| 构造器注入 | `private final XxxService s; public DemoController(XxxService s) { this.s = s; }` | **推荐**，字段可以 final，依赖一眼看清 |
| 字段注入 | `@Autowired private XxxService s;` | 最短，但字段不能 final，测试时不好替换 |
| setter 注入 | `@Autowired public void setXxx(...)` | 少用，适合可选依赖 |

只有一个构造器时 `@Autowired` 可以省略，Spring 会自动用它。

---

# 第二组：微服务

## 项目长什么样

```
                     浏览器
                       │  http://localhost:8080/api/...
                       ▼
          ┌──────────────────────────┐
          │  ms-gateway  :8080       │  路由转发 + 验 JWT
          └──────┬───────────┬───────┘
                 │           │
        ┌────────▼──┐   ┌────▼─────────┐
        │ ms-user   │◄──│ ms-order     │   ◄── Feign：order 调 user 查用户名
        │  :8081    │   │  :8082       │
        │  ms_user  │   │  ms_order    │   各自只读自己的表
        └───────────┘   └──────────────┘

  三个服务都注册到 Nacos，网关和 Feign 靠它查到对方的实际地址
```

四个 Maven 模块：

| 模块 | 端口 | 作用 |
|---|---|---|
| `my-study-common` | — | 公共代码：`Result`、全局异常、JWT、数据源、自动装配入口 |
| `my-study-user` | 8081 | 用户服务：注册 / 登录 / 查用户 + 全部的 Java 基础知识点 demo |
| `my-study-order` | 8082 | 订单服务：下单 / 查订单 + 全部的 SQL 知识点 demo |
| `my-study-gateway` | 8080 | 网关：路由 + 鉴权 + 跨域 |

## 13. 服务注册与发现

每个服务启动时把自己的「服务名 + IP:端口」登记到 Nacos。别人只按**服务名**找，不关心对方部署在哪台机器、几个实例。

- 服务名：各服务 yml 的 `spring.application.name`（`ms-user` / `ms-order` / `ms-gateway`）
- Nacos 地址：`spring.cloud.nacos.discovery.server-addr`，部署在 NAS 上，控制台端口 8080
- 命名空间：本项目用 `dev`，三个服务必须在同一个命名空间才能互相找到

> **坑**：命名空间 ID 不存在时 Nacos **不报错**，而是当成一个空空间注册进去，结果服务之间互相找不到。换环境时先确认目标命名空间已经建好。

## 14. 网关：路由转发

所有请求先进网关，网关按路径决定转给谁。配置在 `my-study-gateway/src/main/resources/application.yml` 的 `routes`：

| 外部路径 | 转给 | 转发后（去掉第一段 `/api`） |
|---|---|---|
| `/api/user/**`、`/api/auth/**`、`/api/demo/**` | `lb://ms-user` | `/user/1`、`/auth/login` |
| `/api/order/**` | `lb://ms-order` | `/order/my` |

`lb://` 表示负载均衡：去 Nacos 查该服务的所有实例，挑一个转发。`StripPrefix=1` 去掉第一段 `/api`。

所以**走网关必须带 `/api` 前缀**：`localhost:8080/order/my` 是 404，`localhost:8080/api/order/my` 才对。

> **坑：白名单放行 ≠ 能访问**。Swagger 文档地址曾经在鉴权白名单里，但没配路由，结果放行了却没人处理，一直 404。白名单只决定"要不要 token"，路由才决定"转到哪去"，两件事都要做。

## 15. 网关：统一鉴权

代码：`my-study-gateway/.../gateway/filter/AuthGlobalFilter.java`

每个经过网关的请求都走这里：

1. 白名单路径直接放行（登录、注册、`/api/demo`、接口文档）
2. `OPTIONS` 预检请求一律放行——浏览器跨域时预检按规范不带 `Authorization`，拦了前端真正的请求就发不出去
3. 没有 `Authorization: Bearer <token>` → 401
4. 验签失败或过期 → 401
5. 通过后把用户 id 写进请求头 `X-User-Id`，再转发给下游

**为什么验一次就够**：下游服务信任 `X-User-Id`，自己不碰 token。鉴权逻辑只写一处，加接口不用每个服务都改。代价是业务服务不能直接暴露到外网——否则任何人都能伪造这个头冒充别人。

**最经典的绕过漏洞**：转发前必须**先 remove 再 set** `X-User-Id`。不先删的话，客户端自己伪造一个同名头会出现两个，下游取到哪个不确定。

## 16. JWT 无状态登录

代码：`my-study-common/.../common/JwtUtil.java`、`my-study-user/.../user/controller/AuthController.java`

流程：

```
POST /api/auth/login  →  user 服务校验密码  →  签发 token（含 userId、过期时间）
                                              │
之后每个请求带 Authorization: Bearer <token>  ▼
                                网关验签 → 解析出 userId → 放进 X-User-Id → 转发
```

- token 里有什么：`sub` 是用户 id，另带 `username`，有效期 120 分钟
- "无状态"的意思：服务端不存会话，全靠 token 自己带着信息 + 签名防篡改
- 密钥 `jwt.secret` 至少 32 字节，**user 和 gateway 必须一致**，否则 user 签发的 token 网关验不过
- 密码用 BCrypt 哈希后入库：同一个密码每次哈希结果都不一样（内置随机盐），校验用 `matches`，不能自己比字符串

## 17. OpenFeign 服务间调用

代码：`my-study-order/.../order/client/UserClient.java`

order 查订单时要显示用户名，但用户表归 user 服务。做法是 order 写一个接口，加 `@FeignClient` 注解，调用时 Feign 在背后发 HTTP 请求，写起来像调本地方法：

```java
@FeignClient(name = "ms-user", path = "/user")
public interface UserClient {

    @GetMapping("/{id}")
    Result<UserVO> getUserById(@PathVariable("id") Long id);
}
```

- `name = "ms-user"` 是服务名，Feign 拿它去 Nacos 查实际地址，不用写死 IP
- 要开启 Feign：启动类上加 `@EnableFeignClients`（`OrderApplication` 上有）
- order 的日志里能看到真实请求：`[UserClient#getUserById] ---> GET http://127.0.0.1:8081/user/1`
- 本地调试不想依赖 Nacos 时，传 `--user-service.url=http://127.0.0.1:8081` 直连

另外两种 HTTP 客户端，了解一下就行，本项目没用：`RestTemplate`（同步，老项目常见）、`WebClient`（异步响应式）。Feign 的好处是不用自己拼 URL、处理序列化，还自带服务发现和超时配置。

## 18. 调用失败降级

代码：`OrderServiceImpl.fetchUsernameSafely`、`loadUsernamesByIds`

订单已经落库了，拿用户名只是为了返回值好看。所以 user 服务连不上或超时时：记一条 warn 日志、`username` 返回 null，**订单照常返回**。

不能让"user 服务挂了"导致"订单也查不了"，这种故障扩散叫**级联故障**。

动手验证：停掉 user 服务，再调 `GET /api/order/my`，订单能查出来，只是 `username` 是 null。

Feign 的超时配置在 order 的 yml：连接 2 秒、读 3 秒，超过就走降级。

## 19. N+1 问题

代码：`OrderServiceImpl.loadUsernames`

列表接口返回的订单可能属于多个用户。两种做法：

| 做法 | HTTP 调用次数 |
|---|---|
| 每条订单调一次 `GET /user/{id}` | 100 条订单 = **100 次** |
| 先收集 `userId` 去重，再调一次 `GET /user/batch?ids=1,2,3` | **1 次** |

后者就是避免 N+1。user 服务挂了同样降级，`username` 为 null。

## 20. 数据库随服务拆分

`sql/ms_tables.sql`，建在独立的 `test` 库里：

| 表 | 归属 | 说明 |
|---|---|---|
| `ms_user` | ms-user | 只 user 服务读写 |
| `ms_order` | ms-order | 只存 `user_id`，**不冗余用户名** |

订单要显示用户名时由 order 通过 Feign 调 user 获取，而不是直接 JOIN `ms_user`。这是"一个服务只拥有自己的表"的最小演示——好处是各服务的表结构可以独立改，改了不影响别人。

测试账号 `admin` / `123456`。

## 21. 跨域 CORS

配置在 `gateway/application.yml` 的 `globalcors`：`allowedOriginPatterns: "*"` + `allowCredentials: true`。

为什么要在网关统一处理：浏览器跨域时会先发一个 `OPTIONS` 预检请求"探路"，这个请求按规范不带 `Authorization` 头。如果预检被鉴权过滤器拦成 401，前端真正的请求根本发不出去。所以鉴权过滤器里对 `OPTIONS` 直接放行。

---

# 第三组：MyBatis-Plus / SQL

知识点全部集中在 `my-study-order/src/main/resources/mapper/OrderMapper.xml`，文件内有逐行注释。

## 22. 写 SQL 的三种方式

| 方式 | 用在哪 | 什么时候用 |
|---|---|---|
| `BaseMapper` 自带方法 | `UserMapper`（空接口，继承 `BaseMapper<User>`） | 单表增删改查。配合 `LambdaQueryWrapper` 一行搞定 `WHERE id IN (...)` |
| 注解 `@Select` 等 | `OrderMapper.countByUserAndStatus` | SQL 很短、没有动态逻辑 |
| XML 映射文件 | `OrderMapper.xml` | 有 `<if>` 动态条件、`<foreach>`、`<sql>` 片段复用、聚合结果映射 |

启动类上必须写 `@MapperScan("...mapper")`。Mapper 是纯接口，不指定扫描路径的话 Spring 不会为它创建 bean。

## 23. 动态 SQL：`<where>` + `<if>`

```xml
<select id="selectByCondition" resultMap="orderResultMap">
    SELECT <include refid="baseColumns"/>
    FROM ms_order
    <where>
        deleted = 0
        <if test="status != null">
            AND status = #{status}
        </if>
        <if test="productName != null and productName != ''">
            AND product_name LIKE CONCAT('%', #{productName}, '%')
        </if>
    </where>
    ORDER BY id DESC
</select>
```

`<where>` 自动处理两件事：一个条件都没传时不会留下孤零零的 `WHERE`；多个条件时自动去掉开头多余的 `AND`。

调 `GET /api/order/search?status=0`，看 order 控制台打印的真实 SQL：传了的条件拼上了，没传的没有。

## 24. 分页

Mapper 方法第一个参数传 `IPage`：

```java
IPage<Order> selectPageByCondition(Page<Order> page, @Param("query") OrderQuery query);
```

分页插件（`MybatisPlusConfig` 里注册的 `PaginationInnerInterceptor`）看到参数里有 `IPage`，自动做两件事：先执行 `SELECT COUNT(*)` 查总数，再在原 SQL 后面拼 `LIMIT`。

- 两个参数时 `query` 必须加 `@Param`，XML 里写 `#{query.userId}`。不加会报 `Parameter 'userId' not found`
- **3.5.9 起要单独引 `mybatis-plus-jsqlparser` 依赖**，否则编译能过、请求分页接口时才报错

## 25. `<foreach>` 拼 `IN`

```xml
AND order_no IN
<foreach collection="orderNos" item="no" open="(" separator="," close=")">
    #{no}
</foreach>
```

拼出来是 `IN (?, ?, ?)`。`collection` 是 `@Param` 指定的名字，`item` 是循环变量名。

**坑**：空集合会拼出 `IN ()`，是 SQL 语法错误。调用方必须保证非空。

## 26. 聚合查询 + 结果映射

```xml
<select id="selectUserOrderStats" resultType="com.ledger.mystudy.order.model.vo.UserOrderStat">
    SELECT
        user_id         AS userId,
        COUNT(*)        AS totalCount,
        SUM(amount)     AS totalAmount,
        MAX(created_at) AS lastOrderTime
    FROM ms_order
    GROUP BY user_id
</select>
```

聚合结果不是一张表的某一行，不能复用 `Order` 实体，单独建一个 record 来接。SQL 里的列别名 = record 的组件名，MyBatis 靠名字自动映射。

**坑**：record 没有 setter，MyBatis 走"构造器自动映射"，要求**结果集的列数 = record 的组件数**，差一个就抛 `Constructor auto-mapping failed`。表里没有的列用 `NULL AS xxx` 占位补齐。

## 27. Map 传参

和 23 的 SQL 完全一样，只是参数容器从 `OrderQuery` record 换成了 `Map<String, Object>`。XML 里直接拿 key 当属性名用：`#{userId}`、`<if test="status != null">`。

| | 对象 `OrderQuery` | `Map<String, Object>` |
|---|---|---|
| key 写错 | 编译期 / IDE 标红 | 运行到那行才发现，没拼上条件也不报错，只是查出来的数据变多 |
| 加条件 | 改 record 定义 | 调用方随手 `put` |
| Swagger 文档 | 能显示字段 | 没有结构，显示不出来 |

- 条件固定就用 record；条件由调用方动态决定、跨多层传递不断累加时用 Map
- **只有一个 Map 参数时不要加 `@Param`**，加了 XML 里必须写 `#{query.userId}`
- **别和 `BaseMapper` 自带方法重名**：`selectByMap` 是自带的，所以自定义方法叫 `selectByConditionMap`
- 没传的条件不要 `put` 进 Map

## 28. Map 接结果

`resultType="map"`，每行结果是「列名 → 值」的 Map，不映射到任何类。没有实体类时最省事，但取值要手动强转。

- **默认不转驼峰**：key 是数据库原样列名 `order_no`，yml 里的 `map-underscore-to-camel-case` 对 Map 结果不生效。想转驼峰要注册 `MybatisMapWrapperFactory`（`MybatisPlusConfig` 里）
- **取值类型要自己保证**：`amount` 列是 `decimal`，拿到的是 `BigDecimal`。写成 `(Long) map.get("amount")` 编译能过，运行时才抛 `ClassCastException`

## 29. 带条件的 UPDATE

```xml
UPDATE ms_order SET status = #{status}
WHERE order_no = #{orderNo}
  AND user_id = #{userId}
  AND status = #{expectedStatus}
```

三个条件各管一件事：`order_no` 定位订单、`user_id` 校验归属（不是你的订单改不了）、`status` 校验前置状态（已支付的不能重复支付）。

受影响行数为 0 就代表三种情况之一，统一返回失败。

**为什么不"先查出来再比较 userId"**：那是两条语句，中间订单可能被别人改掉。一条 `UPDATE` 自带条件，由数据库保证原子性。

动手验证：对同一个订单调两次 `POST /api/order/{orderNo}/pay`，第二次返回 `4006`。

## 30. 逻辑删除

实体类加 `@TableLogic` 字段（本项目字段名 `deleted`，0 正常 / 1 已删），yml 里配 `logic-delete-field: deleted`。

之后 `deleteById` 实际执行的是 `UPDATE ... SET deleted = 1`，所有查询自动加 `AND deleted = 0`。好处是数据不会真丢，出问题能查、能恢复。

## 31. `#{}` vs `${}`

| 写法 | 本质 | 用在哪 |
|---|---|---|
| `#{xx}` | 预编译占位符（JDBC 的 `?`），值不会被当成 SQL 解析 | **传值一律用它**，防 SQL 注入 |
| `${xx}` | 字符串直接拼接 | 只能用在列名、表名这类不能加引号的地方 |

## 32. ORM 层的包结构

`order/model/` 下四种类型，各管各的：

| 包 | 放什么 | 例子 |
|---|---|---|
| `entity` | 和数据库表一一对应的类 | `Order` |
| `dto` | 前端传进来的请求体 | `CreateOrderRequest` |
| `vo` | 返回给前端的对象 | `OrderVO`、`PageResult` |
| `query` | 查询条件 | `OrderQuery` |

为什么不直接把 entity 返回给前端：entity 有 `deleted` 这种内部字段，不想暴露；而且表结构一改，前端拿到的格式就跟着变。中间隔一层 vo，两边可以独立改。

---

# 常用信息速查

## 地址

| | 地址 |
|---|---|
| 网关 | `http://localhost:8080` |
| user 文档（页面） | <http://localhost:8081/swagger-ui.html> 或 <http://localhost:8080/docs/user/swagger-ui/index.html> |
| order 文档（页面） | <http://localhost:8082/swagger-ui.html> 或 <http://localhost:8080/docs/order/swagger-ui/index.html> |
| user 文档（JSON，Apifox 导入用） | `http://localhost:8080/docs/user/v3/api-docs` 或 `http://localhost:8081/v3/api-docs` |
| order 文档（JSON） | `http://localhost:8080/docs/order/v3/api-docs` 或 `http://localhost:8082/v3/api-docs` |
| Nacos 控制台 | `http://10.244.0.1:8080` |
| 测试账号 | `admin` / `123456` |

> 走网关的文档地址必须写到 `swagger-ui/index.html`，不能只到 `swagger-ui.html`（后者是跳转，经过网关会跳错）。`http://localhost:8080/swagger-ui.html` 是单体时期的老地址，现在是 404。

## 接口一览

走网关时都要加 `/api` 前缀。除了登录注册和 demo，都要带 `Authorization: Bearer <token>`。

| 接口 | 说明 |
|---|---|
| `POST /api/auth/register` | 注册 |
| `POST /api/auth/login` | 登录，返回 token |
| `GET /api/user/{id}` | 查用户 |
| `GET /api/user/batch?ids=1&ids=2` | 批量查用户 |
| `POST /api/order` | 下单，body `{"productName","amount"}` |
| `GET /api/order/my` | 我的订单 |
| `GET /api/order/{id}` | 订单详情 |
| `GET /api/order/search` | 按条件搜，`status` / `productName` / `minAmount` / `maxAmount` / `beginTime` / `endTime` 都可选 |
| `GET /api/order/page` | 分页，`current`（默认 1）/ `size`（默认 10，最大 100） |
| `GET /api/order/stats` | 我的订单统计 |
| `POST /api/order/{orderNo}/pay` | 支付，只能付自己的、待支付的 |
| `GET /api/order/search-map` | Map 传参演示，`status` / `statusList`（逗号分隔） |
| `GET /api/order/search-maps` | Map 接结果演示，`status` / `limit` |

知识点演示接口（不需要登录）：

| 接口 | 看什么 |
|---|---|
| `GET /api/demo/order` | Filter 和 Interceptor 的执行顺序 |
| `GET /api/demo/config` | 三种读取配置的方式 |
| `GET /api/demo/scope` | Bean 作用域 |
| `GET /api/demo/async` | 异步，接口立刻返回 |
| `GET /api/demo/async-wait` | 异步并等待结果，阻塞 2 秒 |
| `GET /api/demo/users/abc` | 参数类型不对 → 400 |
| `GET /api/demo/error/business` | 业务异常 → `code=4001` |
| `GET /api/demo/error/boom` | 未知异常 → `code=500`，堆栈只在日志 |

## 怎么运行

**JDK 必须是 25**。PowerShell 切换：`$env:JAVA_HOME = 'D:\Lan\jdk\jdk-25'`。IDEA 里已配好 `temurin-25`。

### 1. 准备

1. 建表：`mysql -h<地址> -uroot -p < sql/ms_tables.sql`（脚本自己会建 `test` 库并切过去）
2. Nacos 已启动（部署在 NAS 上，三个服务默认配置就能连上）

### 2. 编译

IDEA 右侧 Maven 面板双击 `package`。命令行：

```bash
JAVA_HOME='D:\Lan\jdk\jdk-25' mvn -DskipTests clean package
```

**改了 common 模块后必须带 `clean`**。不加的话业务服务的胖 jar 里可能嵌入旧的 common jar，表现为"代码明明改了、运行起来还是老行为"。

### 3. 启动

IDEA 里直接运行三个启动类：`UserApplication` → `OrderApplication` → `GatewayApplication`。顺序不强制，但按这个最顺。

命令行方式：

```bash
java -jar my-study-user/target/my-study-user-0.0.1-SNAPSHOT.jar
java -jar my-study-order/target/my-study-order-0.0.1-SNAPSHOT.jar
java -jar my-study-gateway/target/my-study-gateway-0.0.1-SNAPSHOT.jar
```

注册失败服务会直接退出（`nacos registry ... register failed`），这是故意的。

> **IDEA 里"Port 8080 was already in use"**：多半是上一次以 Debug 启动的服务没真正停掉——调试会话断开后进程变成孤儿，IDEA 的停止按钮管不到它。处理：任务管理器里结束对应的 `java.exe`，或者 PowerShell 执行 `Get-NetTCPConnection -LocalPort 8080,8081,8082 -State Listen | Select OwningProcess` 找到 PID 后 `Stop-Process -Id <PID>`，然后重新启动。

### 4. 快速验证

```bash
# 登录拿 token
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"123456"}'
# 带 token 查用户
curl http://localhost:8080/api/user/1 -H "Authorization: Bearer <token>"
# 下单
curl -X POST http://localhost:8080/api/order -H "Authorization: Bearer <token>" -H 'Content-Type: application/json' -d '{"productName":"test","amount":1.5}'
# 我的订单
curl http://localhost:8080/api/order/my -H "Authorization: Bearer <token>"
```

## 配置文件

| 节点 | 作用 | 在哪个服务 |
|---|---|---|
| `spring.application.name` | 服务名，注册到 Nacos 的名字 | 全部 |
| `spring.cloud.nacos.discovery.*` | Nacos 地址、命名空间、账号 | 全部 |
| `mysql.master.*` | 数据库配置 | user / order |
| `jwt.*` | JWT 密钥与有效期 | user / gateway（**两边密钥必须一致**） |
| `mybatis-plus.*` | 驼峰映射、SQL 日志、逻辑删除 | user / order |
| `spring.cloud.openfeign.client.config.*` | Feign 超时 | order |
| `spring.cloud.gateway.server.webflux.*` | 路由、跨域 | gateway |
| `gateway.whitelist.*` | 鉴权白名单 | gateway |

Nacos 地址、数据库账号密码等都可以用环境变量覆盖：`NACOS_ADDR`、`MYSQL_ADDR`、`MYSQL_PASSWORD`、`JWT_SECRET` 等，不设就用 yml 里的默认值。


## 变更记录

> 规则：每次改动项目，都要在这里追加一条。最新的放最上面。

### 2026-12-06 — README 重写成学习文档

**为什么改**

原来的 README 1000 多行，开头就是数据源配置表、自动装配踩坑过程、和旧项目的对比这类实现细节，知识点被埋在 300 行之后。但这是个学习项目，没有真实业务，看文档的目的是**快速捡起知识点**，不是了解业务。

**新结构**

1. 开头一张「能学到什么」总表：32 个知识点分 3 组（Java 基础 / 微服务 / MyBatis-Plus），每行写清「代码在哪 + 怎么动手验证」
2. 按组展开每个知识点，只讲概念、坑、怎么验证
3. 「还没做的」从 5 行笼统列表扩成两张表，按「要不要装新中间件」分组，共 17 个待补点
4. 「常用信息速查」：地址、接口一览、怎么运行、配置文件
5. 变更记录原样保留

**砍掉的内容**

- 数据源配置项对照表（9 行）、`DataSourceConfig` 为什么是自动配置类的三段踩坑推演
- 与旧项目 ledger-open-api 的对比表
- Nacos 部署细节（Derby、端口 9848/9849、误触建管理员的坑）
- 各服务的详细接口说明表（压缩成速查表里的一张）
- Map 传参的完整对照表（压成一节 8 行）

这些内容在 git 历史里都能找回来（`git show 28fb658:README.md`）。

**新增**

- 「还没做的」清单：盘点依赖和代码后列出的 17 个项目里完全没有的常用点。其中 `spring-boot-starter-actuator` 已引入但没用，Nacos 配置中心不用装新东西就能做
- 「IDEA 里 Port already in use」的处理方法

**订正**

- `@EnableAsync` / `@EnableScheduling` 实际写在 `AsyncConfig` 类上，原文写的是「启动类上要有」
- 依赖注入表的表头重复写了「写法」

**验证**

- 文档提到的 20 个代码文件路径逐个确认存在
- 表格里每张表各行竖线数一致（Markdown 渲染不会错位）
- 文档里的 5 个文档地址在运行中的服务上实测均 200
- demo 接口逐个调用，行为与文档描述一致：`/demo/scope` 计数 1 → 2 且 request 对象 id 每次不同、`/demo/users/abc` 返回 400、`/demo/error/business` 返回 4001、`/demo/error/boom` 返回 500、不带 token 返回 401、走网关不带 `/api` 前缀返回 404、注册传空用户名返回 400

### 2026-12-06 — 修复 Swagger 经网关打不开（8080 一直 404）

**现象**

`http://localhost:8080/swagger-ui.html`、`http://localhost:8080/v3/api-docs` 返回 404；直连 8081 / 8082 的文档是正常的。

**原因**

单体改微服务时，文档从网关自己身上搬到了各服务里，但网关只在鉴权白名单里写了 `/swagger-ui`、`/v3/api-docs`，**没有配对应的路由**。白名单只决定"要不要 token"，路由才决定"转到哪去"，放行了却没人处理，所以 404。

**新增**

- 网关 `application.yml`：`user-docs`、`order-docs` 两条路由，用 `RewritePath` 去掉 `/docs/<服务名>` 前缀
- 鉴权白名单 `pathPrefixes` 加 `/docs`

**修改**

- 网关白名单：删掉无用的 `/doc.html`（Knife4j 的路径，本项目没用）、`/webjars`（springdoc 2.x 不再用 webjars）
- `OpenApiConfig` 注释：文档地址从老的 `localhost:8080/swagger-ui.html` 改为现在的直连 / 经网关两种
- `README.md`：网关路由表、Swagger 一节、坑说明

**验证**（用新打的网关 jar 在 18080 端口单独起了一份，通过 Nacos 转发到 IDEA 里正在运行的 user / order；没动 8080。验证完已停掉）

- `/docs/user/swagger-ui/index.html` 200，`/docs/order/swagger-ui/index.html` 200
- `/docs/user/v3/api-docs` 200，含 `/auth/login`、`/demo/*`；`/docs/order/v3/api-docs` 200，含 `/order/*` —— 两份文档各归各
- 静态资源 `/docs/user/swagger-ui/swagger-ui-bundle.js`（1.5 MB）、`index.css` 均 200
- `/docs/nope/v3/api-docs` 404（没有这个服务的路由，符合预期）
- 文档里 `servers` 为 `http://192.168.1.8:8081`（下游服务视角），按它请求 `/demo/config` 返回 200
- **已知取舍**：经网关打开文档后「Try it out」直连服务端口、不走网关，需要登录的接口会 401。学习项目可接受，没有改下游配置
- **未做**：没有在浏览器里实际打开页面看渲染效果，只验证了页面 / JSON / 静态资源的 HTTP 状态和内容

**生效方式**

网关要**重启**才生效（yml 改动）。重启后访问 <http://localhost:8080/docs/user/swagger-ui/index.html>。

### 2026-12-06 — Mapper 增加 Map 传参 / Map 接结果的 SQL 示例

**新增**

- `OrderMapper.xml`：`selectByConditionMap`（条件装在 `Map<String, Object>` 里，含 `<foreach>` 展开集合）、`selectMapsByMap`（`resultType="map"`，每行结果是 Map，带可选 `LIMIT`）
- `OrderMapper`：上面两个 XML 对应的方法（`Map` 参数不加 `@Param`）
- `MybatisPlusConfig`：注册 `ConfigurationCustomizer` + `MybatisMapWrapperFactory`，让 `resultType="map"` 的 key 也做下划线转驼峰
- `OrderService` / `OrderServiceImpl`：`searchByMap`、`searchMaps`
- 订单新接口：`GET /order/search-map`、`GET /order/search-maps`
- `README.md`：MyBatis 一节补「Map 传参 vs 对象传参」对照表和踩坑说明，接口清单、快速验证同步更新

**修改**

- 无（只新增，没动原有方法）

**验证**

- `mvn -o -pl my-study-order -am -DskipTests compile` 成功，JDK 25
- 用项目真实依赖（MyBatis 3.5.19 + MyBatis-Plus 3.5.19 + jsqlparser 5.4）+ 真实 `OrderMapper.xml` 连 `test` 库跑了一遍 SQL 层（只读，不占端口，不影响 IDEA 里运行的服务；临时程序跑完已删）：
  - `selectByConditionMap`：传 `userId + statusList`、只传 `userId`、传空 Map 三种情况都正常返回，结果映射为 `Order` 对象
  - `selectMapsByMap`：`limit=2` 生效；`amount` 值类型是 `java.math.BigDecimal`
  - 驼峰开关对照：注册 `MybatisMapWrapperFactory` 时 key 为 `orderNo / productName / userId`，不注册时为 `order_no / product_name / user_id`
  - 回归：原有 `selectByCondition`（record 参数）仍正常
- **未做**：没有经过网关的 HTTP 端到端实测（8080 / 8082 被 IDEA 里运行的服务占用）。待重启 order 服务后在 IDEA 自测两个新接口

**踩坑记录**

1. `ConfigurationCustomizer` 不在 `spring-boot-autoconfigure` 里，MyBatis-Plus 3.5.19 自带一个同名的，包名 `com.baomidou.mybatisplus.autoconfigure`，引错包编译报"找不到符号"
2. 自定义方法不能叫 `selectByMap`，那是 `BaseMapper` 自带方法（等值查询），重名会覆盖自带行为
3. MyBatis-Plus 3.5.19 的分页插件要配 jsqlparser **5.x**，用 4.x 会在类加载时抛 `InstantiationError: net.sf.jsqlparser.statement.select.SelectItem`

### 2026-12-05 — 增加 Java / Spring 基础知识点示例

**新增**

- common：`web/LoggingFilter`（过滤器）、`aop/ServiceLogAspect`（AOP 切面，带密码脱敏），依赖 `spring-boot-starter-aop`
- user：`web/LoggingInterceptor`（拦截器）、`config/WebMvcConfig`（注册拦截器）、`config/AppProperties`（读配置）、`config/BeanLifecycleConfig`（Bean 生命周期 / 作用域）、`config/AsyncConfig`（线程池 / 异步 / 定时任务）
- user：`demo/DemoController`（8 个演示接口）、`demo/DemoListener`（事件监听 / 定时任务 / 异步方法）
- 网关：`/api/demo/**` 转发到 ms-user 并加入白名单（不需要登录）

**修改**

- `UserApplication` 加 `@ConfigurationPropertiesScan`
- user 的 yml 加 `app.*` 配置
- `README.md`：新增「知识点」一节（按请求路径排 12 个知识点）和演示接口表

**验证**（用新打的 user jar 在 18081 端口单独起了一份，没动 IDEA 里的服务；验证完已停掉）

- 四模块 `clean package` 成功；启动 0 个 ERROR
- 过滤器 → 拦截器 → Controller → 拦截器 → 过滤器，日志顺序与注释一致，拦截器能打出 `DemoController#order`，过滤器不能
- 三种读配置方式结果一致，列表和嵌套对象都绑定正确
- Bean 作用域：singleton 计数 1 → 2 → 3，request 对象 id 三次都不同
- 异步：不等待时立即返回；等待时耗时 2002ms；任务跑在 `ms-user-*` 线程，Controller 在 `http-nio-*`
- 定时任务跑在 `ms-user-sched-1`；`ApplicationReadyEvent` 在 `Started` 之后触发
- AOP：`login` 被环绕，日志为 `LoginRequest[password=******]`，全日志明文密码 0 次
- 全局异常：类型不对 400、业务异常 4001、未知异常 500（前端只见"系统繁忙"）
- **未做**：网关转发 `/api/demo/**` 没有实测（8080 被占用）。直连 18081 的 `/demo/**` 全部通过

**验证中抓到并修掉的 3 个问题**

1. `AppProperties`（record）加了 `@Component`，启动失败：Spring 把构造器参数当成要注入的 Bean。改为 `@ConfigurationPropertiesScan`
2. `RequestScopedBean` 用 public 字段暴露状态，注入的是代理，直接读字段拿到 null，调 `/demo/scope` 报 NPE。改为 getter
3. AOP 切面把登录请求的明文密码打进了日志。加了按 `password` 字段名脱敏


### 2026-12-05 — 网关配置键改为新前缀（消除启动 WARN）

**修改**

- `my-study-gateway/src/main/resources/application.yml`：`spring.cloud.gateway.*` 下的 `discovery.locator`、`routes`、`globalcors` 全部挪到 `spring.cloud.gateway.server.webflux.*`

**验证**

- `mvn -DskipTests -pl my-study-gateway -am clean package` 成功，JDK 25
- 从打好的 jar 里读三个配置类的 `@ConfigurationProperties` 注解，前缀分别是 `spring.cloud.gateway.server.webflux`（`GatewayProperties`）、`...server.webflux.discovery.locator`（`DiscoveryLocatorProperties`）、`...server.webflux.globalcors`（`GlobalCorsProperties`），与 yml 一致
- 用 Spring Boot 的 `YamlPropertySourceLoader` 解析新 yml：14 个网关配置键全部是新前缀，旧前缀键 0 个
- **未做**：没有重新启动网关看 WARN 是否消失（8080 被 IDEA 里运行的服务占用）。待用户重启网关后确认

**说明**

- Spring Cloud Gateway 2025.0.x 起配置键改名（artifact 版本 4.3.5）。旧键会被自动映射到新键，所以之前网关功能一直正常，那段日志只是 WARN 不是报错
- `gateway.whitelist.*` 是本项目自定义的配置，不是 Spring Cloud Gateway 的，前缀不变


### 2026-12-05 — Mapper 手写 SQL 示例（XML / 注解 / 分页插件）+ 学习表迁到 test 库

**新增**

- `my-study-order/src/main/resources/mapper/OrderMapper.xml`：`resultMap`、`<sql>` 片段、`<where>`+`<if>` 动态条件、`<foreach>`、`GROUP BY` 聚合、带前置条件的 `UPDATE`
- `OrderMapper`：注解写法 `countByUserAndStatus`，以及对应 XML 的 5 个方法
- `model/query/OrderQuery`（查询条件 record）、`model/vo/PageResult`（分页结果）、`model/vo/UserOrderStat`（统计结果）
- `config/MybatisPlusConfig`：注册 `PaginationInnerInterceptor`
- `UserService.listByIds` / `UserController GET /user/batch`：批量查用户，给 order 避免 N+1
- `UserClient.listByIds`：order 侧的 Feign 声明
- 订单新接口：`GET /order/search`、`GET /order/page`、`GET /order/stats`、`POST /order/{orderNo}/pay`
- 依赖：`mybatis-plus-jsqlparser`（分页插件 3.5.9 起需要单独引）

**修改**

- user / order 的 yml：`MYSQL_DATABASE` 默认值改为 `test`；order 加 `mybatis-plus.mapper-locations`
- `OrderService` / `OrderServiceImpl`：新增 `search` / `page` / `statsByUser` / `pay`，批量取用户名抽成 `loadUsernames`
- `sql/ms_tables.sql`：改为自带 `CREATE DATABASE IF NOT EXISTS test` + `USE test`
- `README.md`：项目结构、MyBatis 三种写法对照、order / user 接口清单、数据库一节改为 `test` 库

**验证**

- `mvn -DskipTests clean package` 四模块 SUCCESS，JDK 25；胖 jar 内确认含 `mapper/OrderMapper.xml` 和 `mybatis-plus-jsqlparser-3.5.19.jar`
- **用项目真实依赖（MyBatis 3.5.19）+ 真实 `OrderMapper.xml` 连 `test` 库跑了一遍 SQL 层**（不占端口，不影响 IDEA 里运行的服务）：
  - `selectByCondition`：不传条件时只生成 `WHERE deleted = 0`；传 userId / status / productName / minAmount 时 4 个条件全部拼上，无多余 `AND`
  - `selectUserOrderStats`：正确映射为 `UserOrderStat[userId=1, totalCount=1, totalAmount=1.00, paidAmount=0.00, ...]`
  - `selectPageByCondition`：分页插件生效，`total / pages / current / size` 均正确填充
  - `selectByOrderNos`（`<foreach>`）：按订单号批量查出 1 条
  - `updateStatusByOrderNo` 归属校验（事务内执行后回滚，未留任何改动）：别人（userId=999）支付 → 0 行；本人支付待支付订单 → 1 行；重复支付 → 0 行；回滚后 `status` 仍为 0
- **验证过程中抓到并修掉 3 个编译发现不了的运行时 bug**：
  1. record 做 `resultType` 时列数（5）≠ 组件数（6），`/order/stats` 必报 `Constructor auto-mapping failed` → SQL 补 `NULL AS username`
  2. 分页方法有两个参数，XML 里 `#{userId}` 找不到参数，`/order/page` 必报 `Parameter 'userId' not found` → Mapper 加 `@Param("query")`，XML 用 `query.userId`
  3. `pay` 没校验订单归属，知道 orderNo 就能支付别人的订单 → `UPDATE` 的 `WHERE` 加 `user_id = ?`
- **未做**：没有经过网关的 HTTP 端到端实测（8081 / 8082 被 IDEA 里运行的服务占用，未另起进程）。待用户在 IDEA 重启三个服务后自测

**说明**

- 学习表从 `ledger` 库迁到了 `test` 库（用户要求：不放 `ledger`）。`ledger.ms_user` / `ledger.ms_order` 两张旧表**尚未删除**，等用户确认后再删
- 所有 order 的 SQL 只碰 `ms_order` 一张表，不 JOIN `ms_user`；用户名一律 Feign 批量查 + 降级为 null

### 2026-12-05 — 改成微服务架构（多模块 + Nacos + 网关 + Feign）

**新增**

- 多模块结构：`my-study-common`、`my-study-user`、`my-study-order`、`my-study-gateway`（原 `src/` 用 `git mv` 搬迁，历史保留）
- 公共模块自动装配：`CommonAutoConfiguration` + `AutoConfiguration.imports`
- JWT：`JwtConfig` / `JwtProperties` / `JwtUtil`（common）
- 用户服务：`User` 实体、`UserMapper`、`AuthController`（注册 / 登录）、`UserController`
- 订单服务：`Order` 实体、`OrderMapper`、`OrderController`、`UserClient`（Feign）、`FeignTokenRelayInterceptor`、`fetchUsernameSafely` 降级
- 网关：`AuthGlobalFilter`、`WhitelistProperties`、路由与跨域配置
- `sql/ms_tables.sql`：`ms_user` / `ms_order` 建表语句 + 测试账号
- `deploy/nacos/docker-compose.yml`：Nacos 部署文件副本

**修改**

- Spring Boot 4.2.0 → 3.5.16（4.2.0 没有配套的 Spring Cloud）
- `DataSourceConfig` 改为自动配置类，`@AutoConfigureBefore` MyBatis-Plus（原因见「数据源配置」）
- `GlobalExceptionHandler` 新增 `MissingRequestHeaderException` 处理：缺 `X-User-Id` 返回 401，原来落进兜底返回 500
- user / order 的 yml 加 `spring.autoconfigure.exclude` 排除 `DataSourceAutoConfiguration`
- user / order 启动类加 `@MapperScan`
- order 的 pom 补 `spring-cloud-starter-loadbalancer`（漏了会报 `No Feign Client for loadBalancing defined`）

**删除**

- `src/test/java/.../MyStudyApplicationTests.java`（针对原单体启动类的测试，随 `src/` 一起移除）

**验证**

- `mvn -DskipTests clean package` 四模块 SUCCESS，JDK 25
- 建表后经 MySQL 独立核对，`admin` / `123456` 的 BCrypt 哈希校验通过
- 本地三个服务启动成功，以下接口全部实测通过：
  - 登录（正确 / 错误密码）、查用户（存在 / 不存在）
  - 下单、我的订单、订单详情：返回的 `username` 来自 Feign 调 user（日志可见 `GET /user/1 200 (27ms)`），中文商品名正常
  - 参数校验（`amount=0` → `金额必须大于 0`）
  - 降级：停掉 user 后查订单 / 下单照常成功，`username` 为 null，日志 `调用 ms-user 失败，降级为不显示用户名`
  - 网关：白名单放行、无 token → 401、伪造 token → 401、带 token → 200、未匹配路由 → 404、`OPTIONS` 预检返回 CORS 头
  - 网关安全：客户端伪造 `X-User-Id: 999` 下单，订单 `userId` 仍是 token 里的 1
  - 直连 order 不带 `X-User-Id` → 401
- Nacos 容器启动成功（`Nacos started successfully in stand alone mode`），8848 / 9848 / 9849 / 8080 均监听
- **真实 Nacos 链路端到端验证**（不带任何绕过参数，三个服务正常注册）：
  - Nacos `dev` 命名空间里注册了 `ms-user` / `ms-order` / `ms-gateway`，实例全部 `healthy: true`
  - 经网关登录 → 查用户 → 下单 → 我的订单全部 200，无 token → 401
  - order 的 Feign 日志为 `---> GET http://ms-user/user/1`，地址是**服务名而不是 IP**，证明走的是 Nacos 服务发现
  - 三个服务日志 0 个 ERROR

**说明**

- Nacos 上建了 `dev` 命名空间（原本只有 `public`）。三个服务 yml 的 `NACOS_PASSWORD` 默认值改为实际的 `nacos` 用户密码，IDEA 里直接运行即可
- 部署 Nacos 时误触过一次管理员初始化接口（见「Nacos 注册中心」一节的坑），最终创建出来的管理员账号名是 `nacos`
- 上面「本地三个服务启动成功」那一组接口验证早于 Nacos 账号就绪，是用「关闭注册 + 静态地址」做的；最后一组才是真实链路

**已知取舍**

- `writeTimeout` 未映射到连接池（MySQL 驱动没有独立的写超时参数）
- 数据库密码和 Nacos 密码目前明文写在 `application.yml`，推远端前建议改成环境变量注入
- 网关跨域 `allowedOriginPatterns: "*"` + `allowCredentials: true`，学习用；生产应改成具体域名
- 订单号是时间戳 + 4 位随机数，高并发会重复；生产用雪花算法或独立发号服务
- 服务直接用 Nacos 的管理员账号注册，学习用；生产应给服务建权限受限的独立账号

### 2026-12-05 — 文档补充编译打包说明

**修改**

- `README.md`：新增「怎么编译和打包」一节（编译方式、打 jar 包、产物说明、注意事项）

**验证**

- `mvn -DskipTests clean package` 成功，生成 `target/my-study-0.0.1-SNAPSHOT.jar`（约 28 MB）
- `java -jar` 直接启动该 jar（`--server.port=18080`）：接口、Swagger 均返回 200，数据库连接成功，日志 0 个 ERROR

**说明**

- 本次没有改代码，项目本身就支持打 jar（`spring-boot-maven-plugin` 已在 `pom.xml` 中）

### 2026-12-05 — 启动日志打印服务 / Swagger 地址

**新增**

- `config/StartupInfoLogger.java`：监听 `WebServerInitializedEvent`，启动完成后打印服务地址、Swagger UI、OpenAPI JSON 三个地址

**说明**

- 端口取服务实际监听的端口，文档路径取 `springdoc.api-docs.path` / `springdoc.swagger-ui.path`，改端口或改路径后日志自动跟着变
- 打印时机在 `Started xxxApplication` 那行之前

**验证**

- 用 `--server.port=18080` 启动，日志打印的地址为 18080，两个文档地址请求均返回 200，日志 0 个 ERROR

### 2026-12-05 — 搭建基础骨架（Web + MySQL + Swagger）

**新增**

- 依赖：`spring-boot-starter-webmvc`、`spring-boot-starter-validation`、`spring-boot-starter-jdbc`、`mysql-connector-j`、`springdoc-openapi-starter-webmvc-ui 3.2.1`
- `application.yml`：数据库配置 `mysql.master.*`、端口、springdoc 配置
- `config/MysqlProperties.java`、`config/DataSourceConfig.java`：HikariCP 数据源
- `config/OpenApiConfig.java`：Swagger 文档信息
- `common/Result.java`、`BusinessException.java`、`GlobalExceptionHandler.java`：统一返回 + 全局异常
- `controller/TestController.java`：4 个测试接口
- `README.md`

**删除**

- `src/main/resources/application.properties`（只有一行 `spring.application.name`，已并入 `application.yml`）

**验证**

- 实际启动，11 个请求（4 个接口 + 异常分支 + Swagger）全部通过，日志 0 个 ERROR
- 数据库真实连通 `10.244.0.1:3306/ledger`
- `mvn test` 通过

**已知取舍**

- `writeTimeout` 未映射到连接池（MySQL 驱动没有独立的写超时参数）
- 数据库密码目前明文写在 `application.yml`，推远端前建议改成环境变量注入
