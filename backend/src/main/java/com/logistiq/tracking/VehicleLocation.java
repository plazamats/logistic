package com.logistiq.tracking;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vehicle_locations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VehicleLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;

    @Column(name = "driver_id")
    private UUID driverId;

    @Column(name = "shipment_id")
    private UUID shipmentId;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "speed_kmh", precision = 6, scale = 2)
    @Builder.Default
    private BigDecimal speedKmh = BigDecimal.ZERO;

    @Column(name = "heading_deg", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal headingDeg = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private boolean simulated = false;

    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private Instant recordedAt = Instant.now();
}
