package com.srithanya.order_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.srithanya.order_service.client.CustomerClient;
import com.srithanya.order_service.client.ProductClient;
import com.srithanya.order_service.dto.CustomerResponseDTO;
import com.srithanya.order_service.dto.ProductResponseDTO;
import com.srithanya.order_service.model.Order;
import com.srithanya.order_service.model.OrderStatus;
import com.srithanya.order_service.repository.OrderRepository;
import com.srithanya.order_service.service.OrderService;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void testPlaceOrder_SuccessAndReducesStock() {
        CustomerResponseDTO mockCustomer = new CustomerResponseDTO();
        mockCustomer.setCustomerId(1);
        mockCustomer.setCustomerName("Sri Thanya");

        ProductResponseDTO mockProduct = new ProductResponseDTO();
        mockProduct.setProductId(1);
        mockProduct.setProductName("MacBook Air");
        mockProduct.setProductPrice(50000.0);
        mockProduct.setStock(10);

        Order inputOrder = new Order();
        inputOrder.setCustomerId(1);
        inputOrder.setProductId(1);
        inputOrder.setQuantity(2);

        when(customerClient.getCustomerById(1)).thenReturn(mockCustomer);
        when(productClient.getProductById(1)).thenReturn(mockProduct);
        when(repository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(inputOrder);

        assertEquals(100000.0, result.getTotalPrice());
        assertEquals(OrderStatus.CREATED, result.getOrderStatus());
        verify(productClient).reduceStock(1, 2);
    }

    @Test
    public void testPlaceOrder_InsufficientStock() {
        CustomerResponseDTO mockCustomer = new CustomerResponseDTO();
        mockCustomer.setCustomerId(1);

        ProductResponseDTO mockProduct = new ProductResponseDTO();
        mockProduct.setProductId(1);
        mockProduct.setStock(3);

        Order inputOrder = new Order();
        inputOrder.setCustomerId(1);
        inputOrder.setProductId(1);
        inputOrder.setQuantity(10);

        when(customerClient.getCustomerById(1)).thenReturn(mockCustomer);
        when(productClient.getProductById(1)).thenReturn(mockProduct);

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(inputOrder));
    }

    @Test
    public void testPlaceOrder_InvalidQuantity() {
        Order negativeOrder = new Order();
        negativeOrder.setCustomerId(1);
        negativeOrder.setProductId(1);
        negativeOrder.setQuantity(-3);

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(negativeOrder));
    }

    @Test
    public void testPlaceOrder_CustomerNotFound() {
        Order inputOrder = new Order();
        inputOrder.setCustomerId(99);
        inputOrder.setProductId(1);
        inputOrder.setQuantity(1);

        when(customerClient.getCustomerById(99)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(inputOrder));
    }

    @Test
    public void testUpdateOrderStatus_InvalidStatusRejected() {
        Order existingOrder = new Order();
        existingOrder.setOrderId(1);
        existingOrder.setOrderStatus(OrderStatus.CREATED);

        when(repository.findById(1)).thenReturn(Optional.of(existingOrder));

        assertThrows(RuntimeException.class, () -> orderService.updateOrderStatus(1, "HELLO"));
    }
}
