package br.com.gabxdev.document;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class History {

    private String source;

    private String status;

    private String message;

    private LocalDateTime createdAt;
}
