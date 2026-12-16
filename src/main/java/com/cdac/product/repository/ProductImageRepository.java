package com.cdac.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.product.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductId(Long productId);

}