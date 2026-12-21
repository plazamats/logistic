package com.logistiq.shipment;

import com.logistiq.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments", description = "Shipment lifecycle, assignment and status history")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @GetMapping
    public PageResponse<Shipment> list(
            @RequestParam(required = false) Shipment.Status status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return shipmentService.list(status, search, PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    @GetMapping("/{id}")
    public Shipment getById(@PathVariable UUID id) {
        return shipmentService.getById(id);
    }

    @GetMapping("/{id}/history")
    public List<ShipmentStatusHistory> history(@PathVariable UUID id) {
        return shipmentService.history(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','DISPATCHER')")
    public ResponseEntity<Shipment> create(@Valid @RequestBody ShipmentService.CreateShipmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shipmentService.create(req));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','DISPATCHER')")
    public Shipment assign(@PathVariable UUID id, @Valid @RequestBody ShipmentService.AssignShipmentRequest req) {
        return shipmentService.assign(id, req);
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER','DRIVER')")
    public Shipment updateStatus(@PathVariable UUID id, @Valid @RequestBody ShipmentService.StatusUpdateRequest req) {
        return shipmentService.updateStatus(id, req);
    }
}
