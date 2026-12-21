package com.logistiq.driver;

import com.logistiq.audit.AuditService;
import com.logistiq.common.PageResponse;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverRepository driverRepository;
    private final AuditService auditService;

    public record DriverRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank String licenceNumber,
            @NotBlank String licenceCategory,
            @NotNull LocalDate licenceExpiryDate,
            String employmentStatus,
            String availabilityStatus,
            String emergencyContact,
            UUID assignedVehicleId
    ) {}

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public PageResponse<Driver> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(driverRepository.search(SecurityUtils.currentOrgId(), q, PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public Driver getById(@PathVariable UUID id) {
        Driver d = driverRepository.findById(id).orElseThrow(() -> AppException.notFound("Driver", id));
        SecurityUtils.verifyOrganisationAccess(d.getOrganisationId());
        return d;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public ResponseEntity<Driver> create(@Valid @RequestBody DriverRequest req) {
        UUID orgId = SecurityUtils.currentOrgId();
        Driver d = driverRepository.save(Driver.builder()
                .organisationId(orgId)
                .fullName(req.fullName().trim())
                .email(req.email().trim().toLowerCase())
                .phone(req.phone().trim())
                .licenceNumber(req.licenceNumber().trim().toUpperCase())
                .licenceCategory(req.licenceCategory().trim().toUpperCase())
                .licenceExpiryDate(req.licenceExpiryDate())
                .employmentStatus(req.employmentStatus() != null ? req.employmentStatus() : "ACTIVE")
                .availabilityStatus(req.availabilityStatus() != null ? req.availabilityStatus() : "AVAILABLE")
                .emergencyContact(req.emergencyContact())
                .assignedVehicleId(req.assignedVehicleId())
                .build());
        auditService.log(orgId, SecurityUtils.currentUserId(), "DRIVER_CREATED", "DRIVER", d.getId().toString(), d.getFullName());
        return ResponseEntity.status(HttpStatus.CREATED).body(d);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public Driver update(@PathVariable UUID id, @Valid @RequestBody DriverRequest req) {
        Driver d = driverRepository.findById(id).orElseThrow(() -> AppException.notFound("Driver", id));
        SecurityUtils.verifyOrganisationAccess(d.getOrganisationId());
        d.setFullName(req.fullName().trim());
        d.setEmail(req.email().trim().toLowerCase());
        d.setPhone(req.phone().trim());
        d.setLicenceNumber(req.licenceNumber().trim().toUpperCase());
        d.setLicenceCategory(req.licenceCategory().trim().toUpperCase());
        d.setLicenceExpiryDate(req.licenceExpiryDate());
        if (req.employmentStatus() != null) d.setEmploymentStatus(req.employmentStatus());
        if (req.availabilityStatus() != null) d.setAvailabilityStatus(req.availabilityStatus());
        d.setEmergencyContact(req.emergencyContact());
        d.setAssignedVehicleId(req.assignedVehicleId());
        Driver saved = driverRepository.save(d);
        auditService.log(d.getOrganisationId(), SecurityUtils.currentUserId(), "DRIVER_UPDATED", "DRIVER", d.getId().toString(), d.getFullName());
        return saved;
    }
}
