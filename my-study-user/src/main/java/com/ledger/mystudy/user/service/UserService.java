package com.ledger.mystudy.user.service;

import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;

import java.util.List;

/**
 * 用户业务接口。Controller 只认这个接口，不关心背后是哪个实现类。
 *
 * 为什么要"接口 + 实现类"分开：实现类只有一个时确实显得多余，但这是 Spring 项目的习惯写法 ——
 * AOP（比如 common 里的 ServiceLogAspect）给 service 加日志时，是靠"代理"包一层实现的，
 * 面向接口时代理更好理解；以后想换个实现也只改 @Service 那个类。实现见 impl/UserServiceImpl。
 *
 * 约定：查不到 / 校验不通过时不返回特殊值，而是抛 BusinessException（common 里定义的业务异常），
 * 由全局异常处理器统一转成 {code, msg}，所以接口方法上不用写 throws。
 */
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
