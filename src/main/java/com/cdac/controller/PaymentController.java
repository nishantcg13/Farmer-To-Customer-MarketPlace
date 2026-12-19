package com.cdac.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.cdac.dto.payment.PaymentRequest;
import com.cdac.dto.payment.PaymentResponse;
import com.cdac.service.PaymentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // 1. Process payment
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            Principal principal,
            @Valid @RequestBody PaymentRequest request) {

        Long consumerId = getConsumerId(principal);

        return ResponseEntity.ok(
                paymentService.processPayment(consumerId, request));
    }

    // 2. Get payments by order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByOrder(
            Principal principal,
            @PathVariable Long orderId) {

        Long consumerId = getConsumerId(principal);

        return ResponseEntity.ok(
                paymentService.getPaymentsByOrder(consumerId, orderId));
    }

    // 3. Get customer payment history
    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            Principal principal) {

        Long consumerId = getConsumerId(principal);

        return ResponseEntity.ok(
                paymentService.getMyPayments(consumerId));
    }

    // 4. Refund payment - Admin
    @PutMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            HttpServletRequest request,
            @PathVariable Long paymentId) {

        validateAdmin(request);

        return ResponseEntity.ok(
                paymentService.refundPayment(paymentId));
    }

    // 5. Confirm COD payment - Admin
    @PutMapping("/{paymentId}/confirm-cod")
    public ResponseEntity<PaymentResponse> confirmCodPayment(
            HttpServletRequest request,
            @PathVariable Long paymentId) {

        validateAdmin(request);

        return ResponseEntity.ok(
                paymentService.confirmCodPayment(paymentId));
    }

    // Get logged-in customer ID
    private Long getConsumerId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }

        try {
            return Long.valueOf(principal.getName());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid user ID");
        }
    }

    // Check admin role
    private void validateAdmin(HttpServletRequest request) {

        if (request.getUserPrincipal() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }

        if (!request.isUserInRole("ADMIN")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }
    }
}