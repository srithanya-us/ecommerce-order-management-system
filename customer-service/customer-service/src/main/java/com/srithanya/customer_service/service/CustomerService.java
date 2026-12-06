package com.srithanya.customer_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.srithanya.customer_service.dto.CustomerDTO;
import com.srithanya.customer_service.model.Customer;
import com.srithanya.customer_service.repository.CustomerRepository;
@Service
public class CustomerService {
	 private CustomerRepository repository;
	 
	 public CustomerService(
		        CustomerRepository repository) {
		 this.repository=repository;
	 }
	 
	 public String saveCustomer(Customer customer) {
		 repository.save(customer);
		 return "Customer Saved Successfully";

	 }
	 
	 public String saveCustomer(
		        List<Customer> customers) {

		    repository.saveAll(customers);

		    return "Customers Saved Successfully";
		}
	 
	 public Customer getCustomer(Integer customerId) {
		 Customer customer = repository.findById(customerId) .orElse(null);
		 
		 if (customer==null) {
			 throw new RuntimeException ("Customer Not found!");
		 }
		 return customer;
		 
	 }
	 
	 public String updateCustomer(Integer customerId,Customer customer) {
		 Customer existingCustomer = repository.findById(customerId) .orElse(null);
		 
		 if(existingCustomer==null) {
			 throw new RuntimeException("Customer Not Found");
		 }
		 existingCustomer.setCustomerName(
			        customer.getCustomerName());

			existingCustomer.setEmail(
			        customer.getEmail());

			existingCustomer.setPhoneNumber(
			        customer.getPhoneNumber());

			existingCustomer.setAddress(
			        customer.getAddress());

			repository.save(existingCustomer);
		 
		 return "Customer updated Successfully ";
	 }
	 
	 public String deleteCustomer(Integer customerId) {
		 Customer existingCustomer=repository.findById(customerId).orElse(null);
		 
		 if (existingCustomer==null) {
			 
			 throw new RuntimeException("Customer Not Found");
		 }
		 
		 repository.deleteById(customerId);
		 return "Customer Deleted Successfully";
	 }
	 
	 public List<CustomerDTO> getAllCustomers() {

		    List<Customer> customers =
		            repository.findAll();

		    List<CustomerDTO> dtoList =
		            new ArrayList<>();

		    for(int i = 0; i < customers.size(); i++) {

		        Customer customer =
		                customers.get(i);

		        CustomerDTO dto =
		                new CustomerDTO();
		        
		        dto.setCustomerId(customer.getCustomerId());

		        dto.setCustomerName(
		                customer.getCustomerName());

		        dto.setEmail(
		                customer.getEmail());

		        dto.setPhoneNumber(
		                customer.getPhoneNumber());

		        dtoList.add(dto);
		    }

		    return dtoList;
		}

}
