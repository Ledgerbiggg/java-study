package com.ledger.mystudy.order.model.query;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表的查询条件。所有字段都可以为 null，为 null 表示"不按这个条件筛"。
 *
 * 为什么要单独建一个类：前端可能同时传 userId、status、金额区间、时间区间等好几个条件，
 * 一个个写成方法参数会很长，而且以后加条件就得改方法签名。包成一个对象，加字段不影响接口。
 */
public record OrderQuery(

        /** 按下单用户筛 */
        Long userId,

        /** 按状态筛：0 待支付 1 已支付 2 已取消 */
        Integer status,

        /** 按商品名模糊匹配 */
        String productName,

        /** 金额下限（含） */
        BigDecimal minAmount,

        /** 金额上限（含） */
        BigDecimal maxAmount,

        /** 下单时间下限（含） */
        LocalDateTime beginTime,

        /** 下单时间上限（不含） */
        LocalDateTime endTime
) {
        // record 不用写构造器：上面的 () 里列的就是构造参数，new OrderQuery(...) 时按这个顺序传
        // 也不用写 getter：取值写成 query.status()，带括号，和普通类的 getStatus() 不一样
}
