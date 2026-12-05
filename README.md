# my-study

Spring Boot 后端学习项目。把常用的后端能力（Web、MySQL、接口文档、参数校验、统一返回、全局异常）搭成一个最小可运行的骨架，后面在这个骨架上继续加东西、做实验。

- 技术栈：Spring Boot 4.2.0 + JDK 25 + Maven
- 包名：`com.ledger.mystudy`

## 项目结构

```
src/main/java/com/ledger/mystudy/
├── MyStudyApplication.java        # 启动类
├── common/                        # 通用部分
│   ├── Result.java                # 统一返回结构 {code, msg, data}
│   ├── BusinessException.java     # 业务异常
│   └── GlobalExceptionHandler.java# 全局异常处理
├── config/                        # 配置类
│   ├── MysqlProperties.java       # mysql.master.* 配置映射
│   ├── DataSourceConfig.java      # HikariCP 数据源
│   ├── OpenApiConfig.java         # Swagger 文档信息
│   └── StartupInfoLogger.java     # 启动完成后打印服务/Swagger 地址
└── controller/
    └── TestController.java        # 测试接口
src/main/resources/
└── application.yml                # 配置文件
```

## 这个项目做了什么

### 1. Web

`spring-boot-starter-webmvc`（内嵌 Tomcat + Spring MVC），默认端口 `8080`。

> Spring Boot 4.x 起 Web starter 的正式名称是 `spring-boot-starter-webmvc`，旧的 `spring-boot-starter-web` 只是过渡壳。

### 2. MySQL 连接池

`spring-boot-starter-jdbc` + `mysql-connector-j`（版本由 Boot 统一管理），连接池用 Boot 默认的 HikariCP。

- 配置写在 `application.yml` 的 `mysql.master.*` 节点下（不用 `spring.datasource.*`，方便以后加从库/多数据源）
- `config/MysqlProperties.java` 把配置映射成 record，`5s`、`1h` 这类时长自动转成 `Duration`
- `config/DataSourceConfig.java` 用这份配置组装 HikariCP 数据源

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

### 3. Swagger / OpenAPI

`springdoc-openapi-starter-webmvc-ui` 3.2.1（这个版本的 parent 正是 Spring Boot 4.2.0）。

- Swagger UI：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>
- `config/OpenApiConfig.java` 配置文档标题、描述、版本
- 启动完成后这两个地址会直接打印在控制台日志里（`config/StartupInfoLogger.java`），可以直接复制：

```
----------------------------------------------------------
[my-study] 启动完成
服务地址:      http://localhost:8080
Swagger UI:    http://localhost:8080/swagger-ui.html
OpenAPI JSON:  http://localhost:8080/v3/api-docs
----------------------------------------------------------
```

> 地址不是写死的：端口取服务实际监听的端口，文档路径取 `springdoc.*` 配置。换端口启动（如 `--server.port=18080`），日志里打印的就是新端口。

### 4. 统一返回与全局异常

`common/Result.java` + `common/BusinessException.java` + `common/GlobalExceptionHandler.java`。

所有接口都返回 `Result`，异常由全局处理器转成同样的结构，前端永远拿到 `{ code, msg, data }`：

```json
{ "code": 200, "msg": "success", "data": { "name": "biao", "age": 26 } }
```

HTTP 状态码统一返回 200，成功失败靠 `code` 区分。

| 情况 | code | 说明 |
|---|---|---|
| 成功 | 200 | |
| 业务异常 `BusinessException` | 自定义 | 默认 500，可传 code，如 `4001` |
| `@Valid` 校验失败 | 400 | 只返回校验提示，不拼字段名 |
| 缺少必填参数 / 参数类型不对 | 400 | 提示里带参数名 |
| 请求体不是合法 JSON | 400 | 如 JSON 格式错、编码不是 UTF-8 |
| 其他未知异常 | 500 | 返回「系统繁忙，请稍后重试」，堆栈只打日志 |

> 全局处理器对客户端错误（400 类）打 `WARN`，对未知异常打 `ERROR` 并带堆栈，方便排查。

### 5. 参数校验

`spring-boot-starter-validation`，用法见 `/test/add` 的 `AddRequest`（`@NotBlank`）。

### 6. 测试接口（TestController）

`controller/TestController.java`，前缀 `/test`。

| 接口 | 说明 |
|---|---|
| `GET /test/hello` | 最简单，验证服务启动 |
| `GET /test/echo?name=x&age=18` | 回显参数，`age` 可省略，默认 18 |
| `POST /test/add` | body `{"name":"xx","age":20}`，返回生成的 id；`name` 不能为空（400），`name=admin` 演示业务异常（4001） |
| `GET /test/list` | 返回固定列表 |

## 配置文件说明（application.yml）

`src/main/resources/application.yml` 目前分四段：

| 节点 | 作用 |
|---|---|
| `spring.application.name` | 应用名 |
| `server.port` | 端口，默认 `8080` |
| `mysql.master.*` | 数据库配置（见上文「MySQL 连接池」） |
| `springdoc.*` | Swagger 文档地址和排序方式 |

## 怎么运行

**注意 JDK 版本**：项目是 `java.version=25`，必须用 JDK 25 编译运行。用低版本 JDK 会报「找不到符号」这类编译错误。

命令行（当前终端的 `JAVA_HOME` 可能指向其他版本，需要临时指定）：

```bash
JAVA_HOME='D:\Lan\jdk\jdk-25' mvn spring-boot:run
```

PowerShell：

```powershell
$env:JAVA_HOME = 'D:\Lan\jdk\jdk-25'
mvn spring-boot:run
```

一劳永逸：运行 `D:\Lan\jdk\switch-jdk.ps1 25` 切换全局 `JAVA_HOME`（需要管理员权限）。

IDEA 里已经配好 `temurin-25`，直接运行 `MyStudyApplication`。

跑测试：

```bash
JAVA_HOME='D:\Lan\jdk\jdk-25' mvn test
```

## 变更记录

> 规则：每次改动项目，都要在这里追加一条。最新的放最上面。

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
