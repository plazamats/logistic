package com.logistiq.maintenance;

import com.logistiq.common.PageResponse;
import com.logistiq.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceRepository repository;

    public record MaintenanceRequest(
            @NotNull UUID vehicleId,
            @NotBlank String maintenanceType,
            @NotBlank String description,
            String serviceProvider,
            @NotNull LocalDate serviceDate,
            LocalDate nextServiceDate,
            BigDecimal mileageAtService,
            BigDecimal cost,
            String status,
            String notes
    ) {}

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public PageResponse<MaintenanceRecord> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return PageResponse.from(repository.findByOrganisationIdOrderByServiceDateDesc(SecurityUtils.currentOrgId(), PageRequest.of(page, size)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public ResponseEntity<MaintenanceRecord> create(@Valid @RequestBody MaintenanceRequest req) {
        MaintenanceRecord rec = repository.save(MaintenanceRecord.builder()
                .organisationId(SecurityUtils.currentOrgId())
                .vehicleId(req.vehicleId())
                .maintenanceType(req.maintenanceType())
                .description(req.description())
                .serviceProvider(req.serviceProvider())
                .serviceDate(req.serviceDate())
                .nextServiceDate(req.nextServiceDate())
                .mileageAtService(req.mileageAtService())
                .cost(req.cost() != null ? req.cost() : BigDecimal.ZERO)
                .status(req.status() != null ? req.status() : "SCHEDULED")
                .notes(req.notes())
                .createdBy(SecurityUtils.currentUserId())
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(rec);
    }
}
