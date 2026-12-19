package com.cdac.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cdac.entity.InventoryTransaction;
import com.cdac.serviceimpl.InventoryTransactionService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryTransactionController {

    private final InventoryTransactionService inventoryService;

    public InventoryTransactionController(InventoryTransactionService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Get inventory transactions by product ID
    @GetMapping("/product/{productId}")
    public List<InventoryTransaction> getTransactions(@PathVariable Long productId) {
        return inventoryService.getTransactionsByProductId(productId);
    }

    // Add inventory transaction
    @PostMapping
    public InventoryTransaction addTransaction(@RequestBody InventoryTransaction transaction) {
        return inventoryService.addTransaction(transaction);
    }
}