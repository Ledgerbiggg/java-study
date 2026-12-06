package com.ledger.mystudy.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.order.client.UserClient;
import com.ledger.mystudy.order.mapper.OrderMapper;
import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.entity.Order;
import com.ledger.mystudy.order.model.query.OrderQuery;
import com.ledger.mystudy.order.model.vo.OrderVO;
import com.ledger.mystudy.order.model.vo.PageResult;
import com.ledger.mystudy.order.model.vo.UserOrderStat;
import com.ledger.mystudy.order.model.vo.UserVO;
import com.ledger.mystudy.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    /** 订单状态常量。含义见 ms_order 表 status 列的注释 */
    private static final int STATUS_UNPAID = 0;
    private static final int STATUS_PAID = 1;

    private final OrderMapper orderMapper;
    private final UserClient userClient;

    public OrderServiceImpl(OrderMapper orderMapper, UserClient userClient) {
        this.orderMapper = orderMapper;
        this.userClient = userClient;
    }

    @Override
    @Transactional
    public OrderVO create(Long userId, CreateOrderRequest req) {
        log.info("[create] 创建订单 userId={} product={} amount={}", userId, req.productName(), req.amount());

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setProductName(req.productName());
        order.setAmount(BigDecimal.valueOf(req.amount()));
        order.setStatus(STATUS_UNPAID);
        order.setDeleted(0);
        orderMapper.insert(order);
        log.info("[create] 订单已入库 id={} orderNo={}", order.getId(), order.getOrderNo());

        // 订单已经落库了，这一步只是"为了返回值好看"去拿用户名，失败不影响下单成功
        String username = fetchUsernameSafely(userId);
        return toVO(order, username);
    }

    @Override
    public List<OrderVO> listByUser(Long userId) {
        log.debug("[listByUser] userId={}", userId);
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId).orderByDesc(Order::getId));
        String username = orders.isEmpty() ? null : fetchUsernameSafely(userId);
        return orders.stream().map(o -> toVO(o, username)).toList();
    }

    @Override
    public OrderVO getById(Long id) {
        log.debug("[getById] id={}", id);
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(4005, "订单不存在");
        }
        return toVO(order, fetchUsernameSafely(order.getUserId()));
    }

    // ==================================================================
    // 以下是对应 OrderMapper.xml 里手写 SQL 的几个方法
    // ==================================================================

    /**
     * 按可选条件查列表（XML：selectByCondition，动态 <where> + <if>）。
     * 返回的订单可能属于不同用户，所以用户名是"先收集 userId，再一次性批量查"，不是每条订单查一次。
     */
    @Override
    public List<OrderVO> search(OrderQuery query) {
        log.debug("[search] query={}", query);
        List<Order> orders = orderMapper.selectByCondition(query);
        Map<Long, String> usernameMap = loadUsernames(orders);
        return orders.stream()
                .map(o -> toVO(o, usernameMap.get(o.getUserId())))
                .toList();
    }

    /**
     * 分页查询（XML：selectPageByCondition + 分页插件）。
     * 分页插件只对"数据库查询"做分页；用户名是另外走 Feign 查的，这一页最多 size 条，批量查一次。
     */
    @Override
    public PageResult<OrderVO> page(long current, long size, OrderQuery query) {
        // 页码最小 1、每页最多 100，防止前端传 current=0 或 size=100000 把库拖垮
        current = Math.max(current, 1);
        size = Math.max(1, Math.min(size, 100));
        log.debug("[page] current={} size={} query={}", current, size, query);

        Page<Order> page = new Page<>(current, size);
        IPage<Order> result = orderMapper.selectPageByCondition(page, query);

        List<Order> orders = result.getRecords();
        Map<Long, String> usernameMap = loadUsernames(orders);
        List<OrderVO> vos = orders.stream()
                .map(o -> toVO(o, usernameMap.get(o.getUserId())))
                .toList();

        return new PageResult<>(vos, result.getTotal(), result.getCurrent(),
                result.getSize(), result.getPages());
    }

    /**
     * 按用户统计（XML：selectUserOrderStats，GROUP BY + 聚合）。
     * SQL 只能查出 user_id，用户名还是得问 user 服务。
     */
    @Override
    public List<UserOrderStat> statsByUser(List<Long> userIds) {
        log.debug("[statsByUser] userIds={}", userIds);
        List<UserOrderStat> stats = orderMapper.selectUserOrderStats(userIds);
        Map<Long, String> usernameMap = loadUsernamesByIds(
                stats.stream().map(UserOrderStat::userId).toList());
        // UserOrderStat 是不可变 record，带上用户名要新建一份
        return stats.stream()
                .map(s -> new UserOrderStat(s.userId(), s.totalCount(), s.totalAmount(),
                        s.paidAmount(), s.lastOrderTime(), usernameMap.get(s.userId())))
                .toList();
    }

    /**
     * 支付订单（XML：updateStatusByOrderNo，带前置条件的 UPDATE）。
     * 只允许"待支付 -> 已支付"。受影响行数为 0 说明订单不存在、不是本人的、或已经不是待支付（比如被重复调用），返回 false。
     *
     * 归属校验是放在 SQL 的 WHERE 里的（AND user_id = ?），而不是"先查出来再比较 userId"：
     * 查完再改是两条语句，中间订单可能被别人改掉；一条 UPDATE 自带条件，数据库保证原子性。
     */
    @Override
    public boolean pay(Long userId, String orderNo) {
        log.info("[pay] 支付订单 userId={} orderNo={}", userId, orderNo);
        int affected = orderMapper.updateStatusByOrderNo(orderNo, userId, STATUS_UNPAID, STATUS_PAID);
        if (affected == 0) {
            log.warn("[pay] 支付失败，订单不存在 / 不属于该用户 / 状态不是待支付 userId={} orderNo={}",
                    userId, orderNo);
            return false;
        }
        log.info("[pay] 支付成功 orderNo={}", orderNo);
        return true;
    }

    // ==================================================================
    // 【Map 传参】和上面的 search 对照：SQL 一样，只是条件容器从 OrderQuery 换成了 Map
    // ==================================================================

    /**
     * 条件装在 Map 里传给 XML（selectByConditionMap）。
     *
     * 关键点：没传的条件【不要 put 进 Map】，而不是 put 一个 null。
     * XML 里 <if test="status != null"> 靠"key 不存在"或"值为 null"都能跳过，两种都不会拼条件，
     * 但 Map 里留一堆 null 值容易在日志、调试时看花眼，习惯上只放有值的。
     *
     * statusList 演示 Map 里装集合：XML 用 <foreach collection="statusList"> 展开成 IN (?, ?, ?)。
     */
    @Override
    public List<OrderVO> searchByMap(Long userId, Integer status, List<Integer> statusList) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        if (status != null) {
            params.put("status", status);
        }
        if (statusList != null && !statusList.isEmpty()) {
            params.put("statusList", statusList);
        }
        log.debug("[searchByMap] params={}", params);
        List<Order> orders = orderMapper.selectByConditionMap(params);
        Map<Long, String> usernameMap = loadUsernames(orders);
        return orders.stream()
                .map(o -> toVO(o, usernameMap.get(o.getUserId())))
                .toList();
    }

    /**
     * Map 传参 + Map 接结果（selectMapsByMap）。
     *
     * 结果是 List<Map<String, Object>>，没有实体类，key 是列名（注册 MybatisMapWrapperFactory 后是驼峰）。
     * 取值要手动强转，类型对不对编译期查不出来：amount 列是 decimal，拿到的是 BigDecimal；
     * 写成 (Long) map.get("amount") 编译能过，运行时 ClassCastException。
     */
    @Override
    public List<Map<String, Object>> searchMaps(Long userId, Integer status, Integer limit) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        if (status != null) {
            params.put("status", status);
        }
        if (limit != null) {
            params.put("limit", limit);
        }
        log.debug("[searchMaps] params={}", params);
        return orderMapper.selectMapsByMap(params);
    }

    // ==================================================================
    // 私有辅助方法
    // ==================================================================

    /** 单个用户：通过 Feign 调 ms-user 拿用户名，带降级 */
    private String fetchUsernameSafely(Long userId) {
        try {
            Result<UserVO> result = userClient.getUserById(userId);
            if (result == null || result.data() == null) {
                log.warn("[fetchUsername] user 服务未返回数据 userId={} code={} msg={}",
                        userId, result == null ? null : result.code(), result == null ? null : result.msg());
                return null;
            }
            return result.data().username();
        } catch (Exception e) {
            log.warn("[fetchUsername] 调用 ms-user 失败，降级为不显示用户名 userId={} reason={}",
                    userId, e.getMessage());
            return null;
        }
    }

    /**
     * 一批订单：收集 userId 后一次批量查用户名，返回 userId -> username 的映射。
     * 降级方式和单个一样：user 服务挂了就返回空映射，订单照常返回，只是 username 为 null。
     */
    private Map<Long, String> loadUsernames(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> userIds = orders.stream().map(Order::getUserId).distinct().toList();
        return loadUsernamesByIds(userIds);
    }

    private Map<Long, String> loadUsernamesByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            Result<List<UserVO>> result = userClient.listByIds(userIds);
            if (result == null || result.data() == null) {
                log.warn("[loadUsernames] user 服务未返回数据 userIds={}", userIds);
                return Collections.emptyMap();
            }
            return result.data().stream()
                    .filter(u -> u.id() != null && u.username() != null)
                    .collect(Collectors.toMap(UserVO::id, UserVO::username, (a, b) -> a));
        } catch (Exception e) {
            log.warn("[loadUsernames] 批量调用 ms-user 失败，降级为不显示用户名 reason={}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    /** 订单号：时间戳 + 随机数，学习用；生产会用雪花算法或独立的发号服务 */
    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private OrderVO toVO(Order o, String username) {
        return new OrderVO(o.getId(), o.getOrderNo(), o.getUserId(), username,
                o.getProductName(), o.getAmount(), o.getStatus(), o.getCreatedAt());
    }
}
