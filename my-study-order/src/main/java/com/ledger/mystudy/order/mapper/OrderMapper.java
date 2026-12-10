package com.ledger.mystudy.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.mystudy.order.model.entity.Order;
import com.ledger.mystudy.order.model.query.OrderQuery;
import com.ledger.mystudy.order.model.vo.UserOrderStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 订单 Mapper。三种写法都在这里，从简单到复杂：
 *
 *   1. BaseMapper 自带方法     —— 单表增删改查，一行 SQL 都不用写
 *   2. 注解（@Select 等）      —— SQL 很短时直接写在接口上
 *   3. XML 映射文件            —— SQL 复杂、带动态条件时写到 resources/mapper/OrderMapper.xml
 *
 * 装 MyBatisX 插件后，方法左边有小鸟图标，可以点击跳到对应的 XML。
 */
// @Mapper：把这个接口注册成 MyBatis 的 Mapper Bean。本项目启动类上还有 @MapperScan，两者留一个就够
@Mapper
// extends BaseMapper<Order>：白送一套单表增删改查方法（insert / selectById / selectList / updateById / deleteById ...），
// 泛型写 Order，意思就是"这些方法操作的是 ms_order 表"
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 【注解写法】查某个用户、某个状态下的订单数量。
     *
     * 多个参数必须加 @Param 起名字，否则 SQL 里不知道该用哪个（只有一个参数时可以省略）。
     * 简短 SQL 用注解很方便，但一旦有 <if> 这种动态逻辑，注解要写 <script> 包起来，很难读，就该换 XML。
     */
    // #{userId} 是"预编译占位符"，MyBatis 会把它替换成 ? 并安全地设值，不会有 SQL 注入问题
    @Select("SELECT COUNT(*) FROM ms_order WHERE user_id = #{userId} AND status = #{status} AND deleted = 0")
    long countByUserAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 【XML 写法】按可选条件查订单列表。SQL 在 OrderMapper.xml 的 <select id="selectByCondition">。
     * 参数是一个对象，XML 里直接写它的属性名（#{userId}、#{status} ...）。
     */
    // 方法没有方法体：MyBatis 启动时按"方法名 = XML 里 <select> 的 id"去找对应的 SQL，运行时用动态代理生成实现
    List<Order> selectByCondition(OrderQuery query);

    /**
     * 【XML 写法】按订单号批量查询，演示 <foreach> 拼 IN (...)。
     * 调用前必须保证 orderNos 非空，空集合会拼出 IN () 语法错误。
     */
    // 返回 List<Order>：查到几行就装几个 Order 对象；一条都没有返回空集合（不是 null）
    List<Order> selectByOrderNos(@Param("orderNos") List<String> orderNos);

    /**
     * 【XML 写法】按用户分组统计订单，演示 GROUP BY + 聚合函数 + 结果映射到专门的类。
     * userIds 为空时统计所有用户。
     */
    List<UserOrderStat> selectUserOrderStats(@Param("userIds") List<Long> userIds);

    /**
     * 【XML 写法】带前置状态条件的更新：只有当前状态等于 expectedStatus 时才改成 status。
     * WHERE 里带了 user_id 做归属校验：订单不是这个用户的，同样返回 0。
     * 返回受影响的行数，0 表示订单不存在 / 不属于该用户 / 状态已经被改过。
     * 这是"乐观锁"的一种简化写法，用来防止重复支付、重复取消。
     */
    // 返回 int：这条 UPDATE 实际改了几行。0 就说明条件没匹配上（订单不存在 / 不是本人的 / 状态不对）
    int updateStatusByOrderNo(@Param("orderNo") String orderNo,
                              @Param("userId") Long userId,
                              @Param("expectedStatus") Integer expectedStatus,
                              @Param("status") Integer status);

    /**
     * 【XML + 分页插件】分页查询。
     *
     * 第一个参数传 IPage：MyBatis-Plus 的分页插件拦截这条 SQL，自动做两件事：
     *   1. 先执行 SELECT COUNT(*) 查总数
     *   2. 再在原 SQL 后面拼 LIMIT ?, ? 只取当前页
     * 方法返回的 page 对象里就有记录列表、总数、总页数。
     * 写法约定：IPage 参数放第一个，查询条件放第二个。
     *
     * 为什么 query 要加 @Param：这个方法有两个参数，XML 里写 #{userId} 时 MyBatis 不知道它属于 page 还是 query，
     * 所以要用 @Param 给它起名，XML 里写 #{query.userId}。Page 参数不用加，分页插件是自己从参数列表里找到 IPage 的。
     */
    // 返回值和第一个参数是同一个 page 对象：插件把查到的记录、总数、总页数直接填进去再返回
    IPage<Order> selectPageByCondition(Page<Order> page, @Param("query") OrderQuery query);

    // ==================================================================
    // 【Map 传参】对照上面的 OrderQuery 写法
    // ==================================================================

    /**
     * 【XML 写法 · Map 传参】条件装在 Map 里，key 对应 XML 里的 #{userId} / #{status} / #{statusList}。
     *
     * 和 selectByCondition 的区别只在"参数容器"：那边是 OrderQuery record，这边是 Map。
     * XML 里直接写 key 名，用法和对象属性一样；key 不存在时取到 null，<if> 条件不成立、条件不拼上。
     *
     * 方法名故意不叫 selectByMap：那是 BaseMapper 自带方法（按"列名 = 值"等值查），别和它重名。
     *
     * 【坑】只有一个 Map 参数时不要加 @Param。加了之后 XML 里必须写 #{query.userId}（带前缀），
     * 直接写 #{userId} 会报：BindingException: Parameter 'userId' not found.
     */
    // 注意参数是 Map<String, Object>：什么 key、什么类型的值都能塞，编译期查不出来，写错 key 要到运行时才发现
    List<Order> selectByConditionMap(Map<String, Object> params);

    /**
     * 【XML 写法 · Map 传参 + Map 接结果】条件用 Map 传、结果每行也是 Map（列名 -> 值）。
     * userId / status 精确匹配，limit 限制返回条数。
     */
    // 没有任何注解，SQL 全在 XML 里（id="selectMapsByMap"）
    List<Map<String, Object>> selectMapsByMap(Map<String, Object> params);
}
