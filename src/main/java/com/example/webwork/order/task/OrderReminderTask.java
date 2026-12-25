package com.example.webwork.order.task;

import com.example.webwork.order.entity.OrderStatus;
import com.example.webwork.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderReminderTask {

    private final OrderService orderService;

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    public void remindPendingOrders() {
        long pendingAssign = orderService.countByStatus(OrderStatus.PENDING_ASSIGN.getCode());
        long pendingPayment = orderService.countByStatus(OrderStatus.PENDING_PAYMENT.getCode());
        if (pendingAssign > 0 || pendingPayment > 0) {
            log.info("【定时提醒】待派单工单 {} 个，待返款工单 {} 个", pendingAssign, pendingPayment);
        }
    }
}
