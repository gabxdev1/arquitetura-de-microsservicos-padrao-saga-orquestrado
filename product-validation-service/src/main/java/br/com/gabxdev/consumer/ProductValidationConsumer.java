package br.com.gabxdev.consumer;

import br.com.gabxdev.service.ProductValidationService;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class ProductValidationConsumer {

    private final JsonUtil jsonUtil;

    private final ProductValidationService productValidationService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.product-validation-success}"
    )
    public void consumerSuccessEvent(String payload) {
        log.info("Receiving success event {} from product-validation-success topic", payload);

        var event = jsonUtil.toEvent(payload);

        productValidationService.validateExistingProduct(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.product-validation-fail}"
    )
    public void consumerFailEvent(String payload) {
        log.info("Receiving rollback event {} from product-validation-fail topic", payload);

        var event = jsonUtil.toEvent(payload);

        productValidationService.rollbackEvent(event);
    }
}
