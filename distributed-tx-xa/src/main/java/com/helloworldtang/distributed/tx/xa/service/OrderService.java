package com.helloworldtang.distributed.tx.xa.service;

import com.helloworldtang.distributed.tx.xa.entity.Account;
import com.helloworldtang.distributed.tx.xa.entity.Order;
import com.helloworldtang.distributed.tx.xa.mapper.account.AccountMapper;
import com.helloworldtang.distributed.tx.xa.mapper.order.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * XA分布式事务示例
 * 核心原理：基于两阶段提交（2PC）的强一致性方案
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final AccountMapper accountMapper;

    /**
     * 创建订单并扣减余额
     * XA流程：
     * 1. Prepare阶段：执行SQL但不COMMIT，锁定资源
     * 2. Commit/Rollback阶段：协调者通知提交或回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(Long userId, BigDecimal amount) {
        log.info("XA Prepare: 开始准备阶段，查询账户余额");
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        log.info("XA Prepare: 扣减账户余额, 当前余额: {}, 扣减金额: {}", account.getBalance(), amount);
        int affectedRows = accountMapper.deductBalance(userId, amount);
        if (affectedRows == 0) {
            throw new RuntimeException("扣款失败");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setAmount(amount);
        order.setCreateTime(LocalDateTime.now());

        log.info("XA Prepare: 插入订单记录");
        orderMapper.insert(order);

        log.info("XA Commit: 两阶段提交成功，订单ID: {}, 事务结束", order.getId());
    }
}
