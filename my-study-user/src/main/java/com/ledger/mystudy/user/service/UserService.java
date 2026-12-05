package com.ledger.mystudy.user.service;

import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;

import java.util.List;

public interface UserService {

    /** 注册新用户，返回新用户 id */
    Long register(RegisterRequest req);

    /** 登录，成功返回 token */
    LoginVO login(LoginRequest req);

    /** 按 id 查用户，查不到返回 null（给 order 服务通过 Feign 调用时用） */
    UserVO getById(Long id);

    /**
     * 按 id 批量查用户。给 order 服务查"一批订单对应的用户名"用，
     * 一次调用代替 N 次，避免 N+1 问题。ids 为空时返回空列表。
     */
    List<UserVO> listByIds(List<Long> ids);
}
