package br.com.gabxdev.service;

import br.com.gabxdev.config.exception.ValidationException;
import br.com.gabxdev.dto.Event;
import br.com.gabxdev.dto.History;
import br.com.gabxdev.dto.OrderProducts;
import br.com.gabxdev.model.Validation;
import br.com.gabxdev.producer.KafkaProducer;
import br.com.gabxdev.repository.ProductRepository;
import br.com.gabxdev.repository.ValidationRepository;
import br.com.gabxdev.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static br.com.gabxdev.enums.SagaStatus.*;
import static org.springframework.util.ObjectUtils.isEmpty;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductValidationService {

    private static final String CURRENT_SOURCE = "PRODUCT_VALIDATION_SERVICE";

    private final ProductRepository productRepository;

    private final ValidationRepository validationRepository;

    private final JsonUtil jsonUtil;

    private final KafkaProducer kafkaProducer;

    public void validateExistingProduct(Event event) {
        try {
            checkCurrentValidation(event);
            createValidation(event, true);
            handleSuccess(event);
        } catch (Exception e) {
            log.error("Error trying to validate existing product", e);

            handleFailCurrentNotExecuted(event, e.getMessage());
        }

        kafkaProducer.sendEvent(jsonUtil.toJson(event));
    }

    private void handleFailCurrentNotExecuted(Event event, String message) {
        event.setStatus(ROLLBACK_PENDING);
        event.setSource(CURRENT_SOURCE);

        addHistory(event, "Fail to validate products: " + message);
    }

    private void handleSuccess(Event event) {
        event.setStatus(SUCCESS);
        event.setSource(CURRENT_SOURCE);

        addHistory(event, "Product successfully validated!");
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

    private void checkCurrentValidation(Event event) {
        validateProductsInformed(event);

        validateExistingValidation(event.getOrderId(), event.getTransactionId());

        event.getPayload().getProducts().forEach(product -> {
            validaProductInformed(product);

            validateExistingProduct(product.getProduct().getCode());
        });
    }

    private void validateExistingValidation(String orderId, String transactionId) {
        if (validationRepository.existsByOrderIdAndTransactionId(orderId, transactionId)) {
            throw new ValidationException("There's another transactionID for this validation.");
        }
    }

    private void validaProductInformed(OrderProducts products) {
        if (isEmpty(products.getProduct()) || isEmpty(products.getProduct().getCode())) {
            throw new ValidationException("Product must be informed!");
        }
    }

    private void validateExistingProduct(String code) {
        if (!productRepository.existsByCode(code)) {
            throw new ValidationException("Product does not exist in the database!");
        }
    }

    private void validateProductsInformed(Event event) {
        if (isEmpty(event.getPayload()) || isEmpty(event.getPayload().getProducts())) {
            throw new ValidationException("Product list is empty!");
        }

        if (isEmpty(event.getPayload().getId()) || isEmpty(event.getPayload().getTransactionId())) {
            throw new ValidationException("OrderId and transactionId is empty!");
        }
    }

    private void createValidation(Event event, boolean success) {
        var validation = Validation.builder()
                .orderId(event.getPayload().getId())
                .transactionId(event.getTransactionId())
                .success(success)
                .build();

        validationRepository.save(validation);
    }

    public void rollbackEvent(Event event) {
        changeValidationToFail(event);

        event.setStatus(FAIL);
        event.setSource(CURRENT_SOURCE);
        addHistory(event, "Rollback executed on product validation!");

        kafkaProducer.sendEvent(jsonUtil.toJson(event));
    }

    private void changeValidationToFail(Event event) {
        validationRepository.findByOrderIdAndTransactionId(event.getPayload().getId(), event.getTransactionId())
                .ifPresentOrElse(validation -> {
                    validation.setSuccess(false);
                    validationRepository.save(validation);
                }, () -> createValidation(event, false));
    }
}
