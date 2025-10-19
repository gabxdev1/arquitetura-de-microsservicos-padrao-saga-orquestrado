package br.com.gabxdev.consumer;

import br.com.gabxdev.service.PaymentService;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class PaymentConsumer {

    private final JsonUtil jsonUtil;

    private final PaymentService paymentService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.payment-success}"
    )
    public void consumerSuccessEvent(String payload) {
        log.info("Receiving success event {} from payment-success topic", payload);

        var event = jsonUtil.toEvent(payload);

        paymentService.realizePayment(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.payment-fail}"
    )
    public void consumerFailEvent(String payload) {
        log.info("Receiving rollback event {} from payment-fail topic", payload);

        var event = jsonUtil.toEvent(payload);

        paymentService.realizeRefund(event);
    }
}
