package com.srithanya.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.srithanya.order_service.dto.CustomerResponseDTO;

@FeignClient(name = "customer-service")
public interface CustomerClient {
    @GetMapping("/customer/{customerId}")
    CustomerResponseDTO getCustomerById(@PathVariable("customerId") Integer customerId);
}
