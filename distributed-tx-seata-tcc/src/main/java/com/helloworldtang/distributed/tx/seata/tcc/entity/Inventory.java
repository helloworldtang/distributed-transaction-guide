package com.helloworldtang.distributed.tx.seata.tcc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Inventory {
    private Long id;
    private Long productId;
    private Integer stock;
    private Integer frozenStock;
    private LocalDateTime updateTime;
}
