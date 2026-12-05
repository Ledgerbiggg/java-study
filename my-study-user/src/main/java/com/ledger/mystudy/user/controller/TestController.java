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
 */
@Tag(name = "Test", description = "基础测试接口")
@RestController
@RequestMapping("/test")
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    @Operation(summary = "Hello", description = "最简单的 GET 接口，验证服务是否启动")
    @GetMapping("/hello")
    public Result<String> hello() {
        log.info("[TestController] hello");
        return Result.success("Hello, Spring Boot " + System.getProperty("java.version"));
    }

    @Operation(summary = "回显参数", description = "把传入的参数原样返回")
    @GetMapping("/echo")
    public Result<Map<String, Object>> echo(@RequestParam String name,
                                            @RequestParam(defaultValue = "18") int age) {
        log.info("[TestController] echo name={} age={}", name, age);
        return Result.success(Map.of("name", name, "age", age));
    }

    @Operation(summary = "新增（演示 POST + 参数校验）", description = "name 不能为空")
    @PostMapping("/add")
    public Result<Map<String, Object>> add(@Valid @RequestBody AddRequest req) {
        log.info("[TestController] add name={} age={}", req.name(), req.age());
        if ("admin".equals(req.name())) {
            throw new BusinessException(4001, "名称不允许为 admin");
        }
        return Result.success(Map.of("id", System.currentTimeMillis(), "name", req.name()));
    }

    @Operation(summary = "列表", description = "返回一组固定的测试数据")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(List.of(
                Map.of("id", 1, "name", "张三"),
                Map.of("id", 2, "name", "李四")
        ));
    }

    public record AddRequest(
            @NotBlank(message = "name 不能为空") String name,
            Integer age
    ) {
    }
}
