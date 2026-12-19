
package com.cdac.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cdac.entity.Shipment;
import com.cdac.common.enums.ShipmentStatus;

public interface ShipmentRepository
        extends JpaRepository<Shipment, Long> {

    List<Shipment> findByOrder_Id(Long orderId);

    Optional<Shipment> findByTrackingNumber(
            String trackingNumber);

    List<Shipment> findByShipmentStatus(
            ShipmentStatus shipmentStatus);

    List<Shipment> findByOrder_ConsumerId(
            Long consumerId);
}
