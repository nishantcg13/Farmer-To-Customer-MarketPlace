package com.cdac.order.entity;

import com.cdac.order.entity.Order.DeliveryType;
import com.cdac.order.entity.Order.PaymentMethod;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A daily/weekly/every-N-days subscription (blueprint entity #14).
 * It is a schedule, not a purchase: each due date creates a separate normal Order.
 * One product per plan (milk and bread every day = two plans).
 */
@Entity
@Table(
    name = "recurring_orders",
    indexes = {
        @Index(name = "idx_recurring_status_date", columnList = "status, next_order_date"),
        @Index(name = "idx_recurring_consumer", columnList = "consumer_id"),
        @Index(name = "idx_recurring_farmer", columnList = "farmer_id")
    }
)
public class RecurringOrder {

    public enum Frequency { DAILY, WEEKLY, EVERY_N_DAYS }

    public enum RecurringStatus { ACTIVE, PAUSED, CANCELLED, COMPLETED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO(integration): change to @ManyToOne User (Nishant)
    @Column(name = "consumer_id", nullable = false)
    private Long consumerId;

    // TODO(integration): change to @ManyToOne Product (Ritesh)
    @Column(name = "product_id", nullable = false)
    private Long productId;

    // Copied from the product when the plan is created, so a farmer can see
    // upcoming demand without calling the product module for every plan
    @Column(name = "farmer_id", nullable = false)
    private Long farmerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Frequency frequency;

    // Only used when frequency = EVERY_N_DAYS (2 = every second day)
    @Column(name = "interval_days")
    private Integer intervalDays;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "next_order_date", nullable = false)
    private LocalDate nextOrderDate;

    @Column(name = "last_order_date")
    private LocalDate lastOrderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", nullable = false)
    private DeliveryType deliveryType;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod = PaymentMethod.COD;

    @Column(name = "address_snapshot", nullable = false, columnDefinition = "TEXT")
    private String addressSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecurringStatus status = RecurringStatus.ACTIVE;

    // Set when a delivery could not be created (e.g. out of stock), so it is never silent
    @Column(name = "last_failure_reason")
    private String lastFailureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ---------- behaviour ----------

    /** Number of days between two deliveries. */
    public int stepDays() {
        return switch (frequency) {
            case DAILY -> 1;
            case WEEKLY -> 7;
            case EVERY_N_DAYS -> intervalDays;
        };
    }

    /** Moves to the next delivery date; completes the plan when it passes endDate. */
    public void advanceSchedule() {
        nextOrderDate = nextOrderDate.plusDays(stepDays());
        if (endDate != null && nextOrderDate.isAfter(endDate)) {
            status = RecurringStatus.COMPLETED;
        }
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ---------- getters / setters ----------

    public Long getId() { return id; }
    public Long getConsumerId() { return consumerId; }
    public void setConsumerId(Long consumerId) { this.consumerId = consumerId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public Frequency getFrequency() { return frequency; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }
    public Integer getIntervalDays() { return intervalDays; }
    public void setIntervalDays(Integer intervalDays) { this.intervalDays = intervalDays; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalDate getNextOrderDate() { return nextOrderDate; }
    public void setNextOrderDate(LocalDate nextOrderDate) { this.nextOrderDate = nextOrderDate; }
    public LocalDate getLastOrderDate() { return lastOrderDate; }
    public void setLastOrderDate(LocalDate lastOrderDate) { this.lastOrderDate = lastOrderDate; }
    public DeliveryType getDeliveryType() { return deliveryType; }
    public void setDeliveryType(DeliveryType deliveryType) { this.deliveryType = deliveryType; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getAddressSnapshot() { return addressSnapshot; }
    public void setAddressSnapshot(String addressSnapshot) { this.addressSnapshot = addressSnapshot; }
    public RecurringStatus getStatus() { return status; }
    public void setStatus(RecurringStatus status) { this.status = status; }
    public String getLastFailureReason() { return lastFailureReason; }
    public void setLastFailureReason(String lastFailureReason) { this.lastFailureReason = lastFailureReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
