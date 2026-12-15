package com.cdac.order.dto;

import com.cdac.order.entity.Order.DeliveryType;
import com.cdac.order.entity.Order.OrderStatus;
import com.cdac.order.entity.Order.PaymentMethod;
import com.cdac.order.entity.Order.PaymentStatus;
import com.cdac.order.entity.RecurringOrder.Frequency;
import com.cdac.order.entity.RecurringOrder.RecurringStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Every request/response object of the order module, kept in one file.
 * Prices, farmer IDs and totals are never accepted from the client.
 */
public final class OrderDtos {

    private OrderDtos() {
    }

    // =====================  ORDER REQUESTS  =====================

    public record PlaceOrderRequest(
            Long addressId,                       // required for HOME_DELIVERY
            @NotNull(message = "Delivery type is required") DeliveryType deliveryType,
            PaymentMethod paymentMethod,          // defaults to COD
            @NotEmpty(message = "Order must contain at least one item")
            List<@Valid ItemRequest> items) {
    }

    public record ItemRequest(
            @NotNull(message = "Product ID is required") Long productId,
            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.01", message = "Quantity must be greater than zero") BigDecimal quantity) {
    }

    public record UpdateStatusRequest(
            @NotNull(message = "Order status is required") OrderStatus status) {
    }

    // =====================  ORDER RESPONSES  =====================

    public record OrderResponse(
            Long id, String orderNumber, Long consumerId,
            BigDecimal totalAmount, BigDecimal deliveryCharge, BigDecimal finalAmount,
            OrderStatus orderStatus, PaymentStatus paymentStatus,
            DeliveryType deliveryType, PaymentMethod paymentMethod,
            String deliveryAddressSnapshot, Long recurringOrderId, LocalDate scheduledFor,
            LocalDateTime createdAt, LocalDateTime updatedAt,
            List<ItemResponse> items) {
    }

    public record ItemResponse(
            Long id, Long productId, Long farmerId, String productName,
            BigDecimal quantity, BigDecimal priceAtPurchase, BigDecimal subtotal) {
    }

    /** What a farmer sees: only their own items, never other farmers' items or amounts. */
    public record FarmerOrderResponse(
            Long orderId, String orderNumber, OrderStatus orderStatus,
            DeliveryType deliveryType, String deliveryAddressSnapshot,
            LocalDate scheduledFor, LocalDateTime createdAt,
            BigDecimal farmerSubtotal, List<ItemResponse> items) {
    }

    public record TrackingResponse(
            Long orderId, String orderNumber, OrderStatus orderStatus, DeliveryType deliveryType,
            String message, LocalDateTime placedAt, LocalDateTime lastUpdatedAt) {
    }

    // =====================  RECURRING REQUESTS  =====================

    public record CreateRecurringRequest(
            @NotNull(message = "Product ID is required") Long productId,
            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.01", message = "Quantity must be greater than zero") BigDecimal quantity,
            @NotNull(message = "Frequency is required") Frequency frequency,
            @Min(value = 1, message = "Interval must be at least 1 day") Integer intervalDays, // EVERY_N_DAYS only
            @NotNull(message = "Start date is required") LocalDate startDate,
            LocalDate endDate,                    // optional
            @NotNull(message = "Delivery type is required") DeliveryType deliveryType,
            PaymentMethod paymentMethod,          // defaults to COD
            Long addressId) {                     // required for HOME_DELIVERY
    }

    /** PATCH body: send only the fields you want to change. */
    public record UpdateRecurringRequest(
            @DecimalMin(value = "0.01", message = "Quantity must be greater than zero") BigDecimal quantity,
            Frequency frequency,
            @Min(value = 1, message = "Interval must be at least 1 day") Integer intervalDays,
            LocalDate nextOrderDate,
            LocalDate endDate,
            DeliveryType deliveryType,
            PaymentMethod paymentMethod,
            Long addressId) {
    }

    // =====================  RECURRING RESPONSE  =====================

    public record RecurringOrderResponse(
            Long id, Long consumerId, Long productId, Long farmerId,
            BigDecimal quantity, Frequency frequency, Integer intervalDays,
            LocalDate startDate, LocalDate endDate, LocalDate nextOrderDate, LocalDate lastOrderDate,
            DeliveryType deliveryType, PaymentMethod paymentMethod, String addressSnapshot,
            RecurringStatus status, String lastFailureReason,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
    }
}
