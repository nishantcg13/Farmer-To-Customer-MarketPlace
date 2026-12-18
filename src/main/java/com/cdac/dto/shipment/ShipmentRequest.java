package com.cdac.dto.shipment;

import jakarta.validation.constraints.*;

public record ShipmentRequest(

    @NotNull(message = "Order ID is required")
    @Positive
    Long orderId,

    @NotBlank(message = "Delivery partner is required")
    @Size(max = 100)
    String deliveryPartner

) {
}