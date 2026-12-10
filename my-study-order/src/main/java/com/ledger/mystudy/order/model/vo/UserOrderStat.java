package com.ledger.mystudy.order.model.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 按用户统计的订单汇总，对应 OrderMapper.xml 里的 selectUserOrderStats。
 *
 * 前五个属性名必须和 SQL 里的列别名完全一致（userId / totalCount / totalAmount ...），MyBatis 靠名字自动映射。
 * 聚合查询的结果不是一张表的某一行，所以不能复用 Order 实体，单独建一个类来接。
 *
 * username 在 SQL 里查不到（ms_order 表只有 user_id），由 OrderServiceImpl 调 user 服务后填进来。
 * 但注意：record 没有无参构造器和 setter，MyBatis 走的是"构造器自动映射"，要求结果集的列数 = 组件数。
 * 所以 SQL 里必须有一列和这个组件对应（XML 里用 NULL AS username 占位），少一列映射就直接报错。
 * 映射出来先保持 null，Service 再填真实值。
 */
public record UserOrderStat(
        /** 被统计的用户 id */
        Long userId,
        /** 订单总数（含已取消） */
        Long totalCount,
        /** 订单金额合计 */
        BigDecimal totalAmount,
        /** 其中已支付的金额合计 */
        BigDecimal paidAmount,
        /** 最近一次下单时间 */
        LocalDateTime lastOrderTime,
        /** 来自 ms-user 服务（Feign），不是本服务数据库里的字段 */
        String username
) {
}
