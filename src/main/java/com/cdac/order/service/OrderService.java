package com.cdac.order.service;

import com.cdac.order.dto.OrderDtos.*;
import com.cdac.order.entity.Order;
import com.cdac.order.entity.Order.DeliveryType;
import com.cdac.order.entity.Order.OrderStatus;
import com.cdac.order.entity.OrderItem;
import com.cdac.order.entity.RecurringOrder;
import com.cdac.order.repository.OrderRepository;
import com.cdac.order.service.OrderGateway.ProductDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderGateway gateway;
    private final BigDecimal homeDeliveryCharge;

    public OrderService(OrderRepository orderRepository,
                        OrderGateway gateway,
                        @Value("${marketplace.delivery-charge:0.00}") BigDecimal homeDeliveryCharge) {
        this.orderRepository = orderRepository;
        this.gateway = gateway;
        this.homeDeliveryCharge = homeDeliveryCharge;
    }

    // ------------------------------------------------------------------
    //  Place order (POST /orders)
    // ------------------------------------------------------------------

    public OrderResponse placeOrder(Long consumerId, PlaceOrderRequest request) {

        String address = resolveAddress(consumerId, request.deliveryType(), request.addressId());
        Order order = Order.create(consumerId, request.deliveryType(), request.paymentMethod(), address);

        for (ItemRequest item : request.items()) {
            // Current price + stock are checked and stock reserved by the product module.
            // If any item fails, the whole transaction rolls back (no partial reservation).
            ProductDetails p;
            try {
                p = gateway.reserveStock(item.productId(), item.quantity());
            } catch (IllegalStateException | IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
            }
            order.addItem(item.productId(), p.farmerId(), p.productName(), item.quantity(), p.unitPrice());
        }

        order.applyTotals(deliveryChargeFor(request.deliveryType()));
        return toResponse(orderRepository.save(order));
    }

    /** Used by the recurring-delivery job. Stock has already been reserved by the caller. */
    public Order createRecurringDelivery(RecurringOrder plan, ProductDetails product) {

        Order order = Order.create(plan.getConsumerId(), plan.getDeliveryType(),
                plan.getPaymentMethod(), plan.getAddressSnapshot());
        order.setRecurringOrderId(plan.getId());
        order.setScheduledFor(plan.getNextOrderDate());
        order.addItem(plan.getProductId(), product.farmerId(), product.productName(),
                plan.getQuantity(), product.unitPrice());
        order.applyTotals(deliveryChargeFor(plan.getDeliveryType()));
        return orderRepository.save(order);
    }

    /** Shared by one-time and recurring orders: HOME_DELIVERY needs a verified address. */
    public String resolveAddress(Long consumerId, DeliveryType type, Long addressId) {
        if (type == DeliveryType.FARM_PICKUP) {
            return "FARM_PICKUP";
        }
        if (addressId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "addressId is required for HOME_DELIVERY");
        }
        try {
            return gateway.getAddressSnapshot(consumerId, addressId);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    //  Consumer views
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long consumerId) {
        return orderRepository.findByConsumerIdOrderByCreatedAtDesc(consumerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId, Long consumerId) {
        return toResponse(findOwnedByConsumer(orderId, consumerId));
    }

    @Transactional(readOnly = true)
    public TrackingResponse getTracking(Long orderId, Long consumerId) {
        Order order = findOwnedByConsumer(orderId, consumerId);

        String message = switch (order.getOrderStatus()) {
            case PLACED -> "Your order has been placed successfully.";
            case CONFIRMED -> "The farmer has confirmed your order.";
            case PROCESSING -> "Your order is being prepared.";
            case READY_FOR_PICKUP -> "Your order is ready for pickup at the farm.";
            case SHIPPED -> "Your order has been shipped and is on the way.";
            case DELIVERED -> "Your order has been delivered.";
            case CANCELLED -> "Your order has been cancelled.";
        };

        return new TrackingResponse(order.getId(), order.getOrderNumber(), order.getOrderStatus(),
                order.getDeliveryType(), message, order.getCreatedAt(), order.getUpdatedAt());
    }

    // ------------------------------------------------------------------
    //  Farmer views (a farmer only ever sees their own items)
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<FarmerOrderResponse> getFarmerOrders(Long farmerId) {
        return orderRepository.findDistinctByItemsFarmerIdOrderByCreatedAtDesc(farmerId)
                .stream().map(o -> toFarmerResponse(o, farmerId)).toList();
    }

    @Transactional(readOnly = true)
    public FarmerOrderResponse getFarmerOrder(Long orderId, Long farmerId) {
        return toFarmerResponse(findForFarmer(orderId, farmerId), farmerId);
    }

    // ------------------------------------------------------------------
    //  Status update (PATCH /orders/{id}/status) - farmer fulfilment
    // ------------------------------------------------------------------

    public OrderResponse updateStatus(Long orderId, Long farmerId, OrderStatus newStatus) {

        Order order = findForFarmer(orderId, farmerId);

        if (newStatus == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use PUT /orders/{id}/cancel to cancel an order");
        }
        if (!isAllowedTransition(order, newStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Invalid order status change from " + order.getOrderStatus() + " to " + newStatus);
        }

        order.setOrderStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    private boolean isAllowedTransition(Order order, OrderStatus next) {
        return switch (order.getOrderStatus()) {
            case PLACED -> next == OrderStatus.CONFIRMED;
            case CONFIRMED -> next == OrderStatus.PROCESSING;
            // Home delivery ships; farm pickup becomes ready for pickup
            case PROCESSING -> order.getDeliveryType() == DeliveryType.HOME_DELIVERY
                    ? next == OrderStatus.SHIPPED
                    : next == OrderStatus.READY_FOR_PICKUP;
            case SHIPPED, READY_FOR_PICKUP -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    // ------------------------------------------------------------------
    //  Cancel (PUT /orders/{id}/cancel) - consumer owner OR a farmer on the order
    // ------------------------------------------------------------------

    public OrderResponse cancelOrder(Long orderId, Long consumerId, Long farmerId) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> notFound(orderId));

        boolean isOwner = consumerId != null && order.getConsumerId().equals(consumerId);
        boolean isFarmerOnOrder = farmerId != null && order.hasFarmer(farmerId);
        if (!isOwner && !isFarmerOnOrder) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot cancel this order");
        }

        if (order.getOrderStatus() != OrderStatus.PLACED && order.getOrderStatus() != OrderStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order cannot be cancelled once it is " + order.getOrderStatus());
        }

        // Give the reserved stock back
        for (OrderItem item : order.getItems()) {
            gateway.releaseStock(item.getProductId(), item.getQuantity());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    // ------------------------------------------------------------------
    //  helpers
    // ------------------------------------------------------------------

    private BigDecimal deliveryChargeFor(DeliveryType type) {
        return type == DeliveryType.HOME_DELIVERY ? homeDeliveryCharge : BigDecimal.ZERO;
    }

    private Order findOwnedByConsumer(Long orderId, Long consumerId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> notFound(orderId));
        if (!order.getConsumerId().equals(consumerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your order");
        }
        return order;
    }

    private Order findForFarmer(Long orderId, Long farmerId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> notFound(orderId));
        if (!order.hasFarmer(farmerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This order has none of your products");
        }
        return order;
    }

    private static ResponseStatusException notFound(Long orderId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID: " + orderId);
    }

    private ItemResponse toItemResponse(OrderItem i) {
        return new ItemResponse(i.getId(), i.getProductId(), i.getFarmerId(), i.getProductName(),
                i.getQuantity(), i.getPriceAtPurchase(), i.getSubtotal());
    }

    private OrderResponse toResponse(Order o) {
        return new OrderResponse(o.getId(), o.getOrderNumber(), o.getConsumerId(),
                o.getTotalAmount(), o.getDeliveryCharge(), o.getFinalAmount(),
                o.getOrderStatus(), o.getPaymentStatus(), o.getDeliveryType(), o.getPaymentMethod(),
                o.getDeliveryAddressSnapshot(), o.getRecurringOrderId(), o.getScheduledFor(),
                o.getCreatedAt(), o.getUpdatedAt(),
                o.getItems().stream().map(this::toItemResponse).toList());
    }

    private FarmerOrderResponse toFarmerResponse(Order o, Long farmerId) {
        List<ItemResponse> mine = o.getItems().stream()
                .filter(i -> i.getFarmerId().equals(farmerId))
                .map(this::toItemResponse).toList();
        BigDecimal subtotal = mine.stream().map(ItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new FarmerOrderResponse(o.getId(), o.getOrderNumber(), o.getOrderStatus(),
                o.getDeliveryType(), o.getDeliveryAddressSnapshot(), o.getScheduledFor(),
                o.getCreatedAt(), subtotal, mine);
    }
}
