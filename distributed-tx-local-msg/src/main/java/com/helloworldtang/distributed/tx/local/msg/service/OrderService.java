package com.helloworldtang.distributed.tx.local.msg.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.helloworldtang.distributed.tx.local.msg.entity.Account;
import com.helloworldtang.distributed.tx.local.msg.entity.LocalMessage;
import com.helloworldtang.distributed.tx.local.msg.entity.Order;
import com.helloworldtang.distributed.tx.local.msg.mapper.AccountMapper;
import com.helloworldtang.distributed.tx.local.msg.mapper.LocalMessageMapper;
import com.helloworldtang.distributed.tx.local.msg.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 本地消息表方案示例
 * 核心原理：把分布式事务拆成本地事务+消息队列
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final AccountMapper accountMapper;
    private final LocalMessageMapper localMessageMapper;
    private final RocketMQTemplate rocketMQTemplate;
    private final ObjectMapper objectMapper;

    private static final String MESSAGE_STATUS_PENDING = "PENDING";
    private static final String MESSAGE_STATUS_SENT = "SENT";
    private static final String MESSAGE_STATUS_FAILED = "FAILED";

    /**
     * 创建订单（本地事务：创建订单 + 扣减余额 + 写消息表）
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, BigDecimal amount) throws Exception {
        log.info("本地消息表：开始创建订单, userId: {}, amount: {}", userId, amount);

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

        // 扣减余额
        int affectedRows = accountMapper.deductBalance(userId, amount);
        if (affectedRows == 0) {
            throw new RuntimeException("扣款失败");
        }

        // 写本地消息表（同一本地事务）
        Map<String, Object> messageBody = new HashMap<>();
        messageBody.put("orderId", order.getId());
        messageBody.put("userId", userId);
        messageBody.put("amount", amount);

        LocalMessage localMessage = new LocalMessage();
        localMessage.setOrderId(order.getId());
        localMessage.setTopic("order-created");
        localMessage.setTag("payment");
        localMessage.setMessageKey("ORDER_" + order.getId());
        localMessage.setMessageBody(objectMapper.writeValueAsString(messageBody));
        localMessage.setStatus(MESSAGE_STATUS_PENDING);
        localMessage.setCreateTime(LocalDateTime.now());
        localMessageMapper.insert(localMessage);

        log.info("本地消息表：订单创建成功, orderId: {}", order.getId());
        return order.getId();
    }

    /**
     * 定时任务：扫描PENDING消息，发送到MQ
     */
    @Scheduled(fixedDelay = 5000) // 每5秒执行一次
    public void sendPendingMessages() {
        log.info("本地消息表：开始扫描PENDING消息");

        try {
            // 扫描待发送的消息
            List<LocalMessage> pendingMessages = localMessageMapper.selectPendingMessages(10);

            for (LocalMessage message : pendingMessages) {
                try {
                    // 发送消息到MQ
                    rocketMQTemplate.syncSend(
                            message.getTopic() + ":" + message.getTag(),
                            message.getMessageBody()
                    );

                    // 更新消息状态为SENT
                    localMessageMapper.updateStatus(
                            message.getId(),
                            MESSAGE_STATUS_SENT,
                            LocalDateTime.now()
                    );

                    log.info("本地消息表：消息发送成功, messageId: {}, orderId: {}", message.getId(), message.getOrderId());

                } catch (Exception e) {
                    // 发送失败，更新状态为FAILED
                    localMessageMapper.updateStatus(
                            message.getId(),
                            MESSAGE_STATUS_FAILED,
                            LocalDateTime.now()
                    );

                    log.error("本地消息表：消息发送失败, messageId: {}, orderId: {}", message.getId(), message.getOrderId(), e);
                }
            }

        } catch (Exception e) {
            log.error("本地消息表：扫描PENDING消息失败", e);
        }
    }

    /**
     * 消费者：消费消息，执行业务操作
     * （实际应用中应该在另一个微服务中）
     */
    public void consumeOrderCreated(String messageBody) throws Exception {
        log.info("本地消息表：开始消费消息, messageBody: {}", messageBody);

        // 解析消息
        Map<String, Object> messageMap = objectMapper.readValue(messageBody, Map.class);
        Long orderId = Long.valueOf(messageMap.get("orderId").toString());
        Long userId = Long.valueOf(messageMap.get("userId").toString());
        BigDecimal amount = new BigDecimal(messageMap.get("amount").toString());

        // 执行业务逻辑（如：通知支付系统、更新积分等）
        log.info("本地消息表：执行业务逻辑, orderId: {}, userId: {}, amount: {}", orderId, userId, amount);

        // 更新订单状态
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            orderMapper.updateStatus(orderId, "COMPLETED");
            log.info("本地消息表：订单状态已更新, orderId: {}", orderId);
        }
    }
}

