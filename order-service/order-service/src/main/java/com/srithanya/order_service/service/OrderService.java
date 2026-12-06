package com.srithanya.order_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.srithanya.order_service.client.CustomerClient;
import com.srithanya.order_service.client.ProductClient;
import com.srithanya.order_service.dto.CustomerResponseDTO;
import com.srithanya.order_service.dto.OrderDTO;
import com.srithanya.order_service.dto.ProductResponseDTO;
import com.srithanya.order_service.model.Order;
import com.srithanya.order_service.model.OrderStatus;
import com.srithanya.order_service.repository.OrderRepository;

import feign.FeignException;

@Service
public class OrderService {

    private OrderRepository repository;
    private CustomerClient customerClient;
    private ProductClient productClient;

    public OrderService(OrderRepository repository, CustomerClient customerClient, ProductClient productClient) {
        this.repository = repository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    public Order placeOrder(Order order) {
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be at least 1");
        }

        CustomerResponseDTO customer;
        try {
            customer = customerClient.getCustomerById(order.getCustomerId());
        } catch (FeignException e) {
            throw new RuntimeException("Customer Service error: Customer not found or service unavailable");
        }
        if (customer == null) {
            throw new RuntimeException("Customer Not Found!");
        }

        ProductResponseDTO product;
        try {
            product = productClient.getProductById(order.getProductId());
        } catch (FeignException e) {
            throw new RuntimeException("Product Service error: Product not found or service unavailable");
        }
        if (product == null) {
            throw new RuntimeException("Product Not Found!");
        }
        if (product.getStock() < order.getQuantity()) {
            throw new RuntimeException("Insufficient Product Stock!");
        }

        try {
            productClient.reduceStock(order.getProductId(), order.getQuantity());
        } catch (FeignException e) {
            throw new RuntimeException("Failed to deduct product stock: " + e.contentUTF8());
        }

        order.setTotalPrice(product.getProductPrice() * order.getQuantity());
        order.setOrderStatus(OrderStatus.CREATED);
        return repository.save(order);
    }

    public Order getOrder(Integer orderId) {
        return repository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order Not Found!"));
    }

    public List<OrderDTO> getAllOrders() {
        List<Order> orders = repository.findAll();
        List<OrderDTO> dtoList = new ArrayList<>();

        for (Order order : orders) {
            String customerName = "Unknown Customer";
            String productName = "Unknown Product";

            try {
                CustomerResponseDTO customer = customerClient.getCustomerById(order.getCustomerId());
                if (customer != null) customerName = customer.getCustomerName();
            } catch (FeignException ignored) {
            }

            try {
                ProductResponseDTO product = productClient.getProductById(order.getProductId());
                if (product != null) productName = product.getProductName();
            } catch (FeignException ignored) {
            }

            OrderDTO dto = new OrderDTO();
            dto.setOrderId(order.getOrderId());
            dto.setCustomerName(customerName);
            dto.setProductName(productName);
            dto.setQuantity(order.getQuantity());
            dto.setTotalPrice(order.getTotalPrice());
            dto.setOrderStatus(order.getOrderStatus() != null ? order.getOrderStatus().name() : null);
            dtoList.add(dto);
        }
        return dtoList;
    }

    public String updateOrderStatus(Integer orderId, String status) {
        Order existingOrder = getOrder(orderId);

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new RuntimeException("Invalid Order Status! Allowed values: CREATED, CONFIRMED, CANCELLED");
        }

        if (existingOrder.getOrderStatus() == OrderStatus.CONFIRMED && newStatus == OrderStatus.CREATED) {
            throw new RuntimeException("Cannot revert a CONFIRMED order back to CREATED");
        }
        if (existingOrder.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Cannot update a CANCELLED order");
        }

        existingOrder.setOrderStatus(newStatus);
        repository.save(existingOrder);
        return "Order Status Updated to " + newStatus;
    }

    public String deleteOrder(Integer orderId) {
        getOrder(orderId);
        repository.deleteById(orderId);
        return "Order Deleted Successfully!";
    }
}
