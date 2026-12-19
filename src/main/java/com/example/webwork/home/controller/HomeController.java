package com.example.webwork.home.controller;

import com.example.webwork.order.entity.OrderStatus;
import com.example.webwork.order.service.OrderService;
import com.example.webwork.user.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final OrderService orderService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("realName", SecurityUtils.currentRealName());
        model.addAttribute("totalOrders", orderService.countAll());
        model.addAttribute("pendingAssign", orderService.countByStatus(OrderStatus.PENDING_ASSIGN.getCode()));
        model.addAttribute("repairing", orderService.countByStatus(OrderStatus.REPAIRING.getCode()));
        model.addAttribute("pendingPayment", orderService.countByStatus(OrderStatus.PENDING_PAYMENT.getCode()));
        model.addAttribute("recentOrders", orderService.page(1, 5, null, null).getRecords());
        return "index";
    }
}
