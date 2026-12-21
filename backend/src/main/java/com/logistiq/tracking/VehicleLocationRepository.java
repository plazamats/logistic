package com.logistiq.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, UUID> {
    Optional<VehicleLocation> findFirstByVehicleIdOrderByRecordedAtDesc(UUID vehicleId);
}
