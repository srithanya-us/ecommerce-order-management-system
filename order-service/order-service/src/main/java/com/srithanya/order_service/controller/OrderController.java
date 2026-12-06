package com.srithanya.order_service.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.srithanya.order_service.dto.OrderDTO;
import com.srithanya.order_service.model.Order;
import com.srithanya.order_service.service.OrderService;

import jakarta.validation.Valid;

@RestController
public class OrderController {
    private OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping("/order")
    public Order placeOrder(@Valid @RequestBody Order order) {
        return service.placeOrder(order);
    }


    @GetMapping("/order/{orderId}")
    public Order getOrder(@PathVariable Integer orderId) { return service.getOrder(orderId); }

    @GetMapping("/order")
    public List<OrderDTO> getAllOrders() { return service.getAllOrders(); }

    @PutMapping("/order/{orderId}/status")
    public String updateOrderStatus(@PathVariable Integer orderId, @RequestParam String status) {
        return service.updateOrderStatus(orderId, status);
    }

    @DeleteMapping("/order/{orderId}")
    public String deleteOrder(@PathVariable Integer orderId) { return service.deleteOrder(orderId); }
}
