package com.helloworldtang.distributed.tx.seata.tcc.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private Long userId;
    private Long productId;
    private BigDecimal amount;
    private Integer count;
    private String status;
    private LocalDateTime createTime;
}
