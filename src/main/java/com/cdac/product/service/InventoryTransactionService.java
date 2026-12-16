package com.cdac.product.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.product.entity.InventoryTransaction;
import com.cdac.product.entity.Product;
import com.cdac.product.repository.InventoryTransactionRepository;
import com.cdac.product.repository.ProductRepository;

@Service
public class InventoryTransactionService {

    private final InventoryTransactionRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryTransactionService(
            InventoryTransactionRepository inventoryRepository,
            ProductRepository productRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    // Get transactions by product ID
    public List<InventoryTransaction> getTransactionsByProductId(Long productId) {
        return inventoryRepository.findByProductId(productId);
    }

    // Add inventory transaction and update product quantity
    @Transactional
    public InventoryTransaction addTransaction(InventoryTransaction transaction) {

        // Validate quantity
        if (transaction.getQuantity() == null ||
                transaction.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        // Get product ID
        Long productId = transaction.getProduct().getId();

        // Find existing product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        BigDecimal currentQuantity = product.getAvailableQuantity();
        BigDecimal transactionQuantity = transaction.getQuantity();

        // Check transaction type
        String type = transaction.getTransactionType();

        if ("STOCK_ADDED".equalsIgnoreCase(type)) {

            // Increase available quantity
            product.setAvailableQuantity(
                    currentQuantity.add(transactionQuantity));

        } else if ("STOCK_DEDUCTED".equalsIgnoreCase(type)) {

            // Check available stock
            if (currentQuantity.compareTo(transactionQuantity) < 0) {
                throw new IllegalArgumentException("Insufficient stock available");
            }

            // Decrease available quantity
            product.setAvailableQuantity(
                    currentQuantity.subtract(transactionQuantity));

        } else {
            throw new IllegalArgumentException("Invalid transaction type");
        }

        // Save updated product quantity
        productRepository.save(product);

        // Save transaction history
        return inventoryRepository.save(transaction);
    }
}