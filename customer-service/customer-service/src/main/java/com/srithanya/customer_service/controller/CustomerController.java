package com.srithanya.customer_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.srithanya.customer_service.dto.CustomerDTO;
import com.srithanya.customer_service.model.Customer;
import com.srithanya.customer_service.service.CustomerService;

import jakarta.validation.Valid;

@RestController 
public class CustomerController {
	
	private CustomerService service;
	
	public CustomerController(CustomerService service) {
		this.service=service;
	}
	@PostMapping("/customer")
	public String saveCustomer(@Valid @RequestBody Customer customer) {
		return service.saveCustomer(customer);
	}
	
	@PostMapping("/customer/bulk")
	public String saveCustomers(@Valid @RequestBody List<Customer> customers) {

	    return service.saveCustomer(customers);
	}
	
	@GetMapping("/customer/{customerId}")
	public Customer getCustomer (@PathVariable Integer customerId) {

	    return service.getCustomer(customerId);
	}
	
	@GetMapping("/customer")
	public List<CustomerDTO> getAllCustomers(){
		
		return service.getAllCustomers();
	}
	
	@PutMapping("/customer/{customerId}")
    public String updateCustomer (
            @PathVariable Integer customerId,
            @RequestBody Customer customer) {

        return service.updateCustomer(customerId,
                customer);
    }
	@DeleteMapping("/customer/{id}")
    public String deleteCustomer(
            @PathVariable("customerId") Integer customerId) {

        return service.deleteCustomer(customerId);
    }
}
