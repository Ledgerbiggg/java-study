package com.ledger.mystudy.order.service;

import com.ledger.mystudy.order.model.dto.CreateOrderRequest;
import com.ledger.mystudy.order.model.vo.OrderVO;

import java.util.List;

public interface OrderService {

    /** 创建订单，userId 来自当前登录用户（网关从 token 解析后放进请求头） */
    OrderVO create(Long userId, CreateOrderRequest req);

    /** 查某个用户的全部订单 */
    List<OrderVO> listByUser(Long userId);

    /** 按 id 查订单详情 */
    OrderVO getById(Long id);
}
