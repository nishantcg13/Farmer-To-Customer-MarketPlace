package com.cdac.order.service;

import com.cdac.order.dto.OrderDtos.CreateRecurringRequest;
import com.cdac.order.dto.OrderDtos.RecurringOrderResponse;
import com.cdac.order.dto.OrderDtos.UpdateRecurringRequest;
import com.cdac.order.entity.Order.DeliveryType;
import com.cdac.order.entity.Order.PaymentMethod;
import com.cdac.order.entity.RecurringOrder;
import com.cdac.order.entity.RecurringOrder.Frequency;
import com.cdac.order.entity.RecurringOrder.RecurringStatus;
import com.cdac.order.repository.OrderRepository;
import com.cdac.order.repository.RecurringOrderRepository;
import com.cdac.order.service.OrderGateway.ProductDetails;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class RecurringOrderService {

    private final RecurringOrderRepository recurringRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final OrderGateway gateway;

    public RecurringOrderService(RecurringOrderRepository recurringRepository,
                                 OrderRepository orderRepository,
                                 OrderService orderService,
                                 OrderGateway gateway) {
        this.recurringRepository = recurringRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.gateway = gateway;
    }

    // ------------------------------------------------------------------
    //  Customer operations
    // ------------------------------------------------------------------

    public RecurringOrderResponse create(Long consumerId, CreateRecurringRequest r) {

        if (r.startDate().isBefore(LocalDate.now())) {
            throw bad("Start date cannot be in the past");
        }
        if (r.endDate() != null && r.endDate().isBefore(r.startDate())) {
            throw bad("End date cannot be before the start date");
        }
        checkInterval(r.frequency(), r.intervalDays());

        // Product must be active and belong to an approved farmer
        ProductDetails product;
        try {
            product = gateway.getProduct(r.productId());
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }

        RecurringOrder plan = new RecurringOrder();
        plan.setConsumerId(consumerId);
        plan.setProductId(r.productId());
        plan.setFarmerId(product.farmerId());
        plan.setQuantity(r.quantity());
        plan.setFrequency(r.frequency());
        plan.setIntervalDays(r.frequency() == Frequency.EVERY_N_DAYS ? r.intervalDays() : null);
        plan.setStartDate(r.startDate());
        plan.setEndDate(r.endDate());
        plan.setNextOrderDate(r.startDate());
        plan.setDeliveryType(r.deliveryType());
        plan.setPaymentMethod(r.paymentMethod() == null ? PaymentMethod.COD : r.paymentMethod());
        plan.setAddressSnapshot(orderService.resolveAddress(consumerId, r.deliveryType(), r.addressId()));
        plan.setStatus(RecurringStatus.ACTIVE);

        return toResponse(recurringRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<RecurringOrderResponse> getMine(Long consumerId) {
        return recurringRepository.findByConsumerIdOrderByCreatedAtDesc(consumerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecurringOrderResponse getOne(Long id, Long consumerId) {
        return toResponse(findOwned(id, consumerId));
    }

    public RecurringOrderResponse update(Long id, Long consumerId, UpdateRecurringRequest r) {

        RecurringOrder plan = findOwned(id, consumerId);

        if (plan.getStatus() == RecurringStatus.CANCELLED || plan.getStatus() == RecurringStatus.COMPLETED) {
            throw conflict("A " + plan.getStatus() + " plan cannot be updated");
        }

        if (r.quantity() != null) {
            plan.setQuantity(r.quantity());
        }
        if (r.frequency() != null) {
            plan.setFrequency(r.frequency());
        }
        if (r.intervalDays() != null) {
            plan.setIntervalDays(r.intervalDays());
        }
        checkInterval(plan.getFrequency(), plan.getIntervalDays());
        if (plan.getFrequency() != Frequency.EVERY_N_DAYS) {
            plan.setIntervalDays(null);
        }

        if (r.nextOrderDate() != null) {
            if (r.nextOrderDate().isBefore(LocalDate.now())) {
                throw bad("Next delivery date cannot be in the past");
            }
            plan.setNextOrderDate(r.nextOrderDate());
        }
        if (r.endDate() != null) {
            plan.setEndDate(r.endDate());
        }
        if (plan.getEndDate() != null && plan.getEndDate().isBefore(plan.getNextOrderDate())) {
            throw bad("End date cannot be before the next delivery date");
        }

        if (r.deliveryType() != null) {
            plan.setDeliveryType(r.deliveryType());
        }
        if (r.paymentMethod() != null) {
            plan.setPaymentMethod(r.paymentMethod());
        }
        if (r.addressId() != null || r.deliveryType() != null) {
            plan.setAddressSnapshot(
                    orderService.resolveAddress(consumerId, plan.getDeliveryType(), r.addressId()));
        }

        return toResponse(recurringRepository.save(plan));
    }

    public RecurringOrderResponse pause(Long id, Long consumerId) {
        RecurringOrder plan = findOwned(id, consumerId);
        if (plan.getStatus() != RecurringStatus.ACTIVE) {
            throw conflict("Only ACTIVE plans can be paused");
        }
        plan.setStatus(RecurringStatus.PAUSED);
        return toResponse(recurringRepository.save(plan));
    }

    public RecurringOrderResponse resume(Long id, Long consumerId) {
        RecurringOrder plan = findOwned(id, consumerId);
        if (plan.getStatus() != RecurringStatus.PAUSED) {
            throw conflict("Only PAUSED plans can be resumed");
        }
        plan.setStatus(RecurringStatus.ACTIVE);

        // Deliveries missed while paused are not back-filled: jump to the next date from today
        while (plan.getStatus() == RecurringStatus.ACTIVE && plan.getNextOrderDate().isBefore(LocalDate.now())) {
            plan.advanceSchedule();
        }
        return toResponse(recurringRepository.save(plan));
    }

    public RecurringOrderResponse skipNext(Long id, Long consumerId) {
        RecurringOrder plan = findOwned(id, consumerId);
        if (plan.getStatus() != RecurringStatus.ACTIVE) {
            throw conflict("Only ACTIVE plans can skip a delivery");
        }
        plan.advanceSchedule();
        return toResponse(recurringRepository.save(plan));
    }

    public void cancel(Long id, Long consumerId) {
        RecurringOrder plan = findOwned(id, consumerId);
        if (plan.getStatus() == RecurringStatus.COMPLETED) {
            throw conflict("A COMPLETED plan cannot be cancelled");
        }
        plan.setStatus(RecurringStatus.CANCELLED);
        recurringRepository.save(plan);
    }

    // ------------------------------------------------------------------
    //  Farmer view: upcoming recurring demand for this farmer's products
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<RecurringOrderResponse> getUpcomingForFarmer(Long farmerId, int days) {
        return recurringRepository
                .findByFarmerIdAndStatusAndNextOrderDateLessThanEqualOrderByNextOrderDate(
                        farmerId, RecurringStatus.ACTIVE, LocalDate.now().plusDays(days))
                .stream().map(this::toResponse).toList();
    }

    // ------------------------------------------------------------------
    //  Scheduler operations (called by RecurringOrderScheduler, one plan per transaction)
    // ------------------------------------------------------------------

    /** Ids of ACTIVE plans whose delivery date has arrived. */
    @Transactional(readOnly = true)
    public List<Long> findDuePlanIds() {
        return recurringRepository
                .findByStatusAndNextOrderDateLessThanEqual(RecurringStatus.ACTIVE, LocalDate.now())
                .stream().map(RecurringOrder::getId).toList();
    }

    /**
     * Creates the normal Order for ONE due plan, reserves stock and moves to the next date.
     * If stock/product validation fails the exception propagates, so the whole transaction
     * (including any partial stock reservation) rolls back - see recordMissedDelivery.
     */
    public void generateDueOrder(Long planId) {

        RecurringOrder plan = recurringRepository.findById(planId).orElse(null);
        if (plan == null || plan.getStatus() != RecurringStatus.ACTIVE
                || plan.getNextOrderDate().isAfter(LocalDate.now())) {
            return;
        }

        // Retry-safe: never create two orders for the same plan and date
        if (!orderRepository.existsByRecurringOrderIdAndScheduledFor(planId, plan.getNextOrderDate())) {
            ProductDetails product = gateway.reserveStock(plan.getProductId(), plan.getQuantity());
            orderService.createRecurringDelivery(plan, product);
            plan.setLastOrderDate(plan.getNextOrderDate());
            plan.setLastFailureReason(null);
        }

        plan.advanceSchedule();
        recurringRepository.save(plan);
    }

    /** Records WHY a delivery was not created (e.g. out of stock) and moves past that date. */
    public void recordMissedDelivery(Long planId, String reason) {
        recurringRepository.findById(planId).ifPresent(plan -> {
            plan.setLastFailureReason(plan.getNextOrderDate() + ": " + reason);
            plan.advanceSchedule();
            recurringRepository.save(plan);
        });
    }

    // ------------------------------------------------------------------
    //  helpers
    // ------------------------------------------------------------------

    private void checkInterval(Frequency frequency, Integer intervalDays) {
        if (frequency == Frequency.EVERY_N_DAYS && (intervalDays == null || intervalDays < 1)) {
            throw bad("intervalDays (1 or more) is required for EVERY_N_DAYS");
        }
    }

    private RecurringOrder findOwned(Long id, Long consumerId) {
        RecurringOrder plan = recurringRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Recurring plan not found with ID: " + id));
        if (!plan.getConsumerId().equals(consumerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your recurring plan");
        }
        return plan;
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private RecurringOrderResponse toResponse(RecurringOrder p) {
        return new RecurringOrderResponse(p.getId(), p.getConsumerId(), p.getProductId(), p.getFarmerId(),
                p.getQuantity(), p.getFrequency(), p.getIntervalDays(),
                p.getStartDate(), p.getEndDate(), p.getNextOrderDate(), p.getLastOrderDate(),
                p.getDeliveryType(), p.getPaymentMethod(), p.getAddressSnapshot(),
                p.getStatus(), p.getLastFailureReason(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
