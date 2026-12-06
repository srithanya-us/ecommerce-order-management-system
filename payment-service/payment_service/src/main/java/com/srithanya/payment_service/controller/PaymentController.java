package com.srithanya.payment_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.srithanya.payment_service.dto.PaymentDTO;
import com.srithanya.payment_service.model.Payment;
import com.srithanya.payment_service.service.PaymentService;

import jakarta.validation.Valid;

@RestController
public class PaymentController {

    private PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/payment")
    public Payment processPayment(@Valid @RequestBody Payment payment) {
        return service.processPayment(payment);
    }

    @GetMapping("/payment/{paymentId}")
    public Payment getPayment(@PathVariable Integer paymentId) {
        return service.getPayment(paymentId);
    }

    @GetMapping("/payment")
    public List<PaymentDTO> getAllPayments() {
        return service.getAllPayments();
    }

    @DeleteMapping("/payment/{paymentId}")
    public String deletePayment(@PathVariable Integer paymentId) {
        return service.deletePayment(paymentId);
    }
}
