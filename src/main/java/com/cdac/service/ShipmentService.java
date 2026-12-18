package com.cdac.service;

import java.util.List;

import com.cdac.dto.shipment.ShipmentRequest;
import com.cdac.dto.shipment.ShipmentResponse;
import com.cdac.dto.shipment.ShipmentStatusRequest;

public interface ShipmentService {

    ShipmentResponse createShipment(ShipmentRequest request);

    ShipmentResponse updateShipmentStatus(
            Long shipmentId, ShipmentStatusRequest request);

    ShipmentResponse trackShipment(
            Long consumerId, String trackingNumber);

    List<ShipmentResponse> getShipmentsByOrder(
            Long consumerId, Long orderId);

    List<ShipmentResponse> getMyShipments(Long consumerId);

    List<ShipmentResponse> getAllShipments();
}