package com.ledger.mystudy.order.controller;

import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.vo.OrderVO;
import com.ledger.mystudy.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单接口。
 *
 * 安全模型（重要）：
 *   userId 不是前端传的，而是网关验完 JWT 后，把解析出的用户 id 放进请求头 X-User-Id 传过来。
 *   order 服务信任这个头，自己不解析 token —— 这叫"网关统一鉴权"，好处是鉴权逻辑只写一处。
 *   代价：order 服务不能直接暴露到外网，否则任何人都能伪造 X-User-Id 头冒充别人下单。
 *   所以微服务部署时，业务服务只监听内网，只有网关对外。
 */
@Tag(name = "订单", description = "订单的创建与查询")
@RestController
@RequestMapping("/order")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    /** 网关放入的"当前用户 id"请求头 */
    public static final String HEADER_USER_ID = "X-User-Id";

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "创建订单", description = "下单人取自网关传入的 X-User-Id，前端不能指定")
    @PostMapping
    public Result<OrderVO> create(@RequestHeader(HEADER_USER_ID) Long userId,
                                  @Valid @RequestBody CreateOrderRequest req) {
        log.info("[OrderController] create userId={}", userId);
        return Result.success(orderService.create(userId, req));
    }

    @Operation(summary = "我的订单", description = "查当前登录用户的全部订单")
    @GetMapping("/my")
    public Result<List<OrderVO>> myOrders(@RequestHeader(HEADER_USER_ID) Long userId) {
        log.info("[OrderController] myOrders userId={}", userId);
        return Result.success(orderService.listByUser(userId));
    }

    @Operation(summary = "订单详情", description = "按订单 id 查询，返回里会带上用户名（来自 user 服务）")
    @GetMapping("/{id}")
    public Result<OrderVO> getById(@PathVariable Long id) {
        log.info("[OrderController] getById id={}", id);
        return Result.success(orderService.getById(id));
    }
}
