package com.cdac.order.repository;

import com.cdac.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Consumer order history (newest first)
    List<Order> findByConsumerIdOrderByCreatedAtDesc(Long consumerId);

    // Orders that contain at least one item of this farmer
    List<Order> findDistinctByItemsFarmerIdOrderByCreatedAtDesc(Long farmerId);

    // Duplicate check for recurring deliveries
    boolean existsByRecurringOrderIdAndScheduledFor(Long recurringOrderId, LocalDate scheduledFor);
}
