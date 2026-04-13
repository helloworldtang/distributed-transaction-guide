package com.helloworldtang.distributed.tx.saga.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Inventory {
    private Long id;
    private Long productId;
    private Integer stock;
    private LocalDateTime updateTime;
}
