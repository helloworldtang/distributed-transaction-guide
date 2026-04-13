package com.helloworldtang.distributed.tx.tcc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TccTransaction {
    private String txId;
    private String businessType;
    private String status;
    private LocalDateTime tryTime;
    private LocalDateTime confirmTime;
    private LocalDateTime cancelTime;
    private Integer retryCount;
}
