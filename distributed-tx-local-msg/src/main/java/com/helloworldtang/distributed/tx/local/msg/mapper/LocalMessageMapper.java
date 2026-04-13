package com.helloworldtang.distributed.tx.local.msg.mapper;

import com.helloworldtang.distributed.tx.local.msg.entity.LocalMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LocalMessageMapper {

    @Insert("INSERT INTO t_local_message (order_id, topic, tag, message_key, message_body, status) VALUES (#{orderId}, #{topic}, #{tag}, #{messageKey}, #{messageBody}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LocalMessage message);

    @Select("SELECT * FROM t_local_message WHERE status = 'PENDING' ORDER BY create_time ASC LIMIT #{limit}")
    List<LocalMessage> selectPendingMessages(@Param("limit") int limit);

    @Update("UPDATE t_local_message SET status = #{status}, send_time = #{sendTime} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("sendTime") java.time.LocalDateTime sendTime);

    @Select("SELECT * FROM t_local_message WHERE id = #{id}")
    LocalMessage selectById(@Param("id") Long id);
}
