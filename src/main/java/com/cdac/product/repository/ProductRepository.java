package com.cdac.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByLocationContainingIgnoreCase(String location);

}
