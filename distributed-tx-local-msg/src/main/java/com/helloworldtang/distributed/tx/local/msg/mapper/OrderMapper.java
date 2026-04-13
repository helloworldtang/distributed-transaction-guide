package com.helloworldtang.distributed.tx.local.msg.mapper;

import com.helloworldtang.distributed.tx.local.msg.entity.Order;
import org.apache.ibatis.annotations.*;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO t_order (user_id, amount, status) VALUES (#{userId}, #{amount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Update("UPDATE t_order SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT * FROM t_order WHERE id = #{id}")
    Order selectById(@Param("id") Long id);
}
