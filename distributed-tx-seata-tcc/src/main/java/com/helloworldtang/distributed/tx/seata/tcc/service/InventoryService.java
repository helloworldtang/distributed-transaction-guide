package com.helloworldtang.distributed.tx.seata.tcc.service;

import com.helloworldtang.distributed.tx.seata.tcc.entity.Inventory;
import com.helloworldtang.distributed.tx.seata.tcc.mapper.InventoryMapper;
import io.seata.rm.tcc.api.BusinessActionContext;
import io.seata.rm.tcc.api.BusinessActionContextParameter;
import io.seata.rm.tcc.api.LocalTCC;
import io.seata.rm.tcc.api.TwoPhaseBusinessAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Seata TCC模式示例 - 库存服务
 * Seata TCC的优势：
 * - 自动幂等：Seata记录状态，重复调用自动过滤
 * - 自动空回滚：Try没执行但Cancel到了，自动处理
 * - 自动悬挂检查：Cancel已执行Try到了，自动拒绝
 */
@Slf4j
@Service
@LocalTCC
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;

    /**
     * Try阶段：冻结库存
     * Seata会自动记录事务状态，支持幂等性
     */
    @TwoPhaseBusinessAction(
            name = "decreaseStock",
            commitMethod = "confirm",
            rollbackMethod = "cancel"
    )
    public boolean tryDecreaseStock(
            @BusinessActionContextParameter(paramName = "productId") Long productId,
            @BusinessActionContextParameter(paramName = "count") int count) {

        log.info("Seata TCC Try: 开始冻结库存, productId: {}, count: {}", productId, count);

        // 查询库存
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("商品不存在");
        }
        if (inventory.getStock() < count) {
            throw new RuntimeException("库存不足");
        }

        // 冻结库存
        int affectedRows = inventoryMapper.freezeStock(productId, count);
        if (affectedRows == 0) {
            throw new RuntimeException("冻结库存失败");
        }

        log.info("Seata TCC Try: 库存冻结成功, productId: {}, count: {}", productId, count);
        return true;
    }

    /**
     * Confirm阶段：确认扣减库存
     * Seata会自动处理幂等性，重复调用不会重复扣减
     */
    public boolean confirm(BusinessActionContext context) {
        Long productId = (Long) context.getActionContext("productId");
        Integer count = (Integer) context.getActionContext("count");

        log.info("Seata TCC Confirm: 开始确认扣减库存, productId: {}, count: {}, xid: {}",
                productId, count, context.getXid());

        // Seata会检查TCC Fence Log，确保幂等性
        // 如果已经confirm过，不会重复执行

        int affectedRows = inventoryMapper.confirmDecrease(productId, count);
        if (affectedRows == 0) {
            log.warn("Seata TCC Confirm: 可能已确认或数据异常, productId: {}, xid: {}", productId, context.getXid());
        }

        log.info("Seata TCC Confirm: 库存扣减确认完成, productId: {}, xid: {}", productId, context.getXid());
        return true;
    }

    /**
     * Cancel阶段：取消冻结库存
     * Seata会自动处理：
     * 1. 空回滚：Try未执行但Cancel已到达，自动处理
     * 2. 幂等性：重复Cancel不会重复释放
     * 3. 悬挂检查：Cancel已执行Try到了，自动拒绝
     */
    public boolean cancel(BusinessActionContext context) {
        Long productId = (Long) context.getActionContext("productId");
        Integer count = (Integer) context.getActionContext("count");

        log.info("Seata TCC Cancel: 开始取消冻结库存, productId: {}, count: {}, xid: {}",
                productId, count, context.getXid());

        // Seata会检查TCC Fence Log，处理空回滚和悬挂场景

        int affectedRows = inventoryMapper.cancelFreeze(productId, count);
        if (affectedRows == 0) {
            log.warn("Seata TCC Cancel: 可能已取消或数据异常（空回滚场景）, productId: {}, xid: {}",
                    productId, context.getXid());
        }

        log.info("Seata TCC Cancel: 库存冻结已取消, productId: {}, xid: {}", productId, context.getXid());
        return true;
    }
}

