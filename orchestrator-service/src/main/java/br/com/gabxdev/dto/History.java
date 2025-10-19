package br.com.gabxdev.dto;

import br.com.gabxdev.enums.EventSource;
import br.com.gabxdev.enums.SagaStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class History {

    private EventSource source;

    private SagaStatus status;

    private String message;

    private LocalDateTime createdAt;
}
