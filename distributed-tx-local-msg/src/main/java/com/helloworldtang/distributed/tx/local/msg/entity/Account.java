package com.helloworldtang.distributed.tx.local.msg.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Account {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private LocalDateTime updateTime;
}
