package com.cdac.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.product.entity.InventoryTransaction;

public interface InventoryTransactionRepository
        extends JpaRepository<InventoryTransaction, Long> {

    List<InventoryTransaction> findByProductId(Long productId);
}