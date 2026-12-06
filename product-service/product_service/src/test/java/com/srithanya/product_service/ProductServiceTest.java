package com.srithanya.product_service;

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

import com.srithanya.product_service.dto.ProductDTO;
import com.srithanya.product_service.model.Product;
import com.srithanya.product_service.repository.ProductRepository;
import com.srithanya.product_service.service.ProductService;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

	@Mock
	private ProductRepository repository;

	@InjectMocks
	private ProductService service;

	@Test
	public void testSaveProduct_Success() {
		Product product = new Product();
		product.setProductName("MacBook Air");
		product.setProductPrice(99900.0);
		product.setStock(10);

		String result = service.saveProduct(product);

		assertEquals("Product Saved Successfully", result);
		verify(repository).save(product);
	}

	@Test
	public void testGetAllProducts_ReturnsDTOWithIdAndStock() {
		Product product = new Product();
		product.setProductId(1);
		product.setProductName("MacBook Air");
		product.setProductPrice(99900.0);
		product.setStock(10);

		when(repository.findAll()).thenReturn(List.of(product));

		List<ProductDTO> result = service.getAllProducts();
		assertEquals(1, result.size());
		assertEquals(1, result.get(0).getProductId());
		assertEquals(10, result.get(0).getStock());
	}

	@Test
	public void testReduceStock_Success() {
		Product product = new Product();
		product.setProductId(1);
		product.setStock(10);

		when(repository.findById(1)).thenReturn(Optional.of(product));

		String result = service.reduceStock(1, 3);

		assertEquals("Stock Reduced Successfully", result);
		assertEquals(7, product.getStock());
		verify(repository).save(product);
	}

	@Test
	public void testReduceStock_InsufficientStock() {
		Product product = new Product();
		product.setProductId(1);
		product.setStock(2);

		when(repository.findById(1)).thenReturn(Optional.of(product));

		assertThrows(RuntimeException.class, () -> service.reduceStock(1, 5));
	}

	@Test
	public void testReduceStock_InvalidQuantity() {
		assertThrows(RuntimeException.class, () -> service.reduceStock(1, 0));
		assertThrows(RuntimeException.class, () -> service.reduceStock(1, -2));
	}
}
