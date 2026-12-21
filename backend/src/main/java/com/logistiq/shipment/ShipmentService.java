package com.logistiq.shipment;

import com.logistiq.audit.AuditService;
import com.logistiq.common.PageResponse;
import com.logistiq.config.RabbitMqConfig;
import com.logistiq.dispatch.DispatchService;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository historyRepository;
    private final VehicleRepository vehicleRepository;
    private final DispatchService dispatchService;
    private final RabbitTemplate rabbitTemplate;
    private final AuditService auditService;

    public record CreateShipmentRequest(
            String senderName, String senderPhone, String senderEmail,
            String recipientName, String recipientPhone, String recipientEmail,
            String pickupAddress, Double pickupLat, Double pickupLng,
            String deliveryAddress, Double deliveryLat, Double deliveryLng,
            String description, BigDecimal weightKg, String dimensionsCm,
            String priority, Instant expectedPickupAt, Instant expectedDeliveryAt,
            BigDecimal quotedRevenue
    ) {}

    public record StatusUpdateRequest(Shipment.Status status, String note) {}

    public record AssignShipmentRequest(UUID driverId, UUID vehicleId, Instant scheduledStart, Instant scheduledEnd, String notes) {}

    public PageResponse<Shipment> list(Shipment.Status status, String search, Pageable pageable) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(shipmentRepository.search(SecurityUtils.currentOrgId(), status, q, pageable));
    }

    public Shipment getById(UUID id) {
        Shipment s = shipmentRepository.findById(id).orElseThrow(() -> AppException.notFound("Shipment", id));
        SecurityUtils.verifyOrganisationAccess(s.getOrganisationId());
        return s;
    }

    public List<ShipmentStatusHistory> history(UUID id) {
        getById(id);
        return historyRepository.findByShipmentIdOrderByChangedAtDesc(id);
    }

    @Transactional
    public Shipment create(CreateShipmentRequest req) {
        UUID orgId = SecurityUtils.currentOrgId();
        UUID userId = SecurityUtils.currentUserId();
        String tracking = generateTrackingNumber();

        Shipment s = shipmentRepository.save(Shipment.builder()
                .organisationId(orgId)
                .trackingNumber(tracking)
                .senderName(req.senderName())
                .senderPhone(req.senderPhone())
                .senderEmail(req.senderEmail())
                .recipientName(req.recipientName())
                .recipientPhone(req.recipientPhone())
                .recipientEmail(req.recipientEmail())
                .pickupAddress(req.pickupAddress())
                .pickupLat(req.pickupLat())
                .pickupLng(req.pickupLng())
                .deliveryAddress(req.deliveryAddress())
                .deliveryLat(req.deliveryLat())
                .deliveryLng(req.deliveryLng())
                .description(req.description())
                .weightKg(req.weightKg() != null ? req.weightKg() : BigDecimal.ZERO)
                .dimensionsCm(req.dimensionsCm())
                .priority(req.priority() != null ? req.priority() : "NORMAL")
                .status(Shipment.Status.PENDING)
                .expectedPickupAt(req.expectedPickupAt())
                .expectedDeliveryAt(req.expectedDeliveryAt())
                .quotedRevenue(req.quotedRevenue() != null ? req.quotedRevenue() : BigDecimal.ZERO)
                .createdBy(userId)
                .build());

        historyRepository.save(ShipmentStatusHistory.builder()
                .shipmentId(s.getId())
                .status(Shipment.Status.PENDING)
                .note("Shipment created")
                .changedBy(userId)
                .build());

        auditService.log(orgId, userId, "SHIPMENT_CREATED", "SHIPMENT", s.getId().toString(), s.getTrackingNumber());
        publishEvent("shipment.created", s);
        return s;
    }

    @Transactional
    public Shipment assign(UUID id, AssignShipmentRequest req) {
        dispatchService.assign(new DispatchService.AssignRequest(
                id, req.driverId(), req.vehicleId(),
                req.scheduledStart() != null ? req.scheduledStart() : Instant.now(),
                req.scheduledEnd() != null ? req.scheduledEnd() : Instant.now().plusSeconds(14400),
                req.notes()
        ));
        return getById(id);
    }

    @Transactional
    public Shipment updateStatus(UUID id, StatusUpdateRequest req) {
        Shipment s = getById(id);
        UUID userId = SecurityUtils.currentUserId();
        s.setStatus(req.status());
        if (req.status() == Shipment.Status.PICKED_UP && s.getActualPickupAt() == null) {
            s.setActualPickupAt(Instant.now());
        }
        if (req.status() == Shipment.Status.DELIVERED) {
            s.setActualDeliveryAt(Instant.now());
            if (s.getAssignedVehicleId() != null) {
                vehicleRepository.findById(s.getAssignedVehicleId()).ifPresent(v -> {
                    v.setStatus(Vehicle.Status.AVAILABLE);
                    vehicleRepository.save(v);
                });
            }
        }
        if (req.status() == Shipment.Status.IN_TRANSIT && s.getAssignedVehicleId() != null) {
            vehicleRepository.findById(s.getAssignedVehicleId()).ifPresent(v -> {
                v.setStatus(Vehicle.Status.IN_TRANSIT);
                vehicleRepository.save(v);
            });
        }

        Shipment saved = shipmentRepository.save(s);
        historyRepository.save(ShipmentStatusHistory.builder()
                .shipmentId(saved.getId())
                .status(req.status())
                .note(req.note())
                .changedBy(userId)
                .build());

        auditService.log(s.getOrganisationId(), userId, "SHIPMENT_STATUS_UPDATED", "SHIPMENT",
                s.getId().toString(), "Status -> " + req.status());
        publishEvent("shipment.status." + req.status().name().toLowerCase(), saved);
        return saved;
    }

    private void publishEvent(String routingKey, Shipment shipment) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, routingKey, Map.of(
                    "shipmentId", shipment.getId().toString(),
                    "trackingNumber", shipment.getTrackingNumber(),
                    "status", shipment.getStatus().name(),
                    "organisationId", shipment.getOrganisationId().toString(),
                    "timestamp", Instant.now().toString()
            ));
        } catch (Exception ex) {
            log.debug("RabbitMQ publish skipped ({}): {}", routingKey, ex.getMessage());
        }
    }

    private String generateTrackingNumber() {
        int rand = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "LGQ-" + Year.now().getValue() + "-" + rand;
    }
}
