package br.com.gabxdev.consumer;

import br.com.gabxdev.service.InventoryService;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class InvetoryConsumer {

    private final JsonUtil jsonUtil;

    private final InventoryService inventoryService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.inventory-success}"
    )
    public void consumerSuccessEvent(String payload) {
        log.info("Receiving success event {} from inventory-success topic", payload);

        var event = jsonUtil.toEvent(payload);

        inventoryService.updateInventory(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.inventory-fail}"
    )
    public void consumerFailEvent(String payload) {
        log.info("Receiving rollback event {} from inventory-fail topic", payload);

        var event = jsonUtil.toEvent(payload);

        inventoryService.rollbackInventory(event);
    }
}
