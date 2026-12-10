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
        /** 订单 id（数据库主键） */
        Long id,
        /** 订单号，对外展示用。前端用它在详情页、支付接口里定位订单 */
        String orderNo,
        /** 下单用户的 id */
        Long userId,
        /** 来自 ms-user 服务（Feign），不是本服务数据库里的字段 */
        // user 服务挂了或查不到时，这里是 null，订单照常返回
        String username,
        /** 商品名 */
        String productName,
        /** 订单金额 */
        BigDecimal amount,
        /** 订单状态：0 待支付 1 已支付 2 已取消 */
        Integer status,
        /** 下单时间 */
        LocalDateTime createdAt
) {
}
