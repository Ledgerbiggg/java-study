package com.ledger.mystudy.order.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建订单请求。注意没有 userId：下单人从 token 里取（网关解析后放进请求头），
 * 前端不能自己传一个 userId 给别人下单。
 */
public record CreateOrderRequest(
        @NotBlank(message = "商品名不能为空") String productName,
        @NotNull(message = "金额不能为空")
        @DecimalMin(value = "0.01", message = "金额必须大于 0") Double amount
) {
}
