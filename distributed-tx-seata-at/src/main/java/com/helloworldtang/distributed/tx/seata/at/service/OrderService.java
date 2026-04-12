package com.helloworldtang.distributed.tx.seata.at.service;

import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class OrderService {
    /**
     * Seata AT模式
     * 核心原理：一阶段提交本地事务，二阶段异步回滚或提交
     */
    @GlobalTransactional(name = "create-order", rollbackFor = Exception.class)
    public void createOrder(Long userId, BigDecimal amount) {
        System.out.println("Seata AT: 一阶段 - 执行SQL，记录UNDO LOG，提交本地事务");
        System.out.println("Seata AT: 二阶段 - 异步提交（成功）或回滚（失败）");
    }
}
