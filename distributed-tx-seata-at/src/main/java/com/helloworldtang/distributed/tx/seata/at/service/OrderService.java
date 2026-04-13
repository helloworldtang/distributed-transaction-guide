package com.helloworldtang.distributed.tx.seata.at.service;

import com.helloworldtang.distributed.tx.seata.at.entity.Account;
import com.helloworldtang.distributed.tx.seata.at.entity.Order;
import com.helloworldtang.distributed.tx.seata.at.mapper.AccountMapper;
import com.helloworldtang.distributed.tx.seata.at.mapper.OrderMapper;
import io.seata.core.context.RootContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Seata AT模式示例
 * 核心原理：一阶段提交本地事务，二阶段异步回滚或提交
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final AccountMapper accountMapper;

    /**
     * Seata AT模式
     * 一阶段：
     * 1. 解析SQL
     * 2. 查询前镜像
     * 3. 执行业务SQL
     * 4. 查询后镜像
     * 5. 生成UNDO LOG
     * 6. 提交本地事务（业务数据+UNDO LOG）
     *
     * 二阶段-回滚：根据UNDO LOG生成回滚SQL并执行
     * 二阶段-提交：异步删除UNDO LOG
     */
    @GlobalTransactional(name = "create-order", rollbackFor = Exception.class)
    public void createOrder(Long userId, BigDecimal amount) {
        log.info("Seata AT: 一阶段开始 - 解析SQL");

        // 查询账户
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        log.info("Seata AT: 一阶段 - 查询前镜像，account: {}", account);

        // 扣减余额
        int affectedRows = accountMapper.deductBalance(userId, amount);
        if (affectedRows == 0) {
            throw new RuntimeException("扣款失败");
        }

        log.info("Seata AT: 一阶段 - 执行业务SQL，扣减余额成功");

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setAmount(amount);
        order.setStatus("COMPLETED");
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        log.info("Seata AT: 一阶段 - 执行业务SQL，创建订单成功");

        // 查询后镜像（Seata自动处理）
        // Seata会自动生成UNDO LOG并提交本地事务

        log.info("Seata AT: 一阶段完成 - 本地事务已提交，UNDO LOG已记录，事务ID: {}",
                RootContext.getXID());

        // 如果后续所有操作成功，二阶段会异步提交（删除UNDO LOG）
        // 如果后续任何操作失败，二阶段会回滚（根据UNDO LOG执行补偿）
    }
}

