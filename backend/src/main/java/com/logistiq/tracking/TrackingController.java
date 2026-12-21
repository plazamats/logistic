package com.logistiq.tracking;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Public shipment tracking and vehicle telemetry")
public class TrackingController {

    private final TrackingService trackingService;

    @GetMapping("/api/v1/tracking/{trackingNumber}")
    public TrackingService.PublicTrackingResponse track(@PathVariable String trackingNumber) {
        return trackingService.trackByNumber(trackingNumber);
    }

    @GetMapping("/api/v1/vehicles/{id}/location")
    public VehicleLocation vehicleLocation(@PathVariable UUID id) {
        return trackingService.latestVehicleLocation(id);
    }
}
