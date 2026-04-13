package com.helloworldtang.distributed.tx.tcc.mapper;

import com.helloworldtang.distributed.tx.tcc.entity.Account;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AccountMapper {

    @Select("SELECT * FROM t_account WHERE user_id = #{userId}")
    Account selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE t_account SET frozen_balance = frozen_balance + #{amount} WHERE user_id = #{userId} AND balance >= #{amount}")
    int freezeBalance(@Param("userId") Long userId, @Param("amount") Double amount);

    @Update("UPDATE t_account SET balance = balance - #{amount}, frozen_balance = frozen_balance - #{amount} WHERE user_id = #{userId}")
    int confirmDeduct(@Param("userId") Long userId, @Param("amount") Double amount);

    @Update("UPDATE t_account SET frozen_balance = frozen_balance - #{amount} WHERE user_id = #{userId} AND frozen_balance >= #{amount}")
    int cancelFreeze(@Param("userId") Long userId, @Param("amount") Double amount);
}
