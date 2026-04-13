package com.helloworldtang.distributed.tx.seata.tcc.mapper;

import com.helloworldtang.distributed.tx.seata.tcc.entity.Inventory;
import org.apache.ibatis.annotations.*;

@Mapper
public interface InventoryMapper {

    @Select("SELECT * FROM t_inventory WHERE product_id = #{productId}")
    Inventory selectByProductId(@Param("productId") Long productId);

    @Update("UPDATE t_inventory SET frozen_stock = frozen_stock + #{count} WHERE product_id = #{productId} AND stock >= #{count}")
    int freezeStock(@Param("productId") Long productId, @Param("count") Integer count);

    @Update("UPDATE t_inventory SET stock = stock - #{count}, frozen_stock = frozen_stock - #{count} WHERE product_id = #{productId} AND frozen_stock >= #{count}")
    int confirmDecrease(@Param("productId") Long productId, @Param("count") Integer count);

    @Update("UPDATE t_inventory SET frozen_stock = frozen_stock - #{count} WHERE product_id = #{productId} AND frozen_stock >= #{count}")
    int cancelFreeze(@Param("productId") Long productId, @Param("count") Integer count);
}
