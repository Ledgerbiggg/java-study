package com.ledger.mystudy.order.service;

import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.entity.Order;
import com.ledger.mystudy.order.model.query.OrderQuery;
import com.ledger.mystudy.order.model.vo.OrderVO;
import com.ledger.mystudy.order.model.vo.PageResult;
import com.ledger.mystudy.order.model.vo.UserOrderStat;

import java.util.List;
import java.util.Map;

public interface OrderService {

    /** 创建订单，userId 来自当前登录用户（网关从 token 解析后放进请求头） */
    OrderVO create(Long userId, CreateOrderRequest req);

    /** 查某个用户的全部订单 */
    List<OrderVO> listByUser(Long userId);

    /** 按 id 查订单详情 */
    OrderVO getById(Long id);

    /** 按可选条件查订单列表（XML 动态 SQL） */
    List<OrderVO> search(OrderQuery query);

    /** 分页查询（XML 动态 SQL + MyBatis-Plus 分页插件） */
    PageResult<OrderVO> page(long current, long size, OrderQuery query);

    /** 按用户统计订单（XML：GROUP BY + 聚合） */
    List<UserOrderStat> statsByUser(List<Long> userIds);

    /** 支付订单：只能支付自己的、且是"待支付"的订单，返回是否成功 */
    boolean pay(Long userId, String orderNo);

    /** 【Map 传参】按条件查订单，条件装在 Map 里（XML：selectByConditionMap） */
    List<OrderVO> searchByMap(Long userId, Integer status, List<Integer> statusList);

    /** 【Map 传参 + Map 接结果】按条件查订单，每行结果是一个 Map（XML：selectMapsByMap） */
    List<Map<String, Object>> searchMaps(Long userId, Integer status, Integer limit);
}
