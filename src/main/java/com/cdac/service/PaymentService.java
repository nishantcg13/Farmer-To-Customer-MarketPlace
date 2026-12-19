package com.cdac.service;

import java.util.List;

import com.cdac.dto.payment.PaymentRequest;
import com.cdac.dto.payment.PaymentResponse;

public interface PaymentService {

    PaymentResponse processPayment(Long consumerId, PaymentRequest request);

    List<PaymentResponse> getPaymentsByOrder(Long consumerId, Long orderId);

    List<PaymentResponse> getMyPayments(Long consumerId);

    PaymentResponse refundPayment(Long paymentId);

    PaymentResponse confirmCodPayment(Long paymentId);
}