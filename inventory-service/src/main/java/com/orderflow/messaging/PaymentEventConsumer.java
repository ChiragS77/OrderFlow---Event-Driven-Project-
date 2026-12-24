package com.orderflow.messaging;

import com.orderflow.event.PaymentFailedEvent;
import com.orderflow.event.PaymentSuccessEvent;
import com.orderflow.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {


    private final ObjectMapper objectMapper;
    private final StockService stockService;

    @KafkaListener(topics = "payment-success", groupId = "inventory-service")
    public void onPaymentSuccess(String message) throws Exception {
        PaymentSuccessEvent event = objectMapper.readValue(message, PaymentSuccessEvent.class);
        log.info("Received PaymentSuccess for order {}, confirmi\n" +
                "org.springframework.kafka.listener.ListenerExecutionFailedException: Listener method 'public void com.orderflow.payment_service.messaging.OrderEventConsumer.onPaymentRequested(java.lang.String) throws java.lang.Exception' threw exception\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.decorateException(KafkaMessageListenerContainer.java:3468) ~[spring-kafka-4.2.1.jar:4.2.1]\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.doInvokeOnMessage(KafkaMessageListenerContainer.java:3338) ~[spring-kafka-4.2.1.jar:4.2.1]\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.invokeOnMessage(KafkaMessageListenerContainer.java:3301) ~[spring-kafka-4.2.1.jar:4.2.1]\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.doInvokeRecordListener(KafkaMessageListenerContainer.java:3211) ~[spring-kafka-4.2.1.jar:4.2.1]\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.doInvokeWithRecords(KafkaMessageListenerContainer.java:3021) ~[spring-kafka-4.2.1.jar:4.2.1]\n" +
                "\tat org.springframework.kafka.listener.KafkaMessageListenerContainer$ListenerConsumer.invng stock", event.getOrderId());
        stockService.confirm(event.getOrderId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "inventory-service")
    public void onPaymentFailed(String message) throws Exception {
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        log.info("Received PaymentFailed for order {}, releasing stock", event.getOrderId());
        stockService.release(event.getOrderId());
    }
}
