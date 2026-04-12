package com.helloworldtang.distributed.tx.xa.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * XA分布式事务示例
 * 核心原理：基于两阶段提交（2PC）的强一致性方案
 */
@Service
public class OrderService {

    /**
     * 创建订单并扣减余额
     * XA流程：
     * 1. Prepare阶段：执行SQL但不COMMIT，锁定资源
     * 2. Commit/Rollback阶段：协调者通知提交或回滚
     */
    @Transactional
    public void createOrder(Long userId, BigDecimal amount) {
        System.out.println("XA Prepare: 执行SQL，锁定资源");
        System.out.println("XA Commit: 提交事务，释放锁");
    }
}
