package com.srithanya.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.srithanya.order_service.dto.ProductResponseDTO;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/product/{productId}")
    ProductResponseDTO getProductById(@PathVariable("productId") Integer productId);

    @PutMapping("/product/reduce-stock/{productId}/{quantity}")
    String reduceStock(@PathVariable("productId") Integer productId, @PathVariable("quantity") Integer quantity);
}
