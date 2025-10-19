package br.com.gabxdev.repository;

import br.com.gabxdev.document.Event;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends MongoRepository<Event, String> {
    Optional<Event> findByOrderIdOrderByCreatedAtDesc(String orderId);

    Optional<Event> findByTransactionIdOrderByCreatedAtDesc(String transactionId);
}
