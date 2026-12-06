package com.ledger.mystudy.order.controller;

import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.query.OrderQuery;
import com.ledger.mystudy.order.model.vo.OrderVO;
import com.ledger.mystudy.order.model.vo.PageResult;
import com.ledger.mystudy.order.model.vo.UserOrderStat;
import com.ledger.mystudy.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单接口。
 *
 * 安全模型（重要）：
 *   userId 不是前端传的，而是网关验完 JWT 后，把解析出的用户 id 放进请求头 X-User-Id 传过来。
 *   order 服务信任这个头，自己不解析 token —— 这叫"网关统一鉴权"，好处是鉴权逻辑只写一处。
 *   代价：order 服务不能直接暴露到外网，否则任何人都能伪造 X-User-Id 头冒充别人下单。
 *   所以微服务部署时，业务服务只监听内网，只有网关对外。
 *
 *   下面的 search / page / stats 都能按条件查订单，但 userId 这一条始终取自 X-User-Id，
 *   前端传不了别人的 userId，所以普通用户只能查到自己的订单。
 *   真实系统里如果有"管理员看全部订单"的需求，应该另外做一个 /admin 接口，并在网关或服务里校验角色，
 *   而不是让这个接口允许前端随意传 userId。
 */
@Tag(name = "订单", description = "订单的创建、查询、统计")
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

    // ------------------------------------------------------------------
    // 下面 4 个接口对应 OrderMapper.xml 里的手写 SQL，最后 2 个是 Map 传参的对照演示
    // ------------------------------------------------------------------

    @Operation(summary = "按条件搜索我的订单",
            description = "动态 SQL 演示：所有条件都可选，不传就不筛。只能查自己的订单")
    @GetMapping("/search")
    public Result<List<OrderVO>> search(@RequestHeader(HEADER_USER_ID) Long userId,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) String productName,
                                        @RequestParam(required = false) BigDecimal minAmount,
                                        @RequestParam(required = false) BigDecimal maxAmount,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beginTime,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        // userId 强制用网关传来的，前端没有机会传别人的 id
        OrderQuery query = new OrderQuery(userId, status, productName, minAmount, maxAmount, beginTime, endTime);
        log.info("[OrderController] search {}", query);
        return Result.success(orderService.search(query));
    }

    @Operation(summary = "我的订单（分页）",
            description = "分页插件演示：current 从 1 开始，size 最大 100。返回里有总条数和总页数")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@RequestHeader(HEADER_USER_ID) Long userId,
                                            @RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String productName) {
        OrderQuery query = new OrderQuery(userId, status, productName, null, null, null, null);
        log.info("[OrderController] page current={} size={} {}", current, size, query);
        return Result.success(orderService.page(current, size, query));
    }

    @Operation(summary = "我的订单统计",
            description = "GROUP BY + 聚合函数演示：我的订单总数、总金额、已支付金额、最近下单时间")
    @GetMapping("/stats")
    public Result<List<UserOrderStat>> myStats(@RequestHeader(HEADER_USER_ID) Long userId) {
        log.info("[OrderController] myStats userId={}", userId);
        // 只统计当前用户自己，所以传进去的列表里只有他一个
        return Result.success(orderService.statsByUser(List.of(userId)));
    }

    @Operation(summary = "支付订单",
            description = "带前置条件的 UPDATE 演示：只能支付自己的、待支付的订单；重复支付或支付别人的订单都失败")
    @PostMapping("/{orderNo}/pay")
    public Result<Boolean> pay(@RequestHeader(HEADER_USER_ID) Long userId,
                               @PathVariable String orderNo) {
        log.info("[OrderController] pay userId={} orderNo={}", userId, orderNo);
        boolean ok = orderService.pay(userId, orderNo);
        if (!ok) {
            throw new BusinessException(4006, "支付失败：订单不存在、不是你的订单或不是待支付状态");
        }
        return Result.success(true);
    }

    // ------------------------------------------------------------------
    // 【Map 传参】对照上面的 search：SQL 相同，条件容器换成 Map
    // ------------------------------------------------------------------

    @Operation(summary = "按条件搜索我的订单（Map 传参）",
            description = "Map 传参演示：条件装在 Map 里交给 XML，不建专门的查询类。只能查自己的订单")
    @GetMapping("/search-map")
    public Result<List<OrderVO>> searchByMap(@RequestHeader(HEADER_USER_ID) Long userId,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) List<Integer> statusList) {
        log.info("[OrderController] searchByMap userId={} status={} statusList={}", userId, status, statusList);
        return Result.success(orderService.searchByMap(userId, status, statusList));
    }

    @Operation(summary = "我的订单（Map 接结果）",
            description = "resultType=map 演示：每行结果是一个 Map（列名 -> 值），不映射到实体类")
    @GetMapping("/search-maps")
    public Result<List<Map<String, Object>>> searchMaps(@RequestHeader(HEADER_USER_ID) Long userId,
                                                        @RequestParam(required = false) Integer status,
                                                        @RequestParam(required = false) Integer limit) {
        log.info("[OrderController] searchMaps userId={} status={} limit={}", userId, status, limit);
        return Result.success(orderService.searchMaps(userId, status, limit));
    }
}
