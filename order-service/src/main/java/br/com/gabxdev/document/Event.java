package br.com.gabxdev.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@Document(collection = "event")
public class Event {

    @Id
    private String id;

    private String transactionId;

    private String orderId;

    private Order payload;

    private String source;

    private String status;

    private List<History> eventHistory;

    private LocalDateTime createdAt;
}
