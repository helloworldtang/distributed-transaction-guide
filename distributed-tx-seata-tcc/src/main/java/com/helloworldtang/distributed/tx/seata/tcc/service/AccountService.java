package com.helloworldtang.distributed.tx.seata.tcc.service;

import com.helloworldtang.distributed.tx.seata.tcc.entity.Account;
import com.helloworldtang.distributed.tx.seata.tcc.mapper.AccountMapper;
import io.seata.rm.tcc.api.BusinessActionContext;
import io.seata.rm.tcc.api.BusinessActionContextParameter;
import io.seata.rm.tcc.api.LocalTCC;
import io.seata.rm.tcc.api.TwoPhaseBusinessAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Seata TCC模式示例 - 账户服务
 */
@Slf4j
@Service
@LocalTCC
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;

    /**
     * Try阶段：冻结余额
     */
    @TwoPhaseBusinessAction(
            name = "deductBalance",
            commitMethod = "confirm",
            rollbackMethod = "cancel"
    )
    public boolean tryDeductBalance(
            @BusinessActionContextParameter(paramName = "userId") Long userId,
            @BusinessActionContextParameter(paramName = "amount") BigDecimal amount) {

        log.info("Seata TCC Try: 开始冻结余额, userId: {}, amount: {}", userId, amount);

        // 查询账户
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        // 冻结余额
        int affectedRows = accountMapper.freezeBalance(userId, amount);
        if (affectedRows == 0) {
            throw new RuntimeException("冻结余额失败");
        }

        log.info("Seata TCC Try: 余额冻结成功, userId: {}, amount: {}", userId, amount);
        return true;
    }

    /**
     * Confirm阶段：确认扣减余额
     */
    public boolean confirm(BusinessActionContext context) {
        Long userId = (Long) context.getActionContext("userId");
        BigDecimal amount = (BigDecimal) context.getActionContext("amount");

        log.info("Seata TCC Confirm: 开始确认扣减余额, userId: {}, amount: {}, xid: {}",
                userId, amount, context.getXid());

        int affectedRows = accountMapper.confirmDeduct(userId, amount);
        if (affectedRows == 0) {
            log.warn("Seata TCC Confirm: 可能已确认或数据异常, userId: {}, xid: {}", userId, context.getXid());
        }

        log.info("Seata TCC Confirm: 余额扣减确认完成, userId: {}, xid: {}", userId, context.getXid());
        return true;
    }

    /**
     * Cancel阶段：取消冻结余额
     */
    public boolean cancel(BusinessActionContext context) {
        Long userId = (Long) context.getActionContext("userId");
        BigDecimal amount = (BigDecimal) context.getActionContext("amount");

        log.info("Seata TCC Cancel: 开始取消冻结余额, userId: {}, amount: {}, xid: {}",
                userId, amount, context.getXid());

        int affectedRows = accountMapper.cancelFreeze(userId, amount);
        if (affectedRows == 0) {
            log.warn("Seata TCC Cancel: 可能已取消或数据异常（空回滚场景）, userId: {}, xid: {}",
                    userId, context.getXid());
        }

        log.info("Seata TCC Cancel: 余额冻结已取消, userId: {}, xid: {}", userId, context.getXid());
        return true;
    }
}
