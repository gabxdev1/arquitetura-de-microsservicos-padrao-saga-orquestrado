package br.com.gabxdev.consumer;

import br.com.gabxdev.service.OrchestratorService;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class SagaOrchestratorConsumer {

    private final JsonUtil jsonUtil;

    private final OrchestratorService orchestratorService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.start-saga}"
    )
    public void consumerStartSagaEvent(String payload) {
        log.info("Receiving event {} from start-saga topic", payload);

        var event = jsonUtil.toEvent(payload);

        orchestratorService.startSaga(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.orchestrator}"
    )
    public void consumerOrchestratorEvent(String payload) {
        log.info("Receiving event {} from orchestrator topic", payload);

        var event = jsonUtil.toEvent(payload);

        orchestratorService.continueSaga(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.finish-success}"
    )
    public void consumerFinishSuccessEvent(String payload) {
        log.info("Receiving event {} from finish-success topic", payload);

        var event = jsonUtil.toEvent(payload);

        orchestratorService.finishSagaSuccess(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.finish-fail}"
    )
    public void consumerFinishFailEvent(String payload) {
        log.info("Receiving event {} from finish-fail topic", payload);

        var event = jsonUtil.toEvent(payload);

        orchestratorService.finishSagaFail(event);
    }
}
