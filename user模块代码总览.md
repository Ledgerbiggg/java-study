# my-study 工作区与 user 模块代码总览

> 生成时间：2026-12-11
> 说明：设备列表中没有检测到名为 Ledgebiggg 的已连接对端设备，以下内容取自当前本地工作区 `D:\0-code\java-project\my-study`。
> 目录清单已排除 `.git`、`.idea`、`.mvn`、`.codebuddy` 以及各模块的 `target` 构建目录。

## 1. 工作区目录结构

```text
.
./.gitattributes
./.gitignore
./README.md
./SpringBoot复习计划.md
./deploy
./deploy/nacos
./deploy/nacos/docker-compose.yml
./mvnw
./mvnw.cmd
./my-study-common
./my-study-common/pom.xml
./my-study-common/src
./my-study-common/src/main
./my-study-common/src/main/java
./my-study-common/src/main/java/com
./my-study-common/src/main/java/com/ledger
./my-study-common/src/main/java/com/ledger/mystudy
./my-study-common/src/main/java/com/ledger/mystudy/common
./my-study-common/src/main/java/com/ledger/mystudy/common/BusinessException.java
./my-study-common/src/main/java/com/ledger/mystudy/common/CommonAutoConfiguration.java
./my-study-common/src/main/java/com/ledger/mystudy/common/DataSourceConfig.java
./my-study-common/src/main/java/com/ledger/mystudy/common/GlobalExceptionHandler.java
./my-study-common/src/main/java/com/ledger/mystudy/common/JwtConfig.java
./my-study-common/src/main/java/com/ledger/mystudy/common/JwtProperties.java
./my-study-common/src/main/java/com/ledger/mystudy/common/JwtUtil.java
./my-study-common/src/main/java/com/ledger/mystudy/common/MysqlProperties.java
./my-study-common/src/main/java/com/ledger/mystudy/common/OpenApiConfig.java
./my-study-common/src/main/java/com/ledger/mystudy/common/Result.java
./my-study-common/src/main/java/com/ledger/mystudy/common/StartupInfoLogger.java
./my-study-common/src/main/java/com/ledger/mystudy/common/aop
./my-study-common/src/main/java/com/ledger/mystudy/common/aop/ServiceLogAspect.java
./my-study-common/src/main/java/com/ledger/mystudy/common/web
./my-study-common/src/main/java/com/ledger/mystudy/common/web/LoggingFilter.java
./my-study-common/src/main/resources
./my-study-common/src/main/resources/META-INF
./my-study-common/src/main/resources/META-INF/spring
./my-study-common/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
./my-study-gateway
./my-study-gateway/pom.xml
./my-study-gateway/src
./my-study-gateway/src/main
./my-study-gateway/src/main/java
./my-study-gateway/src/main/java/com
./my-study-gateway/src/main/java/com/ledger
./my-study-gateway/src/main/java/com/ledger/mystudy
./my-study-gateway/src/main/java/com/ledger/mystudy/gateway
./my-study-gateway/src/main/java/com/ledger/mystudy/gateway/GatewayApplication.java
./my-study-gateway/src/main/java/com/ledger/mystudy/gateway/filter
./my-study-gateway/src/main/java/com/ledger/mystudy/gateway/filter/AuthGlobalFilter.java
./my-study-gateway/src/main/java/com/ledger/mystudy/gateway/filter/WhitelistProperties.java
./my-study-gateway/src/main/resources
./my-study-gateway/src/main/resources/application.yml
./my-study-order
./my-study-order/pom.xml
./my-study-order/src
./my-study-order/src/main
./my-study-order/src/main/java
./my-study-order/src/main/java/com
./my-study-order/src/main/java/com/ledger
./my-study-order/src/main/java/com/ledger/mystudy
./my-study-order/src/main/java/com/ledger/mystudy/order
./my-study-order/src/main/java/com/ledger/mystudy/order/OrderApplication.java
./my-study-order/src/main/java/com/ledger/mystudy/order/client
./my-study-order/src/main/java/com/ledger/mystudy/order/client/UserClient.java
./my-study-order/src/main/java/com/ledger/mystudy/order/config
./my-study-order/src/main/java/com/ledger/mystudy/order/config/FeignTokenRelayInterceptor.java
./my-study-order/src/main/java/com/ledger/mystudy/order/config/MybatisPlusConfig.java
./my-study-order/src/main/java/com/ledger/mystudy/order/controller
./my-study-order/src/main/java/com/ledger/mystudy/order/controller/OrderController.java
./my-study-order/src/main/java/com/ledger/mystudy/order/mapper
./my-study-order/src/main/java/com/ledger/mystudy/order/mapper/OrderMapper.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model
./my-study-order/src/main/java/com/ledger/mystudy/order/model/dto
./my-study-order/src/main/java/com/ledger/mystudy/order/model/dto/CreateOrderRequest.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/entity
./my-study-order/src/main/java/com/ledger/mystudy/order/model/entity/Order.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/query
./my-study-order/src/main/java/com/ledger/mystudy/order/model/query/OrderQuery.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/vo
./my-study-order/src/main/java/com/ledger/mystudy/order/model/vo/OrderVO.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/vo/PageResult.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/vo/UserOrderStat.java
./my-study-order/src/main/java/com/ledger/mystudy/order/model/vo/UserVO.java
./my-study-order/src/main/java/com/ledger/mystudy/order/service
./my-study-order/src/main/java/com/ledger/mystudy/order/service/OrderService.java
./my-study-order/src/main/java/com/ledger/mystudy/order/service/impl
./my-study-order/src/main/java/com/ledger/mystudy/order/service/impl/OrderServiceImpl.java
./my-study-order/src/main/resources
./my-study-order/src/main/resources/application.yml
./my-study-order/src/main/resources/mapper
./my-study-order/src/main/resources/mapper/OrderMapper.xml
./my-study-user
./my-study-user/pom.xml
./my-study-user/src
./my-study-user/src/main
./my-study-user/src/main/java
./my-study-user/src/main/java/com
./my-study-user/src/main/java/com/ledger
./my-study-user/src/main/java/com/ledger/mystudy
./my-study-user/src/main/java/com/ledger/mystudy/user
./my-study-user/src/main/java/com/ledger/mystudy/user/UserApplication.java
./my-study-user/src/main/java/com/ledger/mystudy/user/config
./my-study-user/src/main/java/com/ledger/mystudy/user/config/AppProperties.java
./my-study-user/src/main/java/com/ledger/mystudy/user/config/AsyncConfig.java
./my-study-user/src/main/java/com/ledger/mystudy/user/config/BeanLifecycleConfig.java
./my-study-user/src/main/java/com/ledger/mystudy/user/config/DiConfig.java
./my-study-user/src/main/java/com/ledger/mystudy/user/config/WebMvcConfig.java
./my-study-user/src/main/java/com/ledger/mystudy/user/controller
./my-study-user/src/main/java/com/ledger/mystudy/user/controller/AuthController.java
./my-study-user/src/main/java/com/ledger/mystudy/user/controller/TestController.java
./my-study-user/src/main/java/com/ledger/mystudy/user/controller/UserController.java
./my-study-user/src/main/java/com/ledger/mystudy/user/demo
./my-study-user/src/main/java/com/ledger/mystudy/user/demo/DemoController.java
./my-study-user/src/main/java/com/ledger/mystudy/user/demo/DemoListener.java
./my-study-user/src/main/java/com/ledger/mystudy/user/demo/StreamDemo.java
./my-study-user/src/main/java/com/ledger/mystudy/user/mapper
./my-study-user/src/main/java/com/ledger/mystudy/user/mapper/UserMapper.java
./my-study-user/src/main/java/com/ledger/mystudy/user/model
./my-study-user/src/main/java/com/ledger/mystudy/user/model/dto
./my-study-user/src/main/java/com/ledger/mystudy/user/model/dto/LoginRequest.java
./my-study-user/src/main/java/com/ledger/mystudy/user/model/dto/RegisterRequest.java
./my-study-user/src/main/java/com/ledger/mystudy/user/model/entity
./my-study-user/src/main/java/com/ledger/mystudy/user/model/entity/User.java
./my-study-user/src/main/java/com/ledger/mystudy/user/model/vo
./my-study-user/src/main/java/com/ledger/mystudy/user/model/vo/LoginVO.java
./my-study-user/src/main/java/com/ledger/mystudy/user/model/vo/UserVO.java
./my-study-user/src/main/java/com/ledger/mystudy/user/service
./my-study-user/src/main/java/com/ledger/mystudy/user/service/UserService.java
./my-study-user/src/main/java/com/ledger/mystudy/user/service/impl
./my-study-user/src/main/java/com/ledger/mystudy/user/service/impl/UserServiceImpl.java
./my-study-user/src/main/java/com/ledger/mystudy/user/web
./my-study-user/src/main/java/com/ledger/mystudy/user/web/LoggingInterceptor.java
./my-study-user/src/main/resources
./my-study-user/src/main/resources/application.yml
./my-study-user/src/test
./my-study-user/src/test/java
./my-study-user/src/test/java/com
./my-study-user/src/test/java/com/ledger
./my-study-user/src/test/java/com/ledger/mystudy
./my-study-user/src/test/java/com/ledger/mystudy/user
./my-study-user/src/test/java/com/ledger/mystudy/user/config
./pom.xml
./sql
./sql/ms_tables.sql
```

## 2. user 模块分层

| 层次 | 包 / 路径 | 主要类 | 职责 |
| --- | --- | --- | --- |
| 启动 | `user` | `UserApplication` | 启动类；`@MapperScan` 扫描 Mapper，`@ConfigurationPropertiesScan` 扫描配置类 |
| 接口层 | `controller` | `AuthController`、`UserController`、`TestController` | 登录注册、用户查询、基础测试接口 |
| 业务层 | `service` / `service.impl` | `UserService`、`UserServiceImpl` | 注册查重、BCrypt 密码哈希、登录校验、JWT 签发、实体转 VO |
| 数据层 | `mapper` | `UserMapper` | 继承 `BaseMapper<User>`，单表 CRUD 无需写 SQL |
| 模型 | `model` | `User`、`LoginRequest`、`RegisterRequest`、`LoginVO`、`UserVO` | 实体、入参 DTO、出参 VO |
| 配置 | `config` | `AppProperties`、`AsyncConfig`、`BeanLifecycleConfig`、`DiConfig`、`WebMvcConfig` | 配置绑定、线程池/异步/定时、Bean 生命周期、依赖注入演示、MVC 定制 |
| 演示 | `demo` | `DemoController`、`DemoListener`、`StreamDemo` | 知识点演示接口、事件/定时/异步、Stream 示例 |
| Web 扩展 | `web` | `LoggingInterceptor` | 请求日志与耗时统计拦截器 |
| 资源 | `src/main/resources` | `application.yml` | 端口、Nacos、数据源、MyBatis-Plus、JWT、Swagger 配置 |

> 注：`src/test/java/com/ledger/mystudy/user/config` 目录存在，但其中没有测试文件。

对外接口一览：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/auth/login` | 登录，返回 JWT、过期秒数和用户信息 |
| POST | `/auth/register` | 注册，返回新用户 id |
| GET | `/user/{id}` | 按 id 查询用户，不存在抛 `4004` |
| GET | `/user/batch?ids=1&ids=2` | 批量查询用户 |
| GET | `/test/hello`、`/test/echo`、`POST /test/add`、`/test/list` | Web 层基础测试 |
| GET | `/demo/*` | 过滤器/拦截器/AOP/配置读取/作用域/DI/异步等演示 |

业务错误码：`4001` 用户名已存在、`4002` 用户名或密码错误、`4003` 账号已禁用、`4004` 用户不存在。

## 3. user 模块代码文件内容

### 3.1 启动类 UserApplication

`my-study-user/src/main/java/com/ledger/mystudy/user/UserApplication.java`

```java
package com.ledger.mystudy.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 用户服务启动类。
 *
 * @EnableDiscoveryClient 可省略（classpath 有 Nacos 依赖时自动注册），写出来是为了学习时一眼看清。
 * 不需要 @ComponentScan common 包：common 模块通过自动装配（AutoConfiguration.imports）挂进来。
 *
 * @MapperScan：告诉 MyBatis 去哪个包找 Mapper 接口。Mapper 是接口、没有 @Repository 之类的注解，
 * 不指定的话 Spring 不知道要为它创建 bean，启动时报 "required a bean of type 'UserMapper' that could not be found"。
 *
 * @ConfigurationPropertiesScan：扫描带 @ConfigurationProperties 的类并把它们注册成 Bean。
 * 没有它的话 record 写法的配置类（AppProperties）不会被注册，注入时报找不到 Bean。
 * 这是 @ComponentScan 之外的另一套扫描，因为配置属性类是靠"绑定 yml"创建的，不走普通组件扫描。
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.ledger.mystudy.user.mapper")
@ConfigurationPropertiesScan("com.ledger.mystudy.user.config")
public class UserApplication {

    public static void main(String[] args) {
        // 整个服务的入口。run 做的事：创建 Spring 容器 -> 扫描并创建 Bean -> 启动内嵌 Tomcat（端口见 application.yml 的 server.port）
        // -> 注册到 Nacos。控制台打印出端口、启动完成之前，接口都还访问不了。
        // UserApplication.class：告诉 Spring "从启动类所在的包开始扫描"，也就是 com.ledger.mystudy.user 及其子包
        SpringApplication.run(UserApplication.class, args);
    }

}
```

### 3.2 实体 User

`my-study-user/src/main/java/com/ledger/mystudy/user/model/entity/User.java`

```java
package com.ledger.mystudy.user.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 ms_user。
 * 列名 user_name 用下划线、Java 属性 userName 用驼峰，靠 map-underscore-to-camel-case 自动映射。
 */
@TableName("ms_user")
public class User {

    /** 主键，数据库自增（INSERT 后 MyBatis-Plus 会把生成的 id 回填到这个字段） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名，全表唯一（数据库建了唯一索引 uk_username），注册时会先查重 */
    private String username;

    /** BCrypt 哈希，不是明文 */
    private String password;

    /** 昵称，页面上显示的名字。注册时没填就用用户名顶上 */
    private String nickname;

    /** 邮箱，注册时可以不填（不填存空串，因为这一列是 NOT NULL） */
    private String email;

    /** 是否启用：1 正常，0 被禁用（禁用的账号密码对了也不让登录，见 UserServiceImpl.login） */
    private Integer enabled;

    /** 逻辑删除标记：调用 deleteById 时 MyBatis-Plus 自动改成 UPDATE ... SET deleted=1 */
    @TableLogic
    private Integer deleted;

    /** 插入时自动填充 */
    private LocalDateTime createdAt;

    /** 更新时自动填充 */
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

### 3.3 登录请求 LoginRequest

`my-study-user/src/main/java/com/ledger/mystudy/user/model/dto/LoginRequest.java`

```java
package com.ledger.mystudy.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录请求
 *
 * 前端 POST /auth/login 的请求体 JSON 长这样：{"username": "admin", "password": "123456"}
 * 【知识点】record 是"只能装数据"的类：括号里写完字段，构造方法、取值方法 username() 自动生成。
 * 用 record 而不是普通 class：字段少、只读、不用写一堆 getter/setter。
 *
 * 字段上的注解是参数校验规则，但光写注解不会生效 —— 必须在 Controller 参数上加 @Valid
 * （见 AuthController.login），Spring 才会逐个字段检查。不通过会抛 MethodArgumentNotValidException，
 * 由 common 的 GlobalExceptionHandler 转成 {code:400, msg:"用户名不能为空"}。
 */
public record LoginRequest(
        /** 登录名 */
        @NotBlank(message = "用户名不能为空") String username,
        /** 密码明文（只在传输和本次校验里用，数据库里存的是哈希）。@NotBlank = 不能为 null、也不能是空串 */
        @NotBlank(message = "密码不能为空") String password
) {
}
```

### 3.4 注册请求 RegisterRequest

`my-study-user/src/main/java/com/ledger/mystudy/user/model/dto/RegisterRequest.java`

```java
package com.ledger.mystudy.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求
 *
 * 前端 POST /auth/register 的请求体。字段上的注解是校验规则，靠 Controller 参数上的 @Valid 触发。
 * 多个注解可以叠在一个字段上，全部满足才算通过；哪个不通过就用哪个的 message。
 */
public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 32, message = "用户名长度 3~32")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能是字母、数字、下划线")
        String username,

        /** 登录密码明文。只限制 6~64 位，拿到 service 里才做 BCrypt 哈希再入库 */
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 64, message = "密码长度 6~64")
        String password,

        /** 昵称，可以不传（没有 @NotBlank）。不传时 service 里用用户名当昵称 */
        @Size(max = 64, message = "昵称最长 64")
        String nickname,

        /** 邮箱，可以不传。注意 @Email 对 null 直接放行，只检查"传了的话格式对不对" */
        @Size(max = 128, message = "邮箱最长 128")
        @jakarta.validation.constraints.Email(message = "邮箱格式不对")
        String email
) {
}
```

### 3.5 登录结果 LoginVO

`my-study-user/src/main/java/com/ledger/mystudy/user/model/vo/LoginVO.java`

```java
package com.ledger.mystudy.user.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录成功后返回的内容
 */
@Schema(description = "登录结果")
public record LoginVO(
        /** JWT 令牌，后续请求放在请求头 Authorization: Bearer <token>。@Schema 里的说明会显示在 Swagger 文档上 */
        @Schema(description = "JWT 令牌，后续请求放在请求头 Authorization: Bearer <token>")
        String token,

        /** token 多少秒后过期。告诉前端，让它到时间了主动跳回登录页，而不是等接口报错 */
        @Schema(description = "过期时间（秒）") Long expiresIn,
        /** 当前登录用户的基本信息（不含密码），前端一般直接拿来显示"欢迎你，xxx" */
        UserVO user
) {
}
```

### 3.6 用户信息 UserVO

`my-study-user/src/main/java/com/ledger/mystudy/user/model/vo/UserVO.java`

```java
package com.ledger.mystudy.user.model.vo;

import java.time.LocalDateTime;

/**
 * 返回给前端的用户信息。注意：没有 password 字段，密码永远不出服务。
 */
public record UserVO(
        /** 用户 id */
        Long id,
        /** 登录名 */
        String username,
        /** 昵称 */
        String nickname,
        /** 邮箱 */
        String email,
        /** 是否启用：1 正常，0 已禁用。前端可以用它决定要不要显示"账号已禁用" */
        Integer enabled,
        /** 注册时间 */
        LocalDateTime createdAt
) {
}
```

### 3.7 数据访问 UserMapper

`my-study-user/src/main/java/com/ledger/mystudy/user/mapper/UserMapper.java`

```java
package com.ledger.mystudy.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.mystudy.user.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 只要继承 BaseMapper，增删改查的单表方法就都有了（selectById / insert / updateById / deleteById ...），
 * 不用写一行 SQL。复杂查询才需要自己写。
 *
 * 【知识点】MyBatis 的玩法：你只写接口，不写实现类。启动时 MyBatis 用"动态代理"凭空造出一个实现，
 * 你调 selectById，它就去执行对应的 SQL 再把结果映射成 User 对象。
 * 泛型 User 就是在告诉它：这个 Mapper 操作的是 ms_user 表（表名在 User 类的 @TableName 里）。
 *
 * @Mapper：把这个接口标记成 MyBatis 的 Mapper。本项目启动类上还写了 @MapperScan，
 * 两者留一个就够，这里写上是为了单独看这个文件时也知道它是干嘛的。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

### 3.8 业务接口 UserService

`my-study-user/src/main/java/com/ledger/mystudy/user/service/UserService.java`

```java
package com.ledger.mystudy.user.service;

import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;

import java.util.List;

/**
 * 用户业务接口。Controller 只认这个接口，不关心背后是哪个实现类。
 *
 * 为什么要"接口 + 实现类"分开：实现类只有一个时确实显得多余，但这是 Spring 项目的习惯写法 ——
 * AOP（比如 common 里的 ServiceLogAspect）给 service 加日志时，是靠"代理"包一层实现的，
 * 面向接口时代理更好理解；以后想换个实现也只改 @Service 那个类。实现见 impl/UserServiceImpl。
 *
 * 约定：查不到 / 校验不通过时不返回特殊值，而是抛 BusinessException（common 里定义的业务异常），
 * 由全局异常处理器统一转成 {code, msg}，所以接口方法上不用写 throws。
 */
public interface UserService {

    /** 注册新用户，返回新用户 id */
    Long register(RegisterRequest req);

    /** 登录，成功返回 token */
    LoginVO login(LoginRequest req);

    /** 按 id 查用户，查不到返回 null（给 order 服务通过 Feign 调用时用） */
    UserVO getById(Long id);

    /**
     * 按 id 批量查用户。给 order 服务查"一批订单对应的用户名"用，
     * 一次调用代替 N 次，避免 N+1 问题。ids 为空时返回空列表。
     */
    List<UserVO> listByIds(List<Long> ids);
}
```

### 3.9 业务实现 UserServiceImpl

`my-study-user/src/main/java/com/ledger/mystudy/user/service/impl/UserServiceImpl.java`

```java
package com.ledger.mystudy.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.JwtUtil;
import com.ledger.mystudy.user.mapper.UserMapper;
import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.entity.User;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;
import com.ledger.mystudy.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 用户业务实现。Controller -> UserService(接口) -> UserServiceImpl(这里) -> UserMapper -> 数据库。
 *
 * @Service：把这个类交给 Spring 管理，成一个 Bean。别的地方写"我需要 UserService"时，
 * Spring 就把这份实例注入进去（所以 Controller 的构造器里要的是接口，拿到的就是这个类的对象）。
 */
@Service
public class UserServiceImpl implements UserService {

    // 日志对象：getLogger 传的是当前类，日志里就会带上类名，一眼看出这条日志是哪个类打的
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    /** BCrypt：同一个密码每次哈希结果都不一样（内置随机盐），校验用 matches，不能自己比字符串 */
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    // 构造器注入：Spring 创建这个 Bean 时，按参数类型找到 userMapper 和 jwtUtil 传进来
    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 注册：查用户名有没有被占用 -> 没有就哈希密码、插入一行，返回数据库生成的新 id。
     * 用户名已存在时抛 BusinessException(4001)，由全局异常处理器转成 {code:4001, msg:"用户名已存在"}。
     */
    @Override
    @Transactional     // 开启事务：方法里只要有一句数据库操作失败抛异常，前面已执行的也一起回滚
    public Long register(RegisterRequest req) {
        // 只打用户名不打密码 —— 日志会被采集、很多人能看，明文密码绝不能进日志
        log.info("[register] 开始注册 username={}", req.username());

        // 1. 查重：LambdaQueryWrapper 用方法引用指定列，避免手写列名写错
        //    User::getUsername 编译期就能检查方法确实存在；拼出来的 SQL 是 SELECT COUNT(*) FROM ms_user WHERE username = ?
        //    selectCount 返回 Long，不是 int
        Long count = userMapper.selectCount(
                // eq(列, 值)：拼出 WHERE username = ?。User::getUsername 是"方法引用"，指代 username 这一列，
                // 比手写字符串 "username" 好：字段改名时这里编译就报错，而字符串要等到运行时才暴露
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));
        // count > 0 说明库里已经有这个用户名了
        if (count > 0) {
            // 记 warn 而不是 info：这是业务上的异常情况（有人重复注册），排查问题时按 warn 级别好搜
            log.warn("[register] 用户名已存在 username={}", req.username());
            throw new BusinessException(4001, "用户名已存在");
        }

        // 2. 组装实体并插入（密码哈希后存库，created_at 由数据库默认值生成）
        //    这里只 new 对象、还没碰数据库，所以 id 目前是 null
        User user = new User();
        user.setUsername(req.username());
        // encode：把明文变成 BCrypt 哈希串（形如 $2a$10$...）。因为每次盐不同，同一个密码两次 encode 结果也不一样
        user.setPassword(PASSWORD_ENCODER.encode(req.password()));
        // 昵称没填（null / 全是空格）就用用户名顶上，保证页面不会显示空名字
        user.setNickname(req.nickname() == null || req.nickname().isBlank() ? req.username() : req.nickname());
        // 邮箱列是 NOT NULL，所以没填时存空串而不是 null，否则插入会报错
        user.setEmail(req.email() == null ? "" : req.email());
        // 新账号默认启用（1），默认未删除（0）；这两个值的含义见 User 实体的字段注释
        user.setEnabled(1);
        user.setDeleted(0);
        // 执行 INSERT：生成的 SQL 只包含上面设过值的字段（没设的 id、createdAt 不出现在语句里，交给数据库自增 / 默认值）
        userMapper.insert(user);

        // insert 后 MyBatis-Plus 把自增主键回填到 user.id
        log.info("[register] 注册成功 username={} id={}", user.getUsername(), user.getId());
        // 返回给 Controller 的就是刚才回填进来的 id
        return user.getId();
    }

    /**
     * 登录：按用户名查库 -> 校验密码 -> 检查账号状态 -> 签发 JWT。
     * 用户名不存在、密码错误、账号被禁用都抛 BusinessException，不会走到签发 token 那一步。
     */
    @Override
    public LoginVO login(LoginRequest req) {
        log.info("[login] 开始登录 username={}", req.username());

        // selectOne：按条件查，期望最多一条。username 列有唯一索引，所以只可能查到 0 条或 1 条
        // 查不到时返回 null（不抛异常），所以下面要先判 null
        User user = userMapper.selectOne(
                // 同 register 里的写法：WHERE username = ?
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));

        // 用户不存在和密码错误返回同一句话，不告诉外部"这个用户名存不存在"
        //    短路求值：user == null 为 true 时后面的 matches 根本不会执行，所以不会空指针。
        //    matches(明文, 哈希)：用哈希串里记着的盐重新算一遍，再和库里的哈希比对
        if (user == null || !PASSWORD_ENCODER.matches(req.password(), user.getPassword())) {
            // 记 warn：登录失败属于要留痕的异常情况。只打用户名，不打密码
            log.warn("[login] 用户名或密码错误 username={}", req.username());
            // 抛业务异常 → GlobalExceptionHandler 接住 → 前端收到 {code:4002, msg:"用户名或密码错误"}
            throw new BusinessException(4002, "用户名或密码错误");
        }
        if (user.getEnabled() == null || user.getEnabled() != 1) {
            // 先判 null 再比数值：enabled 是包装类型 Integer，直接 != 1 拆箱遇到 null 会空指针
            log.warn("[login] 账号已禁用 username={}", req.username());
            // 抛业务异常 → 前端收到 {code:4003, msg:"账号已被禁用"}。密码对了也不让登录
            throw new BusinessException(4003, "账号已被禁用");
        }

        // 签发 JWT：之后请求带着它，网关本地验签即可，不用再来问 user 服务
        //    载荷里放的是用户 id 和用户名（见 common 的 JwtUtil.createToken），不放密码
        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        log.info("[login] 登录成功 username={} id={}", user.getUsername(), user.getId());
        // 三个返回值：token 本身、多少秒后过期（前端据此决定何时重新登录）、用户信息
        return new LoginVO(token, jwtUtil.getExpireSeconds(), toVO(user));
    }

    /**
     * 按 id 查一个用户，查不到（或已逻辑删除）返回 null。
     * 返回的是 UserVO，不带密码；实体转 VO 在下面的 toVO 里做。
     */
    @Override
    public UserVO getById(Long id) {
        // 用 debug 级别：这种高频的查询日志平时不想刷屏，需要时把日志级别调到 debug 就能看到（application.yml 里已开）
        log.debug("[getById] id={}", id);
        User user = userMapper.selectById(id);   // 逻辑删除的用户 MyBatis-Plus 会自动过滤掉
        // 查不到就返回 null，让调用方（Controller）自己决定怎么处理，service 这里不抛异常
        return user == null ? null : toVO(user);
    }

    /**
     * 按 id 批量查用户，返回 VO 列表。ids 为 null 或空时返回空列表。
     * 查询结果不保证顺序和传入的 ids 一致（没有 ORDER BY），调用方别依赖顺序。
     */
    @Override
    public List<UserVO> listByIds(List<Long> ids) {
        log.debug("[listByIds] ids={}", ids);
        // 空集合必须提前返回：传给 in() 会拼出 IN ()，是 SQL 语法错误
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        // 对比 order 服务 XML 里手写的 <foreach>：这里一行就拼出了 WHERE id IN (?, ?, ?)，
        // 简单查询用它更省事；SQL 一复杂（多表、分组、动态排序）还是得写 XML
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().in(User::getId, ids));
        // stream().map(...).toList()：对每个 User 调一次 toVO，收集成新列表。
        // this::toVO 是方法引用，等价于 lambda 写法 u -> toVO(u)
        return users.stream().map(this::toVO).toList();
    }

    /**
     * 实体转 VO（View Object，返回给前端用的对象）。
     * 单独抽成方法：一是避免把 password 带出去，二是字段增减时只改这一处。
     * UserVO 没有 password、deleted、updatedAt 这几项，所以转换时自然就丢掉了。
     */
    private UserVO toVO(User u) {
        // UserVO 是 record 没有 setter，所以用 new 按字段顺序把值一次性传进去。
        // 括号里没有 u.getPassword()：密码就是在这一步被丢掉的，永远不会离开服务
        return new UserVO(u.getId(), u.getUsername(), u.getNickname(), u.getEmail(),
                u.getEnabled(), u.getCreatedAt());
    }
}
```

### 3.10 认证接口 AuthController

`my-study-user/src/main/java/com/ledger/mystudy/user/controller/AuthController.java`

```java
package com.ledger.mystudy.user.controller;

import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录 / 注册。这两个接口在网关的白名单里，不需要 token。
 *
 * 【知识点】几个注解各管什么：
 *   @RestController  = @Controller + @ResponseBody：方法返回的对象直接写成 JSON 放进响应体，不去找 html 页面
 *   @RequestMapping("/auth")  类上的前缀，和方法的 @PostMapping("/login") 拼成完整路径 /auth/login
 *   @Tag / @Operation  只给 Swagger 接口文档看的，对接口运行没有任何影响
 */
@Tag(name = "认证", description = "登录、注册")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    // 声明成依赖但不 new：Spring 启动时会把它注进来（下面构造器里完成）
    private final UserService userService;

    // 构造器注入：只有一个构造器时，Spring 自动用它创建 Bean，不用写 @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 登录：POST /auth/login。校验通过就返回 JWT 和用户信息，失败由全局异常处理器返回错误码。
     */
    @Operation(summary = "登录", description = "校验用户名密码，成功返回 JWT")
    @PostMapping("/login")
    // @Valid：检查 LoginRequest 字段上的校验注解，不通过就抛异常，不会进到方法体里
    // @RequestBody：把请求的 JSON 解析成 LoginRequest 对象
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        // 打 info：登录是关键操作，出了问题要能查到"谁在什么时候尝试登录"。只打用户名，不打密码
        log.info("[AuthController] login username={}", req.username());
        // 具体怎么校验、怎么签发 token 都在 service 里，Controller 只负责接请求、包结果
        // Result.success(...) 包成统一格式 {code:200, msg:"success", data:{...}}，前端按 code 判断成败
        return Result.success(userService.login(req));
    }

    /**
     * 注册：POST /auth/register。成功返回 {id: 新用户id}。
     */
    @Operation(summary = "注册", description = "创建新用户，返回新用户 id")
    @PostMapping("/register")
    // 返回 Map<String, Long>：只需要回一个 id，没必要专门建一个类，用 Map 装就行
    public Result<Map<String, Long>> register(@Valid @RequestBody RegisterRequest req) {
        // 和 login 一样只打用户名，不打密码
        log.info("[AuthController] register username={}", req.username());
        // 交给 service 查重、哈希密码、入库，返回新用户的 id
        Long id = userService.register(req);
        // Map.of：不可变 Map 的简写，序列化成 JSON 就是 {"id": 1}
        return Result.success(Map.of("id", id));
    }
}
```

### 3.11 用户查询接口 UserController

`my-study-user/src/main/java/com/ledger/mystudy/user/controller/UserController.java`

```java
package com.ledger.mystudy.user.controller;

import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.user.model.vo.UserVO;
import com.ledger.mystudy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户查询接口。
 * 既给前端用，也给 ms-order 服务通过 Feign 调用（Feign 需要知道"是谁"时）。
 *
 * 完整路径是 /user/...：前端经网关访问要加前缀，写成 /api/user/1；
 * Feign 调用直接打 user 服务的端口（8081），不带 /api（见 order 服务的 UserClient）。
 */
@Tag(name = "用户", description = "用户信息查询")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    // 构造器注入，和 AuthController 一样
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 按 id 查一个用户：GET /user/1。用户不存在时抛业务异常（code 4004）。
     */
    @Operation(summary = "按 id 查用户", description = "不带密码。order 服务通过 Feign 调的就是这个接口")
    @GetMapping("/{id}")
    // @PathVariable：把路径里的 {id} 那一段取出来，转成 Long 传给参数。
    // 路径上写的不是数字（比如 /user/abc）时类型转换失败，走全局异常处理返回 400
    public Result<UserVO> getById(@PathVariable Long id) {
        // debug 级别：查询接口调得多，平时不想刷屏；application.yml 里把自己的包开成了 debug 所以能看到
        log.debug("[UserController] getById id={}", id);
        // 查不到时 service 返回 null（不抛异常），所以下一行要自己判断
        UserVO user = userService.getById(id);
        // service 查不到返回 null，不抛异常；在这里转成业务异常，前端拿到的是 {code:4004, msg:"用户不存在"}
        //（如果不判断直接返回，前端收到的是 data:null，分不清是"没有这个人"还是"出错了"）
        if (user == null) {
            throw new BusinessException(4004, "用户不存在");
        }
        // 走到这里 user 一定不是 null，包成 {code:200, data:用户信息} 返回
        return Result.success(user);
    }

    /**
     * 按 id 批量查用户：GET /user/batch?ids=1&ids=2&ids=3。一次调用代替 N 次单查。
     */
    @Operation(summary = "按 id 批量查用户", description = "给 order 服务查一批订单的用户名用，一次调用代替 N 次")
    @GetMapping("/batch")
    // @RequestParam：取 URL 问号后面的参数。同名参数出现多次，Spring MVC 自动收成一个 List
    public Result<List<UserVO>> listByIds(@RequestParam List<Long> ids) {
        // 查询接口调得多，用 debug 级别，不刷屏
        log.debug("[UserController] listByIds ids={}", ids);
        // service 返回的已经是 List<UserVO>，直接包进 Result
        return Result.success(userService.listByIds(ids));
    }
}
```

### 3.12 测试接口 TestController

`my-study-user/src/main/java/com/ledger/mystudy/user/controller/TestController.java`

```java
package com.ledger.mystudy.user.controller;

import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 最基础的测试接口，用来验证 Web 层是否正常。
 *
 * 注意：/test/** 不在网关的路由里（网关只转发 /api/user、/api/auth、/api/demo），
 * 所以要直接访问 user 服务：http://localhost:8081/test/hello
 */
@Tag(name = "Test", description = "基础测试接口")
@RestController
@RequestMapping("/test")
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    /**
     * 最简单的 GET 接口：什么参数都不收，返回一句话。服务起来了能访问到它，说明 Web 层没问题。
     */
    @Operation(summary = "Hello", description = "最简单的 GET 接口，验证服务是否启动")
    @GetMapping("/hello")
    public Result<String> hello() {
        log.info("[TestController] hello");
        // java.version 是 JVM 的系统属性，这里只是顺手把 JDK 版本带出来看看
        return Result.success("Hello, Spring Boot " + System.getProperty("java.version"));
    }

    /**
     * 回显参数：GET /test/echo?name=张三 。age 不传就按 18 算。
     */
    @Operation(summary = "回显参数", description = "把传入的参数原样返回")
    @GetMapping("/echo")
    // @RequestParam：从 URL 问号后面取参数。defaultValue = 没传时用的默认值，所以这个参数可以不传
    public Result<Map<String, Object>> echo(@RequestParam String name,
                                            @RequestParam(defaultValue = "18") int age) {
        log.info("[TestController] echo name={} age={}", name, age);
        // 用 Map<String, Object> 是因为值类型不一样（name 是字符串、age 是数字）
        return Result.success(Map.of("name", name, "age", age));
    }

    /**
     * 新增（只是演示，并没有真的存库）：POST /test/add ，请求体 {"name": "xxx", "age": 1}。
     * 用来演示两件事：@Valid 参数校验、业务异常怎么抛。
     */
    @Operation(summary = "新增（演示 POST + 参数校验）", description = "name 不能为空")
    @PostMapping("/add")
    public Result<Map<String, Object>> add(@Valid @RequestBody AddRequest req) {
        log.info("[TestController] add name={} age={}", req.name(), req.age());
        // 演示"业务规则不满足"：参数格式都对，但业务上不允许。抛 BusinessException 后前端收到 {code:4001, msg:...}
        if ("admin".equals(req.name())) {
            throw new BusinessException(4001, "名称不允许为 admin");
        }
        // 没有数据库，拿当前时间戳当假 id 返回，意思一下
        return Result.success(Map.of("id", System.currentTimeMillis(), "name", req.name()));
    }

    /**
     * 列表：返回两条写死的测试数据，前端可以拿它调试表格渲染。
     */
    @Operation(summary = "列表", description = "返回一组固定的测试数据")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        // List.of(...) 创建不可变列表；这里两层 Map 是因为每条数据本身是 {id, name} 一组键值对
        return Result.success(List.of(
                Map.of("id", 1, "name", "张三"),
                Map.of("id", 2, "name", "李四")
        ));
    }

    /**
     * /test/add 的请求体。record 写在类里面（嵌套 record），因为这个结构只有 add 一个接口用，没必要单独建文件。
     */
    public record AddRequest(
            /** 名称。@NotBlank：不能为 null 也不能是空串，不满足就把 message 返回给前端 */
            @NotBlank(message = "name 不能为空") String name,
            /** 年龄，用包装类型 Integer：不传就是 null，不会变成 0 */
            Integer age
    ) {
    }
}
```

### 3.13 配置绑定 AppProperties

`my-study-user/src/main/java/com/ledger/mystudy/user/config/AppProperties.java`

```java
package com.ledger.mystudy.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 【知识点】读取配置的三种方式。
 *
 * yml 里对应的配置（见 application.yml 的 app: 一节）：
 *   app:
 *     name: ms-user-demo
 *     page-size: 20
 *     features: [register, login]
 *
 * 方式一：@Value("${app.name}")             最简单，读单个值，到处都能写
 * 方式二：@ConfigurationProperties          把一组配置整个绑到一个对象上，配置多的时候用这个
 * 方式三：Environment.getProperty("app.name")  编程式读取，平时用得少
 *
 * 推荐用方式二：@Value 散落在几十个类里，改配置名要全文搜；绑成对象只有一个地方写字符串。
 *
 * 【坑】record 做配置类，【不能】加 @Component。record 没有 setter，只能通过构造器绑定；
 * 如果加了 @Component，Spring 会把它当普通组件、用构造器【注入】的方式创建，
 * 于是把参数 String name 当成"要找一个 String 类型的 Bean"，启动直接失败：
 *   AppProperties is annotated with @ConstructorBinding but it is defined as a regular bean
 * 正确做法：不加 @Component，在启动类上写 @ConfigurationPropertiesScan（见 UserApplication）。
 * 如果是普通 class + setter 的写法，则可以加 @Component，两种写法别混。
 */
@ConfigurationProperties(prefix = "app")
// prefix = "app"：只管 yml 里 app. 开头的配置。下面的字段名就是 app. 后面那一截，
// 中划线自动转驼峰：page-size -> pageSize，login-max-retry -> loginMaxRetry
// record 没有构造器之外的 setter，所以 Spring 走"构造器绑定"：按参数名去 yml 里找值，找到就传进构造器
public record AppProperties(
        /** 应用显示名 */
        String name,
        /** 分页默认大小 */
        @DefaultValue("10") int pageSize,
        /** 开启的功能列表 */
        // @DefaultValue：yml 里没配 app.features 时用的默认值
        @DefaultValue({"register", "login"}) java.util.List<String> features,
        /** 嵌套对象：app.security.login-max-retry */
        // 写成另一个 record，Spring 会按 security. 前缀去绑定它里面的字段
        Security security
) {
    /** 嵌套的配置组 */
    // 对应 yml 里 app.security 这一节，调用方式：appProperties.security().loginMaxRetry()
    public record Security(
            // yml 里没配 login-max-retry 时这里是 5。int 是基本类型，所以必须给默认值，否则没配时会报绑定失败
            @DefaultValue("5") int loginMaxRetry
    ) {
    }
}
```

### 3.14 线程池与异步 AsyncConfig

`my-study-user/src/main/java/com/ledger/mystudy/user/config/AsyncConfig.java`

```java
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
```

### 3.15 Bean 生命周期与作用域 BeanLifecycleConfig

`my-study-user/src/main/java/com/ledger/mystudy/user/config/BeanLifecycleConfig.java`

```java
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
    // 方法体就是普通的 new。Bean 的名字默认 = 方法名 demoLifecycleBean，类型 = 返回值类型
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
    // @RequestScope 是 @Scope(value = "request", proxyMode = ...) 的简写，所以下面只写了类名这一个参数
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

        // 注意这个 Bean 同时配了注解和 initMethod，所以 start/stop 两个都会被调。
        // 看启动日志的顺序：@PostConstruct 在前，init-method 在后；销毁时反过来 @PreDestroy 在前
        @PostConstruct
        public void onCreated() {
            log.info("[Bean] DemoLifecycleBean 初始化完成（@PostConstruct）");
        }

        // 由上面 @Bean(initMethod = "start") 指定，容器按方法名字符串找到它来调
        public void start() {
            log.info("[Bean] DemoLifecycleBean start()（init-method）");
        }

        @PreDestroy
        public void onClosing() {
            log.info("[Bean] DemoLifecycleBean 即将销毁（@PreDestroy）");
        }

        // 由 @Bean(destroyMethod = "stop") 指定，应用正常关闭时调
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
        // 两个值都在 new 的时候定下来，之后不变。所以每个请求拿到的是不同的时间 / 不同的 id
        private final LocalDateTime createdAt = LocalDateTime.now();
        // identityHashCode：根据对象在内存里的身份算出的哈希值，不同的对象基本上不一样。用它当"是不是同一个对象"的标记
        private final String id = Integer.toHexString(System.identityHashCode(this));

        // 两个 getter 必须有：外面只能通过方法拿值（代理只拦方法调用，直接读字段会拿到 null，见上面的【坑】）
        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getId() { return id; }
    }

    /** 全局一个实例 */
    public static class SingletonCounter {
        // AtomicInteger：支持多线程安全的加减计数器。普通 int 的 count++ 在并发下会丢数
        private final AtomicInteger count = new AtomicInteger();

        // 先加 1 再返回加完之后的值，所以第一次调用得到 1
        public int next() {
            return count.incrementAndGet();
        }
    }
}
```

### 3.16 依赖注入演示 DiConfig

`my-study-user/src/main/java/com/ledger/mystudy/user/config/DiConfig.java`

```java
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
```

### 3.17 MVC 定制 WebMvcConfig

`my-study-user/src/main/java/com/ledger/mystudy/user/config/WebMvcConfig.java`

```java
package com.ledger.mystudy.user.config;

import com.ledger.mystudy.user.web.LoggingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 【知识点】WebMvcConfigurer —— 定制 Spring MVC 的"官方入口"。
 *
 * Spring Boot 已经把 Spring MVC 配好了，想改其中某一项（加拦截器、跨域、参数转换器、消息转换器、静态资源映射）
 * 不是去改它的配置，而是自己写一个类实现 WebMvcConfigurer，覆盖对应的方法。Boot 会把所有 WebMvcConfigurer 合并起来。
 *
 * 不要用 WebMvcConfigurationSupport：那个会【完全接管】MVC 配置，Boot 的默认配置（Jackson 的 JSON 设置、
 * 静态资源映射等）全部失效。要用就用 WebMvcConfigurer。
 *
 * 拦截器必须在这里 addInterceptor 才生效 —— 这是初学者最常见的"拦截器没反应"的原因。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoggingInterceptor loggingInterceptor;

    // 构造器注入：Spring 会把上面那个 @Component 的拦截器传进来
    public WebMvcConfig(LoggingInterceptor loggingInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
    }

    /**
     * 注册拦截器。Spring 启动时会自动调用这个方法（覆盖的是 WebMvcConfigurer 接口里的默认空实现）。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // addInterceptor(拦截器实例)：注册；后面两句用"."链着写，都是对这个拦截器的补充设置
        registry.addInterceptor(loggingInterceptor)
                .addPathPatterns("/**")                 // 拦哪些路径。/** 表示所有
                .excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**", "/actuator/**");  // 这些不拦
                // 多个拦截器按 add 的顺序执行；也可以用 .order(n) 指定
    }

    /*
     * 跨域也可以在这里配（本项目的跨域统一配在网关，所以这里不启用）：
     *
     * @Override
     * public void addCorsMappings(CorsRegistry registry) {
     *     registry.addMapping("/**")
     *             .allowedOriginPatterns("*")
     *             .allowedMethods("*")
     *             .allowCredentials(true);
     * }
     */
}
```

### 3.18 日志拦截器 LoggingInterceptor

`my-study-user/src/main/java/com/ledger/mystudy/user/web/LoggingInterceptor.java`

```java
package com.ledger.mystudy.user.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 【知识点】拦截器 Interceptor —— Spring MVC 自己的"关卡"。
 *
 * 和过滤器（见 common 的 LoggingFilter）是同一类东西，但归属和位置不同：
 *
 *                      Filter                    Interceptor
 *   ---------------------------------------------------------------
 *   属于            Servlet 规范               Spring MVC
 *   位置            DispatcherServlet 之前      DispatcherServlet 之后
 *   知不知道        不知道                      知道（能拿到 HandlerMethod）
 *     是哪个接口
 *   能拿到          HttpServletRequest          同左，还能拿到 Handler（哪个 Controller 的哪个方法）
 *   典型用途        编码、跨域、Security         登录校验、权限、接口耗时
 *
 * 三个方法的执行时机：
 *   preHandle         Controller 之前。return false 就中断，后面都不执行
 *   postHandle        Controller 之后、渲染响应之前。此时可以改 ModelAndView / 响应头
 *   afterCompletion   整个请求结束后。preHandle 返回 true 就一定会调，适合清理资源
 *
 * 拦截器写完【必须注册】才生效（见 WebMvcConfig），光加 @Component 是没用的。
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    /** 只打日志，不改变请求 */
    public static final String ATTR_INTERCEPTOR_TIME = "interceptorTime";

    /**
     * 请求进入 Controller 之前被调用。这里记下"开始时间"存在请求对象里，afterCompletion 再取出来算耗时。
     * @return true 继续往下走（去执行拦截器链的下一个 / Controller）；false 请求到此为止
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long now = System.currentTimeMillis();
        // setAttribute：往"这一次请求"里塞一个值，同一个请求后面的 preHandle / postHandle / afterCompletion 都能取到。
        // 为什么不存成员变量：拦截器是单例，所有请求共用同一个实例，存成员变量会互相覆盖
        request.setAttribute(ATTR_INTERCEPTOR_TIME, now);

        // handler 就是"将要处理这个请求的东西"，通常是 HandlerMethod（Controller 的某个方法）
        // instanceof HandlerMethod hm 是"模式匹配"：判断类型的同时定义一个变量 hm，成立时才能用
        // getBeanType() 是 Controller 类，getMethod().getName() 是方法名，拼出来像 UserController#getById
        String handlerName = (handler instanceof org.springframework.web.method.HandlerMethod hm)
                ? hm.getBeanType().getSimpleName() + "#" + hm.getMethod().getName()
                : String.valueOf(handler);

        // request.getMethod() 是 GET/POST 这种请求方式，getRequestURI() 是路径（不含问号后面的参数）
        log.info("[Interceptor] preHandle  -> {} {}", request.getMethod(), request.getRequestURI());
        log.info("[Interceptor] 将交给: {}", handlerName);

        // return false 请求到此为止（比如没登录就直接 response 写 401 然后 return false）
        return true;
    }

    /**
     * Controller 执行完、响应还没写完时被调用。本类只打一行日志，没改任何东西。
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           org.springframework.web.servlet.ModelAndView modelAndView) {
        // @RestController 返回的对象已经被 HttpMessageConverter 写进响应体了，modelAndView 通常是 null
        log.info("[Interceptor] postHandle <- {}", request.getRequestURI());
    }

    /**
     * 整个请求彻底结束（响应已经发出去）后被调用，一定执行，适合算耗时、清理资源。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        // 取出 preHandle 存的开始时间。getAttribute 返回 Object，所以下面要判断它是不是 Long
        Object start = request.getAttribute(ATTR_INTERCEPTOR_TIME);
        // instanceof Long t：是 Long 就相减得到耗时；不是（说明没存上）就给 -1 表示"算不出来"
        long cost = (start instanceof Long t) ? System.currentTimeMillis() - t : -1;
        // ex 是 Controller 抛出的、没被处理的异常；被 @ExceptionHandler / 全局异常处理掉的话这里是 null
        log.info("[Interceptor] afterCompletion cost={}ms ex={}", cost,
                ex == null ? "无" : ex.getClass().getSimpleName());
    }
}
```

### 3.19 知识点演示接口 DemoController

`my-study-user/src/main/java/com/ledger/mystudy/user/demo/DemoController.java`

```java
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
    // 参数 1、2：读配置的方式二（AppProperties）和方式三（Environment），见上面字段处的说明
    public DemoController(AppProperties appProperties,
                          Environment env,
                          // 参数 3、4：作用域演示用。singletonCounter 是全局只有一个的计数器；
                          // requestScopedBean 是 request 作用域的 Bean，注入进来的其实是代理（见上面字段处的说明）
                          BeanLifecycleConfig.SingletonCounter singletonCounter,
                          BeanLifecycleConfig.RequestScopedBean requestScopedBean,
                          // 参数 5：DemoListener 里有 @Async 方法 asyncTask，/demo/async 接口用它发起异步任务
                          // 参数 6：DiConfig 里的 InjectService，/demo/di 接口演示依赖注入靠的就是它
                          DemoListener demoListener,
                          DiConfig.InjectService injectService) {
        // 构造器方法体：把参数挨个赋给上面声明的成员变量。字段是 final 的，赋完这一次就不会再变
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
        // 包装成统一格式返回。三个值应该完全一样，不一样说明哪一项配置写错了
        return Result.success(data);
    }

    /**
     * 对比 singleton 和 request 两种作用域：多刷几次，singleton 的计数一直涨，request 的 id 每次都变。
     */
    @Operation(summary = "Bean 作用域：singleton vs request",
            description = "多刷几次：singleton 计数一直累加；request 每次都是新对象（id 不同）")
    @GetMapping("/scope")
    public Result<Map<String, Object>> scope() {
        // LinkedHashMap：保持放入顺序。返回给前端时字段顺序和这里 put 的顺序一致，比 HashMap 的乱序好读
        Map<String, Object> data = new LinkedHashMap<>();
        // singletonCounter 全局只有一个实例，next() 每调一次 +1 并返回。所以多刷几次，这个数会一直涨
        data.put("singleton第几次调用", singletonCounter.next());
        // 下面两行取的是"当前这次请求"那个对象的 id 和创建时间。requestScopedBean 是代理，
        // 调方法时它才去当前请求里找到真正的对象。每来一个新请求都是新对象，所以这两个值每次都变
        // 注意这里必须调 getter 方法：requestScopedBean 是代理，直接读字段拿不到值（见 BeanLifecycleConfig 的说明）
        data.put("request对象的id", requestScopedBean.getId());
        // getCreatedAt() 返回 LocalDateTime，toString() 转成文字（如 2026-12-10T10:20:30.123）才能直接放进返回结果
        data.put("request对象创建于", requestScopedBean.getCreatedAt().toString());
        // 包装成统一格式返回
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
        // 装返回结果的容器。LinkedHashMap 保持放入顺序，前端看到的字段顺序和下面 put 的顺序一致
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
        // 记下进方法的时间（毫秒时间戳），最后用它算这个接口一共花了多久
        long start = System.currentTimeMillis();
        // 和上面 async() 一样发起异步任务，拿到"以后取结果的凭证"。这一行本身不卡，立刻返回
        CompletableFuture<String> future = demoListener.asyncTask("export");
        // get() 返回的是任务的结果（asyncTask 里 completedFuture 包的那个字符串）
        String result = future.get();        // 阻塞，最多等 2 秒
        // 装返回结果的容器
        Map<String, Object> data = new LinkedHashMap<>();
        // 任务算出来的结果，这里是 "done:export"
        data.put("result", result);
        // 当前时间 - 进方法时记的 start = 一共花了多少毫秒（任务里 sleep 2 秒，所以结果在 2000 左右）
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
        // 起个短别名，下面连续调它 6 次，写 service.xxx() 比 injectService.xxx() 短
        var service = injectService;
        // 装返回结果的容器。LinkedHashMap 保持放入顺序，前端看到的字段顺序和下面 put 的顺序一致
        Map<String, Object> data = new LinkedHashMap<>();
        // 同一个 Notifier 接口有两个实现（邮件 / 短信）。这一行不指定名字，InjectService 内部用的是 @Primary 那个 → 返回"邮件通知: hello"
        data.put("默认注入(@Primary)", service.notifyByDefault("hello"));
        // 这一行 InjectService 内部用的是 @Qualifier("smsNotifier") 指定的那个 → 返回"短信通知: hello"
        data.put("指定名字(@Qualifier)", service.notifyBySms("hello"));
        // 第一次调它时 LazyBean 才被创建，返回创建时间。如果是第一次调，控制台会同时打出 "[Bean] LazyBean 创建了"
        data.put("懒加载Bean创建于", service.touchLazy());
        // 字段里注入的 prototype 只注入一次：多刷几次这个 id 不变。用 ObjectProvider 每次取才是新对象
        data.put("字段里的prototype-id", service.prototypeInFieldId());
        // 下面两个各取一次，所以两个 id 不一样
        // 每调一次 newPrototypeId()，InjectService 都通过 ObjectProvider 现创建一个 PrototypeBean，返回它的"身份证号"
        data.put("每次新取的prototype-id-1", service.newPrototypeId());
        // 再取一次 → 又是一个新对象，id 和上一行不同。和上面"字段里的"对比：那个多刷几次也不变
        data.put("每次新取的prototype-id-2", service.newPrototypeId());
        // 纯说明文字，方便看返回结果时对照理解
        data.put("说明", "新取的两个 id 每次都不同；'字段里的'多刷几次接口也不变 -> 字段注入只发生一次");
        // 包装成统一格式返回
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
        // 字符串比较要写 "常量".equals(变量)，不能写 type.equals("business")：type 是 null 时前者是 false，后者会空指针
        if ("business".equals(type)) {
            // 业务异常：消息是给用户看的，处理器会把 msg 原样返回给前端
            throw new com.ledger.mystudy.common.BusinessException(4001, "这是业务异常，消息可以直接给前端看");
        }
        // 未知异常：落进兜底的 handleOther，前端只看到"系统繁忙"，完整堆栈打在服务端日志里
        throw new IllegalStateException("这是没预料到的异常，前端只会看到'系统繁忙'，堆栈在日志里");
    }
}
```

### 3.20 事件/定时/异步 DemoListener

`my-study-user/src/main/java/com/ledger/mystudy/user/demo/DemoListener.java`

```java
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
```

### 3.21 Stream 示例 StreamDemo

`my-study-user/src/main/java/com/ledger/mystudy/user/demo/StreamDemo.java`

```java
package com.ledger.mystudy.user.demo;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Stream 入门：从最普通的字符串开始，一步一步加难度。
 * <p>
 * 【怎么看到输出】
 * 在 IDEA 里打开这个文件，点 main 方法左边的绿色三角 → Run 'StreamDemo.main()'，
 * 下面的 Run 窗口就是全部结果。不用启动服务、不用调接口。
 * 命令行也行：java -cp target/classes com.ledger.mystudy.user.demo.StreamDemo
 * <p>
 * 【为什么先讲字符串】
 * 字符串是你最熟的东西，"筛选、转换、排序"一看就懂，不会被实体类字段拦住。
 * 等字符串玩明白了，第 4 步换成对象集合，写法一模一样。
 * <p>
 * 【一句话原理】
 * stream() 是"打开水管"，filter/map/sorted 是"接在管子上的加工段"，
 * toList/forEach/count 是"最后的水龙头"——不打开水龙头，前面接多少段都不会流一滴水。
 */
public class StreamDemo {

    public static void main(String[] args) {
        // 想看哪一步就把哪一行前面的 // 去掉。现在只开着第 1 步
        step1_字符串流最基础();
//        step2_字符串常用操作();
//        step3_数字流();
//        step4_对象集合();
//        step5_一条规矩();
//        System.out.println();
//        System.out.println("全部演示结束。");
    }

    /**
     * 小节标题，让控制台输出有条理
     */
    private static void title(String text) {
        System.out.println();
        System.out.println("========== " + text + " ==========");
    }

    // ==================================================================
    // 第 1 步：字符串流，一个 filter 一个 forEach，就这两个
    // ==================================================================
    private static void step1_字符串流最基础() {
        title("第 1 步  字符串流最基础");
        // List.of(...)：快速造一个不可变的列表
        List<String> names = List.of("张三", "李四", "王五", "赵六");
        System.out.println("数据：4 个名字 " + names);

        // 老写法：for 循环 + if
        System.out.println();
        System.out.println("老写法（for 循环）—— 找姓张的：");
        // 增强 for：挨个把 names 里的元素取出来，每取一个叫它 name
        for (String name : names) {
            // startsWith("张")：判断这个字符串是不是以"张"开头，是就是姓张
            if (name.startsWith("张")) {
                System.out.println("    找到了 " + name);
            }
        }

        // 新写法：流。filter = 筛选条件，forEach = 对每个结果做什么
        System.out.println("新写法（流）—— 同样的活：");
        // name -> name.startsWith("张") 是 lambda：左边 name 是当前这个元素，右边是判断结果（true 留下 / false 丢掉）
        names.stream()
                .filter(name -> name.startsWith("张"))     // 留下姓张的
                .forEach(name -> System.out.println("    找到了 " + name));  // 每个都打印

        System.out.println("两段结果一模一样。流只是把\"筛选\"和\"打印\"分开写成两步，读起来像一句话。");

        // ---- 下面全是"同一个东西的另一种写法"，看不看都不影响理解 ----
        // 方法引用 :: 的规矩只有一条：把参数【原样】转给后面的方法。
        // 所以 name -> System.out.println(name) 可以写成 System.out::println，
        // 但 name -> System.out.println("找到了" + name) 不行——多了一步拼字符串，:: 不管这个。
        System.out.println();
        System.out.println("写法 2：拼接留在 map 里，打印用 System.out::println");
        // 这里打印的是名字本身（没拼"找到了"），所以参数能原样交给 println，才能用 ::
        names.stream()
                .filter(n -> n.startsWith("张"))
                .forEach(System.out::println);

        System.out.println("写法 3：连条件也写成方法，用 类名::方法名");
        // StreamDemo::姓张 指向下面那个 姓张(String) 方法，filter 对每个元素调它一次
        names.stream()
                .filter(StreamDemo::姓张)
                .forEach(System.out::println);
    }

    /**
     * 给 StreamDemo::姓张 用的：判断是不是姓张
     */
    // 方法名可以用中文，是合法的 Java 标识符
    private static boolean 姓张(String name) {
        return name.startsWith("张");
    }

    /**
     * 给 StreamDemo::printFound 用的：打印一条找到的
     */
    // 目前上面的代码没有引用它，留着当"类名::方法名"写法的备选例子
    private static void printFound(String name) {
        System.out.println("    找到了 " + name);
    }

    // ==================================================================
    // 第 2 步：字符串常用操作，每行一个操作 + 打印结果，边看边对
    // ==================================================================
    private static void step2_字符串常用操作() {
        title("第 2 步  字符串常用操作（每行都能单独用）");
        List<String> names = List.of("张三", "李四", "王五", "赵六", "张三丰");
        System.out.println("数据：" + names);

        // filter：按条件留
        System.out.println("filter 只要姓张的      -> "
                + names.stream().filter(n -> n.startsWith("张")).toList());

        // map：把每个元素变成另一样东西（这里名字 → 几个字）
        System.out.println("map 每个名字几个字      -> "
                + names.stream().map(String::length).toList());

        // distinct：去重
        System.out.println("distinct 去重           -> "
                + names.stream().distinct().toList());

        // sorted：排序（默认字典序）
        System.out.println("sorted 字典序           -> "
                + names.stream().sorted().toList());

        // sorted + Comparator：按自己的规则排（字数少的在前）
        System.out.println("sorted 按字数排         -> "
                + names.stream().sorted(Comparator.comparingInt(String::length)).toList());

        // limit / skip：取前几个 / 跳过前几个
        System.out.println("limit 取前 2 个         -> " + names.stream().limit(2).toList());
        System.out.println("skip 跳过前 2 个        -> " + names.stream().skip(2).toList());

        // count：算个数
        System.out.println("count 一共几个          -> " + names.stream().count());

        // anyMatch / allMatch：判断"有没有" / "是不是都"
        System.out.println("anyMatch 有姓张的吗     -> " + names.stream().anyMatch(n -> n.startsWith("张")));
        System.out.println("allMatch 都姓张吗       -> " + names.stream().allMatch(n -> n.startsWith("张")));

        // joining：拼成一个字符串，第二个参数是中间的分隔符
        System.out.println("joining 拼起来          -> "
                + names.stream().collect(Collectors.joining("、", "【", "】")));

        // 串起来：筛选 → 去重 → 排序 → 收集，这就是真实项目里的写法
        System.out.println("串起来 filter+distinct+sorted -> "
                + names.stream()
                .filter(n -> n.length() >= 2)
                .distinct()
                .sorted()
                .toList());
    }

    // ==================================================================
    // 第 3 步：数字。为什么金额不能用 double
    // ==================================================================
    private static void step3_数字流() {
        title("第 3 步  数字流：求和 / 最大 / 平均 / 金额精度");
        List<Integer> nums = List.of(3, 1, 4, 1, 5, 9, 2, 6);
        System.out.println("数据：" + nums);

        // mapToInt：把 Stream<Integer> 变成 IntStream（专门装 int 的流），这样才有 sum/max/average 这些方法
        // max / average 返回的是 Optional（"可能有值也可能没有"，比如流是空的），orElse(0) = 没有就取 0
        System.out.println("sum 求和        -> " + nums.stream().mapToInt(Integer::intValue).sum());
        System.out.println("max 最大值      -> " + nums.stream().mapToInt(Integer::intValue).max().orElse(0));
        System.out.println("average 平均    -> " + nums.stream().mapToInt(Integer::intValue).average().orElse(0));
        // range(1, 5) 生成 1,2,3,4（含头不含尾）；boxed() 把 int 包回 Integer 才能放进 List
        System.out.println("IntStream.range(1,5) 造 1~4 -> " + IntStream.range(1, 5).boxed().toList());

        System.out.println();
        System.out.println("金额为什么不能用 double：");
        // mapToDouble：把流变成专门装 double 的流，这样才有 sum()。结果本该是 0.6，实际是 0.6000000000000001
        double d = List.of(0.1, 0.2, 0.3).stream().mapToDouble(Double::doubleValue).sum();
        System.out.println("    double 相加 0.1+0.2+0.3 -> " + d + "    <- 见鬼了吧");
        // reduce(起始值, 怎么合并)：从 BigDecimal.ZERO（0）开始，每次拿"累计值"和"当前金额"相加。
        // BigDecimal::add 就是 (a, b) -> a.add(b)。注意 BigDecimal 一定要用字符串构造，用 new BigDecimal(0.1) 一样有误差
        BigDecimal b = List.of(new BigDecimal("0.1"), new BigDecimal("0.2"), new BigDecimal("0.3"))
                .stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("    BigDecimal 相加         -> " + b);
        System.out.println("    结论：金额一律 BigDecimal，求和用 reduce(BigDecimal.ZERO, BigDecimal::add)");
    }

    // ==================================================================
    // 第 4 步：对象集合。写法跟字符串完全一样，只是 lambda 里取字段
    // ==================================================================

    /**
     * 演示用订单：故意只留 3 个字段，别被真实实体那 30 个字段劝退
     */
    record Order(long userId, String product, BigDecimal amount) {
    }

    private static void step4_对象集合() {
        title("第 4 步  对象集合（订单），写法跟字符串一模一样");
        // 故意让 userId 为 1 和为 2 的各下两单，方便下面看分组求和
        List<Order> orders = List.of(
                new Order(1, "遮光窗帘", new BigDecimal("128.50")),
                new Order(1, "纱帘", new BigDecimal("68.00")),
                new Order(2, "遮光窗帘", new BigDecimal("128.50")),
                new Order(2, "罗马杆", new BigDecimal("39.90")));
        System.out.println("数据：4 条订单，2 个用户，\"遮光窗帘\"出现两次（故意留的重复）");

        // 筛选：跟字符串的 filter 一模一样，只是条件是取字段
        System.out.println("filter 只要 1 号用户的单 -> "
                + orders.stream().filter(o -> o.userId() == 1).map(Order::product).toList());

        // map 取某一列：相当于 SQL 的 SELECT product
        System.out.println("map 取出产品名这一列    -> "
                + orders.stream().map(Order::product).toList());

        // 按用户分组求和：这就是 SQL 的 GROUP BY userId + SUM(amount)
        Map<Long, BigDecimal> sumByUser = orders.stream().collect(Collectors.groupingBy(
                Order::userId,                                        // 按什么分组
                TreeMap::new,                                         // 结果用 TreeMap，key 有序
                Collectors.reducing(BigDecimal.ZERO, Order::amount, BigDecimal::add)));  // 组内干什么
        System.out.println("groupingBy 按用户求和   -> " + sumByUser);

        // 列表转 Map：产品名 → 金额。有重复 key 必须给第三个参数说明留哪个，否则抛异常
        // toMap(取什么当key, 取什么当value, key重复了怎么办)。(a, b) -> a = 留先出现的那条
        Map<String, BigDecimal> priceMap = orders.stream()
                .collect(Collectors.toMap(Order::product, Order::amount, (a, b) -> a));
        System.out.println("toMap 产品 -> 金额      -> " + priceMap);

        // 总金额：金额求和只有这一种写法是对的
        System.out.println("总金额                  -> "
                + orders.stream().map(Order::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // ==================================================================
    // 第 5 步：只剩一条必须记住的规矩
    // ==================================================================
    private static void step5_一条规矩() {
        title("第 5 步  一条流只能用一次");
        List<String> names = List.of("张三", "李四");

        var stream = names.stream();
        // count() 是"终结操作"，流一到这一步就算用完了
        System.out.println("第一次 count -> " + stream.count());
        try {
            // 对同一个流再用一次终结操作 -> 抛 IllegalStateException，被下面接住
            System.out.println("第二次 count -> " + stream.count());
        } catch (IllegalStateException e) {
            System.out.println("第二次 count -> 报错：" + e.getMessage());
        }
        System.out.println("结论：流用完就报废，要再用就重新 names.stream()，别存成变量反复用。");
    }
}
```

### 3.22 配置文件 application.yml

`my-study-user/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: ms-user                       # 服务名：注册到 Nacos 的名字，别的服务按这个名字找到我
                                        # （order 调它用 @FeignClient("ms-user")，网关转发用 lb://ms-user，改了要一起改）

  autoconfigure:                       # 控制自动配置：这里是"排除"某个自动配置类
    # 排除 Boot 默认的数据源自动配置。它只认 spring.datasource.*，不认识下面的 mysql.master.*，
    # 但只要 classpath 有 JDBC 驱动就会注册一个叫 dataSource 的空连接池，和 common 里自定义的 dataSource 重名冲突。
    exclude:
      - org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration

  cloud:                               # Spring Cloud 相关配置
    nacos:
      discovery:                       # 服务【注册与发现】：把本服务地址登记到 Nacos，并能查到别的服务
        server-addr: ${NACOS_ADDR:10.244.0.1:8848}   # Nacos 注册中心地址（环境变量 NACOS_ADDR 可覆盖）
        namespace: ${NACOS_NAMESPACE:dev}            # 命名空间：dev / prod 隔离，不同环境的服务互相看不见
        username: ${NACOS_USERNAME:nacos}            # Nacos 登录用户名（Nacos 开了鉴权，不配会注册失败）
        password: ${NACOS_PASSWORD:biaoge666}        # Nacos 登录密码

  datasource:
    # 读取自定义 mysql.master.* 配置，由 common 的 DataSourceConfig 组装成 HikariCP 数据源
    # （spring.datasource.* 不直接写，方便以后加从库/多数据源）
    # 注意：这个节点下面【没有任何配置】。Boot 默认的数据源只认 spring.datasource.*，
    # 而本项目连库配置写的是下面的 mysql.master.*（想看默认写法可参考 Boot 文档的 spring.datasource.*）

server:                                # 内嵌 Web 服务器（Tomcat）配置
  port: 8081                           # 本服务监听端口。网关是 8080，order 是 8082，三个不能重复

# 数据库配置（自定义节点，不是 Spring Boot 官方配置：由 common 的 MysqlProperties 读取）
mysql:
  master:                              # 主库。名字随项目定，叫 slave 就能再加一个从库
    address: ${MYSQL_ADDR:10.244.0.1}       # 数据库服务器地址
    port: 3306                              # 数据库端口号
    username: ${MYSQL_USER:root}            # 连接用户名
    password: ${MYSQL_PASSWORD:biaoge666}   # 连接密码
    database: ${MYSQL_DATABASE:test}         # 学习专用表建在 test 库，不碰 ledger 等业务库

    # 下面三个是超时（都带单位，s = 秒，m = 分钟，h = 小时），由 DataSourceConfig 转成毫秒使用：
    #   timeout     建立数据库连接的超时，同时也是"从连接池借一个连接"的等待上限
    #   readTimeout 连上后等数据库返回数据（socket 读）的超时；写操作超时并没有单独配，共用这个值
    #   writeTimeout 预留给写操作超时；目前代码没有读取它，写了也不生效
    timeout: 5s                    # 连接超时时间（MySQL 驱动支持）
    readTimeout: 5s                # 读操作超时时间（MySQL 驱动支持）
    writeTimeout: 5s               # 写操作超时时间（MySQL 驱动支持）

    # 下面四个是连接池（HikariCP）参数：池子里的连接是复用的，用完归还，不用每次新建
    # 对照 DataSourceConfig 里的赋值：maxIdleConns -> minimumIdle（最少保留的空闲连接数），
    # maxOpenConns -> maximumPoolSize（连接池上限，满了就得排队等），
    # connMaxLifetime -> maxLifetime（连接最多存活多久，到点后归还时被关闭，下次再新建替换），
    # connMaxIdleTime -> idleTimeout（连接闲置多久后被回收，直到只剩 maxIdleConns 个）
    maxIdleConns: 10               # 连接池中最大空闲连接数
    maxOpenConns: 100              # 连接池中最大打开连接数
    connMaxLifetime: 1h            # 连接最大生命周期，超过该时间连接会被关闭重建
    connMaxIdleTime: 10m           # 连接最大空闲时间，超过该时间连接会被关闭重建

# MyBatis-Plus：操作数据库的 ORM 框架（MyBatis 的增强版，单表增删改查不用写 SQL）
mybatis-plus:
  configuration:                      # MyBatis 本身的运行行为
    map-underscore-to-camel-case: true     # 数据库下划线列名 user_name 自动映射到 Java 驼峰属性 userName
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl   # 控制台打印执行的 SQL（学习用，生产去掉）
  global-config:                      # MyBatis-Plus 的全局配置（开头没有 mybatis-plus.，别和 configuration 搞混）
    db-config:
      logic-delete-field: deleted          # 逻辑删除字段名。标了它之后：调用删除方法只把 deleted 改成 1，查询自动加上 deleted = 0
      logic-delete-value: 1                 # "已删除"用哪个值表示
      logic-not-delete-value: 0             # "未删除"用哪个值表示

# JWT（登录成功后签发 token；网关用同一个密钥校验）
jwt:
  secret: ${JWT_SECRET:my-study-jwt-secret-key-must-be-at-least-32-bytes-long}   # 至少 32 字节（HS256 要求）；这是签名密钥，网关用同一个密钥校验
  expire-minutes: 120                     # token 有效期（分钟），120 = 2 小时

# 自定义配置。演示三种读取方式（@Value / @ConfigurationProperties / Environment），见 config/AppProperties
app:                                      # 整个节点是自定义的，Spring 不认识它，靠代码主动来读
  name: ms-user-demo                      # 字符串值
  page-size: 20                           # 数字值（中划线写法，绑定时自动对应驼峰属性 pageSize）
  features:                               # 列表写法：- 开头的每一项是一个元素
    - register
    - login
  security:                               # 嵌套对象
    login-max-retry: 5                    # 最大登录重试次数（演示用，代码里没有真正限制）

# Swagger / OpenAPI 文档（springdoc：扫描 Controller 自动生成接口文档 + 提供调试页面）
springdoc:
  api-docs:
    path: /v3/api-docs                    # 接口描述数据（JSON）的访问地址
  swagger-ui:
    path: /swagger-ui.html                # 调试页面的入口地址，访问后会跳到 /swagger-ui/index.html
    operations-sorter: method     # 接口按请求方式分组排序
    tags-sorter: alpha            # 标签按字母排序

logging:
  level:                       # 按包名设置日志级别：debug 信息最详细，一般开发时用
    com.ledger.mystudy: debug     # 打印自己代码的 debug 日志，方便学习时看调用过程
    # 想看 Spring MVC 自己怎么处理一个请求（遍历 HandlerMapping 找接口、执行拦截器链），打开下面这行：
    # org.springframework.web.servlet: trace
```

### 3.23 模块依赖 pom.xml

`my-study-user/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- 用户服务：可独立运行的 Spring Boot 应用 -->
    <!-- parent：继承根 pom（my-study），版本号、依赖版本管理都从它那里来 -->
    <parent>
        <groupId>com.ledger</groupId>
        <artifactId>my-study</artifactId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>

    <!-- 子模块坐标 = 父 groupId + 这里的 artifactId + 父 version -->
    <artifactId>my-study-user</artifactId>
    <name>my-study-user</name>
    <description>用户服务</description>

    <dependencies>
        <!-- 本项目公共模块：Result 统一返回、全局异常处理、数据源、JWT 工具、Swagger 配置都在里面。
             版本由根 pom 的 dependencyManagement 锁定为 ${project.version} -->
        <dependency>
            <groupId>com.ledger</groupId>
            <artifactId>my-study-common</artifactId>
        </dependency>

        <!-- Nacos 注册中心客户端：启动时把本服务注册到 Nacos -->
        <!-- 版本来自根 pom 导入的 spring-cloud-alibaba-dependencies -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>

        <!-- MyBatis-Plus：ORM，做数据库增删改查 -->
        <!-- spring-boot3-starter 是给 Boot 3 用的 starter：自动配置 SqlSessionFactory，并扫描 Mapper 接口 -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>

        <!-- 只用它的 BCryptPasswordEncoder 做密码哈希。
             注意是 spring-security-crypto（单独的加密工具包），不是 spring-boot-starter-security，
             后者会给所有接口加上登录拦截 -->
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>

        <!-- 测试支持（JUnit 5、Spring Test 等），只在 src/test 里可用 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <!-- Actuator：生产运维端点，如 /actuator/health（健康检查，K8s / 容器探针用它判断服务是否存活）、
             /actuator/info。目前只引入了依赖，端点暴露和 details 还没在 yml 里配置 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- 继承根 pom 的 Spring Boot 打包插件，这里重新声明是为了强调：本模块要打成可执行 jar
                 （java -jar target/my-study-user-0.0.1-SNAPSHOT.jar 即可启动） -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

文档结束。
