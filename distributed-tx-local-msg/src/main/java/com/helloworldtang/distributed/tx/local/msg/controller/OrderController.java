package com.helloworldtang.distributed.tx.local.msg.controller;

import com.helloworldtang.distributed.tx.local.msg.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestParam Long userId, @RequestParam BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();

        try {
            Long orderId = orderService.createOrder(userId, amount);

            result.put("success", true);
            result.put("message", "订单创建成功，消息已写入本地消息表");
            result.put("orderId", orderId);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }
}
