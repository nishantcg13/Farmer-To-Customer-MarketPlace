package com.cdac.serviceImpl;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.cdac.common.enums.ShipmentStatus;
import com.cdac.dto.shipment.ShipmentRequest;
import com.cdac.dto.shipment.ShipmentResponse;
import com.cdac.dto.shipment.ShipmentStatusRequest;
import com.cdac.entity.Shipment;
import com.cdac.order.entity.Order;
import com.cdac.order.entity.Order.OrderStatus;
import com.cdac.order.entity.Order.DeliveryType;
import com.cdac.order.entity.Order.PaymentMethod;
import com.cdac.order.entity.Order.PaymentStatus;
import com.cdac.order.repository.OrderRepository;
import com.cdac.repository.ShipmentRepository;
import com.cdac.service.ShipmentService;
@Service
@Transactional
public class ShipmentServiceImpl implements ShipmentService {
    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    // Constructor injection
    public ShipmentServiceImpl(
            ShipmentRepository shipmentRepository,
            OrderRepository orderRepository) {
        this.shipmentRepository = shipmentRepository;
        this.orderRepository = orderRepository;
    }
    // 1. Create shipment
    @Override
    public ShipmentResponse createShipment(ShipmentRequest request) {
        Order order = findOrder(request.orderId());
        if (order.getOrderStatus() != OrderStatus.CONFIRMED
                && order.getOrderStatus() != OrderStatus.PROCESSING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order is not ready for shipment");
        }
        if (order.getDeliveryType() == DeliveryType.FARM_PICKUP) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Farm pickup does not require shipment");
        }
        if (order.getPaymentMethod() != PaymentMethod.COD
                && order.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Complete payment before shipment");
        }
        if (!shipmentRepository.findByOrder_Id(order.getId()).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipment already exists");
        }
        Shipment shipment = new Shipment();
        shipment.setOrder(order);
        shipment.setTrackingNumber("TRK-" + UUID.randomUUID());
        shipment.setDeliveryPartner(request.deliveryPartner());
        shipment.setShipmentStatus(ShipmentStatus.PENDING);
        return toResponse(shipmentRepository.save(shipment));
    }
    // 2. Update shipment status
    @Override
    public ShipmentResponse updateShipmentStatus(
            Long shipmentId, ShipmentStatusRequest request) {
        Shipment shipment = findShipment(shipmentId);
        Order order = shipment.getOrder();
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order is cancelled");
        }
        ShipmentStatus currentStatus = shipment.getShipmentStatus();
        ShipmentStatus newStatus = request.shipmentStatus();
        if (currentStatus == newStatus) {
            return toResponse(shipment);
        }
        if (currentStatus == ShipmentStatus.DELIVERED
                || currentStatus == ShipmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Shipment is already closed");
        }
        // Prevent shipment status from moving backwards
        if (newStatus == ShipmentStatus.PENDING
                || (currentStatus == ShipmentStatus.OUT_FOR_DELIVERY
                && newStatus == ShipmentStatus.SHIPPED)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid shipment status");
        }
        // Shipment must be dispatched before delivery
        if (newStatus == ShipmentStatus.DELIVERED
                && shipment.getShippedAt() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Shipment must be dispatched first");
        }
        if (newStatus == ShipmentStatus.SHIPPED
                || newStatus == ShipmentStatus.OUT_FOR_DELIVERY) {
            if (shipment.getShippedAt() == null) {
                shipment.setShippedAt(LocalDateTime.now());
            }
            order.setOrderStatus(OrderStatus.SHIPPED);
        } else if (newStatus == ShipmentStatus.DELIVERED) {
            shipment.setDeliveredAt(LocalDateTime.now());
            order.setOrderStatus(OrderStatus.DELIVERED);
        }
        shipment.setShipmentStatus(newStatus);
        orderRepository.save(order);
        return toResponse(shipmentRepository.save(shipment));
    }
    // 3. Track shipment
    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse trackShipment(
            Long consumerId, String trackingNumber) {
        Shipment shipment = shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shipment not found"));
        validateOwner(shipment.getOrder(), consumerId);
        return toResponse(shipment);
    }
    // 4. Get shipments by order
    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByOrder(
            Long consumerId, Long orderId) {
        Order order = findOrder(orderId);
        validateOwner(order, consumerId);
        List<Shipment> shipments =
                shipmentRepository.findByOrder_Id(orderId);
        return toResponseList(shipments);
    }
    // 5. Get customer shipment history
    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getMyShipments(Long consumerId) {
        List<Shipment> shipments =
                shipmentRepository.findByOrder_ConsumerId(consumerId);
        return toResponseList(shipments);
    }
    // 6. Get all shipments - Admin
    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAllShipments() {
        return toResponseList(shipmentRepository.findAll());
    }
    // Find order by ID
    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
    }
    // Find shipment by ID
    private Shipment findShipment(Long shipmentId) {
        return shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shipment not found"));
    }
    // Check customer ownership
    private void validateOwner(Order order, Long consumerId) {
        if (consumerId == null
                || !Objects.equals(order.getConsumerId(), consumerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
    }
    // Convert entity to response DTO
    private ShipmentResponse toResponse(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getOrder().getId(),
                shipment.getOrder().getOrderNumber(),
                shipment.getTrackingNumber(),
                shipment.getDeliveryPartner(),
                shipment.getShipmentStatus(),
                shipment.getShippedAt(),
                shipment.getDeliveredAt(),
                shipment.getCreatedAt()
        );
    }
    // Convert list of entities to list of DTOs
    private List<ShipmentResponse> toResponseList(
            List<Shipment> shipments) {
        List<ShipmentResponse> response = new ArrayList<>();
        for (Shipment shipment : shipments) {
            response.add(toResponse(shipment));
        }
        return response;
    }
}
