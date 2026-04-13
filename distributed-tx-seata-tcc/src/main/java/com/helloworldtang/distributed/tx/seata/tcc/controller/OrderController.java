package com.helloworldtang.distributed.tx.seata.tcc.controller;

import com.helloworldtang.distributed.tx.seata.tcc.service.OrderService;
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
    public Map<String, Object> createOrder(
            @RequestParam Long userId,
            @RequestParam Long productId,
            @RequestParam BigDecimal amount,
            @RequestParam Integer count) {

        Map<String, Object> result = new HashMap<>();

        try {
            orderService.createOrder(userId, productId, amount, count);

            result.put("success", true);
            result.put("message", "Seata TCC事务成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }
}
