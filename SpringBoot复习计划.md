# Spring Boot 定向复习计划（基于 my-study）

> 目标：跳过 Java 基础语法，用 7 天、每天 90–120 分钟，把项目里的 **Spring Boot 常用规则、数据库查询逻辑、配置项** 串成一套能脱稿讲清楚的知识体系。
>
> 项目基线：Spring Boot 3.5.16 / Spring Cloud 2025.0.3 / Spring Cloud Alibaba 2025.0.0.0 / MyBatis-Plus 3.5.19 / JDK 25 / Maven 多模块。
>
> 复习资料以 [README.md](README.md) 为主线，代码为证据。**不重抄 README**，而是给出「读哪节 → 看哪个文件 → 动手验证 → 自测」的路线。

---

## 0. 范围与跳过项

**本次复习的三条主线**

| 主线 | 对应 README | 对应代码 |
|---|---|---|
| Spring Boot 常用规则 | 第 1–12 节 + 「常见注解速查」第 1–6、9 组 | 启动类、`common`、`user/config`、`user/web`、`common/web` |
| 数据库查询逻辑 | 第 22–32 节 | `OrderMapper.xml`、`OrderMapper.java`、`MybatisPlusConfig`、两个 ServiceImpl |
| 配置项 | 第 4 节 + 「配置文件」+ 三份 `application.yml` | `my-study-{user,order,gateway}/src/main/resources/application.yml` |

**明确跳过**

- Java 基础语法、集合、Lambda 写法本身。
- README 第 33 节 Stream 专题：只在读 `OrderServiceImpl` 时顺带看懂 `.stream().map(...).toList()`，不单独复习。
- Nacos 部署细节、Docker、CI/CD。
- 微服务只复习与「查询逻辑 + 配置项」相关的部分（Feign 调用、降级、N+1、网关路由），不深挖注册中心原理。

**时间弹性**：7 天是默认节奏。时间紧可合并 Day 1+2、Day 4+5，压成 4 天；想扎实可把每天拆成两个半天，拉长到 10 天。

---

## 1. 资料地图

### 1.1 模块与职责

| 模块 | 端口 | 复习时看什么 |
|---|---|---|
| `my-study-common` | — | 自动装配、统一返回、全局异常、JWT、数据源、Filter、AOP |
| `my-study-user` | 8081 | Spring Boot 基础演示、配置绑定、DI、AOP、事务、BaseMapper |
| `my-study-order` | 8082 | 全部 SQL 写法、分页、聚合、Map 传参、Feign、降级 |
| `my-study-gateway` | 8080 | 路由、鉴权、白名单、跨域、Nacos 配置 |

### 1.2 必须精读的文件

**Spring Boot 规则**

- `my-study-user/src/main/java/com/ledger/mystudy/user/UserApplication.java`
- `my-study-common/src/main/java/com/ledger/mystudy/common/CommonAutoConfiguration.java`
- `my-study-common/src/main/java/com/ledger/mystudy/common/DataSourceConfig.java`
- `my-study-common/src/main/java/com/ledger/mystudy/common/GlobalExceptionHandler.java`、`Result.java`
- `my-study-common/src/main/java/com/ledger/mystudy/common/web/LoggingFilter.java`
- `my-study-common/src/main/java/com/ledger/mystudy/common/aop/ServiceLogAspect.java`
- `my-study-user/src/main/java/com/ledger/mystudy/user/web/LoggingInterceptor.java`、`config/WebMvcConfig.java`
- `my-study-user/src/main/java/com/ledger/mystudy/user/config/DiConfig.java`、`BeanLifecycleConfig.java`、`AsyncConfig.java`
- `my-study-user/src/main/java/com/ledger/mystudy/user/config/AppProperties.java`
- `my-study-user/src/main/java/com/ledger/mystudy/user/service/impl/UserServiceImpl.java`
- `my-study-order/src/main/java/com/ledger/mystudy/order/service/impl/OrderServiceImpl.java`

**数据库查询**

- `my-study-order/src/main/resources/mapper/OrderMapper.xml`（**核心，逐行注释**）
- `my-study-order/src/main/java/com/ledger/mystudy/order/mapper/OrderMapper.java`
- `my-study-order/src/main/java/com/ledger/mystudy/order/config/MybatisPlusConfig.java`
- `my-study-order/src/main/java/com/ledger/mystudy/order/model/entity/Order.java`
- `my-study-user/src/main/java/com/ledger/mystudy/user/model/entity/User.java`
- `my-study-order/src/main/java/com/ledger/mystudy/order/model/query/OrderQuery.java`
- `my-study-order/src/main/java/com/ledger/mystudy/order/model/vo/UserOrderStat.java`、`PageResult.java`
- `sql/ms_tables.sql`

**配置**

- 三份 `application.yml`：`my-study-user`、`my-study-order`、`my-study-gateway`
- 根 `pom.xml`（版本配套关系）
- `my-study-common/src/main/java/com/ledger/mystudy/common/MysqlProperties.java`、`JwtProperties.java`
- `my-study-gateway/src/main/java/com/ledger/mystudy/gateway/filter/WhitelistProperties.java`

---

## 2. 七天总览

| 天 | 主题 | 时长 | 核心产出 |
|---|---|---|---|
| Day 1 | 启动类、自动配置、分层与依赖注入 | 90 min | 画一张「启动类注解 + 模块依赖」图 |
| Day 2 | Web 层规则：Filter/Interceptor/AOP/异常/校验/事务 | 120 min | 默写一个请求的完整链路和日志顺序 |
| Day 3 | 配置体系：yml、绑定、环境变量、服务差异 | 90 min | 凭记忆填出三份 yml 的配置项表 |
| Day 4 | 数据访问入口：三种写法、参数绑定、逻辑删除 | 120 min | 一张「需求 → 写法」决策表 |
| Day 5 | SQL 进阶：动态 SQL、分页、聚合、Map、条件更新 | 120 min | 给 `OrderMapper.xml` 每个标签写一句用途 |
| Day 6 | 跨服务查询与网关配置：N+1、降级、路由、鉴权 | 90 min | 画一张「请求 + 数据」双链路时序图 |
| Day 7 | 闭卷自测 + 动手验收 + 错题回顾 | 90 min | 自测卷 ≥ 80 分，5 个实操全通过 |

每天固定动作：

1. 先读当天对应的 README 小节，**不逐字背**，只提炼「规则 + 坑」。
2. 打开列出的源码，把注释当第二份教材读。
3. 启动服务，按「动手验证」逐条调接口，观察日志和返回。
4. 合上资料，用 3–5 句话复述当天规则，写进自己的笔记。
5. 做当天自测题，答不出的标红，第二天开头先回顾。

---

## 3. 每日详细安排

### Day 1 — 启动类、自动配置、分层与依赖注入

**读**：README 第 1、10、12 节；「常见注解速查」第 1–3、9 组。

**看**：三个 `XxxApplication`、`CommonAutoConfiguration`、`DataSourceConfig`、`DiConfig`、`DemoController`、根 `pom.xml`。

**必须掌握的规则**

- `@SpringBootApplication` = `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`，默认只扫**启动类所在包及子包**。
- `common` 模块不靠启动类扫描，而是通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 自动装配。
- 启动类上的四类「扫描/开关」注解各自解决什么：
  - `@MapperScan`：Mapper 是纯接口，不扫描就没有 Bean。
  - `@ConfigurationPropertiesScan`：record 配置类不走组件扫描，必须靠它注册。
  - `@EnableFeignClients`：扫描 `@FeignClient` 接口。
  - `@EnableDiscoveryClient`：可省略，写出来是为了显式。
- 自动配置的条件：`@ConditionalOnProperty`、`@ConditionalOnWebApplication`、`@AutoConfigureBefore`。
- 自定义 `DataSourceConfig` 为什么必须排在 MyBatis-Plus 自动配置之前；为什么业务服务要排除 `DataSourceAutoConfiguration`。
- 分层约定：`controller → service → mapper`；`entity / dto / vo / query` 各放什么，为什么不直接把 entity 返回前端。
- 依赖注入优先级：构造器注入 > 字段注入；`@Primary` 定默认、`@Qualifier` 按名指定；`@Lazy` 要写两处；prototype 字段只注入一次。

**动手验证**

```bash
# 启动 user 服务后观察启动日志
# 应看到 [DataSource] 初始化连接池 ... maxPool=100
curl http://localhost:8081/api/demo/di
curl http://localhost:8081/api/demo/config
```

**自测**

1. 为什么 `common` 里的 `Result` / `GlobalExceptionHandler` 不用在 user 启动类写 `@ComponentScan` 也能生效？
2. 不写 `@MapperScan` 会发生什么？报错关键词是什么？
3. record 写法的配置类为什么不能加 `@Component`？
4. `@Component` 和 `@Bean` 的区别，各写在什么位置？
5. 为什么 user / order 的 yml 要 `exclude: DataSourceAutoConfiguration`？

**完成标准**：能画出「启动类 → common 自动装配 → user 业务 Bean」的依赖关系，并解释每个注解去掉后的后果。

---

### Day 2 — Web 层规则：Filter / Interceptor / AOP / 异常 / 校验 / 事务

**读**：README 第 1–3、8–11 节。

**看**：`LoggingFilter`、`LoggingInterceptor`、`WebMvcConfig`、`ServiceLogAspect`、`GlobalExceptionHandler`、`Result`、`TestController`、`DemoController`、`UserServiceImpl.register`、`OrderServiceImpl.create`。

**必须掌握的规则**

- 请求链路：Filter → DispatcherServlet → Interceptor.preHandle → 参数解析/校验 → Controller → AOP → Service → Mapper。
- Filter 属于 Servlet 规范，加 `@Component` 即生效；Interceptor 属于 Spring MVC，**必须在 `WebMvcConfigurer.addInterceptors` 注册**。
- 用 `WebMvcConfigurer`，不要用 `WebMvcConfigurationSupport`，否则默认配置被整体接管。
- AOP 术语：切点、通知、切面、连接点；`@Around` 固定写法；代理导致「同类自调用」失效。
- `@Transactional`：默认只对 `RuntimeException` 回滚；失效场景 = 自调用、非 public、异常被吞。
- 统一返回 `Result{code,msg,data}`；除 401 外 HTTP 状态码统一 200，成功失败看 `code`。
- 业务异常消息可给前端；未知异常只返回「系统繁忙」，堆栈只进日志。
- `@Valid` + `@NotBlank/@NotNull/@Size/@Pattern/@DecimalMin`；校验失败抛 `MethodArgumentNotValidException`。
- 参数类型转换失败抛 `MethodArgumentTypeMismatchException`，同样由全局异常处理器接住。

**动手验证**

```bash
# 观察 Filter/Interceptor 日志顺序
curl http://localhost:8081/api/demo/order

# 观察 AOP 日志（密码脱敏为 ******）
curl -X POST http://localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}'

# 业务异常 vs 未知异常
curl http://localhost:8081/api/demo/error/business
curl http://localhost:8081/api/demo/error/boom

# 参数校验失败
curl -X POST http://localhost:8081/api/auth/register \
  -H 'Content-Type: application/json' -d '{"username":"","password":"123456"}'

# 类型转换失败
curl http://localhost:8081/api/demo/users/abc
```

**自测**

1. Filter 和 Interceptor 的三点区别是什么？拦截器忘了注册会怎样？
2. 为什么同类内 `this.a()` 调用带 `@Transactional` 的 `b()` 不生效？
3. 哪些异常默认不回滚？怎么改成全部回滚？
4. 为什么 401 用真实 HTTP 状态码，其他异常却返回 200？
5. AOP 切面里为什么要把密码脱敏？不脱敏的风险是什么？

**完成标准**：能默写请求链路和一段典型日志，并能解释每个环节「如果去掉会怎样」。

---

### Day 3 — 配置体系：yml、绑定、环境变量、服务差异

**读**：README 第 4 节 + 「配置文件」；「常见注解速查」第 3 组。

**看**：三份 `application.yml`、`AppProperties`、`MysqlProperties`、`JwtProperties`、`DataSourceConfig`、`WhitelistProperties`。

**必须掌握的规则**

- 三种读取方式：`@Value`（单值）、`@ConfigurationProperties`（一组，推荐）、`Environment`（编程式，少用）。
- record 绑定：`@ConfigurationProperties(prefix=...)` + `@DefaultValue`，类上**不加** `@Component`，启动类加 `@ConfigurationPropertiesScan`。
- `${ENV:默认值}`：环境变量优先，没有就用冒号后的默认值。
- 每个服务的配置边界：
  - user：`mysql.master.*`、`jwt.*`、`mybatis-plus.*`、`app.*`、`springdoc.*`。
  - order：`mysql.master.*`、`mybatis-plus.*`、`openfeign.client.config.*`，**故意不配 `jwt.secret`**。
  - gateway：`spring.cloud.gateway.server.webflux.routes`、`globalcors`、`gateway.whitelist.*`、`jwt.*`。
- `jwt.secret` 必须 user 和 gateway 完全一致，且至少 32 字节，否则网关验不过 user 签发的 token。
- Spring Cloud Gateway 2025.0.x 起配置前缀改为 `spring.cloud.gateway.server.webflux.*`，旧键会 WARN 并自动映射。
- 配置覆盖优先级（从高到低）：命令行参数 > 环境变量 > `application.yml` 默认值。例：`--server.port=18081`。

**动手验证**

```bash
# 三种方式读到的结果应一致
curl http://localhost:8081/api/demo/config

# 用命令行覆盖端口，启动一个临时实例（验证优先级）
java -jar my-study-user/target/my-study-user-0.0.1-SNAPSHOT.jar --server.port=18081

# 关闭 SQL 日志：把 log-impl 改成 NoLoggingImpl，重启后调订单接口，控制台不再打印 SQL
```

**自测**

1. `app.page-size` 用三种方式分别怎么写？
2. 为什么 order 服务不需要 `jwt.secret`？它怎么知道当前用户是谁？
3. 只改 user 的 `JWT_SECRET`、不改 gateway，会发生什么？
4. `mysql.master.address` 可以用哪个环境变量覆盖？
5. 网关路由为什么是 `spring.cloud.gateway.server.webflux.routes` 而不是旧前缀？

**完成标准**：合上 yml，能按服务列出「它有哪些配置组、每组干什么、缺了会怎样」。

---

### Day 4 — 数据访问入口：三种写法、参数绑定、逻辑删除

**读**：README 第 22、29、30、32 节。

**看**：`UserMapper`、`UserServiceImpl`、`OrderMapper.java`、`Order` / `User` 实体、`MybatisPlusConfig`、两份 yml 的 `mybatis-plus` 段。

**必须掌握的规则**

- 三种写法及选择：
  - `BaseMapper` + `LambdaQueryWrapper`：单表 CRUD、简单条件，优先用。
  - 注解 `@Select`：SQL 很短、无动态逻辑。
  - XML：动态条件、`<foreach>`、聚合、复杂结果映射。
- `@MapperScan` 扫包 + `@Mapper` 标记；Mapper 不用写实现类，MP 用动态代理生成。
- 参数绑定三条硬规则：
  1. 只有一个对象参数：XML 直接写 `#{userId}`，不加 `@Param`。
  2. 多个参数：必须给查询对象加 `@Param("query")`，XML 写 `#{query.userId}`。
  3. 只有一个 Map 参数：**不要加 `@Param`**，否则 XML 必须写 `#{query.xxx}`。
- 逻辑删除：实体字段 `@TableLogic` + yml `logic-delete-field: deleted`；`deleteById` 实际执行 `UPDATE ... SET deleted = 1`；查询自动加 `AND deleted = 0`。
- `#{ }` 是预编译占位符（防注入）；`${ }` 是字符串拼接，只能用于列名/表名。
- `<foreach>` 空集合会拼出 `IN ()` 语法错误，调用方必须先判空。

**动手验证**

```bash
# 登录拿 token
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

# 直连 order 服务时需要 X-User-Id（正常应走网关）
curl http://localhost:8082/order/my -H "X-User-Id: 1"
curl -X POST http://localhost:8082/order -H "X-User-Id: 1" \
  -H 'Content-Type: application/json' -d '{"productName":"复习测试","amount":9.9}'
```

观察控制台：`insert`、`selectList` 的真实 SQL；`deleted = 0` 是否自动出现。

**自测**

1. 单表按 id 查询、按用户名等值查询、批量 `IN` 查询，分别用哪种写法？
2. 为什么 `@Param` 有时加有时不加？判断依据是什么？
3. `deleteById` 真正执行的 SQL 是什么？查询时 `deleted` 条件从哪来？
4. 空集合传给 `IN` 会发生什么？在 Service 层怎么防？
5. `#{}` 和 `${}` 的本质区别，各自唯一允许的使用场景？

**完成标准**：给出一个查询需求，能在 10 秒内选出写法并写出 Mapper 方法签名。

---

### Day 5 — SQL 进阶：动态 SQL、分页、聚合、Map、条件更新

**读**：README 第 23–29、31 节。

**看**：完整 `OrderMapper.xml`、`OrderMapper.java`、`MybatisPlusConfig`、`OrderServiceImpl.search/page/statsByUser/pay/searchByMap/searchMaps`、`OrderQuery`、`UserOrderStat`、`PageResult`。

**必须掌握的规则**

- `<where>` + `<if>`：没条件不留 `WHERE`，有条件自动去开头多余 `AND`。
- `<sql>` + `<include>`：复用列清单和条件片段；`conditionWhere` 与 `conditionWhereForPage` 为什么要两份。
- 分页：Mapper 第一个参数传 `IPage`；`PaginationInnerInterceptor` 自动生成 `COUNT` + `LIMIT`；MyBatis-Plus 3.5.9+ 必须单独引 `mybatis-plus-jsqlparser`。
- `<foreach>`：拼 `IN (?, ?, ?)`，`collection` = `@Param` 名，`item` = 循环变量。
- 聚合：`GROUP BY` + `COUNT/SUM/MAX`；结果用专门的 record 接，列别名 = 组件名。
- record 做 `resultType` 的坑：无 setter，走构造器自动映射，要求**结果列数 = 组件数**，缺列用 `NULL AS xxx` 补齐。
- Map 传参：key 当属性名；条件固定用对象，动态累加用 Map；未传的条件不要 `put`。
- Map 接结果：`resultType="map"`，默认 key 是数据库原样列名；注册 `MybatisMapWrapperFactory` 才转驼峰；取值要自己保证类型（`decimal → BigDecimal`）。
- 带条件 UPDATE：`WHERE order_no + user_id + status + deleted`；用受影响行数判断成功；不「先查再改」，避免两条语句之间的竞态。
- `#{}` vs `${}` 再强调一次。

**动手验证**

```bash
# 动态条件：只传 status，观察 SQL 只拼了一个 AND
curl "http://localhost:8082/order/search?status=0" -H "X-User-Id: 1"

# 分页：观察 COUNT 和 LIMIT
curl "http://localhost:8082/order/page?current=1&size=2" -H "X-User-Id: 1"

# 聚合：观察 GROUP BY 结果映射
curl "http://localhost:8082/order/stats" -H "X-User-Id: 1"

# 条件更新：同一个订单支付两次，第二次 4006（把 {orderNo} 换成真实订单号）
curl -X POST "http://localhost:8082/order/{orderNo}/pay" -H "X-User-Id: 1"

# Map 传参 / Map 接结果
curl "http://localhost:8082/order/search-map?statusList=0,1" -H "X-User-Id: 1"
curl "http://localhost:8082/order/search-maps?limit=2" -H "X-User-Id: 1"
```

**自测**

1. `<where>` 自动处理了哪两件事？
2. 为什么分页方法的 XML 必须写 `#{query.userId}`，而列表方法可以写 `#{userId}`？
3. record 做 `resultType` 时列数不匹配会报什么错？为什么用 `NULL AS username`？
4. `resultType="map"` 时 key 为什么是 `order_no` 而不是 `orderNo`？怎么改？
5. 为什么支付用一条带条件的 UPDATE，而不是先 `select` 再比较 `userId`？
6. `#{}` 和 `${}` 各自的一个真实使用场景。

**完成标准**：能对着 `OrderMapper.xml` 的每个标签解释「解决什么问题、写错会怎样」。

---

### Day 6 — 跨服务查询与网关配置：N+1、降级、路由、鉴权

**读**：README 第 13–21 节（重点 17–19、14–16）。

**看**：`UserClient`、`FeignTokenRelayInterceptor`、`OrderServiceImpl.fetchUsernameSafely/loadUsernames/loadUsernamesByIds`、网关 `application.yml`、`AuthGlobalFilter`、`WhitelistProperties`、`JwtUtil`、`sql/ms_tables.sql`。

**必须掌握的规则**

- 数据库随服务拆分：order 只碰 `ms_order`，不 JOIN `ms_user`；只存 `user_id`，用户名通过 Feign 查。
- N+1 问题：逐条调用 → 收集去重 `userId` → 一次批量调用；`loadUsernames` 用 `distinct` 去重。
- 降级：user 服务不可用时记 warn、`username` 返回 null、订单照常返回，避免级联故障。
- Feign：`@FeignClient(name = "ms-user")` 走 Nacos 服务名；`connectTimeout=2000`、`readTimeout=3000`；日志级别 `basic`。
- 网关：`routes` 三要素 `id / uri / predicates`；`lb://` 负载均衡；`StripPrefix=1` 去掉 `/api`；`RewritePath` 处理文档路径。
- 白名单 ≠ 路由：白名单只决定「要不要 token」，路由才决定「转到哪」；两者都要配。
- 鉴权：白名单放行、`OPTIONS` 放行、无/伪 token 401、验签后先 `remove` 再 `set` `X-User-Id`。
- CORS：`globalcors` 在网关统一处理；预检 `OPTIONS` 不带 `Authorization`，不能拦。
- Nacos：`spring.application.name` 是服务名；`namespace` 不一致会互相找不到，且不报错。

**动手验证**

```bash
# 停掉 user 服务，再查订单：订单仍返回，username 为 null
curl http://localhost:8082/order/my -H "X-User-Id: 1"

# 不带 token 走网关：401
curl http://localhost:8080/api/order/my

# 不带 /api 前缀：404
curl http://localhost:8080/order/my

# OPTIONS 预检：应返回 CORS 头而不是 401
curl -i -X OPTIONS http://localhost:8080/api/order/my \
  -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: GET"
```

**自测**

1. 为什么订单表不冗余用户名、也不 JOIN 用户表？
2. N+1 是什么？本项目怎么把 100 次调用降到 1 次？
3. 降级和「吞异常」的区别是什么？为什么这里可以降级？
4. 网关白名单和路由各管什么？只配白名单会发生什么？
5. 为什么转发前必须先删除客户端传来的 `X-User-Id`？
6. `lb://ms-user` 和写死 `http://127.0.0.1:8081` 的区别？

**完成标准**：能画两条链路：① HTTP 请求经网关到订单服务；② 订单服务经 Feign 到用户服务查用户名。

---

### Day 7 — 闭卷自测 + 动手验收

**安排**

- 30 min：闭卷做第 6 节自测卷。
- 40 min：完成第 7 节实操清单，记录实际返回和日志。
- 20 min：回看错题，回到对应文件补一遍，写 3 条「今天才真正理解的点」。

**通过标准**

- 自测卷 ≥ 80 分（20 题，每题 5 分）。
- 实操清单 10 项全通过。
- 能不看资料讲清：一个请求的链路、一条动态 SQL 的拼接、一份 yml 的配置归属。

---

## 4. Spring Boot 常用规则速查

| 规则 | 正确做法 | 项目证据 | 常见错误 |
|---|---|---|---|
| 组件扫描 | 启动类只扫本包；公共模块用 `AutoConfiguration.imports` | `CommonAutoConfiguration` | 在启动类手写一长串 `@ComponentScan`，服务多了漏写 |
| Mapper 注册 | 启动类 `@MapperScan("...mapper")` | `UserApplication` / `OrderApplication` | 只加 `@Mapper` 没扫描，启动报找不到 Bean |
| 配置类 | 普通 class 可 `@Component`；record 只能 `@ConfigurationPropertiesScan` | `AppProperties` | record 加 `@Component`，启动把构造器参数当依赖 |
| 数据源 | 自定义 `DataSourceConfig` + 排除 Boot 自动配置 | `DataSourceConfig`、两份 yml | 不排除会 Bean 重名冲突 |
| 依赖注入 | 构造器注入，字段 `final` | `OrderController` | 字段注入导致不能 final、难测试 |
| 多实现 | `@Primary` 定默认，`@Qualifier` 精确指定 | `DiConfig` | 两个实现都不标，启动 `NoUniqueBeanDefinitionException` |
| Web 拦截 | 实现 `WebMvcConfigurer.addInterceptors` | `WebMvcConfig` | 只加 `@Component`，拦截器静默不生效 |
| 统一异常 | `@RestControllerAdvice` + `@ExceptionHandler` | `GlobalExceptionHandler` | 每个接口 try/catch；把堆栈返回前端 |
| 参数校验 | DTO 字段加注解，参数加 `@Valid` | `RegisterRequest`、`TestController` | 只在 Controller 手写 if 判断 |
| 事务 | 加在 public Service 方法；按需 `rollbackFor` | `UserServiceImpl.register` | 自调用、private、异常被 catch |
| 异步 | `@EnableAsync` + 指定线程池 + 跨 Bean 调用 | `AsyncConfig`、`DemoListener` | 用默认 `SimpleAsyncTaskExecutor`，每次新线程 |
| 定时 | `@EnableScheduling` + 专用调度线程池 | `AsyncConfig` | 默认单线程，一个任务卡住全部延后 |
| 条件装配 | `@ConditionalOnProperty` / `@ConditionalOnWebApplication` | `CommonAutoConfiguration` | 不看条件，以为引了依赖就一定生效 |
| 配置读取 | 一组配置用 `@ConfigurationProperties` | `MysqlProperties` | `@Value` 散落各处，改配置名全文搜 |

---

## 5. 数据库查询逻辑速查

### 5.1 写法决策表

| 需求 | 首选 | 备选 | 不要用 |
|---|---|---|---|
| 按 id 查 / 插入 / 删除 | `BaseMapper.selectById/insert/deleteById` | — | 手写 XML |
| 单表等值、范围、排序 | `LambdaQueryWrapper` | 注解 `@Select` | Map 传参 |
| 批量 `IN`（简单） | `LambdaQueryWrapper.in` | XML `<foreach>` | 循环单查 |
| 动态多条件 | XML `<where> + <if>` | Map 传参 | 字符串拼 SQL |
| 分页 | `IPage` + 分页插件 | — | 内存分页 |
| 聚合统计 | XML `GROUP BY` + 专门 record/VO | — | 查出全部再 Java 算 |
| 带前置状态更新 | 一条条件 `UPDATE`，看受影响行数 | 乐观锁版本号 | 先查再改 |
| 无实体类的临时查询 | `resultType="map"` | — | 为一次性查询建类 |

### 5.2 参数绑定检查表

- [ ] 只有一个对象参数 → XML 直接写属性名，不加 `@Param`。
- [ ] 多个参数 → 查询对象加 `@Param("query")`，XML 写 `query.xxx`。
- [ ] 只有一个 Map 参数 → **不加** `@Param`，XML 直接写 key。
- [ ] 集合参数 → 调用方保证非空，XML 用 `<foreach>`。
- [ ] 分页参数 → `IPage` 放第一个，查询条件放第二个。

### 5.3 SQL 安全与正确性

- 传值一律 `#{}`；`${}` 只用于列名/表名。
- 逻辑删除查询自动加 `AND deleted = 0`；手写 SQL 要自己写。
- 更新必须带归属条件（`user_id`）和前置状态（`status`）。
- 聚合/record 映射：列数 = 组件数，别名 = 组件名。
- Map 结果：默认不转驼峰；取值类型按 JDBC 驱动实际类型强转。

---

## 6. 配置项速查

| 配置组 | 所在服务 | 作用 | 示例 / 默认值 |
|---|---|---|---|
| `spring.application.name` | 全部 | 注册到 Nacos 的服务名 | `ms-user` / `ms-order` / `ms-gateway` |
| `spring.cloud.nacos.discovery.*` | 全部 | 注册中心地址、命名空间、账号 | `${NACOS_ADDR:10.244.0.1:8848}`、`dev` |
| `spring.autoconfigure.exclude` | user / order | 排除 Boot 默认数据源 | `DataSourceAutoConfiguration` |
| `mysql.master.*` | user / order | 自定义数据源，绑定 `MysqlProperties` | `${MYSQL_ADDR:10.244.0.1}`、`test` 库 |
| `mybatis-plus.configuration.*` | user / order | 驼峰映射、SQL 日志 | `map-underscore-to-camel-case: true` |
| `mybatis-plus.global-config.db-config.*` | user / order | 逻辑删除字段与值 | `deleted` / `1` / `0` |
| `mybatis-plus.mapper-locations` | order | XML 位置 | `classpath*:/mapper/**/*.xml` |
| `jwt.secret` / `jwt.expire-minutes` | user / gateway | 签发与验签；两边必须一致 | 至少 32 字节、120 分钟 |
| `spring.cloud.openfeign.client.config.default.*` | order | Feign 超时与日志 | 连接 2000 ms、读 3000 ms |
| `spring.cloud.gateway.server.webflux.routes` | gateway | 路由：id / uri / predicates / filters | `lb://ms-user`、`StripPrefix=1` |
| `spring.cloud.gateway.server.webflux.globalcors` | gateway | 跨域 | `allowedOriginPatterns: "*"` |
| `gateway.whitelist.paths/pathPrefixes` | gateway | 免 token 路径 | `/api/auth/login`、`/api/demo` |
| `springdoc.*` | user / order | Swagger 文档路径 | `/v3/api-docs`、`/swagger-ui.html` |
| `logging.level.*` | 全部 | 业务包 / Feign / 网关日志级别 | `com.ledger.mystudy: debug` |
| `app.*` | user | 配置绑定演示 | `app.name`、`page-size`、`features`、`security` |

**环境变量覆盖**：`NACOS_ADDR`、`NACOS_NAMESPACE`、`NACOS_USERNAME`、`NACOS_PASSWORD`、`MYSQL_ADDR`、`MYSQL_USER`、`MYSQL_PASSWORD`、`MYSQL_DATABASE`、`JWT_SECRET`。命令行参数优先级更高，如 `--server.port=18081`。

**配置实验清单**

1. 把 `mybatis-plus.configuration.log-impl` 改为 `org.apache.ibatis.logging.nologging.NoLoggingImpl`，确认 SQL 日志消失。
2. 用 `--server.port=18081` 启动 user，确认端口覆盖生效。
3. 同时修改 user 和 gateway 的 `JWT_SECRET` 为同一新值，登录后调订单接口应成功；只改一边应 401。
4. 修改 `app.name` 后重启，`/api/demo/config` 返回值随之变化。
5. 在网关白名单中加一个路径，确认不带 token 可访问；再删掉对应路由，确认变成 404。

---

## 7. 动手验收清单

逐项执行并记录结果：

- [ ] 登录成功，拿到 token；错误密码返回 `code=4002`。
- [ ] 不带 token 走网关返回 401；带 token 返回 200。
- [ ] 网关不带 `/api` 前缀返回 404。
- [ ] `GET /api/demo/order` 日志顺序为 Filter → Interceptor → Controller → Interceptor → Filter。
- [ ] `POST /api/auth/login` 日志出现 `[AOP]`，密码为 `******`。
- [ ] `POST /api/auth/register` 空用户名返回 400，消息包含字段错误。
- [ ] `GET /api/order/search?status=0` 的 SQL 只拼传入的条件。
- [ ] `GET /api/order/page?current=1&size=2` 的 SQL 出现 `COUNT` 和 `LIMIT`。
- [ ] `GET /api/order/stats` 返回聚合结果，`username` 由 Feign 补齐。
- [ ] 同一订单支付两次，第二次返回 `4006`。
- [ ] 停掉 user 服务后 `GET /api/order/my` 仍成功，`username` 为 null。
- [ ] `GET /api/order/search-maps?limit=2` 的 key 为驼峰（默认配置下）。
- [ ] 关闭 `MybatisMapWrapperFactory` 后，同一接口 key 变回 `order_no` 形式（改完记得还原）。

---

## 8. 闭卷自测卷（20 题）

1. `@SpringBootApplication` 由哪三个注解组成？
2. `common` 模块的 Bean 为什么不用在启动类扫描？
3. 不写 `@MapperScan` 会报什么错？
4. Filter 和 Interceptor 的三点区别。
5. 拦截器加了 `@Component` 仍不生效，最可能忘了什么？
6. 为什么同类自调用会让 `@Transactional` / `@Async` 失效？
7. `@Transactional` 默认对哪些异常回滚？如何全部回滚？
8. 读取一组配置推荐哪种方式？record 配置类为什么不能加 `@Component`？
9. `${MYSQL_ADDR:10.244.0.1}` 的含义是什么？
10. 哪些服务必须配置相同的 `jwt.secret`？为什么？
11. MyBatis 写 SQL 的三种方式及适用场景。
12. Mapper 方法有两个参数时，XML 为什么要写 `#{query.userId}`？
13. 只有一个 Map 参数时加 `@Param` 会怎样？
14. 分页插件自动做哪两件事？3.5.9+ 还要额外引什么依赖？
15. record 做 `resultType` 的硬性要求是什么？不满足报什么错？
16. `resultType="map"` 默认 key 是什么形式？怎么转驼峰？
17. 为什么支付用一条条件 UPDATE，而不是先查再改？
18. `#{}` 和 `${}` 的本质区别。
19. N+1 问题是什么？本项目的解决步骤。
20. 网关白名单和路由各管什么？只配白名单会怎样？

<details>
<summary>参考答案</summary>

1. `@SpringBootConfiguration`、`@EnableAutoConfiguration`、`@ComponentScan`。
2. 通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 自动装配。
3. `required a bean of type 'XxxMapper' that could not be found`（或 Mapper 未注册相关错误）。
4. 归属规范不同（Servlet vs Spring MVC）、位置不同（DispatcherServlet 前后）、能否知道目标 Handler；拦截器还需注册。
5. 忘了在 `WebMvcConfigurer.addInterceptors` 中注册。
6. 注解靠代理生效，`this` 调用绕过代理，直接执行原对象方法。
7. 默认只回滚 `RuntimeException` / `Error`；加 `rollbackFor = Exception.class` 可全部回滚。
8. `@ConfigurationProperties`；record 无 setter，加 `@Component` 会被当作构造器注入，把参数当成依赖。
9. 优先读环境变量 `MYSQL_ADDR`，没有则用默认值 `10.244.0.1`。
10. user 和 gateway；user 签发、gateway 验签，密钥不一致会导致验签失败 401。
11. `BaseMapper`（单表 CRUD）、注解 `@Select`（短 SQL）、XML（动态/复杂 SQL）。
12. 多参数时 MyBatis 无法区分属性归属，必须用 `@Param` 命名并带前缀访问。
13. XML 必须写 `#{query.xxx}`，否则报 `Parameter 'xxx' not found`。
14. 自动执行 `COUNT(*)` 查总数、原 SQL 拼 `LIMIT`；额外引 `mybatis-plus-jsqlparser`。
15. 结果列数必须等于 record 构造器组件数；否则 `Constructor auto-mapping failed`。
16. 数据库原样列名（下划线）；注册 `MybatisMapWrapperFactory`。
17. 先查再改是两条语句，中间可能被并发修改；一条 UPDATE 由数据库保证原子性，且可用受影响行数判断。
18. `#{}` 预编译占位符，值不参与 SQL 解析；`${}` 字符串拼接，只能用于列名/表名。
19. 1 次列表查询 + N 次关联查询；先收集去重 userId，再一次批量查询，最后 Map 回填。
20. 白名单决定要不要 token，路由决定转发到哪；只配白名单会放行但无人处理，返回 404。

</details>

---

## 9. 破坏性实验（可选，强烈推荐）

在独立分支做，做完还原：`git switch -c review-lab`。

| 实验 | 操作 | 预期现象 | 对应知识点 |
|---|---|---|---|
| 1 | 给 `AppProperties` 加 `@Component` | 启动失败，提示构造器参数找不到 Bean | record 配置绑定 |
| 2 | 删掉 `WebMvcConfig.addInterceptors` 里的注册 | 拦截器日志消失，接口仍正常 | 拦截器注册 |
| 3 | 把 `selectPageByCondition` 的 `@Param("query")` 去掉 | 分页请求报 `Parameter 'userId' not found` | 多参数绑定 |
| 4 | 给 `selectUserOrderStats` 的 SQL 去掉 `NULL AS username` | 报 `Constructor auto-mapping failed` | record 结果映射 |
| 5 | 把 `pay` 的 `WHERE` 去掉 `user_id` | 能支付别人的订单 | 条件更新的安全边界 |
| 6 | 网关转发前不 `remove` `X-User-Id` | 客户端伪造头可能与真实头并存，下游取值不确定 | 网关鉴权 |

每次实验后执行 `git diff` 确认改动，再 `git restore .` 还原。

---

## 10. 进度打卡

| Day | 主题 | 计划时长 | 实际用时 | 自测得分 | 完成 |
|---|---|---|---|---|---|
| 1 | 启动、自动配置、DI | 90 min | | /5 | [ ] |
| 2 | Web 层规则 | 120 min | | /5 | [ ] |
| 3 | 配置体系 | 90 min | | /5 | [ ] |
| 4 | 数据访问入口 | 120 min | | /5 | [ ] |
| 5 | SQL 进阶 | 120 min | | /6 | [ ] |
| 6 | 跨服务与网关 | 90 min | | /6 | [ ] |
| 7 | 综合自测 | 90 min | | /100 | [ ] |

**最终检验**：任选一个知识点，能在 2 分钟内说清「是什么、项目里在哪、什么时候用、一个坑、怎么验证」。说不出来就回到对应 Day 重读，而不是从头再看一遍。
