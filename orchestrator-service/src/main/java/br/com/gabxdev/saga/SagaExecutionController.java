package br.com.gabxdev.saga;

import br.com.gabxdev.config.exception.ValidationException;
import br.com.gabxdev.dto.Event;
import br.com.gabxdev.enums.Topics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;

import static br.com.gabxdev.saga.SagaHandler.*;
import static org.springframework.util.ObjectUtils.isEmpty;


@Component
@Slf4j
@RequiredArgsConstructor
public class SagaExecutionController {

    private static final String SAGA_LOG_iD = "ORDER ID: %s | TRANSACTION ID: %s | EVENT ID %s";

    public Topics getNextTopic(Event event) {
        if (isEmpty(event.getStatus()) || isEmpty(event.getStatus())) {
            throw new ValidationException("Source and status must be informed.");
        }

        var topic = findTopicBySourceAndStatus(event);

        logCurrentSaga(event, topic);

        return topic;
    }

    private Topics findTopicBySourceAndStatus(Event event) {
        return (Topics) Arrays.stream(SAGA_HANDLER)
                .filter(row -> isEventSourceAndStatusValid(event, row))
                .map(i -> i[TOPIC_INDEX])
                .findFirst()
                .orElseThrow(() -> new ValidationException("Topic not found!"));
    }

    private boolean isEventSourceAndStatusValid(Event event, Object[] row) {
        var source = row[EVENT_SOURCE_INDEX];
        var status = row[SAGA_STATUS_INDEX];

        return event.getStatus().equals(status) && source.equals(event.getSource());
    }

    private void logCurrentSaga(Event event, Topics topic) {
        var sagaId = createSagaId(event);

        var source = event.getSource();

        switch (event.getStatus()) {
            case SUCCESS -> log.info("### CURRENT SAGA: {} | SUCCESS | NEXT TOPIC {} | {}",
                    source, topic, sagaId);
            case ROLLBACK_PENDING -> log.info("### CURRENT SAGA: {} | SENDING TO ROLLBACK CURRENT SERVICE | NEXT TOPIC {} | {}",
                    source, topic, sagaId);
            case FAIL -> log.info("### CURRENT SAGA: {} | SENDING TO ROLLBACK PREVIOUS SERVICE | NEXT TOPIC {} | {}",
                    source, topic, sagaId);
        }
    }

    private String createSagaId(Event event) {
        return String.format(SAGA_LOG_iD,
                event.getPayload().getId(), event.getTransactionId(), event.getId());
    }
}
