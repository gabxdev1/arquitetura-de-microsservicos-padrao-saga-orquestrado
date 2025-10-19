package br.com.gabxdev.consumer;

import br.com.gabxdev.service.EventService;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class EventConsumer {

    private final JsonUtil jsonUtil;

    private final EventService eventService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.notify-ending}"
    )
    public void consumerNotifyEndingEvent(String payload) {
        log.info("Receiving ending event notification event {} from notify-ending topic", payload);

        var event = jsonUtil.toEvent(payload);

        eventService.notifyEnding(event);
    }
}
