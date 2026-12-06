package com.srithanya.payment_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.srithanya.payment_service.client.OrderClient;
import com.srithanya.payment_service.dto.OrderResponseDTO;
import com.srithanya.payment_service.model.Payment;
import com.srithanya.payment_service.model.PaymentStatus;
import com.srithanya.payment_service.repository.PaymentRepository;
import com.srithanya.payment_service.service.PaymentService;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @Mock
    private OrderClient orderClient;

    @InjectMocks
    private PaymentService service;

    @Test
    public void testProcessPayment_Success() {
        OrderResponseDTO mockOrder = new OrderResponseDTO();
        mockOrder.setOrderId(1);
        mockOrder.setTotalPrice(50000.0);
        mockOrder.setOrderStatus("CREATED");

        Payment inputPayment = new Payment();
        inputPayment.setOrderId(1);
        inputPayment.setPaymentMethod("UPI");

        when(repository.existsByOrderId(1)).thenReturn(false);
        when(orderClient.getOrderById(1)).thenReturn(mockOrder);
        when(repository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = service.processPayment(inputPayment);

        assertEquals(50000.0, result.getAmount());
        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        verify(orderClient).updateOrderStatus(1, "CONFIRMED");
    }

    @Test
    public void testProcessPayment_DuplicatePaymentRejected() {
        Payment inputPayment = new Payment();
        inputPayment.setOrderId(1);
        inputPayment.setPaymentMethod("UPI");

        when(repository.existsByOrderId(1)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> service.processPayment(inputPayment));
    }

    @Test
    public void testProcessPayment_OrderNotFound() {
        Payment inputPayment = new Payment();
        inputPayment.setOrderId(99);
        inputPayment.setPaymentMethod("CARD");

        when(repository.existsByOrderId(99)).thenReturn(false);
        when(orderClient.getOrderById(99)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> service.processPayment(inputPayment));
    }

    @Test
    public void testProcessPayment_AlreadyConfirmedOrder() {
        OrderResponseDTO mockOrder = new OrderResponseDTO();
        mockOrder.setOrderId(1);
        mockOrder.setOrderStatus("CONFIRMED");

        Payment inputPayment = new Payment();
        inputPayment.setOrderId(1);
        inputPayment.setPaymentMethod("UPI");

        when(repository.existsByOrderId(1)).thenReturn(false);
        when(orderClient.getOrderById(1)).thenReturn(mockOrder);

        assertThrows(RuntimeException.class, () -> service.processPayment(inputPayment));
    }
}
