package com.helloworldtang.distributed.tx.tcc.controller;

import com.helloworldtang.distributed.tx.tcc.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestParam Long userId, @RequestParam BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        String txId = UUID.randomUUID().toString();

        try {
            // Try阶段
            orderService.tryCreateOrder(userId, amount, txId);

            // Confirm阶段（实际应用中可能由TCC框架协调）
            orderService.confirm(txId);

            result.put("success", true);
            result.put("message", "TCC事务成功");
            result.put("txId", txId);
        } catch (Exception e) {
            // Cancel阶段
            try {
                orderService.cancel(txId);
            } catch (Exception cancelEx) {
                log.error("Cancel失败", cancelEx);
            }

            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("txId", txId);
        }
        return result;
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OrderController.class);
}
