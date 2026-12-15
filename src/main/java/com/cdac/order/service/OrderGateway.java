package com.cdac.order.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * The ONLY place where the order module talks to other team members' modules.
 *
 *   product / stock  ->  Ritesh
 *   address          ->  Nishant
 *
 * Contract for implementers: throw IllegalArgumentException if the product/address does not
 * exist, and IllegalStateException if the product is inactive, its farmer is not approved,
 * or stock is insufficient. The order module turns these into clear API errors.
 * Run implementations inside the caller's transaction (default @Transactional behaviour),
 * so a failed order also rolls back its stock reservation.
 */
public interface OrderGateway {

    /** Validates product is active and its farmer approved (no stock change). */
    ProductDetails getProduct(Long productId);

    /** Validates product and stock, then reserves the quantity. Returns the CURRENT price. */
    ProductDetails reserveStock(Long productId, BigDecimal quantity);

    /** Gives reserved stock back (order cancelled). */
    void releaseStock(Long productId, BigDecimal quantity);

    /** Returns the formatted address text if the address belongs to the consumer. */
    String getAddressSnapshot(Long consumerId, Long addressId);

    record ProductDetails(Long farmerId, String productName, BigDecimal unitPrice) {
    }

    /**
     * Temporary in-memory implementation so this module runs and can be tested alone.
     * Every product has 100 units, costs 50.00, and belongs to farmer 1 (odd ids) or 2 (even ids).
     * Active only while spring.profiles.active=standalone. Delete after integration.
     */
    @Component("demoOrderGateway")
    @Profile("standalone")
    class DemoGateway implements OrderGateway {

        private final Map<Long, BigDecimal> stock = new HashMap<>();

        @Override
        public ProductDetails getProduct(Long productId) {
            if (productId == null || productId <= 0) {
                throw new IllegalArgumentException("Product not found: " + productId);
            }
            return new ProductDetails(productId % 2 == 1 ? 1L : 2L,
                    "Demo product #" + productId, new BigDecimal("50.00"));
        }

        @Override
        public synchronized ProductDetails reserveStock(Long productId, BigDecimal quantity) {
            ProductDetails details = getProduct(productId);
            BigDecimal available = stock.getOrDefault(productId, new BigDecimal("100"));
            if (available.compareTo(quantity) < 0) {
                throw new IllegalStateException("Insufficient stock for " + details.productName()
                        + " (available: " + available + ")");
            }
            stock.put(productId, available.subtract(quantity));
            return details;
        }

        @Override
        public synchronized void releaseStock(Long productId, BigDecimal quantity) {
            stock.merge(productId, quantity, BigDecimal::add);
        }

        @Override
        public String getAddressSnapshot(Long consumerId, Long addressId) {
            return "Demo address #" + addressId + " (consumer " + consumerId + ")";
        }
    }
}
