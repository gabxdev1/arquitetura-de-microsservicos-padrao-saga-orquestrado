package br.com.gabxdev.service;

import br.com.gabxdev.config.exception.ValidationException;
import br.com.gabxdev.dto.Event;
import br.com.gabxdev.dto.History;
import br.com.gabxdev.dto.OrderProducts;
import br.com.gabxdev.enums.PaymentStatus;
import br.com.gabxdev.model.Payment;
import br.com.gabxdev.producer.KafkaProducer;
import br.com.gabxdev.repository.PaymentRepository;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static br.com.gabxdev.enums.SagaStatus.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    public static final double MIN_AMOUNT_VALUE = 0.1;

    private static final String CURRENT_SOURCE = "PAYMENT_SERVICE";

    private final PaymentRepository paymentRepository;

    private final JsonUtil jsonUtil;

    private final KafkaProducer kafkaProducer;

    public void realizePayment(Event event) {
        try {
            checkCurrentValidation(event);

            createPendingPayment(event);

            var payment = findByOrderIdAndTransactionId(event);

            validateAmount(payment.getTotalAmount());

            changePaymentToSuccess(payment);

            handleSuccess(event);
        } catch (Exception e) {
            log.error("Error trying to make payment: ", e);

            handleFailCurrentNotExecuted(event, e.getMessage());
        }

        kafkaProducer.sendEvent(jsonUtil.toJson(event));
    }

    public void realizeRefund(Event event) {
        event.setStatus(FAIL);
        event.setSource(CURRENT_SOURCE);

        try {
            changePaymentStatusRefund(event);
            addHistory(event, "Rollback executed for payment!");
        } catch (Exception e) {
            addHistory(event, "Rollback not executed for payment: ".concat(e.getMessage()));
        }

        kafkaProducer.sendEvent(jsonUtil.toJson(event));
    }

    private void handleFailCurrentNotExecuted(Event event, String message) {
        event.setStatus(ROLLBACK_PENDING);
        event.setSource(CURRENT_SOURCE);

        addHistory(event, "Fail to validate payment: " + message);
    }

    private void handleSuccess(Event event) {
        event.setStatus(SUCCESS);
        event.setSource(CURRENT_SOURCE);

        addHistory(event, "Payment successful!");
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

    private void createPendingPayment(Event event) {
        var totalAmount = calculateTotalAmount(event);
        var totalItems = calculateTotalItems(event);

        var payment = Payment.builder()
                .orderId(event.getOrderId())
                .transactionId(event.getTransactionId())
                .totalAmount(totalAmount)
                .totalItems(totalItems)
                .build();

        save(payment);

        setEventAmountItems(event, payment);
    }

    private void setEventAmountItems(Event event, Payment payment) {
        event.getPayload().setTotalAmount(payment.getTotalAmount());

        event.getPayload().setTotalItems(payment.getTotalItems());
    }

    private double calculateTotalAmount(Event event) {
        return event
                .getPayload()
                .getProducts()
                .stream()
                .mapToDouble(orderProducts ->
                        orderProducts.getProduct().getUnitValue() * orderProducts.getQuantity()
                )
                .sum();
    }

    private int calculateTotalItems(Event event) {
        return event
                .getPayload()
                .getProducts()
                .stream()
                .mapToInt(OrderProducts::getQuantity)
                .sum();
    }

    private void save(Payment payment) {
        paymentRepository.save(payment);
    }

    private void checkCurrentValidation(Event event) {
        validateExistingPayment(event.getOrderId(), event.getTransactionId());
    }

    private void validateExistingPayment(String orderId, String transactionId) {
        if (paymentRepository.existsByOrderIdAndTransactionId(orderId, transactionId)) {
            throw new ValidationException("There's another transactionID for this validation.");
        }
    }

    private void validateAmount(double amount) {
        if (amount < MIN_AMOUNT_VALUE) {
            throw new ValidationException("Amount must be greater than ".concat(String.valueOf(MIN_AMOUNT_VALUE)));
        }
    }

    private Payment findByOrderIdAndTransactionId(Event event) {
        return paymentRepository.findByOrderIdAndTransactionId(
                        event.getOrderId(), event.getTransactionId())
                .orElseThrow(() -> new ValidationException("There is no payment with this orderId and transactionId."));
    }

    private void changePaymentToSuccess(Payment payment) {
        payment.setStatus(PaymentStatus.SUCCESS);

        paymentRepository.save(payment);
    }

    private void changePaymentStatusRefund(Event event) {
        var payment = findByOrderIdAndTransactionId(event);

        payment.setStatus(PaymentStatus.REFUND);

        save(payment);
    }
}
