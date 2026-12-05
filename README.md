# my-study

Spring Cloud 微服务学习项目。从一个单体骨架（Web + MySQL + Swagger）改成 4 个 Maven 模块：1 个公共模块 + 网关 + 用户服务 + 订单服务，注册中心用 Nacos。

目标不是做一个完整业务，而是把微服务里最核心的几件事各做一遍最小实现：**服务注册与发现、网关统一鉴权、服务间调用（Feign）、调用失败降级、数据库随服务拆分**。

- 技术栈：Spring Boot 3.5.16 + Spring Cloud 2025.0.3 + Spring Cloud Alibaba 2025.0.0.0 + JDK 25 + Maven 多模块
- 包名：`com.ledger.mystudy.<模块名>`

## 项目结构

```
my-study/
├── pom.xml                         # 聚合根：只管模块列表和依赖版本，本身不打包
├── my-study-common/                # 公共模块（普通 jar，被下面三个依赖，自己不能运行）
│   └── com.ledger.mystudy.common/
│       ├── Result.java             # 统一返回 {code, msg, data}
│       ├── BusinessException.java  # 业务异常
│       ├── GlobalExceptionHandler.java
│       ├── DataSourceConfig.java   # HikariCP 数据源（自动配置类，排在 MyBatis-Plus 之前）
│       ├── MysqlProperties.java    # mysql.master.* 配置映射
│       ├── JwtConfig / JwtProperties / JwtUtil   # JWT 签发与解析
│       ├── OpenApiConfig.java      # Swagger 文档信息
│       ├── StartupInfoLogger.java  # 启动完成后打印服务 / Swagger 地址
│       └── CommonAutoConfiguration.java          # 公共模块的自动装配入口
│   └── resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
├── my-study-user/     (8081, ms-user)    # 用户服务：注册 / 登录 / 签发 JWT / 查用户
├── my-study-order/    (8082, ms-order)   # 订单服务：下单 / 查订单，通过 Feign 调 user
├── my-study-gateway/  (8080, ms-gateway) # 网关：路由转发 + JWT 统一鉴权 + 跨域
├── sql/ms_tables.sql               # 学习专用表 ms_user / ms_order + 测试账号
└── deploy/nacos/docker-compose.yml  # Nacos 在 NAS 上的部署文件（副本）
```

## 架构

```
                        浏览器 / 前端
                             │  http://<host>:8080/api/...
                             ▼
┌─────────────────────────────────────────────────────────────┐
│  ms-gateway (8080)  Spring Cloud Gateway / WebFlux          │
│  1. 路由：/api/user/** /api/auth/** -> ms-user               │
│          /api/order/**              -> ms-order             │
│  2. 鉴权：AuthGlobalFilter 验 JWT，把 userId 写进 X-User-Id   │
│  3. StripPrefix=1：/api/order/my -> /order/my               │
└───────────────┬─────────────────────────────┬───────────────┘
                │ lb://ms-user                │ lb://ms-order
                ▼                             ▼
┌──────────────────────────┐      ┌──────────────────────────┐
│  ms-user (8081)          │      │  ms-order (8082)         │
│  /auth/login /auth/register│      │  /order  /order/my       │
│  /user/{id}              │◄─────│  UserClient (Feign)       │
│  拥有 ms_user 表          │ HTTP │  拥有 ms_order 表         │
└───────────┬──────────────┘      └───────────┬──────────────┘
            │                                 │
            └───────────────┬─────────────────┘
                            ▼
                   MySQL（ledger 库）
          ms_user（只 user 读写）  ms_order（只 order 读写）

  三个服务启动时都注册到 Nacos（8848），网关和 Feign 靠它查到对方的实际地址
```

## 这个项目做了什么

### 1. 多模块与公共模块的自动装配

根 `pom.xml` 的 `<packaging>pom</packaging>`，只做聚合和 `dependencyManagement`。三个要点：

- **版本要配套**：Boot、Spring Cloud、Spring Cloud Alibaba 三者不能随便组合（Cloud 2025.0.x ↔ Boot 3.5.x ↔ Alibaba 2025.0.0.0）。最初用的 Boot 4.2.0 没有配套的 Spring Cloud，所以降到了 3.5.16。
- **子服务怎么用上 common 里的 Bean**：Spring Boot 默认只扫启动类所在包，扫不到 `com.ledger.mystudy.common`。common 在 `AutoConfiguration.imports` 里声明 `CommonAutoConfiguration`（内部 `@ComponentScan("com.ledger.mystudy.common")`），子服务只要依赖 common 就自动生效，启动类不用写 `@ComponentScan`。
- **网关不能带 MVC/JDBC**：网关是 WebFlux 响应式栈，MVC 和 WebFlux 同时在 classpath 时 Boot 会起 MVC，网关路由就不工作。所以 gateway 的 pom 引 common 时排除了 web / jdbc / validation / mysql / springdoc。
- **common 不能被 repackage**：common 是类库没有启动类，根 pom 继承来的 `spring-boot-maven-plugin` 会对它执行 repackage 并报 `Unable to find main class`，所以 common 的 pom 里把该插件 `<skip>true</skip>`。

### 2. 数据源配置（DataSourceConfig）

配置写在 `application.yml` 的 `mysql.master.*` 下（不用 `spring.datasource.*`，方便以后加从库/多数据源）。`MysqlProperties` 是 record，`5s`、`1h` 这类时长自动转成 `Duration`。

| 配置项 | 含义 | 映射到 |
|---|---|---|
| `address` / `port` / `database` | 服务器地址、端口、库名 | JDBC URL |
| `username` / `password` | 账号密码 | Hikari username/password |
| `timeout` | 连接超时 | JDBC `connectTimeout` + Hikari `connectionTimeout` |
| `readTimeout` | 读超时 | JDBC `socketTimeout`（驱动里读写共用） |
| `writeTimeout` | 写超时 | **未映射**（驱动没有独立的写超时参数），字段保留 |
| `maxOpenConns` | 最大打开连接数 | Hikari `maximumPoolSize` |
| `maxIdleConns` | 最大空闲连接数 | Hikari `minimumIdle` |
| `connMaxLifetime` | 连接最大生命周期 | Hikari `maxLifetime` |
| `connMaxIdleTime` | 连接最大空闲时间 | Hikari `idleTimeout` |

JDBC URL 里固定带了 `useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true`，需要改在 `DataSourceConfig` 里改。

**这个类为什么是"自动配置类"**（三个问题都是运行时才发现的，编译发现不了）：

1. Boot 自带的 `DataSourceAutoConfiguration` 只认 `spring.datasource.*`，但只要 classpath 有 JDBC 驱动就会注册一个叫 `dataSource` 的空连接池，和自定义的同名 bean 冲突，启动报 `BeanDefinitionOverrideException`。所以 user / order 的 yml 里用 `spring.autoconfigure.exclude` 把它排除。
2. 排除后 MyBatis-Plus 又因为"容器里没有 DataSource"被整个跳过（它的条件是 `@ConditionalOnSingleCandidate(DataSource.class)`），报 `Property 'sqlSessionFactory' or 'sqlSessionTemplate' are required`。原因是 `DataSourceConfig` 原本只是被 `@ComponentScan` 扫进来的普通配置类，Boot 无法保证它先于 MyBatis-Plus 注册。
3. 最终做法：`DataSourceConfig` 自己也登记进 `AutoConfiguration.imports`，加 `@AutoConfigureBefore(name = "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration")`（用字符串而不是 `.class`，common 就不用在编译期依赖 MyBatis-Plus，网关引 common 时也不用带数据库相关的类）；`CommonAutoConfiguration` 的扫描排除它，避免注册两次；`MysqlProperties` 没有被扫描，改用 `@EnableConfigurationProperties(MysqlProperties.class)` 显式注册。

### 3. MyBatis-Plus 与 Mapper 扫描

- 启动类上必须写 `@MapperScan("com.ledger.mystudy.user.mapper")`。Mapper 是纯接口，不指定扫描路径的话 Spring 不会为它创建 bean，启动报 `required a bean of type 'UserMapper' that could not be found`。
- 下划线列名自动映射驼峰属性（`map-underscore-to-camel-case`），逻辑删除字段 `deleted`（1 已删 0 正常）。
- `log-impl: StdOutImpl` 把执行的 SQL 打到控制台，学习用，生产去掉。

### 4. 用户服务（ms-user）

| 接口 | 说明 |
|---|---|
| `POST /auth/register` | 注册，body `{"username","password","nickname"}`，返回新用户 id。密码用 BCrypt 哈希后入库，不存明文 |
| `POST /auth/login` | 登录，body `{"username","password"}`，返回 `{token, expiresIn, user}`。token 有效期 120 分钟 |
| `GET /user/{id}` | 查用户。这个接口主要给 order 服务通过 Feign 调 |
| `GET /test/*` | 原单体骨架留下的 4 个测试接口，原样保留 |

业务码：`4001` 用户名已存在 / 名称不允许为 admin，`4002` 用户名或密码错误，`4003` 账号已被禁用，`4004` 用户不存在。

JWT 用 jjwt 0.13.0，HS256。`sub` 放用户 id，另带一个 `username` claim。密钥 `jwt.secret` 至少 32 字节，**必须和网关一致**，否则 user 签发的 token 网关验不过。

### 5. 订单服务（ms-order）与 Feign 调用

| 接口 | 说明 |
|---|---|
| `POST /order` | 下单，body `{"productName","amount"}`。下单人取自请求头 `X-User-Id`，前端不能指定 |
| `GET /order/my` | 当前用户的全部订单 |
| `GET /order/{id}` | 订单详情 |

**服务间调用**：`client/UserClient.java` 是一个带 `@FeignClient(name = "ms-user", path = "/user")` 的接口，调用时 Feign 在背后发 HTTP 请求：`ms-user` 这个名字 → 去 Nacos 查到实际地址 → `GET /user/{id}`。

启动日志里能看到真实请求：

```
[UserClient#getUserById] ---> GET http://127.0.0.1:8081/user/1 HTTP/1.1
[UserClient#getUserById] <--- HTTP/1.1 200 (27ms)
```

- `url = "${user-service.url:}"`：默认空字符串表示走 Nacos 服务发现。本地调试不想依赖 Nacos 时传 `--user-service.url=http://127.0.0.1:8081` 直连。
- **降级**（`OrderServiceImpl.fetchUsernameSafely`）：订单已经落库，拿用户名只是为了返回值好看。user 服务连不上或超时，记一条 warn 日志、`username` 返回 null，订单照常返回。不能让"user 服务挂了"导致"订单也查不了"，这种故障扩散叫级联故障。
- `FeignTokenRelayInterceptor` 把进来的 `Authorization` 头原样带给 user 服务，服务间调用不丢登录态。
- **order 故意不配 `jwt.secret`**：它不解析 token，鉴权统一在网关做。

**安全模型**：`userId` 不是前端传的，而是网关验完 JWT 后把解析出的用户 id 放进 `X-User-Id` 请求头。order 信任这个头。代价是业务服务不能直接暴露到外网，否则任何人都能伪造这个头冒充别人下单。所以请求缺少 `X-User-Id` 时返回 **401**「未登录（请求未经过网关）」，而不是落进兜底变成 500。

### 6. 网关（ms-gateway）

**路由**（`application.yml` 的 `spring.cloud.gateway.routes`）：

| 路径 | 转发到 | 转发后 |
|---|---|---|
| `/api/user/**`、`/api/auth/**` | `lb://ms-user` | `/user/1`、`/auth/login` |
| `/api/order/**` | `lb://ms-order` | `/order/my` |

`lb://` 表示负载均衡：去 Nacos 查该服务的所有实例，挑一个转发。`StripPrefix=1` 去掉第一段 `/api`。`discovery.locator.enabled: false` 关掉"按服务名自动建路由"，只走手写的路由，避免把内部接口无意暴露。

**鉴权**（`filter/AuthGlobalFilter.java`，`order = -100`，在路由转发之前执行）：

1. 白名单路径直接放行（`/api/auth/login`、`/api/auth/register`、接口文档、actuator）
2. `OPTIONS` 预检请求一律放行——浏览器跨域时预检按规范不带 `Authorization`，拦了前端真正的请求就发不出去
3. 没有 `Authorization: Bearer <token>` → 401「未登录，请先登录」
4. 验签失败或过期 → 401「登录已过期，请重新登录」
5. 通过后**先 remove 再 set** `X-User-Id` / `X-Username`。不先删的话客户端伪造一个同名头会出现两个，下游取到哪个不确定，这是网关鉴权最经典的绕过漏洞

网关的 401 响应体和业务服务用同一个 `Result` 结构，前端只需一套解析逻辑。

**跨域**：统一配在 `gateway.globalcors`，`allowedOriginPatterns: "*"` + `allowCredentials: true`。

### 7. 统一返回与全局异常

所有接口都返回 `Result`，异常由全局处理器转成同样的结构：

```json
{ "code": 200, "msg": "success", "data": { "id": 1, "username": "admin" } }
```

| 情况 | HTTP | code | 说明 |
|---|---|---|---|
| 成功 | 200 | 200 | |
| 业务异常 `BusinessException` | 200 | 自定义 | 默认 500，可传 code，如 `4001` |
| `@Valid` 校验失败 | 200 | 400 | 只返回校验提示，不拼字段名 |
| 缺少必填参数 / 参数类型不对 | 200 | 400 | 提示里带参数名 |
| 请求体不是合法 JSON | 200 | 400 | 如 JSON 格式错、编码不是 UTF-8 |
| 缺少网关身份头 `X-User-Id` | **401** | 401 | 请求没经过网关 |
| 网关鉴权失败 | **401** | 401 | 缺 token / token 无效 |
| 其他未知异常 | 200 | 500 | 返回「系统繁忙，请稍后重试」，堆栈只打日志 |

> 除 401 外 HTTP 状态码统一返回 200，成功失败靠 `code` 区分。401 单独用真实状态码，方便前端拦截器统一跳登录。

### 8. Swagger / OpenAPI

`springdoc-openapi-starter-webmvc-ui` 2.8.17。user 和 order 各有一份文档，直接访问各自端口：

- ms-user：<http://localhost:8081/swagger-ui.html>、<http://localhost:8081/v3/api-docs>
- ms-order：<http://localhost:8082/swagger-ui.html>、<http://localhost:8082/v3/api-docs>

启动完成后这两个地址会直接打印在控制台日志里（`StartupInfoLogger`）。网关没有文档（它是 WebFlux，且 pom 里排除了 springdoc）。

### 9. 数据库随服务拆分

`sql/ms_tables.sql`，学习专用表，建在现有的 `ledger` 库里：

| 表 | 归属 | 说明 |
|---|---|---|
| `ms_user` | ms-user | 用户表，只 user 服务读写 |
| `ms_order` | ms-order | 订单表，只存 `user_id`，**不冗余用户名** |

订单要显示用户名时由 order 通过 Feign 调 user 获取，而不是直接 join `ms_user`。这是"一个服务只拥有自己的表"的最小演示。测试账号 `admin` / `123456`。

### 10. 与旧项目（ledger-open-api）的对比

| | ledger-open-api | 本项目 |
|---|---|---|
| 服务间调用 | api_order 在 pom 里依赖 api_user，把 user 的代码拷一份进自己的 jar，然后 import 直接调它的 Service | Feign 声明式 HTTP 调用，order 只声明"user 有哪些接口"，不依赖 user 的代码 |
| 鉴权 | 网关的 `AuthorizeFilter` 里鉴权逻辑整个被注释掉，等于所有接口裸奔；而且网关自己连数据库查权限 | 网关 `AuthGlobalFilter` 统一验 JWT，网关不连数据库 |
| 配置 | 写死 | 环境变量可覆盖（`NACOS_ADDR`、`MYSQL_ADDR`、`JWT_SECRET` 等） |

## 配置文件说明（application.yml）

| 节点 | 作用 |
|---|---|
| `spring.application.name` | 服务名，注册到 Nacos 的名字，别的服务按它找到我 |
| `spring.cloud.nacos.discovery.*` | Nacos 地址、命名空间、账号 |
| `spring.autoconfigure.exclude` | 排除 Boot 默认数据源自动配置（仅 user / order） |
| `server.port` | 端口 |
| `mysql.master.*` | 数据库配置（见上文「数据源配置」） |
| `jwt.*` | JWT 密钥与有效期（user 和 gateway） |
| `mybatis-plus.*` | 驼峰映射、SQL 日志、逻辑删除（user / order） |
| `spring.cloud.openfeign.client.config.default.*` | Feign 连接 2 秒 / 读 3 秒超时（order） |
| `spring.cloud.gateway.*` | 路由、跨域（gateway） |
| `gateway.whitelist.*` | 鉴权白名单（gateway） |

可用环境变量覆盖的项（都有默认值）：`NACOS_ADDR`、`NACOS_NAMESPACE`、`NACOS_USERNAME`、`NACOS_PASSWORD`、`MYSQL_ADDR`、`MYSQL_USER`、`MYSQL_PASSWORD`、`JWT_SECRET`。

## Nacos 注册中心

Nacos 3.1.1 部署在 NAS 上，compose 文件在 NAS 的 `/vol1/1000/系统/docker-compose/nacos/`（本项目 `deploy/nacos/docker-compose.yml` 是同一份的副本）。

| 端口 | 用途 |
|---|---|
| 8848 | 主服务，Spring Cloud 服务注册 / 发现用这个 |
| 9848 / 9849 | gRPC（客户端 2.x+ 必需，= 主端口 + 1000 / + 1001） |
| 8080 | 控制台（浏览器打开） |

- 单机模式，内嵌 Derby，数据在 `/vol3/1000/西数500G/docker/nacos/`。
- 鉴权已开启（`NACOS_AUTH_ENABLE=true`）。
- 启动日志出现 `Nacos started successfully in stand alone mode` 即成功。

**命名空间**：Nacos 上有两个，`public`（自带的）和 `dev`（本项目用）。三个服务的 yml 里 `namespace: ${NACOS_NAMESPACE:dev}`，都注册到 `dev`。

> 命名空间 ID 不存在时 Nacos **不报错**，而是当成一个空空间注册进去，结果服务之间互相找不到（网关查不到 `ms-user`）。换环境时先确认目标命名空间已经建好。

**账号**：服务用 `nacos` 用户（`NACOS_USERNAME` / `NACOS_PASSWORD`，默认值写在各自的 yml 里）。

> Nacos 3.x 有个坑：`POST /v3/auth/user/admin` 不带密码调用会**直接创建管理员并返回随机密码**，不是"探测接口是否存在"。本项目部署时误触过一次，排查接口时不要对陌生接口发带副作用的请求。

**当前状态（2026-12-05）**：三个服务已真实注册到 Nacos 的 `dev` 命名空间（实例 `healthy: true`），网关路由和 Feign 调用都走 Nacos 服务发现，端到端验证通过。

## 怎么运行

**注意 JDK 版本**：项目是 `java.version=25`，必须用 JDK 25 编译运行。

### 1. 准备

1. 建表：`mysql -h<地址> -uroot -p ledger < sql/ms_tables.sql`
2. Nacos 已启动（见上一节）

### 2. 编译打包

```bash
JAVA_HOME='D:\Lan\jdk\jdk-25' mvn -DskipTests clean package
```

**改了 common 模块后必须带 `clean`**。不加的话业务服务的胖 jar 里可能嵌入旧的 common jar（实测出现过：改了 `GlobalExceptionHandler`，order 的 jar 里还是 12:07 的旧 common），表现为"代码明明改了、运行起来还是老行为"。

### 3. 按顺序启动

先启动的先注册，顺序本身不强制（网关发现不了服务会临时 503，等服务上来就恢复），但按 user → order → gateway 最顺：

```bash
java -jar my-study-user/target/my-study-user-0.0.1-SNAPSHOT.jar
java -jar my-study-order/target/my-study-order-0.0.1-SNAPSHOT.jar
java -jar my-study-gateway/target/my-study-gateway-0.0.1-SNAPSHOT.jar
```

三个 jar 的默认配置就是可用的（Nacos 地址、账号、命名空间都写在 yml 里），不需要额外传参。要换环境时用环境变量覆盖：`NACOS_ADDR`、`NACOS_NAMESPACE`、`NACOS_USERNAME`、`NACOS_PASSWORD`。

**注册失败服务会直接退出**（`nacos registry ... register failed ... ErrCode:403`，然后 `Application run failed`）。这是故意的：注册不上说明 Nacos 不可达或账号不对，带着问题启动没有意义。注意启动日志里那块「启动完成 / 服务地址」的提示框打印在注册**之前**，看到它不代表启动成功，要看后面有没有 `Started XxxApplication`。

**不依赖 Nacos 的本地调试方式**（三个服务都关掉注册，网关用静态地址表代替服务发现，order 的 Feign 直连 user）。只调某个服务自己的代码、不想起 Nacos 时用：

```bash
# 终端 1
java -jar my-study-user/target/my-study-user-0.0.1-SNAPSHOT.jar --spring.cloud.nacos.discovery.register-enabled=false
# 终端 2
java -jar my-study-order/target/my-study-order-0.0.1-SNAPSHOT.jar --spring.cloud.nacos.discovery.register-enabled=false --user-service.url=http://127.0.0.1:8081
# 终端 3
java -jar my-study-gateway/target/my-study-gateway-0.0.1-SNAPSHOT.jar --spring.cloud.nacos.discovery.register-enabled=false --spring.cloud.nacos.discovery.enabled=false --spring.cloud.discovery.client.simple.instances.ms-user[0].uri=http://127.0.0.1:8081 --spring.cloud.discovery.client.simple.instances.ms-order[0].uri=http://127.0.0.1:8082
```

这种方式验证的是「路由 + 鉴权 + Feign + 降级」这些代码逻辑，**不验证** Nacos 注册发现本身。

### 4. 快速验证

```bash
# 登录拿 token
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"123456"}'
# 带 token 查用户
curl http://localhost:8080/api/user/1 -H "Authorization: Bearer <token>"
# 下单（不需要传 userId，网关从 token 里解析）
curl -X POST http://localhost:8080/api/order -H "Authorization: Bearer <token>" -H 'Content-Type: application/json' -d '{"productName":"test","amount":1.5}'
# 我的订单
curl http://localhost:8080/api/order/my -H "Authorization: Bearer <token>"
```

> Git Bash 里 curl 的 `-d` 直接写中文会按 GBK 发出去，服务端报 `Invalid UTF-8 start byte`。测中文把请求体写成 UTF-8 文件用 `--data-binary @file.json`。

PowerShell 切 JDK：`$env:JAVA_HOME = 'D:\Lan\jdk\jdk-25'`，或运行 `D:\Lan\jdk\switch-jdk.ps1 25` 切全局（需要管理员权限）。IDEA 里已配好 `temurin-25`，三个启动类 `UserApplication` / `OrderApplication` / `GatewayApplication` 直接运行。

跑测试：`JAVA_HOME='D:\Lan\jdk\jdk-25' mvn test`

## 打包产物

`mvn package` 时 `spring-boot-maven-plugin` 执行 `repackage`，把所有依赖塞进 jar，生成可独立运行的胖 jar：

| 模块 | 产物 | 大小 |
|---|---|---|
| my-study-user | `my-study-user-0.0.1-SNAPSHOT.jar` | 约 48 MB |
| my-study-order | `my-study-order-0.0.1-SNAPSHOT.jar` | 约 57 MB |
| my-study-gateway | `my-study-gateway-0.0.1-SNAPSHOT.jar` | 约 52 MB |
| my-study-common | `my-study-common-0.0.1-SNAPSHOT.jar` | 约 18 KB，普通类库，不能运行 |

- `mvn package` 默认会先跑单元测试，加 `-DskipTests` 跳过
- 运行环境 JDK ≥ 25
- Windows 上服务运行时会锁住 jar，重新打包前先停服务，否则报 `Unable to rename ... to ....original`

## 变更记录

> 规则：每次改动项目，都要在这里追加一条。最新的放最上面。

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
