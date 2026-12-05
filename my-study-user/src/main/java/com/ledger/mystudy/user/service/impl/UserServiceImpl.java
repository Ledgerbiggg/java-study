package com.ledger.mystudy.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.mystudy.common.BusinessException;
import com.ledger.mystudy.common.JwtUtil;
import com.ledger.mystudy.user.mapper.UserMapper;
import com.ledger.mystudy.user.model.dto.LoginRequest;
import com.ledger.mystudy.user.model.dto.RegisterRequest;
import com.ledger.mystudy.user.model.entity.User;
import com.ledger.mystudy.user.model.vo.LoginVO;
import com.ledger.mystudy.user.model.vo.UserVO;
import com.ledger.mystudy.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    /** BCrypt：同一个密码每次哈希结果都不一样（内置随机盐），校验用 matches，不能自己比字符串 */
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional
    public Long register(RegisterRequest req) {
        log.info("[register] 开始注册 username={}", req.username());

        // 1. 查重：LambdaQueryWrapper 用方法引用指定列，避免手写列名写错
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));
        if (count > 0) {
            log.warn("[register] 用户名已存在 username={}", req.username());
            throw new BusinessException(4001, "用户名已存在");
        }

        // 2. 组装实体并插入（密码哈希后存库，created_at 由数据库默认值生成）
        User user = new User();
        user.setUsername(req.username());
        user.setPassword(PASSWORD_ENCODER.encode(req.password()));
        user.setNickname(req.nickname() == null || req.nickname().isBlank() ? req.username() : req.nickname());
        user.setEmail(req.email() == null ? "" : req.email());
        user.setEnabled(1);
        user.setDeleted(0);
        userMapper.insert(user);

        // insert 后 MyBatis-Plus 把自增主键回填到 user.id
        log.info("[register] 注册成功 username={} id={}", user.getUsername(), user.getId());
        return user.getId();
    }

    @Override
    public LoginVO login(LoginRequest req) {
        log.info("[login] 开始登录 username={}", req.username());

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));

        // 用户不存在和密码错误返回同一句话，不告诉外部"这个用户名存不存在"
        if (user == null || !PASSWORD_ENCODER.matches(req.password(), user.getPassword())) {
            log.warn("[login] 用户名或密码错误 username={}", req.username());
            throw new BusinessException(4002, "用户名或密码错误");
        }
        if (user.getEnabled() == null || user.getEnabled() != 1) {
            log.warn("[login] 账号已禁用 username={}", req.username());
            throw new BusinessException(4003, "账号已被禁用");
        }

        // 签发 JWT：之后请求带着它，网关本地验签即可，不用再来问 user 服务
        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        log.info("[login] 登录成功 username={} id={}", user.getUsername(), user.getId());
        return new LoginVO(token, jwtUtil.getExpireSeconds(), toVO(user));
    }

    @Override
    public UserVO getById(Long id) {
        log.debug("[getById] id={}", id);
        User user = userMapper.selectById(id);   // 逻辑删除的用户 MyBatis-Plus 会自动过滤掉
        return user == null ? null : toVO(user);
    }

    @Override
    public List<UserVO> listByIds(List<Long> ids) {
        log.debug("[listByIds] ids={}", ids);
        // 空集合必须提前返回：传给 in() 会拼出 IN ()，是 SQL 语法错误
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        // 对比 order 服务 XML 里手写的 <foreach>：这里一行就拼出了 WHERE id IN (?, ?, ?)，
        // 简单查询用它更省事；SQL 一复杂（多表、分组、动态排序）还是得写 XML
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().in(User::getId, ids));
        return users.stream().map(this::toVO).toList();
    }

    private UserVO toVO(User u) {
        return new UserVO(u.getId(), u.getUsername(), u.getNickname(), u.getEmail(),
                u.getEnabled(), u.getCreatedAt());
    }
}
