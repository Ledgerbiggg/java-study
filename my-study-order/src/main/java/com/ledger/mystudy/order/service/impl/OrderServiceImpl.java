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

// @Service：把这个类注册成 Bean，名字默认是 orderServiceImpl。Controller 里注入 OrderService 时给的就是它
@Service
public class OrderServiceImpl implements OrderService {

    // 日志对象：getClass() 传的是本类，日志里就会带上类名，方便知道是哪儿打出来的
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    /** 订单状态常量。含义见 ms_order 表 status 列的注释 */
    // 用常量而不直接写数字：代码里出现 order.setStatus(0)，过两个月就看不懂 0 是什么了；STATUS_UNPAID 一眼能懂
    private static final int STATUS_UNPAID = 0;
    private static final int STATUS_PAID = 1;

    // 两个依赖都是"接口类型"：orderMapper 是 MyBatis 代理出来的，userClient 是 Feign 代理出来的，都不用自己 new
    private final OrderMapper orderMapper;
    private final UserClient userClient;

    // 构造器注入：Spring 创建这个 Bean 时，会在容器里找到这两个类型的 Bean 传进来（只有一个构造器时 @Autowired 可以省略）
    public OrderServiceImpl(OrderMapper orderMapper, UserClient userClient) {
        this.orderMapper = orderMapper;
        this.userClient = userClient;
    }

    // @Override：表示这个方法是实现 OrderService 接口里声明的，写错方法名编译器会报错
    @Override
    // @Transactional：这个方法里多条 SQL 要么全成功、要么全回滚（方法抛异常时自动回滚）
    @Transactional
    public OrderVO create(Long userId, CreateOrderRequest req) {
        // 请求体是 record，取字段是 req.productName() 这种"带括号"的写法（不是 getProductName()）
        log.info("[create] 创建订单 userId={} product={} amount={}", userId, req.productName(), req.amount());

        // new 出来的 Order 现在所有字段都是 null，下面几行把前端传的值 + 自己生成的值一个个填进去
        Order order = new Order();
        // 订单号自己生成（不是前端传的），规则见下面的 generateOrderNo()
        order.setOrderNo(generateOrderNo());
        // 下单人是网关从 token 里解析出来、放进 X-User-Id 请求头的那个 id，不是前端传的（防冒充）
        order.setUserId(userId);
        // 商品名直接用前端传的
        order.setProductName(req.productName());
        // 实体类里 amount 是 BigDecimal，请求里是 Double，类型不一样必须转一下
        order.setAmount(BigDecimal.valueOf(req.amount()));
        // 新订单一律是"待支付"
        order.setStatus(STATUS_UNPAID);
        // deleted = 0 表示"没被逻辑删除"。之后调用 MyBatis-Plus 的删除方法不会真删行，而是把它改成 1
        order.setDeleted(0);
        // BaseMapper 自带的插入方法，生成的 SQL 里只包含不是 null 的字段。
        // 插入后 order.getId() 就有值了：MyBatis-Plus 会把数据库自增出来的主键回填进对象
        orderMapper.insert(order);
        // 只打 id、订单号这些关键信息，不打整个对象，日志短
        log.info("[create] 订单已入库 id={} orderNo={}", order.getId(), order.getOrderNo());

        // 订单已经落库了，这一步只是"为了返回值好看"去拿用户名，失败不影响下单成功
        String username = fetchUsernameSafely(userId);
        // 把入库后的 Order 和查到的用户名包成 VO 返回给 Controller
        return toVO(order, username);
    }

    @Override
    public List<OrderVO> listByUser(Long userId) {
        // debug 级别：平时不输出，排查问题时在配置里把本包日志级别调到 debug 才看得到
        log.debug("[listByUser] userId={}", userId);
        // LambdaQueryWrapper：用"方法引用"拼查询条件，不用手写列名字符串。
        // eq(Order::getUserId, userId)  ->  WHERE user_id = ?      （写错字段名编译就过不去，这是它比字符串好的地方）
        // orderByDesc(Order::getId)      ->  ORDER BY id DESC      （新订单排在前面）
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId).orderByDesc(Order::getId));
        // 这个用户所有订单的 username 都是同一个人，所以只查一次；没有订单就不用白跑一趟
        String username = orders.isEmpty() ? null : fetchUsernameSafely(userId);
        // stream().map(...).toList()：把 List<Order> 逐个转成 OrderVO，收集成一个新的不可变 List
        return orders.stream().map(o -> toVO(o, username)).toList();
    }

    @Override
    public OrderVO getById(Long id) {
        log.debug("[getById] id={}", id);
        // 按主键查一条。查不到返回 null（不抛异常），所以要自己判空
        Order order = orderMapper.selectById(id);
        if (order == null) {
            // 抛业务异常 -> 被全局异常处理器接住 -> 前端收到 {code:4005, msg:"订单不存在"}
            throw new BusinessException(4005, "订单不存在");
        }
        // 先问 user 服务拿这单的下单人用户名（失败返回 null），再把 Order 和用户名一起包成 VO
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
        // 调的是 XML 里手写的 selectByCondition：动态 SQL，传了几个条件就拼几个
        List<Order> orders = orderMapper.selectByCondition(query);
        // usernameMap：userId -> 用户名。查一次放在 Map 里，下面每条订单按自己的 userId 去取
        Map<Long, String> usernameMap = loadUsernames(orders);
        // usernameMap.get(...) 取不到（user 服务挂了）会得到 null，订单照常返回，只是不显示用户名
        // lambda 里的 o 是当前这条订单，toVO 把它和查到的用户名包成给前端看的 OrderVO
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
        // Math.max(a, b) 取两者中大的：current 传 0 或负数时取 1
        current = Math.max(current, 1);
        // Math.min(a, b) 取两者中小的：size 传 100000 时取 100；再套一层 max(…, 1) 保证最小是 1（传 0 时取 1）
        size = Math.max(1, Math.min(size, 100));
        log.debug("[page] current={} size={} query={}", current, size, query);

        // Page 是 IPage 的实现类，两个参数：第几页、每页几条。它只是个"参数载体"，真正分页的是拦截器
        Page<Order> page = new Page<>(current, size);
        // 分页插件会拦截这条 SQL：先查 COUNT，再拼 LIMIT，然后把结果填回 page 对象
        IPage<Order> result = orderMapper.selectPageByCondition(page, query);

        // getRecords()：当前这一页的订单列表（已经只有 size 条以内了）
        List<Order> orders = result.getRecords();
        // 这一页的订单可能属于不同用户：先把这些订单里的 userId 收集起来，一次批量查出用户名，得到 userId -> 用户名 的 Map
        Map<Long, String> usernameMap = loadUsernames(orders);
        // stream().map().toList()：把 List<Order> 逐个转成 List<OrderVO>。lambda 里的 o 是当前这条订单，
        // usernameMap.get(o.getUserId()) 是按它的 userId 去 Map 里取用户名；取不到（user 服务挂了）就是 null，不影响订单返回
        List<OrderVO> vos = orders.stream()
                .map(o -> toVO(o, usernameMap.get(o.getUserId())))
                .toList();

        // 把 MyBatis-Plus 的 IPage 转成我们自己的 PageResult 再返回，不让框架的类型泄露到接口上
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
        // SQL 已经按用户分好组，每个用户一条汇总，此时 username 还是 null
        List<UserOrderStat> stats = orderMapper.selectUserOrderStats(userIds);
        // 从统计结果里把 userId 抽出来（map(UserOrderStat::userId)），一次性批量查用户名
        Map<Long, String> usernameMap = loadUsernamesByIds(
                stats.stream().map(UserOrderStat::userId).toList());
        // UserOrderStat 是不可变 record，带上用户名要新建一份
        return stats.stream()
                // s 是 SQL 查出来的一条统计。record 没有 setter，没法直接改 s 里的 username，只能 new 一个新的：
                // 前五个值原样抄过来，最后一个参数（username）从 null 换成 usernameMap 里查到的用户名
                .map(s -> new UserOrderStat(s.userId(), s.totalCount(), s.totalAmount(),
                        s.paidAmount(), s.lastOrderTime(), usernameMap.get(s.userId())))
                // toList()：把 map 出来的新对象收成一个新的 List 返回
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
        // 一条带条件的 UPDATE：状态从"待支付"改成"已支付"，WHERE 里限定订单号 + 用户 + 当前必须是待支付
        // affected = 实际改了几行
        int affected = orderMapper.updateStatusByOrderNo(orderNo, userId, STATUS_UNPAID, STATUS_PAID);
        // 支付成功 affected 是 1。是 0 说明 WHERE 一条都没匹配上：订单号不存在、不是本人的、或者状态已经不是待支付（被重复支付）
        if (affected == 0) {
            // 三种失败原因在这里长得一模一样（都是 0 行），分不出是哪一种，所以把 userId、orderNo 都打进日志，方便对着查。
            // 也无法向前端区分具体原因（手上只有"0 行"这一个信息）。不区分反而更安全：不会泄露"这个订单号是否存在"
            log.warn("[pay] 支付失败，订单不存在 / 不属于该用户 / 状态不是待支付 userId={} orderNo={}",
                    userId, orderNo);
            // 返回 false 而不是抛异常：Service 只说明"没改成"这个事实，怎么回应前端交给 Controller（它会抛 4006 的 BusinessException）
            return false;
        }
        // 走到这里 affected 是 1：支付成功，打一条 info 日志留下记录
        log.info("[pay] 支付成功 orderNo={}", orderNo);
        // 返回 true，Controller 据此给前端返回 Result.success(true)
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
        // params 就是交给 XML 的"条件袋"，key 要和 XML 里 #{}、<if test="..."> 用到的名字一致
        Map<String, Object> params = new HashMap<>();
        // userId 不用判空：它是 Controller 用 @RequestHeader 从 X-User-Id 取的，这个头必传（缺了直接 401）。
        // 所以它一定进 Map，XML 里 user_id = ? 这个条件一定生效 —— 这个接口只能查到自己的订单
        params.put("userId", userId);
        // status 是可选筛选（?status=0 只看待支付）。前端没传时它是 null，null 就不 put，
        // XML 里对应的 <if test="status != null"> 整段跳过 = 不按状态筛选
        if (status != null) {
            params.put("status", status);
        }
        // 空列表也别放进去：XML 的 <foreach> 遇到空集合会拼出 IN () 报语法错误
        // 两个条件要一起看：statusList != null 是"前端传没传"，!statusList.isEmpty() 是"传了但里面一个值都没有"。
        // && 是短路求值：左边不成立时右边根本不执行，所以 statusList 为 null 时不会去调 isEmpty() 造成空指针
        if (statusList != null && !statusList.isEmpty()) {
            // statusList = [0, 1] 表示"待支付、已支付的都查出来"，对应 URL ?statusList=0&statusList=1，
            // 放进 Map 后 XML 用 <foreach collection="statusList"> 把它展开成 AND status IN ( ?, ? )
            params.put("statusList", statusList);
        }
        // 把 Map 整个打出来：排查"这条订单为什么没查出来"时，先看条件袋里到底装了什么
        log.debug("[searchByMap] params={}", params);
        // 把条件袋交给 XML 里的 selectByConditionMap（方法名 = <select id>）。只有一个 Map 参数，所以 XML 里能直接写 #{userId}
        List<Order> orders = orderMapper.selectByConditionMap(params);
        // 和 search 一样：先把这批订单涉及的用户名一次查出来，得到 userId -> 用户名 的 Map
        Map<Long, String> usernameMap = loadUsernames(orders);
        // 和上面 search 的最后一步一样：先批量查用户名，再把 List<Order> 转成 List<OrderVO>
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
        // 和上面一样：只把有值的条件放进 Map
        Map<String, Object> params = new HashMap<>();
        // userId 必传（来自 X-User-Id 请求头），固定按用户过滤
        params.put("userId", userId);
        // status 可选：没传（null）就不 put，XML 里就不会拼 status = ?
        if (status != null) {
            params.put("status", status);
        }
        // limit 可选：传了就在 SQL 末尾拼 LIMIT ?，只返回前几条（结果按 id 倒序，所以就是最近下的几笔）；不传就返回全部
        if (limit != null) {
            params.put("limit", limit);
        }
        // 把条件袋整个打出来，排查时看看到底带了哪些条件
        log.debug("[searchMaps] params={}", params);
        // 返回值不转 VO：Mapper 查出来的是 List<Map<列名, 值>>，原样返回，演示"没有实体类时数据长什么样"
        return orderMapper.selectMapsByMap(params);
    }

    // ==================================================================
    // 私有辅助方法
    // ==================================================================

    /** 单个用户：通过 Feign 调 ms-user 拿用户名，带降级 */
    private String fetchUsernameSafely(Long userId) {
        try {
            // 这一行看起来是普通方法调用，实际是 Feign 发了一个 HTTP 请求到 ms-user，返回的 JSON 已被转成 Result<UserVO>
            Result<UserVO> result = userClient.getUserById(userId);
            // 拿到的是 {code, msg, data}：data 里才是用户信息，data 为 null 说明没查到这个人
            // 两个判空用 || 连起来，任何一个成立都算"没拿到用户"：
            //   result == null        连响应对象都没有
            //   result.data() == null 有响应，但 data 是空的。最常见的是这个 id 没有对应用户：
            //                         user 服务会抛 BusinessException(4004, "用户不存在")，返回的 Result 里 data 就是 null
            if (result == null || result.data() == null) {
                // 三元运算符"条件 ? 真时的值 : 假时的值"：result 为 null 时直接写 result.code() 会空指针，
                // 所以先判断 —— 是 null 就打 null，不是就打 code / msg（比如 4004 / 用户不存在）
                log.warn("[fetchUsername] user 服务未返回数据 userId={} code={} msg={}",
                        userId, result == null ? null : result.code(), result == null ? null : result.msg());
                return null;
            }
            // 能走到这里 result 和 data 都不为 null 了，放心取用户名（UserVO 是 record，访问器写法是 username()）
            return result.data().username();
        } catch (Exception e) {
            // 走到这里说明 HTTP 请求本身出错了（连接超时、user 服务宕机...）。
            // 捕获后返回 null 而不是往外抛：用户名只是"锦上添花"，不能因为它让下单/查订单失败，这叫"降级"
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
        // 没有订单就不需要查用户名，返回一个空的不可变 Map（不用再 new HashMap，也省一次远程调用）
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyMap();
        }
        // 把订单里的 userId 抽出来，distinct() 去重，toList() 收成 List<Long>
        List<Long> userIds = orders.stream().map(Order::getUserId).distinct().toList();
        // 去重后的 id 列表交给下面那个方法，一次 HTTP 请求批量查回来
        return loadUsernamesByIds(userIds);
    }

    /** 一批 userId：调 ms-user 的批量接口一次拿回用户名，返回 userId -> username 的映射 */
    private Map<Long, String> loadUsernamesByIds(List<Long> userIds) {
        // 和上面 loadUsernames 一样：没有要查的 id 就直接返回空 Map，不发这次 HTTP 请求
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            // 一次 HTTP 请求查一批用户（对应 GET /user/batch?ids=1&ids=2...），比循环单查快得多
            Result<List<UserVO>> result = userClient.listByIds(userIds);
            // 和 fetchUsernameSafely 里一样：result 为 null 是连响应都没有，data 为 null 是 user 服务返回了失败结果
            // （Result.fail(...) 里 data 就是 null，比如 user 服务内部出异常被它的全局异常处理器接住）
            if (result == null || result.data() == null) {
                // 把整批 userId 打出来，方便去 user 服务的日志里对照这批人为什么没返回
                log.warn("[loadUsernames] user 服务未返回数据 userIds={}", userIds);
                // 返回空 Map 而不是 null：调用方拿它 .get(...) 取不到就是 null，不用再多判一次空
                return Collections.emptyMap();
            }
            // 把 List<UserVO> 转成 Map<用户id, 用户名>，之后按 id 取用户名是 O(1)
            return result.data().stream()
                    // 先滤掉脏数据：id 或 username 缺失的用户不放进 Map
                    .filter(u -> u.id() != null && u.username() != null)
                    // toMap(键, 值, 遇到重复键怎么办)：(a, b) -> a 表示保留先出现的那个。
                    // 不写第三个参数的话，一旦有重复 id 就会直接抛 IllegalStateException
                    // collect(...)：流的收尾操作，比 toList() 更通用 —— 收成什么东西由括号里传的"收集器"决定，这里是收成 Map。
                    // 前两个参数 UserVO::id、UserVO::username 是方法引用，等价于 u -> u.id()、u -> u.username()：
                    // 第一个参数当 key，第二个参数当 value，所以得到的是 {用户id=用户名}
                    .collect(Collectors.toMap(UserVO::id, UserVO::username, (a, b) -> a));
        } catch (Exception e) {
            // 走到这里说明这次 HTTP 调用本身出错了（连不上 ms-user、超时、返回的内容解析失败...），
            // 和上面"data 为 null"不是一回事：那是对方正常回话但没数据，这是话都没说上
            log.warn("[loadUsernames] 批量调用 ms-user 失败，降级为不显示用户名 reason={}", e.getMessage());
            // 降级：返回空 Map，这一页订单照常返回，只是 username 为 null。不能往外抛，否则整页订单都查不出来
            return Collections.emptyMap();
        }
    }

    /** 订单号：时间戳 + 随机数，学习用；生产会用雪花算法或独立的发号服务 */
    private String generateOrderNo() {
        // 形如 202612101530451234：前 14 位是精确到秒的时间，后 4 位随机数避免同一秒内的订单撞号
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    /** 把数据库实体 Order 转成返回给前端的 OrderVO（少暴露 updated_at、deleted 这些内部字段） */
    private OrderVO toVO(Order o, String username) {
        // OrderVO 是 record，没有 setter，只能用 new 一次性把 8 个字段按顺序传进去。
        // 前 3 个（id、orderNo、userId）和后 4 个从实体 Order 上取；第 4 个 username 是外面查好传进来的（Order 表里没有用户名）
        return new OrderVO(o.getId(), o.getOrderNo(), o.getUserId(), username,
                o.getProductName(), o.getAmount(), o.getStatus(), o.getCreatedAt());
    }
}
