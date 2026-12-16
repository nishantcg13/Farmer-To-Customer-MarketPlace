package com.cdac.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entity.RecurringOrder;
import com.cdac.entity.RecurringOrder.RecurringStatus;

import java.time.LocalDate;
import java.util.List;

public interface RecurringOrderRepository extends JpaRepository<RecurringOrder, Long> {

    List<RecurringOrder> findByConsumerIdOrderByCreatedAtDesc(Long consumerId);

    // Used by the scheduler: plans whose delivery date has arrived
    List<RecurringOrder> findByStatusAndNextOrderDateLessThanEqual(RecurringStatus status, LocalDate date);

    // Farmer's upcoming demand
    List<RecurringOrder> findByFarmerIdAndStatusAndNextOrderDateLessThanEqualOrderByNextOrderDate(
            Long farmerId, RecurringStatus status, LocalDate date);
}
