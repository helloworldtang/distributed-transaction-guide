package com.helloworldtang.distributed.tx.tcc.service;

import com.helloworldtang.distributed.tx.tcc.entity.Account;
import com.helloworldtang.distributed.tx.tcc.entity.Order;
import com.helloworldtang.distributed.tx.tcc.entity.TccTransaction;
import com.helloworldtang.distributed.tx.tcc.mapper.AccountMapper;
import com.helloworldtang.distributed.tx.tcc.mapper.OrderMapper;
import com.helloworldtang.distributed.tx.tcc.mapper.TccTransactionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final AccountMapper accountMapper;
    private final TccTransactionMapper tccTransactionMapper;

    private static final String TX_STATUS_TRY = "TRY";
    private static final String TX_STATUS_CONFIRMED = "CONFIRMED";
    private static final String TX_STATUS_CANCELLED = "CANCELLED";

    /**
     * Try阶段：冻结资源
     * 1. 创建订单（状态PENDING）
     * 2. 冻结账户余额
     * 3. 记录事务状态
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean tryCreateOrder(Long userId, BigDecimal amount, String txId) {
        log.info("TCC Try: 开始Try阶段, txId: {}", txId);

        // 检查事务是否已存在（幂等性）
        TccTransaction existingTx = tccTransactionMapper.selectByTxId(txId);
        if (existingTx != null && TX_STATUS_CONFIRMED.equals(existingTx.getStatus())) {
            log.info("TCC Try: 事务已确认，无需重复Try");
            return true;
        }

        // 查询账户
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setAmount(amount);
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 冻结余额
        int affectedRows = accountMapper.freezeBalance(userId, amount.doubleValue());
        if (affectedRows == 0) {
            throw new RuntimeException("冻结余额失败");
        }

        // 记录事务状态
        TccTransaction transaction = new TccTransaction();
        transaction.setTxId(txId);
        transaction.setBusinessType("ORDER_CREATE");
        transaction.setStatus(TX_STATUS_TRY);
        transaction.setTryTime(LocalDateTime.now());
        transaction.setRetryCount(0);
        tccTransactionMapper.insert(transaction);

        log.info("TCC Try: Try阶段完成, 订单ID: {}, txId: {}", order.getId(), txId);
        return true;
    }

    /**
     * Confirm阶段：确认执行
     * 1. 更新订单状态为CONFIRMED
     * 2. 扣除冻结的余额
     * 3. 更新事务状态
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean confirm(String txId) {
        log.info("TCC Confirm: 开始Confirm阶段, txId: {}", txId);

        // 查询事务状态
        TccTransaction transaction = tccTransactionMapper.selectByTxId(txId);
        if (transaction == null) {
            log.warn("TCC Confirm: 事务不存在，可能发生了空回滚, txId: {}", txId);
            return false;
        }

        // 幂等性检查
        if (TX_STATUS_CONFIRMED.equals(transaction.getStatus())) {
            log.info("TCC Confirm: 事务已确认，无需重复确认, txId: {}", txId);
            return true;
        }

        // 更新订单状态（这里简化处理，实际应根据业务查询订单）
        // 在实际应用中，需要在订单表中关联txId

        // 确认扣除余额
        Order order = orderMapper.selectById(1L); // 简化处理
        if (order != null) {
            accountMapper.confirmDeduct(order.getUserId(), order.getAmount().doubleValue());
            orderMapper.updateStatus(order.getId(), "CONFIRMED");
        }

        // 更新事务状态
        tccTransactionMapper.updateConfirm(txId, TX_STATUS_CONFIRMED, LocalDateTime.now());

        log.info("TCC Confirm: Confirm阶段完成, txId: {}", txId);
        return true;
    }

    /**
     * Cancel阶段：取消回滚
     * 1. 更新订单状态为CANCELLED
     * 2. 释放冻结的余额
     * 3. 更新事务状态
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean cancel(String txId) {
        log.info("TCC Cancel: 开始Cancel阶段, txId: {}", txId);

        // 查询事务状态
        TccTransaction transaction = tccTransactionMapper.selectByTxId(txId);

        // 处理空回滚：Try未执行但Cancel已到达
        if (transaction == null) {
            log.warn("TCC Cancel: 空回滚 - Try未执行, txId: {}", txId);
            // 在实际应用中，可以记录事务为已取消，避免后续Try执行（悬挂）
            return true;
        }

        // 幂等性检查
        if (TX_STATUS_CANCELLED.equals(transaction.getStatus())) {
            log.info("TCC Cancel: 事务已取消，无需重复取消, txId: {}", txId);
            return true;
        }

        // 释放冻结余额
        Order order = orderMapper.selectById(1L); // 简化处理
        if (order != null) {
            accountMapper.cancelFreeze(order.getUserId(), order.getAmount().doubleValue());
            orderMapper.updateStatus(order.getId(), "CANCELLED");
        }

        // 更新事务状态
        tccTransactionMapper.updateCancel(txId, TX_STATUS_CANCELLED, LocalDateTime.now());

        log.info("TCC Cancel: Cancel阶段完成, txId: {}", txId);
        return true;
    }
}

