package com.helloworldtang.distributed.tx.tcc.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class OrderService {
    // Try：冻结资源
    public boolean tryCreateOrder(Long userId, BigDecimal amount) {
        System.out.println("TCC Try: 冻结资源");
        return true;
    }
    // Confirm：确认执行
    public boolean confirm(String txId) {
        System.out.println("TCC Confirm: 确认执行");
        return true;
    }
    // Cancel：取消回滚
    public boolean cancel(String txId) {
        System.out.println("TCC Cancel: 释放资源");
        return true;
    }
}
