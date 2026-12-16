package com.cdac.product.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cdac.product.entity.ProductImage;
import com.cdac.product.repository.ProductImageRepository;

@Service
public class ProductImageService {

    private final ProductImageRepository productImageRepository;

    public ProductImageService(ProductImageRepository productImageRepository) {
        this.productImageRepository = productImageRepository;
    }

    // Get all images of a product
    public List<ProductImage> getImagesByProductId(Long productId) {
        return productImageRepository.findByProductId(productId);
    }

    // Add a product image
    public ProductImage addProductImage(ProductImage productImage) {
        return productImageRepository.save(productImage);
    }

    // Delete a product image
    public void deleteProductImage(Long id) {
        productImageRepository.deleteById(id);
    }
}