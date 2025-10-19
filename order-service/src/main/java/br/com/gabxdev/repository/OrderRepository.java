package br.com.gabxdev.repository;

import br.com.gabxdev.document.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository extends MongoRepository<Order, String> {
}
