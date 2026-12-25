package com.example.webwork.order.mq;

import com.example.webwork.common.config.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderMessageListener {

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onOrderMessage(String message) {
        log.info("【RabbitMQ 收到工单消息】{}", message);
    }
}
