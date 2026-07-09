package com.example.order.service;

import com.example.order.client.InventoryClient;
import com.example.order.dto.OrderLineItemsDto;
import com.example.order.dto.OrderRequest;
import com.example.order.model.Order;
import com.example.order.model.OrderLineItems;
import com.example.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @CircuitBreaker(name = "inventory-service", fallbackMethod = "fallbackPlaceOrder")
    @Retry(name = "inventory-service")
    public String placeOrder(OrderRequest orderRequest) {
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());

        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        order.setOrderLineItemsList(orderLineItems);

        // Check stock availability for every line item before confirming the order
        boolean allInStock = orderLineItems.stream()
                .allMatch(item -> inventoryClient.isInStock(item.getSkuCode(), item.getQuantity()));

        if (allInStock) {
            orderRepository.save(order);
            return "Order placed successfully, order number: " + order.getOrderNumber();
        } else {
            throw new RuntimeException("One or more products are out of stock. Please try again later.");
        }
    }

    // Fallback triggered when inventory-service is down / circuit is open
    public String fallbackPlaceOrder(OrderRequest orderRequest, Throwable throwable) {
        log.warn("Inventory service unavailable, order not placed. Reason: {}", throwable.getMessage());
        return "Order could not be placed right now — inventory service is unavailable. Please try again later.";
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private OrderLineItems mapToDto(OrderLineItemsDto dto) {
        OrderLineItems items = new OrderLineItems();
        items.setSkuCode(dto.getSkuCode());
        items.setPrice(dto.getPrice());
        items.setQuantity(dto.getQuantity());
        return items;
    }
}
