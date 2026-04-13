package com.helloworldtang.distributed.tx.saga.service;

import com.helloworldtang.distributed.tx.saga.entity.Account;
import com.helloworldtang.distributed.tx.saga.entity.Inventory;
import com.helloworldtang.distributed.tx.saga.entity.Order;
import com.helloworldtang.distributed.tx.saga.entity.SagaLog;
import com.helloworldtang.distributed.tx.saga.mapper.AccountMapper;
import com.helloworldtang.distributed.tx.saga.mapper.InventoryMapper;
import com.helloworldtang.distributed.tx.saga.mapper.OrderMapper;
import com.helloworldtang.distributed.tx.saga.mapper.SagaLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Saga分布式事务示例
 * 核心原理：把长事务拆成多个本地事务，失败时逆序执行补偿操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final InventoryMapper inventoryMapper;
    private final AccountMapper accountMapper;
    private final SagaLogMapper sagaLogMapper;

    private static final String STEP_TYPE_FORWARD = "FORWARD";
    private static final String STEP_TYPE_COMPENSATE = "COMPENSATE";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";

    /**
     * 执行Saga事务
     * 正向：T1(T1) → T2 → T3
     * 补偿：C2 ← C1 (如果T3失败)
     */
    public void executeSaga(Long userId, Long productId, BigDecimal amount, Integer count) {
        String sagaId = UUID.randomUUID().toString();
        log.info("Saga开始执行, sagaId: {}", sagaId);

        try {
            // T1: 创建订单
            Long orderId = createOrder(userId, productId, amount, count, sagaId);
            logSagaStep(sagaId, "T1_CREATE_ORDER", STEP_TYPE_FORWARD, STATUS_SUCCESS);

            // T2: 扣减库存
            decreaseInventory(productId, count, sagaId);
            logSagaStep(sagaId, "T2_DECREASE_INVENTORY", STEP_TYPE_FORWARD, STATUS_SUCCESS);

            // T3: 扣减余额（假设这里失败）
            decreaseBalance(userId, amount, sagaId);
            logSagaStep(sagaId, "T3_DECREASE_BALANCE", STEP_TYPE_FORWARD, STATUS_SUCCESS);

            log.info("Saga执行成功, sagaId: {}", sagaId);

        } catch (Exception e) {
            log.error("Saga执行失败，开始补偿, sagaId: {}", sagaId, e);

            // 读取已执行的正向步骤，逆序补偿
            List<SagaLog> logs = sagaLogMapper.selectBySagaId(sagaId);

            // 逆序补偿：C2 ← C1 (跳过T3，因为T3已经失败)
            for (int i = logs.size() - 1; i >= 0; i--) {
                SagaLog log = logs.get(i);
                if (STEP_TYPE_FORWARD.equals(log.getStepType())) {
                    try {
                        compensateStep(log, sagaId);
                        logSagaStep(sagaId, "C_" + log.getStepName(), STEP_TYPE_COMPENSATE, STATUS_SUCCESS);
                    } catch (Exception ex) {
                        logSagaStep(sagaId, "C_" + log.getStepName(), STEP_TYPE_COMPENSATE, STATUS_FAILED);
                        log.error("补偿步骤失败: {}, sagaId: {}", log.getStepName(), sagaId, ex);
                    }
                }
            }

            throw new RuntimeException("Saga事务已回滚");
        }
    }

    // ========== 正向操作 ==========

    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, Long productId, BigDecimal amount, Integer count, String sagaId) {
        log.info("Saga T1: 创建订单, sagaId: {}", sagaId);

        // 查询库存是否充足
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null || inventory.getStock() < count) {
            throw new RuntimeException("库存不足");
        }

        // 查询账户余额是否充足
        Account account = accountMapper.selectByUserId(userId);
        if (account == null || account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setAmount(amount);
        order.setCount(count);
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        log.info("Saga T1: 订单创建成功, orderId: {}, sagaId: {}", order.getId(), sagaId);
        return order.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void decreaseInventory(Long productId, Integer count, String sagaId) {
        log.info("Saga T2: 扣减库存, sagaId: {}", sagaId);

        int affectedRows = inventoryMapper.decreaseStock(productId, count);
        if (affectedRows == 0) {
            throw new RuntimeException("扣减库存失败");
        }

        log.info("Saga T2: 库存扣减成功, productId: {}, count: {}, sagaId: {}", productId, count, sagaId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void decreaseBalance(Long userId, BigDecimal amount, String sagaId) {
        log.info("Saga T3: 扣减余额, sagaId: {}", sagaId);

        int affectedRows = accountMapper.decreaseBalance(userId, amount);
        if (affectedRows == 0) {
            throw new RuntimeException("扣减余额失败");
        }

        log.info("Saga T3: 余额扣减成功, userId: {}, amount: {}, sagaId: {}", userId, amount, sagaId);
    }

    // ========== 补偿操作（注意是反向操作，不是回滚）==========

    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String sagaId) {
        log.info("Saga C1: 取消订单, orderId: {}, sagaId: {}", orderId, sagaId);

        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            orderMapper.updateStatus(orderId, "CANCELLED");
            log.info("Saga C1: 订单已取消, orderId: {}, sagaId: {}", orderId, sagaId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void increaseInventory(Long productId, Integer count, String sagaId) {
        log.info("Saga C2: 恢复库存（加库存，不是回滚）, productId: {}, count: {}, sagaId: {}", productId, count, sagaId);

        inventoryMapper.increaseStock(productId, count);
        log.info("Saga C2: 库存已恢复, productId: {}, count: {}, sagaId: {}", productId, count, sagaId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void increaseBalance(Long userId, BigDecimal amount, String sagaId) {
        log.info("Saga C3: 恢复余额, userId: {}, amount: {}, sagaId: {}", userId, amount, sagaId);

        accountMapper.increaseBalance(userId, amount);
        log.info("Saga C3: 余额已恢复, userId: {}, amount: {}, sagaId: {}", userId, amount, sagaId);
    }

    // ========== 辅助方法 ==========

    private void compensateStep(SagaLog log, String sagaId) {
        String stepName = log.getStepName();

        switch (stepName) {
            case "T2_DECREASE_INVENTORY":
                // C2: 恢复库存（需要从订单数据中获取productId和count）
                // 简化处理，实际应用中需要维护步骤执行上下文
                increaseInventory(1L, 1, sagaId);
                break;
            case "T1_CREATE_ORDER":
                // C1: 取消订单
                // 简化处理
                cancelOrder(1L, sagaId);
                break;
            default:
                log.warn("未知的补偿步骤: {}", stepName);
        }
    }

    private void logSagaStep(String sagaId, String stepName, String stepType, String status) {
        SagaLog log = new SagaLog();
        log.setSagaId(sagaId);
        log.setStepName(stepName);
        log.setStepType(stepType);
        log.setStatus(status);
        log.setCreateTime(LocalDateTime.now());
        sagaLogMapper.insert(log);
    }
}

