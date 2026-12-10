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
