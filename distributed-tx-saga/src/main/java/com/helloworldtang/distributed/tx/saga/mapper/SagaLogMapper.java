package com.helloworldtang.distributed.tx.saga.mapper;

import com.helloworldtang.distributed.tx.saga.entity.SagaLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SagaLogMapper {

    @Insert("INSERT INTO t_saga_log (saga_id, step_name, step_type, status) VALUES (#{sagaId}, #{stepName}, #{stepType}, #{status})")
    int insert(SagaLog log);

    @Select("SELECT * FROM t_saga_log WHERE saga_id = #{sagaId} ORDER BY create_time DESC")
    List<SagaLog> selectBySagaId(@Param("sagaId") String sagaId);
}
