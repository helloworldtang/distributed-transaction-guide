package com.helloworldtang.distributed.tx.tcc.mapper;

import com.helloworldtang.distributed.tx.tcc.entity.TccTransaction;
import org.apache.ibatis.annotations.*;

@Mapper
public interface TccTransactionMapper {

    @Insert("INSERT INTO t_tcc_transaction (tx_id, business_type, status, try_time) VALUES (#{txId}, #{businessType}, #{status}, #{tryTime})")
    int insert(TccTransaction transaction);

    @Update("UPDATE t_tcc_transaction SET status = #{status}, confirm_time = #{confirmTime}, retry_count = retry_count + 1 WHERE tx_id = #{txId}")
    int updateConfirm(@Param("txId") String txId, @Param("status") String status, @Param("confirmTime") java.time.LocalDateTime confirmTime);

    @Update("UPDATE t_tcc_transaction SET status = #{status}, cancel_time = #{cancelTime}, retry_count = retry_count + 1 WHERE tx_id = #{txId}")
    int updateCancel(@Param("txId") String txId, @Param("status") String status, @Param("cancelTime") java.time.LocalDateTime cancelTime);

    @Select("SELECT * FROM t_tcc_transaction WHERE tx_id = #{txId}")
    TccTransaction selectByTxId(@Param("txId") String txId);
}
