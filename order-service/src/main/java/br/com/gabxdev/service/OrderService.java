package br.com.gabxdev.service;

import br.com.gabxdev.document.Event;
import br.com.gabxdev.document.Order;
import br.com.gabxdev.dto.OrderRequest;
import br.com.gabxdev.producer.SagaProducer;
import br.com.gabxdev.repository.OrderRepository;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    private final JsonUtil jsonUtil;

    private final SagaProducer sagaProducer;

    private final EventService eventService;

    private static final String TRANSACTION_ID_PATTERN = "%s_%s";

    public Order createOrder(OrderRequest request) {
        var orderToSave = Order.builder()
                .products(request.getProducts())
                .createdAt(LocalDateTime.now())
                .transactionId(
                        String.format(TRANSACTION_ID_PATTERN, Instant.now().toEpochMilli(),
                                UUID.randomUUID())
                )
                .build();

        var order = orderRepository.save(orderToSave);

        sagaProducer.sendEvent(jsonUtil.toJson(createPayload(order)));

        return order;
    }

    private Event createPayload(Order order) {
        var event = Event.builder()
                .orderId(order.getId())
                .transactionId(order.getTransactionId())
                .payload(order)
                .createdAt(LocalDateTime.now())
                .build();

        return eventService.save(event);
    }
}
