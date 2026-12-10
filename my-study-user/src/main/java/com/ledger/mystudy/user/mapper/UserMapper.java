package com.ledger.mystudy.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.mystudy.user.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 只要继承 BaseMapper，增删改查的单表方法就都有了（selectById / insert / updateById / deleteById ...），
 * 不用写一行 SQL。复杂查询才需要自己写。
 *
 * 【知识点】MyBatis 的玩法：你只写接口，不写实现类。启动时 MyBatis 用"动态代理"凭空造出一个实现，
 * 你调 selectById，它就去执行对应的 SQL 再把结果映射成 User 对象。
 * 泛型 User 就是在告诉它：这个 Mapper 操作的是 ms_user 表（表名在 User 类的 @TableName 里）。
 *
 * @Mapper：把这个接口标记成 MyBatis 的 Mapper。本项目启动类上还写了 @MapperScan，
 * 两者留一个就够，这里写上是为了单独看这个文件时也知道它是干嘛的。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
