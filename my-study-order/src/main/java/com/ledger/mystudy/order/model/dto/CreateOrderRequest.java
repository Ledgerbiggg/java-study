package com.ledger.mystudy.order.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建订单请求。注意没有 userId：下单人从 token 里取（网关解析后放进请求头），
 * 前端不能自己传一个 userId 给别人下单。
 */
public record CreateOrderRequest(
        // 下面这些注解是参数校验规则，要 Controller 参数上写了 @Valid 才会触发，不通过会进全局异常处理的校验分支
        /** 商品名，不能是空串或纯空格 */
        @NotBlank(message = "商品名不能为空") String productName,
        /** 订单金额，必须传且大于 0（最小 0.01，也就是最多两位小数的金额不能是 0） */
        @NotNull(message = "金额不能为空")
        @DecimalMin(value = "0.01", message = "金额必须大于 0") Double amount
) {
}
