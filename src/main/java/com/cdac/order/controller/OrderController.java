package com.cdac.order.controller;

import com.cdac.order.dto.OrderDtos.*;
import com.cdac.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Order APIs (blueprint section 5-D).
 *
 * TEMPORARY IDENTITY: until Nishant's JWT module is merged, the caller is identified by
 *   X-User-Id    = consumer's user id
 *   X-Farmer-Id  = farmer's profile id
 * After integration, replace these two headers with the authenticated principal
 * (e.g. @AuthenticationPrincipal). Nothing else in this module needs to change.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@RequestHeader("X-User-Id") Long userId,
                                    @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(userId, request);
    }

    @GetMapping("/my-orders")
    public List<OrderResponse> myOrders(@RequestHeader("X-User-Id") Long userId) {
        return orderService.getMyOrders(userId);
    }

    @GetMapping("/farmer")
    public List<FarmerOrderResponse> farmerOrders(@RequestHeader("X-Farmer-Id") Long farmerId) {
        return orderService.getFarmerOrders(farmerId);
    }

    @GetMapping("/farmer/{id}")
    public FarmerOrderResponse farmerOrder(@PathVariable Long id,
                                           @RequestHeader("X-Farmer-Id") Long farmerId) {
        return orderService.getFarmerOrder(id, farmerId);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id,
                                  @RequestHeader("X-User-Id") Long userId) {
        return orderService.getOrder(id, userId);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @RequestHeader("X-Farmer-Id") Long farmerId,
                                      @Valid @RequestBody UpdateStatusRequest request) {
        return orderService.updateStatus(id, farmerId, request.status());
    }

    // Send X-User-Id (the consumer who placed it) OR X-Farmer-Id (a farmer on the order)
    @PutMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id,
                                @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                @RequestHeader(value = "X-Farmer-Id", required = false) Long farmerId) {
        return orderService.cancelOrder(id, userId, farmerId);
    }

    @GetMapping("/{id}/tracking")
    public TrackingResponse tracking(@PathVariable Long id,
                                     @RequestHeader("X-User-Id") Long userId) {
        return orderService.getTracking(id, userId);
    }
}
