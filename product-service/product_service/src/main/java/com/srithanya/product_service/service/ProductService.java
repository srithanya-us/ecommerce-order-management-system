package com.srithanya.product_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.srithanya.product_service.dto.ProductDTO;
import com.srithanya.product_service.model.Product;
import com.srithanya.product_service.repository.ProductRepository;

@Service
public class ProductService {
	
	private ProductRepository repository;
	
	public ProductService(ProductRepository repository) {
		this.repository=repository;
	}
	public String saveProducts(List<Product> products) {
		
		repository.saveAll(products);
		
		return "Products Added Successfully!!";
		
	}
	public String saveProduct(
			Product product) {

        repository.save(product);

        return "Product Saved Successfully";
    }
	
    public Product getProduct(Integer productId) {
    	
    	Product product=repository.findById(productId).orElse(null);
    	
    	if (product==null) {
    		throw new RuntimeException("Product Not Found");
    	}
    	return product;
    }
    public List<ProductDTO> getAllProducts(){
    	
    	List<Product> products= repository.findAll();
    	
    	List<ProductDTO> dtoList = new ArrayList<>();
    	
	    	for(Product product : products) {
	    		
	    		ProductDTO dto = new ProductDTO();
	    		
	    		dto.setProductId(product.getProductId());
				dto.setProductName(product.getProductName());
				dto.setProductPrice(product.getProductPrice());
				dto.setStock(product.getStock());
				dtoList.add(dto);
  
	    	}

	    	return dtoList;
		}
    	public String updateProduct(Integer productId, Product product) {
    	
    	Product existingProduct = repository.findById(productId).orElse(null);
    	
    	if(existingProduct==null) {
    		throw new RuntimeException("Product not found");
    	}
    	existingProduct.setProductName(product.getProductName());
    	existingProduct.setProductPrice(product.getProductPrice());
    	existingProduct.setStock(product.getStock());       // if in your Entity
    	existingProduct.setCategory(product.getCategory()); // if in your Entity

    	repository.save(existingProduct);
    	
    	return "Product Updated Successfully!!";
    	
    }
    public String deleteProduct(Integer productId) {
    	Product existingProduct=repository.findById(productId).orElse(null);
    	
    	if(existingProduct==null) {
    		throw new RuntimeException("Product not found");
    	}
    	
    	repository.deleteById(productId);
    	
    	return "Product Deleted Successfully!!";
    }
    public String reduceStock(Integer productId, Integer quantity) {
		if (quantity == null || quantity <= 0) {
			throw new RuntimeException("Quantity must be at least 1");
		}
		Product product = repository.findById(productId).orElse(null);
		if (product == null) {
			throw new RuntimeException("Product Not Found");
		}
		if (product.getStock() < quantity) {
			throw new RuntimeException("Insufficient Product Stock!");
		}
		product.setStock(product.getStock() - quantity);
		repository.save(product);
		return "Stock Reduced Successfully";
	}
}

