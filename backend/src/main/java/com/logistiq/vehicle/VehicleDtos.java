package com.logistiq.vehicle;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class VehicleDtos {

    private VehicleDtos() {}

    public record VehicleRequest(
            @NotBlank @Size(max = 40) String registrationNumber,
            @NotBlank @Size(max = 60) String make,
            @NotBlank @Size(max = 60) String model,
            @NotNull @Min(1990) @Max(2030) Integer year,
            @NotBlank @Size(max = 40) String vehicleType,
            @NotBlank @Size(max = 40) String vin,
            @NotNull @DecimalMin("0.1") BigDecimal capacityKg,
            @NotBlank @Size(max = 30) String fuelType,
            @NotNull @DecimalMin("0.0") BigDecimal currentMileageKm,
            LocalDate insuranceExpiry,
            LocalDate licenceExpiry,
            Vehicle.Status status,
            String notes
    ) {}

    public record VehicleResponse(
            UUID id,
            UUID organisationId,
            String registrationNumber,
            String make,
            String model,
            Integer year,
            String vehicleType,
            String vin,
            BigDecimal capacityKg,
            String fuelType,
            BigDecimal currentMileageKm,
            LocalDate insuranceExpiry,
            LocalDate licenceExpiry,
            Vehicle.Status status,
            String notes,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static VehicleResponse from(Vehicle v) {
            return new VehicleResponse(
                    v.getId(), v.getOrganisationId(), v.getRegistrationNumber(),
                    v.getMake(), v.getModel(), v.getYear(), v.getVehicleType(),
                    v.getVin(), v.getCapacityKg(), v.getFuelType(), v.getCurrentMileageKm(),
                    v.getInsuranceExpiry(), v.getLicenceExpiry(), v.getStatus(),
                    v.getNotes(), v.getCreatedAt(), v.getUpdatedAt()
            );
        }
    }
}
