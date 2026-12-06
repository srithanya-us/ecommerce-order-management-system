package com.srithanya.payment_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.srithanya.payment_service.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    boolean existsByOrderId(Integer orderId);
}
