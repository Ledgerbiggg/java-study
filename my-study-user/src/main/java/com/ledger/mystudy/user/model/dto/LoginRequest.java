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
