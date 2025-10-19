package br.com.gabxdev.dto;

import br.com.gabxdev.enums.EventSource;
import br.com.gabxdev.enums.SagaStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Event {

    private String id;

    private String transactionId;

    private String orderId;

    private Order payload;

    private EventSource source;

    private SagaStatus status;

    private List<History> eventHistory;

    private LocalDateTime createdAt;

    public void addToHistory(History h) {
        if (isEmpty(eventHistory)) {
            eventHistory = new ArrayList<>();
        }

        eventHistory.add(h);
    }
}
