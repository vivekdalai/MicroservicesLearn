package com.example.microservices.order;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final ProductClient productClient;

    public OrderController(ProductClient productClient) {
        this.productClient = productClient;
    }

    @GetMapping(value = "/orders/product/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getProductForOrder(@PathVariable("id") long id) {
        return productClient.fetchProduct(id);
    }
}
