package com.helloworldtang.distributed.tx.saga.mapper;

import com.helloworldtang.distributed.tx.saga.entity.Inventory;
import org.apache.ibatis.annotations.*;

@Mapper
public interface InventoryMapper {

    @Select("SELECT * FROM t_inventory WHERE product_id = #{productId}")
    Inventory selectByProductId(@Param("productId") Long productId);

    @Update("UPDATE t_inventory SET stock = stock - #{count} WHERE product_id = #{productId} AND stock >= #{count}")
    int decreaseStock(@Param("productId") Long productId, @Param("count") Integer count);

    @Update("UPDATE t_inventory SET stock = stock + #{count} WHERE product_id = #{productId}")
    int increaseStock(@Param("productId") Long productId, @Param("count") Integer count);
}
