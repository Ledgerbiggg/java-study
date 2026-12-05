package com.ledger.mystudy.order.model.vo;

import java.util.List;

/**
 * 分页结果，返回给前端。
 *
 * 不直接把 MyBatis-Plus 的 IPage 丢给前端：那是持久层框架的类型，一旦换成别的框架前端也得跟着改。
 * 在 Service 层把它转成这个普通的 record，前端只依赖这个。
 */
public record PageResult<T>(
        /** 当前页的数据 */
        List<T> records,
        /** 符合条件的总条数（不是当前页的条数） */
        long total,
        /** 当前页码，从 1 开始 */
        long current,
        /** 每页条数 */
        long size,
        /** 总页数 */
        long pages
) {
}
