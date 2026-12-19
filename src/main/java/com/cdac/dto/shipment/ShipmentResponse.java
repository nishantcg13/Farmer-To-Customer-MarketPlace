package com.cdac.dto.shipment;

import java.time.LocalDateTime;

import com.cdac.common.enums.ShipmentStatus;

public record ShipmentResponse(

    Long id,
    Long orderId,
    String orderNumber,
    String trackingNumber,
    String deliveryPartner,
    ShipmentStatus shipmentStatus,
    LocalDateTime shippedAt,
    LocalDateTime deliveredAt,
    LocalDateTime createdAt

) {
}