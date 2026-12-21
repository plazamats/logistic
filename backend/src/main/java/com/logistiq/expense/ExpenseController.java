package com.logistiq.expense;

import com.logistiq.common.PageResponse;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseRepository repository;

    public record ExpenseRequest(
            UUID vehicleId,
            UUID driverId,
            @NotBlank String category,
            @NotBlank String description,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotNull LocalDate expenseDate
    ) {}

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public PageResponse<Expense> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return PageResponse.from(repository.findByOrganisationIdOrderByExpenseDateDesc(SecurityUtils.currentOrgId(), PageRequest.of(page, size)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public ResponseEntity<Expense> create(@Valid @RequestBody ExpenseRequest req) {
        Expense e = repository.save(Expense.builder()
                .organisationId(SecurityUtils.currentOrgId())
                .vehicleId(req.vehicleId())
                .driverId(req.driverId())
                .category(req.category().toUpperCase())
                .description(req.description())
                .amount(req.amount())
                .currency("ZAR")
                .expenseDate(req.expenseDate())
                .status("PENDING")
                .createdBy(SecurityUtils.currentUserId())
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(e);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public Expense approve(@PathVariable UUID id) {
        Expense e = repository.findById(id).orElseThrow(() -> AppException.notFound("Expense", id));
        SecurityUtils.verifyOrganisationAccess(e.getOrganisationId());
        e.setStatus("APPROVED");
        e.setApprovedBy(SecurityUtils.currentUserId());
        e.setApprovedAt(Instant.now());
        return repository.save(e);
    }
}
