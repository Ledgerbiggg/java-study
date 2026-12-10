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
