package com.helloworldtang.distributed.tx.seata.at.mapper;

import com.helloworldtang.distributed.tx.seata.at.entity.Account;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;

@Mapper
public interface AccountMapper {

    @Select("SELECT * FROM t_account WHERE user_id = #{userId}")
    Account selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE t_account SET balance = balance - #{amount} WHERE user_id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
