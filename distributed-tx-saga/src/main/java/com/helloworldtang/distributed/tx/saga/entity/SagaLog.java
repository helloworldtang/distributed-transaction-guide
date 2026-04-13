package com.helloworldtang.distributed.tx.saga.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SagaLog {
    private Long id;
    private String sagaId;
    private String stepName;
    private String stepType;
    private String status;
    private LocalDateTime createTime;
}
