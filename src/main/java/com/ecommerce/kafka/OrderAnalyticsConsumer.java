package com.ecommerce.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderAnalyticsConsumer {
    @KafkaListener(topics = "order-events", groupId = "ecommerce-analytics")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Received order event for analytics: orderId={}, userId={}, amount={}",
                event.getOrderId(), event.getUserId(), event.getTotalAmount());
    }
}
