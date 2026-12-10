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
