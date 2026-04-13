package com.helloworldtang.distributed.tx.xa.mapper.order;

import com.helloworldtang.distributed.tx.xa.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {
    @Insert("INSERT INTO t_order (user_id, amount) VALUES (#{userId}, #{amount})")
    int insert(Order order);
}
