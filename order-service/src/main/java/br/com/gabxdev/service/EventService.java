package br.com.gabxdev.service;

import br.com.gabxdev.config.exception.ValidationException;
import br.com.gabxdev.document.Event;
import br.com.gabxdev.dto.EventFilters;
import br.com.gabxdev.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;

    public void notifyEnding(Event event) {
        save(event);

        log.info("Order {} with saga notified! TransactionId: {}", event.getId(), event.getTransactionId());
    }

    public Event save(Event event) {
        return eventRepository.save(event);
    }

    public List<Event> findAll() {
        return eventRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Event findByFilters(EventFilters filters) {
        validateEmptyFilters(filters);

        if (!isEmpty(filters.getOrderId())) {
            return eventRepository.findByOrderIdOrderByCreatedAtDesc(filters.getOrderId())
                    .orElseThrow(() -> new ValidationException("Event not found by orderId"));
        }

        return eventRepository.findByTransactionIdOrderByCreatedAtDesc(filters.getTransactionId())
                .orElseThrow(() -> new ValidationException("Event not found by transactionId"));
    }


    private void validateEmptyFilters(EventFilters filters) {
        if (isEmpty(filters.getTransactionId()) && isEmpty(filters.getOrderId())) {
            throw new ValidationException("TransactionId and orderId cannot be empty");
        }
    }

}
