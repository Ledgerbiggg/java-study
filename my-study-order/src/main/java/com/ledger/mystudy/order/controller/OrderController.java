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
// @Tag：Knife4j / Swagger 接口文档里这个 Controller 显示的分组名
@Tag(name = "订单", description = "订单的创建、查询、统计")
// @RestController = @Controller + @ResponseBody：这个类里所有方法的返回值直接写成 JSON 返回，不走页面模板
@RestController
// 这个类下所有接口的公共前缀，完整路径是 /order/xxx
@RequestMapping("/order")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    /** 网关放入的"当前用户 id"请求头 */
    // 定义成常量：下面的 @RequestHeader 都引用它，头名只写一处，改名只改这里
    public static final String HEADER_USER_ID = "X-User-Id";

    private final OrderService orderService;

    // 构造器注入：Spring 创建 Controller 时把 OrderService 的实现类传进来
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // @Operation：接口文档里这个接口的标题和说明
    @Operation(summary = "创建订单", description = "下单人取自网关传入的 X-User-Id，前端不能指定")
    // 不写路径 = 用类上的 /order；POST /order
    @PostMapping
    // @RequestHeader(HEADER_USER_ID) Long userId：从请求头 X-User-Id 里取值并转成 Long（网关验完 token 写进来的）
    // @Valid：对参数对象执行字段上的校验注解（@NotBlank、@DecimalMin...），不通过会抛异常
    // @RequestBody：把请求体里的 JSON 转成 CreateOrderRequest 对象
    public Result<OrderVO> create(@RequestHeader(HEADER_USER_ID) Long userId,
                                  @Valid @RequestBody CreateOrderRequest req) {
        log.info("[OrderController] create userId={}", userId);
        // Result.success(...)：包装成统一返回结构 {code:200, msg:"success", data:订单}
        return Result.success(orderService.create(userId, req));
    }

    @Operation(summary = "我的订单", description = "查当前登录用户的全部订单")
    @GetMapping("/my")
    // @RequestHeader(HEADER_USER_ID) Long userId：和 create 一样，从请求头 X-User-Id 取当前用户 id
    public Result<List<OrderVO>> myOrders(@RequestHeader(HEADER_USER_ID) Long userId) {
        // 只打 userId 不打别的：这个接口没有别的参数
        log.info("[OrderController] myOrders userId={}", userId);
        // 把网关给的 userId 交给 service 去查，查出来的是 List<OrderVO>，直接包装进 Result
        return Result.success(orderService.listByUser(userId));
    }

    @Operation(summary = "订单详情", description = "按订单 id 查询，返回里会带上用户名（来自 user 服务）")
    @GetMapping("/{id}")
    // @PathVariable：把路径里 {id} 那一段取出来转成 Long。例如请求 /order/5，id 就是 5
    public Result<OrderVO> getById(@PathVariable Long id) {
        log.info("[OrderController] getById id={}", id);
        // service 查不到时抛业务异常（不会返回 null），所以这里不用判空
        return Result.success(orderService.getById(id));
    }

    // ------------------------------------------------------------------
    // 下面 4 个接口对应 OrderMapper.xml 里的手写 SQL，最后 2 个是 Map 传参的对照演示
    // ------------------------------------------------------------------

    @Operation(summary = "按条件搜索我的订单",
            description = "动态 SQL 演示：所有条件都可选，不传就不筛。只能查自己的订单")
    // @RequestParam(required = false)：从 URL 问号后面取参数；required = false 表示可以不传，不传就是 null
    // 条件全部可选：不传的条件为 null，XML 的 <if> 判断成立就不拼进 SQL
    @GetMapping("/search")
    // 方法参数和 URL 参数同名一一对应：?status=1 对应 Integer status，?productName=手机 对应 String productName ...
    // 不写括号里的名字时，Spring 默认按"参数名"去 URL 里找同名参数，所以变量名要和前端传的键保持一致
    // @RequestHeader(HEADER_USER_ID)：从请求头 X-User-Id 里取值转成 Long，这是网关验完 token 写进来的当前用户 id
    public Result<List<OrderVO>> search(@RequestHeader(HEADER_USER_ID) Long userId,
                                        // 订单状态：0 待支付 1 已支付 2 已取消。不传 = 不按状态筛
                                        @RequestParam(required = false) Integer status,
                                        // 商品名，按模糊匹配筛。不传 = 不按商品名筛
                                        @RequestParam(required = false) String productName,
                                        // 金额下限（含）：SQL 里拼 amount >= ?。不传 = 不限下限
                                        @RequestParam(required = false) BigDecimal minAmount,
                                        // 金额上限（含）：SQL 里拼 amount <= ?。不传 = 不限上限
                                        @RequestParam(required = false) BigDecimal maxAmount,
                                        // 下面两个是时间区间的筛选条件，不传 = 不限时间
                                        @RequestParam(required = false)
                                        // @DateTimeFormat(iso = DATE_TIME)：规定时间参数的格式是 ISO 格式，如 2026-01-01T00:00:00
                                        // 不加的话前端传的字符串不知道按什么格式转成 LocalDateTime
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beginTime,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        // userId 强制用网关传来的，前端没有机会传别人的 id
        // OrderQuery 是专门装查询条件的 record（7 个字段和上面的参数一一对应），交给 service 再传给 XML
        OrderQuery query = new OrderQuery(userId, status, productName, minAmount, maxAmount, beginTime, endTime);
        log.info("[OrderController] search {}", query);
        return Result.success(orderService.search(query));
    }

    @Operation(summary = "我的订单（分页）",
            description = "分页插件演示：current 从 1 开始，size 最大 100。返回里有总条数和总页数")
    // @RequestParam(defaultValue = "1")：不传就用默认值，所以 long current 不会因为"没传"而报错
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@RequestHeader(HEADER_USER_ID) Long userId,
                                            // current 是第几页（从 1 开始）：URL 写 ?current=2 就是查第 2 页
                                            // defaultValue = "1"：前端不传 current 时的默认值是第 1 页。写上它就等于"可以不传"
                                            @RequestParam(defaultValue = "1") long current,
                                            // size 是每页几条：URL 写 ?size=20 就是每页 20 条，不传默认 10 条
                                            // 注意类型是基本类型 long 而不是 Long：有 defaultValue 兜底，永远会有值，不会出现 null
                                            @RequestParam(defaultValue = "10") long size,
                                            // 下面两个是可选的筛选条件，不传 = 不筛，只按页码取
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String productName) {
        // 分页接口只支持按状态、商品名筛，所以后面 4 个条件（金额区间、时间区间）直接传 null = 不筛
        OrderQuery query = new OrderQuery(userId, status, productName, null, null, null, null);
        log.info("[OrderController] page current={} size={} {}", current, size, query);
        // current / size 是页码和每页条数，query 是筛选条件，分开传给 service
        return Result.success(orderService.page(current, size, query));
    }

    @Operation(summary = "我的订单统计",
            description = "GROUP BY + 聚合函数演示：我的订单总数、总金额、已支付金额、最近下单时间")
    @GetMapping("/stats")
    // @RequestHeader(HEADER_USER_ID) Long userId：从请求头 X-User-Id 取当前用户 id
    public Result<List<UserOrderStat>> myStats(@RequestHeader(HEADER_USER_ID) Long userId) {
        log.info("[OrderController] myStats userId={}", userId);
        // 只统计当前用户自己，所以传进去的列表里只有他一个
        return Result.success(orderService.statsByUser(List.of(userId)));
    }

    @Operation(summary = "支付订单",
            description = "带前置条件的 UPDATE 演示：只能支付自己的、待支付的订单；重复支付或支付别人的订单都失败")
    @PostMapping("/{orderNo}/pay")
    // userId 来自请求头（谁在支付），orderNo 来自路径（支付哪一单）
    public Result<Boolean> pay(@RequestHeader(HEADER_USER_ID) Long userId,
                               // 支付接口用的是订单号（路径里的 {orderNo}），不是数据库 id
                               @PathVariable String orderNo) {
        log.info("[OrderController] pay userId={} orderNo={}", userId, orderNo);
        // service 返回 boolean：true 支付成功，false 失败
        boolean ok = orderService.pay(userId, orderNo);
        if (!ok) {
            // 失败原因统一在 service 里写了日志，这里只给前端一句能看懂的话。4006 是自定义的业务码
            throw new BusinessException(4006, "支付失败：订单不存在、不是你的订单或不是待支付状态");
        }
        // 成功时 data 里放 true
        return Result.success(true);
    }

    // ------------------------------------------------------------------
    // 【Map 传参】对照上面的 search：SQL 相同，条件容器换成 Map
    // ------------------------------------------------------------------

    @Operation(summary = "按条件搜索我的订单（Map 传参）",
            description = "Map 传参演示：条件装在 Map 里交给 XML，不建专门的查询类。只能查自己的订单")
    @GetMapping("/search-map")
    // userId 来自请求头，status 是单个状态筛选（不传 = 不筛）
    public Result<List<OrderVO>> searchByMap(@RequestHeader(HEADER_USER_ID) Long userId,
                                             @RequestParam(required = false) Integer status,
                                             // 同名参数传多次会收成一个 List：?statusList=0&statusList=1
                                             @RequestParam(required = false) List<Integer> statusList) {
        log.info("[OrderController] searchByMap userId={} status={} statusList={}", userId, status, statusList);
        // service 里把这三个值装进 Map 再交给 XML 查询
        return Result.success(orderService.searchByMap(userId, status, statusList));
    }

    @Operation(summary = "我的订单（Map 接结果）",
            description = "resultType=map 演示：每行结果是一个 Map（列名 -> 值），不映射到实体类")
    // 返回 List<Map<String, Object>>：每行订单就是一个 Map（列名 -> 值），没有专门的类，字段是什么全看 SQL 查了什么
    @GetMapping("/search-maps")
    public Result<List<Map<String, Object>>> searchMaps(@RequestHeader(HEADER_USER_ID) Long userId,
                                                        // 订单状态筛选：?status=1 只看已支付。不传 = 不按状态筛
                                                        @RequestParam(required = false) Integer status,
                                                        // 最多返回几条：?limit=5 就只查 5 条，SQL 里拼的是 LIMIT ?。不传 = 不限制条数
                                                        @RequestParam(required = false) Integer limit) {
        // service 返回的已经是 List<Map<String, Object>>，直接包装进 Result 返回，这里不用再转换
        log.info("[OrderController] searchMaps userId={} status={} limit={}", userId, status, limit);
        return Result.success(orderService.searchMaps(userId, status, limit));
    }
}
