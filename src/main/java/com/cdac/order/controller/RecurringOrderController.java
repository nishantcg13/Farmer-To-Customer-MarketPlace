package com.cdac.order.controller;

import com.cdac.order.dto.OrderDtos.CreateRecurringRequest;
import com.cdac.order.dto.OrderDtos.RecurringOrderResponse;
import com.cdac.order.dto.OrderDtos.UpdateRecurringRequest;
import com.cdac.order.service.RecurringOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Recurring delivery APIs (blueprint section 5-D).
 * Uses the same temporary X-User-Id / X-Farmer-Id headers as OrderController.
 */
@RestController
@RequestMapping("/recurring-orders")
public class RecurringOrderController {

    private final RecurringOrderService service;

    public RecurringOrderController(RecurringOrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecurringOrderResponse create(@RequestHeader("X-User-Id") Long userId,
                                         @Valid @RequestBody CreateRecurringRequest request) {
        return service.create(userId, request);
    }

    @GetMapping("/my")
    public List<RecurringOrderResponse> my(@RequestHeader("X-User-Id") Long userId) {
        return service.getMine(userId);
    }

    @GetMapping("/farmer/upcoming")
    public List<RecurringOrderResponse> farmerUpcoming(
            @RequestHeader("X-Farmer-Id") Long farmerId,
            @RequestParam(defaultValue = "7") int days) {
        return service.getUpcomingForFarmer(farmerId, days);
    }

    @GetMapping("/{id}")
    public RecurringOrderResponse getOne(@PathVariable Long id,
                                         @RequestHeader("X-User-Id") Long userId) {
        return service.getOne(id, userId);
    }

    @PatchMapping("/{id}")
    public RecurringOrderResponse update(@PathVariable Long id,
                                         @RequestHeader("X-User-Id") Long userId,
                                         @Valid @RequestBody UpdateRecurringRequest request) {
        return service.update(id, userId, request);
    }

    @PatchMapping("/{id}/pause")
    public RecurringOrderResponse pause(@PathVariable Long id,
                                        @RequestHeader("X-User-Id") Long userId) {
        return service.pause(id, userId);
    }

    @PatchMapping("/{id}/resume")
    public RecurringOrderResponse resume(@PathVariable Long id,
                                         @RequestHeader("X-User-Id") Long userId) {
        return service.resume(id, userId);
    }

    @PostMapping("/{id}/skip-next")
    public RecurringOrderResponse skipNext(@PathVariable Long id,
                                           @RequestHeader("X-User-Id") Long userId) {
        return service.skipNext(id, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id,
                       @RequestHeader("X-User-Id") Long userId) {
        service.cancel(id, userId);
    }
}
