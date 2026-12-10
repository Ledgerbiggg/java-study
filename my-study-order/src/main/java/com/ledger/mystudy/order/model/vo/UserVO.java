package com.ledger.mystudy.order.model.vo;

import java.time.LocalDateTime;

/**
 * 用户信息 —— order 服务自己定义的一份，只包含 order 需要的字段。
 *
 * 为什么不直接复用 user 服务的 UserVO：
 * 微服务之间只约定"接口返回什么 JSON"，不共享 Java 类。这样 user 服务内部怎么改实体、加字段，
 * 都不会要求 order 服务跟着改代码重新发布。JSON 字段名对得上就能反序列化。
 */
public record UserVO(
        /** 用户 id，和 order 表里存的 user_id 对应 */
        Long id,
        /** 登录名 */
        String username,
        /** 昵称，页面上显示的名字 */
        String nickname,
        /** 邮箱 */
        String email,
        /** 是否启用：1 是 0 否（被禁用的用户不该能下单，这里带着是为了让 order 能判断） */
        Integer enabled,
        /** 用户的注册时间 */
        LocalDateTime createdAt
) {
}
