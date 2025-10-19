package br.com.gabxdev.service;

import br.com.gabxdev.dto.Event;
import br.com.gabxdev.dto.History;
import br.com.gabxdev.enums.Topics;
import br.com.gabxdev.producer.SagaOrchestratorProducer;
import br.com.gabxdev.saga.SagaExecutionController;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static br.com.gabxdev.enums.EventSource.ORCHESTRATOR;
import static br.com.gabxdev.enums.SagaStatus.FAIL;
import static br.com.gabxdev.enums.SagaStatus.SUCCESS;
import static br.com.gabxdev.enums.Topics.NOTIFY_ENDING;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrchestratorService {

    private final SagaOrchestratorProducer producer;

    private final SagaExecutionController sagaExecutionController;

    private final JsonUtil jsonUtil;

    public void startSaga(Event event) {
        event.setSource(ORCHESTRATOR);
        event.setStatus(SUCCESS);

        var topic = getTopic(event);

        addHistory(event, "Saga started!");

        log.info("Saga started for event: {}", event.getId());

        producer.sendEvent(jsonUtil.toJson(event), topic.getTopic());
    }

    public void finishSagaSuccess(Event event) {
        event.setSource(ORCHESTRATOR);
        event.setStatus(SUCCESS);

        addHistory(event, "Saga finished successfully!");

        log.info("Saga finished successfully for event: {}", event.getId());

        notifyFinishedSaga(event);
    }

    public void finishSagaFail(Event event) {
        event.setSource(ORCHESTRATOR);
        event.setStatus(FAIL);

        addHistory(event, "Saga finished with errors!");

        log.info("Saga finished with errors for event: {}", event.getId());

        notifyFinishedSaga(event);
    }

    public void continueSaga(Event event) {
        var topic = getTopic(event);

        log.info("Saga continued for event: {}", event.getId());

        producer.sendEvent(jsonUtil.toJson(event), topic.getTopic());
    }

    public Topics getTopic(Event event) {
        return sagaExecutionController.getNextTopic(event);
    }

    private void addHistory(Event event, String message) {
        var history = History
                .builder()
                .source(event.getSource())
                .status(event.getStatus())
                .message(message)
                .createdAt(LocalDateTime.now())
                .build();

        event.addToHistory(history);
    }

    private void notifyFinishedSaga(Event event) {
        producer.sendEvent(jsonUtil.toJson(event), NOTIFY_ENDING.getTopic());
    }
}
