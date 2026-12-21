package com.logistiq.dispatch;

import com.logistiq.audit.AuditService;
import com.logistiq.driver.Driver;
import com.logistiq.driver.DriverRepository;
import com.logistiq.exception.AppException;
import com.logistiq.security.AuthenticatedUser;
import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.shipment.ShipmentStatusHistoryRepository;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DispatchServiceTest {

    @Mock DispatchAssignmentRepository dispatchRepository;
    @Mock ShipmentRepository shipmentRepository;
    @Mock ShipmentStatusHistoryRepository historyRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock DriverRepository driverRepository;
    @Mock AuditService auditService;

    @InjectMocks DispatchService dispatchService;

    private final UUID orgId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        var user = new AuthenticatedUser(userId, orgId, "dispatch@logistiq.co.za", "hash", "DISPATCHER", true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsVehicleInMaintenance() {
        UUID shipmentId = UUID.randomUUID();
        UUID vehicleId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(
                Shipment.builder().id(shipmentId).organisationId(orgId).trackingNumber("LGQ-1").build()));
        when(vehicleRepository.findByIdForUpdate(vehicleId, orgId)).thenReturn(Optional.of(
                Vehicle.builder().id(vehicleId).organisationId(orgId).registrationNumber("GP-1").status(Vehicle.Status.MAINTENANCE).build()));

        var req = new DispatchService.AssignRequest(shipmentId, driverId, vehicleId,
                Instant.now(), Instant.now().plusSeconds(3600), null);

        AppException ex = assertThrows(AppException.class, () -> dispatchService.assign(req));
        assertEquals(409, ex.getStatus().value());
        verify(dispatchRepository, never()).save(any());
    }

    @Test
    void rejectsExpiredDriverLicence() {
        UUID shipmentId = UUID.randomUUID();
        UUID vehicleId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(
                Shipment.builder().id(shipmentId).organisationId(orgId).trackingNumber("LGQ-2").build()));
        when(vehicleRepository.findByIdForUpdate(vehicleId, orgId)).thenReturn(Optional.of(
                Vehicle.builder().id(vehicleId).organisationId(orgId).registrationNumber("GP-2").status(Vehicle.Status.AVAILABLE).build()));
        when(driverRepository.findByIdForUpdate(driverId, orgId)).thenReturn(Optional.of(
                Driver.builder().id(driverId).organisationId(orgId).fullName("Test Driver")
                        .employmentStatus("ACTIVE").availabilityStatus("AVAILABLE")
                        .licenceExpiryDate(LocalDate.now().minusDays(1)).build()));

        var req = new DispatchService.AssignRequest(shipmentId, driverId, vehicleId,
                Instant.now(), Instant.now().plusSeconds(3600), null);

        AppException ex = assertThrows(AppException.class, () -> dispatchService.assign(req));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    void rejectsOverlappingDriverAssignment() {
        UUID shipmentId = UUID.randomUUID();
        UUID vehicleId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();
        Instant start = Instant.now();
        Instant end = start.plusSeconds(7200);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(
                Shipment.builder().id(shipmentId).organisationId(orgId).trackingNumber("LGQ-3").build()));
        when(vehicleRepository.findByIdForUpdate(vehicleId, orgId)).thenReturn(Optional.of(
                Vehicle.builder().id(vehicleId).organisationId(orgId).registrationNumber("GP-3").status(Vehicle.Status.AVAILABLE).build()));
        when(driverRepository.findByIdForUpdate(driverId, orgId)).thenReturn(Optional.of(
                Driver.builder().id(driverId).organisationId(orgId).fullName("Busy Driver")
                        .employmentStatus("ACTIVE").availabilityStatus("AVAILABLE")
                        .licenceExpiryDate(LocalDate.now().plusYears(1)).build()));
        when(dispatchRepository.hasDriverConflict(driverId, start, end)).thenReturn(true);

        var req = new DispatchService.AssignRequest(shipmentId, driverId, vehicleId, start, end, null);

        AppException ex = assertThrows(AppException.class, () -> dispatchService.assign(req));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    void deniesCrossOrganisationAccess() {
        UUID otherOrgId = UUID.randomUUID();
        UUID shipmentId = UUID.randomUUID();

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(
                Shipment.builder().id(shipmentId).organisationId(otherOrgId).trackingNumber("LGQ-OTHER").build()));

        var req = new DispatchService.AssignRequest(shipmentId, UUID.randomUUID(), UUID.randomUUID(),
                Instant.now(), Instant.now().plusSeconds(3600), null);

        AppException ex = assertThrows(AppException.class, () -> dispatchService.assign(req));
        assertEquals(403, ex.getStatus().value());
    }
}
