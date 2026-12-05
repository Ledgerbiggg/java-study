package com.ledger.mystudy.user.service;

import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;

public interface UserService {

    /** 注册新用户，返回新用户 id */
    Long register(RegisterRequest req);

    /** 登录，成功返回 token */
    LoginVO login(LoginRequest req);

    /** 按 id 查用户，查不到返回 null（给 order 服务通过 Feign 调用时用） */
    UserVO getById(Long id);
}
