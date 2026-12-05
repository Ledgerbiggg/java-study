package com.ledger.mystudy.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.mystudy.user.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 只要继承 BaseMapper，增删改查的单表方法就都有了（selectById / insert / updateById / deleteById ...），
 * 不用写一行 SQL。复杂查询才需要自己写。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
