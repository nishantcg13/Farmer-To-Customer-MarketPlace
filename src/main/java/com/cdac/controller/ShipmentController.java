
package com.cdac.controller;

import java.util.List;
import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.cdac.dto.shipment.ShipmentRequest;
import com.cdac.dto.shipment.ShipmentResponse;
import com.cdac.dto.shipment.ShipmentStatusRequest;
import com.cdac.service.ShipmentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    // Create shipment - Admin

    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(
            HttpServletRequest httpRequest,
            @Valid @RequestBody ShipmentRequest request) {

        validateAdmin(httpRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shipmentService.createShipment(request));
    }

    // Update shipment status - Admin

    @PutMapping("/{shipmentId}/status")
    public ResponseEntity<ShipmentResponse> updateShipmentStatus(
            HttpServletRequest httpRequest,
            @PathVariable Long shipmentId,
            @Valid @RequestBody ShipmentStatusRequest request) {

        validateAdmin(httpRequest);

        return ResponseEntity.ok(
                shipmentService.updateShipmentStatus(
                        shipmentId, request));
    }

    // Track shipment

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ShipmentResponse> trackShipment(
            Principal principal,
            @PathVariable String trackingNumber) {

        return ResponseEntity.ok(
                shipmentService.trackShipment(
                        getConsumerId(principal),
                        trackingNumber));
    }

    // Get shipments by order

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ShipmentResponse>> getShipmentsByOrder(
            Principal principal,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                shipmentService.getShipmentsByOrder(
                        getConsumerId(principal), orderId));
    }

    // Get customer's own shipments

    @GetMapping("/my")
    public ResponseEntity<List<ShipmentResponse>> getMyShipments(
            Principal principal) {

        return ResponseEntity.ok(
                shipmentService.getMyShipments(
                        getConsumerId(principal)));
    }

    // Get all shipments - Admin

    @GetMapping("/all")
    public ResponseEntity<List<ShipmentResponse>> getAllShipments(
            HttpServletRequest httpRequest) {

        validateAdmin(httpRequest);

        return ResponseEntity.ok(
                shipmentService.getAllShipments());
    }

    // Validate authenticated customer

    private Long getConsumerId(Principal principal) {

        if (principal == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        try {

            return Long.valueOf(principal.getName());

        } catch (NumberFormatException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unable to resolve authenticated user ID");
        }
    }

    // Validate admin access

    private void validateAdmin(HttpServletRequest request) {

        if (request.getUserPrincipal() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        if (!request.isUserInRole("ADMIN")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin access required");
        }
    }
}
