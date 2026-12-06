package com.srithanya.payment_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.srithanya.payment_service.client.OrderClient;
import com.srithanya.payment_service.dto.OrderResponseDTO;
import com.srithanya.payment_service.dto.PaymentDTO;
import com.srithanya.payment_service.model.Payment;
import com.srithanya.payment_service.model.PaymentStatus;
import com.srithanya.payment_service.repository.PaymentRepository;

import feign.FeignException;

@Service
public class PaymentService {

    private PaymentRepository repository;
    private OrderClient orderClient;

    public PaymentService(PaymentRepository repository, OrderClient orderClient) {
        this.repository = repository;
        this.orderClient = orderClient;
    }

    public Payment processPayment(Payment payment) {
        // 1. Prevent duplicate payment for the same order
        if (repository.existsByOrderId(payment.getOrderId())) {
            throw new RuntimeException("Duplicate Payment: Payment already exists for this Order!");
        }

        // 2. Fetch Order via OpenFeign with failure handling
        OrderResponseDTO order;
        try {
            order = orderClient.getOrderById(payment.getOrderId());
        } catch (FeignException e) {
            throw new RuntimeException("Order Service error: Order not found or service unavailable");
        }

        if (order == null) {
            throw new RuntimeException("Order Not Found!");
        }
        if ("CONFIRMED".equalsIgnoreCase(order.getOrderStatus())) {
            throw new RuntimeException("Payment Already Completed for this Order!");
        }
        if ("CANCELLED".equalsIgnoreCase(order.getOrderStatus())) {
            throw new RuntimeException("Cannot process payment for a CANCELLED order!");
        }

        // 3. Create payment in PENDING state first
        payment.setAmount(order.getTotalPrice());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        Payment savedPayment = repository.save(payment);

        // 4. Confirm Order in order-service; mark FAILED if confirmation fails
        try {
            orderClient.updateOrderStatus(order.getOrderId(), "CONFIRMED");
            savedPayment.setPaymentStatus(PaymentStatus.SUCCESS);
            return repository.save(savedPayment);
        } catch (FeignException e) {
            savedPayment.setPaymentStatus(PaymentStatus.FAILED);
            repository.save(savedPayment);
            throw new RuntimeException("Payment failed because Order Service could not confirm the order");
        }
    }

    public Payment getPayment(Integer paymentId) {
        return repository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment Not Found!"));
    }

    public List<PaymentDTO> getAllPayments() {
        List<Payment> payments = repository.findAll();
        List<PaymentDTO> dtoList = new ArrayList<>();

        for (Payment payment : payments) {
            PaymentDTO dto = new PaymentDTO();
            dto.setPaymentId(payment.getPaymentId());
            dto.setOrderId(payment.getOrderId());
            dto.setAmount(payment.getAmount());
            dto.setPaymentMethod(payment.getPaymentMethod());
            dto.setPaymentStatus(payment.getPaymentStatus() != null ? payment.getPaymentStatus().name() : null);
            dtoList.add(dto);
        }
        return dtoList;
    }

    public String deletePayment(Integer paymentId) {
        getPayment(paymentId);
        repository.deleteById(paymentId);
        return "Payment Deleted Successfully!";
    }
}
