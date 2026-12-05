package com.ledger.mystudy.user.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录成功后返回的内容
 */
@Schema(description = "登录结果")
public record LoginVO(
        @Schema(description = "JWT 令牌，后续请求放在请求头 Authorization: Bearer <token>")
        String token,

        @Schema(description = "过期时间（秒）") Long expiresIn,
        UserVO user
) {
}
