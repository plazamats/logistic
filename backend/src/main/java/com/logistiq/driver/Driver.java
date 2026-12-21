package com.logistiq.driver;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "drivers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(name = "licence_number", nullable = false, length = 60)
    private String licenceNumber;

    @Column(name = "licence_category", nullable = false, length = 20)
    private String licenceCategory;

    @Column(name = "licence_expiry_date", nullable = false)
    private LocalDate licenceExpiryDate;

    @Column(name = "employment_status", nullable = false, length = 30)
    @Builder.Default
    private String employmentStatus = "ACTIVE";

    @Column(name = "availability_status", nullable = false, length = 30)
    @Builder.Default
    private String availabilityStatus = "AVAILABLE";

    @Column(name = "emergency_contact", length = 150)
    private String emergencyContact;

    @Column(name = "assigned_vehicle_id")
    private UUID assignedVehicleId;

    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal rating = new BigDecimal("5.00");

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    public boolean isEligibleForDispatch() {
        return "ACTIVE".equalsIgnoreCase(employmentStatus)
                && "AVAILABLE".equalsIgnoreCase(availabilityStatus)
                && licenceExpiryDate != null
                && !licenceExpiryDate.isBefore(LocalDate.now());
    }
}
