package com.ledger.mystudy.order.model.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情，返回给前端。
 *
 * username 不是从 ms_order 表读的（表里只有 user_id），
 * 而是 order 服务通过 Feign 调用 user 服务拿到的 —— 两个服务各管各的数据，接口处拼装。
 */
public record OrderVO(
        Long id,
        String orderNo,
        Long userId,
        /** 来自 ms-user 服务（Feign），不是本服务数据库里的字段 */
        String username,
        String productName,
        BigDecimal amount,
        Integer status,
        LocalDateTime createdAt
) {
}
