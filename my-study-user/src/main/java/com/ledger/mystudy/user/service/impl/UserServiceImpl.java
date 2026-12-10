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


/**
 * 用户业务实现。Controller -> UserService(接口) -> UserServiceImpl(这里) -> UserMapper -> 数据库。
 *
 * @Service：把这个类交给 Spring 管理，成一个 Bean。别的地方写"我需要 UserService"时，
 * Spring 就把这份实例注入进去（所以 Controller 的构造器里要的是接口，拿到的就是这个类的对象）。
 */
@Service
public class UserServiceImpl implements UserService {

    // 日志对象：getLogger 传的是当前类，日志里就会带上类名，一眼看出这条日志是哪个类打的
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    /** BCrypt：同一个密码每次哈希结果都不一样（内置随机盐），校验用 matches，不能自己比字符串 */
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    // 构造器注入：Spring 创建这个 Bean 时，按参数类型找到 userMapper 和 jwtUtil 传进来
    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 注册：查用户名有没有被占用 -> 没有就哈希密码、插入一行，返回数据库生成的新 id。
     * 用户名已存在时抛 BusinessException(4001)，由全局异常处理器转成 {code:4001, msg:"用户名已存在"}。
     */
    @Override
    @Transactional     // 开启事务：方法里只要有一句数据库操作失败抛异常，前面已执行的也一起回滚
    public Long register(RegisterRequest req) {
        // 只打用户名不打密码 —— 日志会被采集、很多人能看，明文密码绝不能进日志
        log.info("[register] 开始注册 username={}", req.username());

        // 1. 查重：LambdaQueryWrapper 用方法引用指定列，避免手写列名写错
        //    User::getUsername 编译期就能检查方法确实存在；拼出来的 SQL 是 SELECT COUNT(*) FROM ms_user WHERE username = ?
        //    selectCount 返回 Long，不是 int
        Long count = userMapper.selectCount(
                // eq(列, 值)：拼出 WHERE username = ?。User::getUsername 是"方法引用"，指代 username 这一列，
                // 比手写字符串 "username" 好：字段改名时这里编译就报错，而字符串要等到运行时才暴露
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));
        // count > 0 说明库里已经有这个用户名了
        if (count > 0) {
            // 记 warn 而不是 info：这是业务上的异常情况（有人重复注册），排查问题时按 warn 级别好搜
            log.warn("[register] 用户名已存在 username={}", req.username());
            throw new BusinessException(4001, "用户名已存在");
        }

        // 2. 组装实体并插入（密码哈希后存库，created_at 由数据库默认值生成）
        //    这里只 new 对象、还没碰数据库，所以 id 目前是 null
        User user = new User();
        user.setUsername(req.username());
        // encode：把明文变成 BCrypt 哈希串（形如 $2a$10$...）。因为每次盐不同，同一个密码两次 encode 结果也不一样
        user.setPassword(PASSWORD_ENCODER.encode(req.password()));
        // 昵称没填（null / 全是空格）就用用户名顶上，保证页面不会显示空名字
        user.setNickname(req.nickname() == null || req.nickname().isBlank() ? req.username() : req.nickname());
        // 邮箱列是 NOT NULL，所以没填时存空串而不是 null，否则插入会报错
        user.setEmail(req.email() == null ? "" : req.email());
        // 新账号默认启用（1），默认未删除（0）；这两个值的含义见 User 实体的字段注释
        user.setEnabled(1);
        user.setDeleted(0);
        // 执行 INSERT：生成的 SQL 只包含上面设过值的字段（没设的 id、createdAt 不出现在语句里，交给数据库自增 / 默认值）
        userMapper.insert(user);

        // insert 后 MyBatis-Plus 把自增主键回填到 user.id
        log.info("[register] 注册成功 username={} id={}", user.getUsername(), user.getId());
        // 返回给 Controller 的就是刚才回填进来的 id
        return user.getId();
    }

    /**
     * 登录：按用户名查库 -> 校验密码 -> 检查账号状态 -> 签发 JWT。
     * 用户名不存在、密码错误、账号被禁用都抛 BusinessException，不会走到签发 token 那一步。
     */
    @Override
    public LoginVO login(LoginRequest req) {
        log.info("[login] 开始登录 username={}", req.username());

        // selectOne：按条件查，期望最多一条。username 列有唯一索引，所以只可能查到 0 条或 1 条
        // 查不到时返回 null（不抛异常），所以下面要先判 null
        User user = userMapper.selectOne(
                // 同 register 里的写法：WHERE username = ?
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.username()));

        // 用户不存在和密码错误返回同一句话，不告诉外部"这个用户名存不存在"
        //    短路求值：user == null 为 true 时后面的 matches 根本不会执行，所以不会空指针。
        //    matches(明文, 哈希)：用哈希串里记着的盐重新算一遍，再和库里的哈希比对
        if (user == null || !PASSWORD_ENCODER.matches(req.password(), user.getPassword())) {
            // 记 warn：登录失败属于要留痕的异常情况。只打用户名，不打密码
            log.warn("[login] 用户名或密码错误 username={}", req.username());
            // 抛业务异常 → GlobalExceptionHandler 接住 → 前端收到 {code:4002, msg:"用户名或密码错误"}
            throw new BusinessException(4002, "用户名或密码错误");
        }
        if (user.getEnabled() == null || user.getEnabled() != 1) {
            // 先判 null 再比数值：enabled 是包装类型 Integer，直接 != 1 拆箱遇到 null 会空指针
            log.warn("[login] 账号已禁用 username={}", req.username());
            // 抛业务异常 → 前端收到 {code:4003, msg:"账号已被禁用"}。密码对了也不让登录
            throw new BusinessException(4003, "账号已被禁用");
        }

        // 签发 JWT：之后请求带着它，网关本地验签即可，不用再来问 user 服务
        //    载荷里放的是用户 id 和用户名（见 common 的 JwtUtil.createToken），不放密码
        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        log.info("[login] 登录成功 username={} id={}", user.getUsername(), user.getId());
        // 三个返回值：token 本身、多少秒后过期（前端据此决定何时重新登录）、用户信息
        return new LoginVO(token, jwtUtil.getExpireSeconds(), toVO(user));
    }

    /**
     * 按 id 查一个用户，查不到（或已逻辑删除）返回 null。
     * 返回的是 UserVO，不带密码；实体转 VO 在下面的 toVO 里做。
     */
    @Override
    public UserVO getById(Long id) {
        // 用 debug 级别：这种高频的查询日志平时不想刷屏，需要时把日志级别调到 debug 就能看到（application.yml 里已开）
        log.debug("[getById] id={}", id);
        User user = userMapper.selectById(id);   // 逻辑删除的用户 MyBatis-Plus 会自动过滤掉
        // 查不到就返回 null，让调用方（Controller）自己决定怎么处理，service 这里不抛异常
        return user == null ? null : toVO(user);
    }

    /**
     * 按 id 批量查用户，返回 VO 列表。ids 为 null 或空时返回空列表。
     * 查询结果不保证顺序和传入的 ids 一致（没有 ORDER BY），调用方别依赖顺序。
     */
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
        // stream().map(...).toList()：对每个 User 调一次 toVO，收集成新列表。
        // this::toVO 是方法引用，等价于 lambda 写法 u -> toVO(u)
        return users.stream().map(this::toVO).toList();
    }

    /**
     * 实体转 VO（View Object，返回给前端用的对象）。
     * 单独抽成方法：一是避免把 password 带出去，二是字段增减时只改这一处。
     * UserVO 没有 password、deleted、updatedAt 这几项，所以转换时自然就丢掉了。
     */
    private UserVO toVO(User u) {
        // UserVO 是 record 没有 setter，所以用 new 按字段顺序把值一次性传进去。
        // 括号里没有 u.getPassword()：密码就是在这一步被丢掉的，永远不会离开服务
        return new UserVO(u.getId(), u.getUsername(), u.getNickname(), u.getEmail(),
                u.getEnabled(), u.getCreatedAt());
    }
}
