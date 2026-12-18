package com.cdac.serviceimpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cdac.dto.payment.PaymentRequest;
import com.cdac.dto.payment.PaymentResponse;
import com.cdac.entity.Payment;
import com.cdac.order.entity.Order;
import com.cdac.order.entity.Order.OrderStatus;
import com.cdac.order.entity.Order.PaymentMethod;
import com.cdac.order.entity.Order.PaymentStatus;
import com.cdac.order.repository.OrderRepository;
import com.cdac.repository.PaymentRepository;
import com.cdac.service.PaymentService;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    // Constructor injection
    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // 1. Process payment
    @Override
    public PaymentResponse processPayment(Long consumerId,
                                          PaymentRequest request) {

        Order order = findOrder(request.orderId());

        validateOwner(order, consumerId);

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order is cancelled");
        }

        if (order.getPaymentStatus() == PaymentStatus.SUCCESS
                || order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already settled");
        }

        if (paymentRepository.existsByOrder_IdAndPaymentStatus(
                order.getId(), PaymentStatus.SUCCESS)
                || paymentRepository.existsByOrder_IdAndPaymentStatus(
                order.getId(), PaymentStatus.PENDING)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already exists");
        }

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getFinalAmount());
        payment.setPaymentMethod(order.getPaymentMethod());
        payment.setPaymentReference("PAY-" + UUID.randomUUID());

        // Cash on delivery
        if (order.getPaymentMethod() == PaymentMethod.COD) {

            payment.setPaymentStatus(PaymentStatus.PENDING);

        } else {

            // Dummy online payment
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setPaymentDate(LocalDateTime.now());
        }

        order.setPaymentStatus(payment.getPaymentStatus());

        orderRepository.save(order);

        return toResponse(paymentRepository.save(payment));
    }

    // 2. Get payments by order
    @Override
    public List<PaymentResponse> getPaymentsByOrder(
            Long consumerId, Long orderId) {

        Order order = findOrder(orderId);

        validateOwner(order, consumerId);

        List<Payment> payments =
                paymentRepository.findByOrder_Id(orderId);

        return toResponseList(payments);
    }

    // 3. Get customer payment history
    @Override
    public List<PaymentResponse> getMyPayments(Long consumerId) {

        List<Payment> payments =
                paymentRepository.findByOrder_ConsumerId(consumerId);

        return toResponseList(payments);
    }

    // 4. Refund payment
    @Override
    public PaymentResponse refundPayment(Long paymentId) {

        Payment payment = findPayment(paymentId);

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only successful payments can be refunded");
        }

        payment.setPaymentStatus(PaymentStatus.REFUNDED);

        Order order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.REFUNDED);

        orderRepository.save(order);

        return toResponse(paymentRepository.save(payment));
    }

    // 5. Confirm COD payment
    @Override
    public PaymentResponse confirmCodPayment(Long paymentId) {

        Payment payment = findPayment(paymentId);

        if (payment.getPaymentMethod() != PaymentMethod.COD) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Not a COD payment");
        }

        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment is not pending");
        }

        Order order = payment.getOrder();

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order is not delivered");
        }

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());

        order.setPaymentStatus(PaymentStatus.SUCCESS);

        orderRepository.save(order);

        return toResponse(paymentRepository.save(payment));
    }

    // Find order by ID
    private Order findOrder(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
    }

    // Find payment by ID
    private Payment findPayment(Long paymentId) {

        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));
    }

    // Check customer ownership
    private void validateOwner(Order order, Long consumerId) {

        if (consumerId == null
                || !Objects.equals(order.getConsumerId(), consumerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
    }

    // Convert Payment entity to DTO
    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getOrder().getOrderNumber(),
                payment.getPaymentReference(),
                payment.getPaymentMethod(),
                payment.getAmount(),
                payment.getPaymentStatus(),
                payment.getPaymentDate(),
                payment.getCreatedAt()
        );
    }

    // Convert list of entities to list of DTOs
    private List<PaymentResponse> toResponseList(
            List<Payment> payments) {

        List<PaymentResponse> response = new ArrayList<>();

        for (Payment payment : payments) {
            response.add(toResponse(payment));
        }

        return response;
    }
}
