package com.logistiq.tracking;

import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.shipment.ShipmentStatusHistory;
import com.logistiq.shipment.ShipmentStatusHistoryRepository;
import com.logistiq.exception.AppException;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final VehicleLocationRepository locationRepository;
    private final VehicleRepository vehicleRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository historyRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${logistiq.tracking.simulation-enabled:true}")
    private boolean simulationEnabled;

    // Pretoria -> Johannesburg -> Bloemfontein -> Cape Town corridor waypoints (South Africa N1)
    private static final double[][] N1_CORRIDOR = {
            {-25.7479, 28.2293}, // Pretoria CBD
            {-25.8603, 28.1894}, // Centurion
            {-26.0022, 28.1288}, // Midrand
            {-26.2041, 28.0473}, // Johannesburg
            {-26.6731, 27.9261}, // Vereeniging
            {-27.6606, 27.2349}, // Kroonstad
            {-29.0852, 26.1596}, // Bloemfontein
            {-33.9249, 18.4241}  // Cape Town
    };

    private final Map<UUID, AtomicInteger> simIndices = new ConcurrentHashMap<>();

    public record PublicTrackingResponse(
            String trackingNumber,
            String status,
            String pickupAddress,
            String deliveryAddress,
            Instant expectedDeliveryAt,
            List<ShipmentStatusHistory> history,
            VehicleLocation latestLocation
    ) {}

    public PublicTrackingResponse trackByNumber(String trackingNumber) {
        Shipment s = shipmentRepository.findByTrackingNumberIgnoreCase(trackingNumber.trim())
                .orElseThrow(() -> AppException.notFound("Shipment", trackingNumber));
        VehicleLocation loc = s.getAssignedVehicleId() != null
                ? locationRepository.findFirstByVehicleIdOrderByRecordedAtDesc(s.getAssignedVehicleId()).orElse(null)
                : null;
        return new PublicTrackingResponse(
                s.getTrackingNumber(),
                s.getStatus().name(),
                s.getPickupAddress(),
                s.getDeliveryAddress(),
                s.getExpectedDeliveryAt(),
                historyRepository.findByShipmentIdOrderByChangedAtDesc(s.getId()),
                loc
        );
    }

    public VehicleLocation latestVehicleLocation(UUID vehicleId) {
        return locationRepository.findFirstByVehicleIdOrderByRecordedAtDesc(vehicleId)
                .orElseThrow(() -> AppException.notFound("Location for vehicle", vehicleId));
    }

    @Scheduled(fixedDelayString = "${logistiq.tracking.simulation-interval-ms:5000}")
    public void simulateInTransitPositions() {
        if (!simulationEnabled) {
            return;
        }
        List<Vehicle> activeVehicles = vehicleRepository.findAll().stream()
                .filter(v -> !v.isArchived() && v.getStatus() == Vehicle.Status.IN_TRANSIT)
                .toList();

        for (Vehicle v : activeVehicles) {
            int idx = simIndices.computeIfAbsent(v.getId(), k -> new AtomicInteger(0))
                    .getAndUpdate(i -> (i + 1) % N1_CORRIDOR.length);
            double[] coord = N1_CORRIDOR[idx];

            VehicleLocation loc = locationRepository.save(VehicleLocation.builder()
                    .vehicleId(v.getId())
                    .latitude(coord[0])
                    .longitude(coord[1])
                    .speedKmh(BigDecimal.valueOf(82 + (idx % 18)))
                    .headingDeg(BigDecimal.valueOf(215))
                    .simulated(true)
                    .recordedAt(Instant.now())
                    .build());

            messagingTemplate.convertAndSend("/topic/tracking/" + v.getOrganisationId(), Map.of(
                    "vehicleId", v.getId().toString(),
                    "registrationNumber", v.getRegistrationNumber(),
                    "latitude", loc.getLatitude(),
                    "longitude", loc.getLongitude(),
                    "speedKmh", loc.getSpeedKmh(),
                    "simulated", true,
                    "recordedAt", loc.getRecordedAt().toString()
            ));
        }
    }
}
