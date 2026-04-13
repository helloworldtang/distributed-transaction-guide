package com.helloworldtang.distributed.tx.seata.tcc.service;

import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Seata TCC模式示例 - 订单服务
 * 使用@GlobalTransactional注解协调多个TCC服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final InventoryService inventoryService;
    private final AccountService accountService;

    /**
     * 创建订单
     * 协调多个TCC服务：库存服务 + 账户服务
     */
    @GlobalTransactional(name = "create-order-tcc", rollbackFor = Exception.class)
    public void createOrder(Long userId, Long productId, BigDecimal amount, Integer count) {
        log.info("Seata TCC: 开始创建订单, userId: {}, productId: {}, amount: {}, count: {}",
                userId, productId, amount, count);

        // 调用库存服务Try阶段
        inventoryService.tryDecreaseStock(productId, count);

        // 调用账户服务Try阶段
        accountService.tryDeductBalance(userId, amount);

        // 所有Try成功后，Seata会自动调用Confirm阶段
        // 如果任何Try失败，Seata会自动调用Cancel阶段

        log.info("Seata TCC: Try阶段全部成功，等待Seata协调Confirm阶段");
    }
}
