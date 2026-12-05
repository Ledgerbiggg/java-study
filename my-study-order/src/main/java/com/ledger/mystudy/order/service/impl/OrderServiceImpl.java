package com.ledger.mystudy.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.Result;
import com.ledger.mystudy.order.client.UserClient;
import com.ledger.mystudy.order.mapper.OrderMapper;
import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.entity.Order;
import com.ledger.mystudy.order.model.vo.OrderVO;
import com.ledger.mystudy.order.model.vo.UserVO;
import com.ledger.mystudy.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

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
        order.setStatus(0);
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

    /**
     * 通过 Feign 调用 ms-user 拿用户名，带降级：
     * - user 服务正常且用户存在 -> 返回用户名
     * - 用户不存在 -> 返回 null（订单数据照常返回）
     * - user 服务连不上 / 超时 -> 记一条 warn 日志，返回 null。不能让"user 服务挂了"导致"订单也查不了"，
     *   这种一个服务故障扩散到其他服务的现象叫级联故障，是微服务里要重点防的。
     */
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
