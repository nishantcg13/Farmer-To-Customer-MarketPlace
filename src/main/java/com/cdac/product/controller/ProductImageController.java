package com.cdac.product.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cdac.product.entity.ProductImage;
import com.cdac.product.service.ProductImageService;

@RestController
@RequestMapping("/api/product-images")
public class ProductImageController {

    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    // Get images by product ID
    @GetMapping("/product/{productId}")
    public List<ProductImage> getImagesByProductId(@PathVariable Long productId) {
        return productImageService.getImagesByProductId(productId);
    }

    // Add product image
    @PostMapping
    public ProductImage addProductImage(@RequestBody ProductImage productImage) {
        return productImageService.addProductImage(productImage);
    }

    // Delete product image
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductImage(@PathVariable Long id) {
        productImageService.deleteProductImage(id);
        return ResponseEntity.ok("Product image deleted successfully");
    }
}