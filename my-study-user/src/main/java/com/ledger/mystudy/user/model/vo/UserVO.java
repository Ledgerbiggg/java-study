package com.ledger.mystudy.user.model.vo;

import java.time.LocalDateTime;

/**
 * 返回给前端的用户信息。注意：没有 password 字段，密码永远不出服务。
 */
public record UserVO(
        Long id,
        String username,
        String nickname,
        String email,
        Integer enabled,
        LocalDateTime createdAt
) {
}
