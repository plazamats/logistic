package com.logistiq.dispatch;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DispatchAssignmentRepository extends JpaRepository<DispatchAssignment, UUID> {

    List<DispatchAssignment> findByOrganisationIdAndStatusOrderByScheduledStartAsc(UUID organisationId, String status);

    @Query("""
        SELECT COUNT(d) > 0 FROM DispatchAssignment d
        WHERE d.driverId = :driverId
          AND d.status = 'ACTIVE'
          AND d.scheduledStart < :end
          AND d.scheduledEnd > :start
        """)
    boolean hasDriverConflict(
            @Param("driverId") UUID driverId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    @Query("""
        SELECT COUNT(d) > 0 FROM DispatchAssignment d
        WHERE d.vehicleId = :vehicleId
          AND d.status = 'ACTIVE'
          AND d.scheduledStart < :end
          AND d.scheduledEnd > :start
        """)
    boolean hasVehicleConflict(
            @Param("vehicleId") UUID vehicleId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );
}
