package com.example.webwork.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.webwork.order.entity.WorkOrder;
import com.example.webwork.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderApiController {

    private final OrderService orderService;

    @GetMapping
    public Map<String, Object> list(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String status) {
        IPage<WorkOrder> result = orderService.page(page, 10, keyword, status);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("total", result.getTotal());
        body.put("current", result.getCurrent());
        body.put("pages", result.getPages());
        body.put("records", result.getRecords());
        return body;
    }
}