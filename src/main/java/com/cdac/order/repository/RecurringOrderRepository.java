package com.cdac.order.repository;

import com.cdac.order.entity.RecurringOrder;
import com.cdac.order.entity.RecurringOrder.RecurringStatus;
import org.springframework.data.jpa.repository.JpaRepository;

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
