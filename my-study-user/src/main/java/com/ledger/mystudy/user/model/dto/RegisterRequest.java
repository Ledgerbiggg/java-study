package com.ledger.mystudy.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求
 */
public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 32, message = "用户名长度 3~32")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能是字母、数字、下划线")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 64, message = "密码长度 6~64")
        String password,

        @Size(max = 64, message = "昵称最长 64")
        String nickname,

        @Size(max = 128, message = "邮箱最长 128")
        @jakarta.validation.constraints.Email(message = "邮箱格式不对")
        String email
) {
}
