package com.helloworldtang.distributed.tx.seata.tcc.service;

import io.seata.rm.tcc.api.BusinessActionContext;
import io.seata.rm.tcc.api.BusinessActionContextParameter;
import io.seata.rm.tcc.api.LocalTCC;
import io.seata.rm.tcc.api.TwoPhaseBusinessAction;
import org.springframework.stereotype.Service;

@Service
@LocalTCC
public class InventoryService {
    @TwoPhaseBusinessAction(name = "decreaseStock", commitMethod = "confirm", rollbackMethod = "cancel")
    public boolean tryDecreaseStock(
            @BusinessActionContextParameter(paramName = "productId") Long productId,
            @BusinessActionContextParameter(paramName = "count") int count) {
        System.out.println("Seata TCC Try: 冻结库存");
        return true;
    }
    public boolean confirm(BusinessActionContext context) {
        System.out.println("Seata TCC Confirm: 扣减冻结库存（Seata自动幂等）");
        return true;
    }
    public boolean cancel(BusinessActionContext context) {
        System.out.println("Seata TCC Cancel: 释放库存（Seata自动空回滚、悬挂检查）");
        return true;
    }
}
