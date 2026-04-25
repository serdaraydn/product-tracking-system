package com.uruntakip.urun_takip.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.uruntakip.urun_takip.entity.Product;
import com.uruntakip.urun_takip.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    
    public Product updateProduct(Product product) {
		return productRepository.save(product);
	}
    
    public void deleteProduct(Long id) {
		productRepository.deleteById(id);
	}

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}