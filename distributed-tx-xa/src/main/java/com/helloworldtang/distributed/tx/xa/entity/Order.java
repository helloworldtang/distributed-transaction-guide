package com.helloworldtang.distributed.tx.xa.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private LocalDateTime createTime;
}
