package com.srithanya.customer_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.srithanya.customer_service.dto.CustomerDTO;
import com.srithanya.customer_service.model.Customer;
import com.srithanya.customer_service.repository.CustomerRepository;
import com.srithanya.customer_service.service.CustomerService;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

	@Mock
	private CustomerRepository repository;

	@InjectMocks
	private CustomerService service;

	@Test
	public void testSaveCustomer_Success() {
		Customer customer = new Customer();
		customer.setCustomerName("Sri Thanya");
		customer.setEmail("sri@example.com");

		String result = service.saveCustomer(customer);

		assertEquals("Customer Saved Successfully", result);
		verify(repository).save(customer);
	}

	@Test
	public void testGetCustomer_Success() {
		Customer customer = new Customer();
		customer.setCustomerId(1);
		customer.setCustomerName("Sri Thanya");

		when(repository.findById(1)).thenReturn(Optional.of(customer));

		Customer result = service.getCustomer(1);
		assertEquals("Sri Thanya", result.getCustomerName());
	}

	@Test
	public void testGetCustomer_NotFound() {
		when(repository.findById(99)).thenReturn(Optional.empty());

		assertThrows(RuntimeException.class, () -> service.getCustomer(99));
	}

	@Test
	public void testGetAllCustomers_ReturnsDTOWithId() {
		Customer customer = new Customer();
		customer.setCustomerId(1);
		customer.setCustomerName("Sri Thanya");
		customer.setEmail("sri@example.com");
		customer.setPhoneNumber(9876543210L);

		when(repository.findAll()).thenReturn(List.of(customer));

		List<CustomerDTO> result = service.getAllCustomers();
		assertEquals(1, result.size());
		assertEquals(1, result.get(0).getCustomerId());
		assertEquals("Sri Thanya", result.get(0).getCustomerName());
	}

	@Test
	public void testDeleteCustomer_Success() {
		Customer customer = new Customer();
		customer.setCustomerId(1);
		when(repository.findById(1)).thenReturn(Optional.of(customer));

		String result = service.deleteCustomer(1);

		assertEquals("Customer Deleted Successfully", result);
		verify(repository).deleteById(1);
	}
}
