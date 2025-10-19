package br.com.gabxdev.repository;

import br.com.gabxdev.model.Product;
import br.com.gabxdev.model.Validation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    boolean existsByCode(String code);
}
