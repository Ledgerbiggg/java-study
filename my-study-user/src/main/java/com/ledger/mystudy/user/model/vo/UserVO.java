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
