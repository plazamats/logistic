package com.logistiq.dispatch;

import com.logistiq.audit.AuditService;
import com.logistiq.driver.Driver;
import com.logistiq.driver.DriverRepository;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.shipment.ShipmentStatusHistory;
import com.logistiq.shipment.ShipmentStatusHistoryRepository;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DispatchService {

    private final DispatchAssignmentRepository dispatchRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository historyRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final AuditService auditService;

    public record AssignRequest(
            UUID shipmentId,
            UUID driverId,
            UUID vehicleId,
            Instant scheduledStart,
            Instant scheduledEnd,
            String notes
    ) {}

    public List<DispatchAssignment> listActive() {
        return dispatchRepository.findByOrganisationIdAndStatusOrderByScheduledStartAsc(SecurityUtils.currentOrgId(), "ACTIVE");
    }

    @Transactional
    public DispatchAssignment assign(AssignRequest req) {
        UUID orgId = SecurityUtils.currentOrgId();
        UUID userId = SecurityUtils.currentUserId();

        if (req.scheduledStart() == null || req.scheduledEnd() == null || !req.scheduledEnd().isAfter(req.scheduledStart())) {
            throw AppException.badRequest("Scheduled end must be after scheduled start.");
        }

        Shipment shipment = shipmentRepository.findById(req.shipmentId())
                .orElseThrow(() -> AppException.notFound("Shipment", req.shipmentId()));
        SecurityUtils.verifyOrganisationAccess(shipment.getOrganisationId());

        // Pessimistic write locks prevent concurrent double-booking
        Vehicle vehicle = vehicleRepository.findByIdForUpdate(req.vehicleId(), orgId)
                .orElseThrow(() -> AppException.notFound("Vehicle", req.vehicleId()));
        if (!vehicle.isAssignable()) {
            throw AppException.conflict("Vehicle " + vehicle.getRegistrationNumber() + " is not available (status: " + vehicle.getStatus() + ").");
        }

        Driver driver = driverRepository.findByIdForUpdate(req.driverId(), orgId)
                .orElseThrow(() -> AppException.notFound("Driver", req.driverId()));
        if (!driver.isEligibleForDispatch()) {
            throw AppException.conflict("Driver " + driver.getFullName() + " is unavailable, inactive, or has an expired licence.");
        }

        if (dispatchRepository.hasDriverConflict(driver.getId(), req.scheduledStart(), req.scheduledEnd())) {
            throw AppException.conflict("Driver " + driver.getFullName() + " already has an overlapping dispatch in that time window.");
        }
        if (dispatchRepository.hasVehicleConflict(vehicle.getId(), req.scheduledStart(), req.scheduledEnd())) {
            throw AppException.conflict("Vehicle " + vehicle.getRegistrationNumber() + " already has an overlapping dispatch in that time window.");
        }

        DispatchAssignment assignment = dispatchRepository.save(DispatchAssignment.builder()
                .organisationId(orgId)
                .shipmentId(shipment.getId())
                .driverId(driver.getId())
                .vehicleId(vehicle.getId())
                .dispatchedBy(userId)
                .scheduledStart(req.scheduledStart())
                .scheduledEnd(req.scheduledEnd())
                .status("ACTIVE")
                .notes(req.notes())
                .build());

        vehicle.setStatus(Vehicle.Status.ASSIGNED);
        vehicleRepository.save(vehicle);

        driver.setAvailabilityStatus("ON_DUTY");
        driver.setAssignedVehicleId(vehicle.getId());
        driverRepository.save(driver);

        shipment.setAssignedDriverId(driver.getId());
        shipment.setAssignedVehicleId(vehicle.getId());
        shipment.setStatus(Shipment.Status.ASSIGNED);
        shipmentRepository.save(shipment);

        historyRepository.save(ShipmentStatusHistory.builder()
                .shipmentId(shipment.getId())
                .status(Shipment.Status.ASSIGNED)
                .note("Assigned driver " + driver.getFullName() + " & vehicle " + vehicle.getRegistrationNumber())
                .changedBy(userId)
                .build());

        auditService.log(orgId, userId, "DISPATCH_ASSIGNED", "DISPATCH", assignment.getId().toString(),
                "Shipment " + shipment.getTrackingNumber() + " -> " + vehicle.getRegistrationNumber());

        return assignment;
    }
}
