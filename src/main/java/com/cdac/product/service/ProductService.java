package com.cdac.product.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cdac.product.entity.Product;
import com.cdac.product.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
 // Search products by name
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

 // Get products by category
    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }
    
 // Search products by location
    public List<Product> searchProductsByLocation(String location) {
        return productRepository.findByLocationContainingIgnoreCase(location);
    }
    
    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Add a new product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Update complete product
    public Optional<Product> updateProduct(Long id, Product updatedProduct) {

        return productRepository.findById(id).map(existingProduct -> {

            existingProduct.setName(updatedProduct.getName());
            existingProduct.setDescription(updatedProduct.getDescription());
            existingProduct.setPrice(updatedProduct.getPrice());
            existingProduct.setUnit(updatedProduct.getUnit());
            existingProduct.setAvailableQuantity(updatedProduct.getAvailableQuantity());
            existingProduct.setMinimumOrderQuantity(updatedProduct.getMinimumOrderQuantity());
            existingProduct.setHarvestDate(updatedProduct.getHarvestDate());
            existingProduct.setExpiryDate(updatedProduct.getExpiryDate());
            existingProduct.setLocation(updatedProduct.getLocation());
            existingProduct.setStatus(updatedProduct.getStatus());
            existingProduct.setCategory(updatedProduct.getCategory());

            return productRepository.save(existingProduct);
        });
    }

    // Update only product price
    public Optional<Product> updateProductPrice(Long id, BigDecimal newPrice) {

        return productRepository.findById(id).map(existingProduct -> {

            existingProduct.setPrice(newPrice);

            return productRepository.save(existingProduct);
        });
    }

    // Delete product
    public boolean deleteProduct(Long id) {

        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }

        return false;
    }
}