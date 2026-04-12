package com.helloworldtang.distributed.tx.local.msg.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class OrderService {
    @Transactional
    public void createOrder(Long userId, BigDecimal amount) {
        System.out.println("本地事务：创建订单 + 写消息表");
    }
    @Scheduled(fixedDelay = 5000)
    public void sendPendingMessages() {
        System.out.println("定时任务：扫描PENDING消息，发送到MQ");
    }
}
