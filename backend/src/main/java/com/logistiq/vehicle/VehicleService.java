package com.logistiq.vehicle;

import com.logistiq.audit.AuditService;
import com.logistiq.common.PageResponse;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import com.logistiq.vehicle.VehicleDtos.VehicleRequest;
import com.logistiq.vehicle.VehicleDtos.VehicleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final AuditService auditService;

    public PageResponse<VehicleResponse> list(Vehicle.Status status, String search, Pageable pageable) {
        UUID orgId = SecurityUtils.currentOrgId();
        String query = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(vehicleRepository.search(orgId, status, query, pageable).map(VehicleResponse::from));
    }

    public VehicleResponse getById(UUID id) {
        Vehicle v = findAndVerify(id);
        return VehicleResponse.from(v);
    }

    @Transactional
    public VehicleResponse create(VehicleRequest req) {
        UUID orgId = SecurityUtils.currentOrgId();
        if (vehicleRepository.existsByOrganisationIdAndRegistrationNumberIgnoreCase(orgId, req.registrationNumber().trim())) {
            throw AppException.conflict("Vehicle registration already exists in this organisation.");
        }
        Vehicle v = vehicleRepository.save(Vehicle.builder()
                .organisationId(orgId)
                .registrationNumber(req.registrationNumber().trim().toUpperCase())
                .make(req.make().trim())
                .model(req.model().trim())
                .year(req.year())
                .vehicleType(req.vehicleType().trim())
                .vin(req.vin().trim().toUpperCase())
                .capacityKg(req.capacityKg())
                .fuelType(req.fuelType().trim())
                .currentMileageKm(req.currentMileageKm())
                .insuranceExpiry(req.insuranceExpiry())
                .licenceExpiry(req.licenceExpiry())
                .status(req.status() != null ? req.status() : Vehicle.Status.AVAILABLE)
                .notes(req.notes())
                .build());

        auditService.log(orgId, SecurityUtils.currentUserId(), "VEHICLE_CREATED", "VEHICLE",
                v.getId().toString(), "Registered " + v.getRegistrationNumber());
        return VehicleResponse.from(v);
    }

    @Transactional
    public VehicleResponse update(UUID id, VehicleRequest req) {
        Vehicle v = findAndVerify(id);
        v.setRegistrationNumber(req.registrationNumber().trim().toUpperCase());
        v.setMake(req.make().trim());
        v.setModel(req.model().trim());
        v.setYear(req.year());
        v.setVehicleType(req.vehicleType().trim());
        v.setVin(req.vin().trim().toUpperCase());
        v.setCapacityKg(req.capacityKg());
        v.setFuelType(req.fuelType().trim());
        v.setCurrentMileageKm(req.currentMileageKm());
        v.setInsuranceExpiry(req.insuranceExpiry());
        v.setLicenceExpiry(req.licenceExpiry());
        if (req.status() != null) {
            v.setStatus(req.status());
        }
        v.setNotes(req.notes());
        Vehicle saved = vehicleRepository.save(v);
        auditService.log(v.getOrganisationId(), SecurityUtils.currentUserId(), "VEHICLE_UPDATED", "VEHICLE",
                v.getId().toString(), "Updated " + v.getRegistrationNumber());
        return VehicleResponse.from(saved);
    }

    @Transactional
    public void archive(UUID id) {
        Vehicle v = findAndVerify(id);
        if (v.getStatus() == Vehicle.Status.IN_TRANSIT || v.getStatus() == Vehicle.Status.ASSIGNED) {
            throw AppException.conflict("Cannot archive a vehicle that is currently assigned or in transit.");
        }
        v.setArchived(true);
        v.setStatus(Vehicle.Status.OUT_OF_SERVICE);
        vehicleRepository.save(v);
        auditService.log(v.getOrganisationId(), SecurityUtils.currentUserId(), "VEHICLE_ARCHIVED", "VEHICLE",
                v.getId().toString(), "Archived " + v.getRegistrationNumber());
    }

    private Vehicle findAndVerify(UUID id) {
        Vehicle v = vehicleRepository.findById(id).orElseThrow(() -> AppException.notFound("Vehicle", id));
        SecurityUtils.verifyOrganisationAccess(v.getOrganisationId());
        if (v.isArchived()) {
            throw AppException.notFound("Vehicle", id);
        }
        return v;
    }
}
