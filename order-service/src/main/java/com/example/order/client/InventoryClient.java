package com.example.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

// Declarative REST client - talks to inventory-service by its Eureka service name.
// No manual RestTemplate/WebClient boilerplate needed.
@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @GetMapping("/api/inventory/{skuCode}")
    Boolean isInStock(@PathVariable String skuCode, @RequestParam Integer quantity);
}
