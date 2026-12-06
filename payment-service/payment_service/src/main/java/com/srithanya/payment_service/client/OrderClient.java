package com.srithanya.payment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.srithanya.payment_service.dto.OrderResponseDTO;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/order/{orderId}")
    OrderResponseDTO getOrderById(@PathVariable("orderId") Integer orderId);

    @PutMapping("/order/{orderId}/status")
    String updateOrderStatus(@PathVariable("orderId") Integer orderId, @RequestParam("status") String status);
}
