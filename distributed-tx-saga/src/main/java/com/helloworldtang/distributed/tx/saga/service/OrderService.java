package com.helloworldtang.distributed.tx.saga.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class OrderService {
    // 正向操作
    public void createOrder(Long userId, BigDecimal amount) {
        System.out.println("Saga T1: 创建订单");
    }
    public void decreaseInventory(Long productId, int count) {
        System.out.println("Saga T2: 扣减库存");
    }
    public void decreaseBalance(Long userId, BigDecimal amount) {
        System.out.println("Saga T3: 扣减余额");
    }
    // 补偿操作（注意是反向操作，不是回滚）
    public void cancelOrder(Long orderId) {
        System.out.println("Saga C1: 取消订单");
    }
    public void increaseInventory(Long productId, int count) {
        System.out.println("Saga C2: 恢复库存（加库存，不是回滚）");
    }
    public void increaseBalance(Long userId, BigDecimal amount) {
        System.out.println("Saga C3: 恢复余额");
    }
}
