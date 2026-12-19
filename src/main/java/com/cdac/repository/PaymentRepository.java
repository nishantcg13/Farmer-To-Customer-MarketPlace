package com.cdac.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entity.Payment;
import com.cdac.order.entity.Order.PaymentStatus;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByOrder_Id(Long orderId);

    Optional<Payment> findByPaymentReference(String paymentReference);

    boolean existsByOrder_IdAndPaymentStatus(
            Long orderId, PaymentStatus paymentStatus);

    List<Payment> findByOrder_ConsumerId(Long consumerId);
}