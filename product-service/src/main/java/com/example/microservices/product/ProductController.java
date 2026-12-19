package com.example.microservices.product;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private static final Product DUMMY_PRODUCT = new Product(1L, "Notebook", new BigDecimal("19.99"));

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable("id") long id) {
        if (id == DUMMY_PRODUCT.id()) {
            return ResponseEntity.ok(DUMMY_PRODUCT);
        }
        return ResponseEntity.notFound().build();
    }

    public record Product(long id, String name, BigDecimal price) {
    }
}
