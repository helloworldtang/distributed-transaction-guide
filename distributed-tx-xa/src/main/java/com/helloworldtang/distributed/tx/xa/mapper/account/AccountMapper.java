package com.helloworldtang.distributed.tx.xa.mapper.account;

import com.helloworldtang.distributed.tx.xa.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface AccountMapper {

    @Select("SELECT * FROM t_account WHERE user_id = #{userId}")
    Account selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE t_account SET balance = balance - #{amount} WHERE user_id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
