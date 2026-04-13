package com.helloworldtang.distributed.tx.local.msg.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LocalMessage {
    private Long id;
    private Long orderId;
    private String topic;
    private String tag;
    private String messageKey;
    private String messageBody;
    private String status;
    private LocalDateTime sendTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
