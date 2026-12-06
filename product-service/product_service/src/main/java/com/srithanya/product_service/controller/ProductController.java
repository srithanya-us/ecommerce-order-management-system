package com.srithanya.product_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.srithanya.product_service.dto.ProductDTO;
import com.srithanya.product_service.model.Product;
import com.srithanya.product_service.service.ProductService;

import jakarta.validation.Valid;

@RestController
public class ProductController {
	
	private ProductService service;
	
	public ProductController(ProductService service) {
		this.service=service;
	}
	
	@PostMapping("/product")
	public String saveProduct(@Valid @RequestBody Product product) {
		
		return service.saveProduct(product);
	}
	
	@PostMapping("/product/bulk")
	public String saveProducts(@Valid @RequestBody List<Product> product) {
		return service.saveProducts(product);
	}
	
	@GetMapping("/product/{productId}")
	public Product getProduct(@PathVariable Integer productId) {
		return service.getProduct(productId);
	}
	
	@GetMapping("/product")
	public List<ProductDTO> getAllProducts(){
		return service.getAllProducts();
	}
	
	@PutMapping("/product/{productId}")
	public String updateProduct(@PathVariable Integer productId, @Valid @RequestBody Product product) {
		
		return service.updateProduct(productId, product);
	}
	
	@DeleteMapping("/product/{productId}")
	public String deleteProduct(@PathVariable Integer productId) {
		return service.deleteProduct(productId);
	}
	
	@PutMapping("/product/reduce-stock/{productId}/{quantity}")
	public String reduceStock(@PathVariable Integer productId, @PathVariable Integer quantity) {
		return service.reduceStock(productId, quantity);
	}
}
