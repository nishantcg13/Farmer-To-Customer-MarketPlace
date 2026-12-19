package com.cdac.dto.shipment;

import com.cdac.common.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

public record ShipmentStatusRequest(

    @NotNull(message = "Shipment status is required")
    ShipmentStatus shipmentStatus

) {
}