package com.cdac.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cdac.order.entity.Order.PaymentMethod;
import com.cdac.order.entity.Order.PaymentStatus;

public record PaymentResponse(
    Long id,
    Long orderId,
    String orderNumber,
    String paymentReference,
    PaymentMethod paymentMethod,
    BigDecimal amount,
    PaymentStatus paymentStatus,
    LocalDateTime paymentDate,
    LocalDateTime createdAt
) {
}