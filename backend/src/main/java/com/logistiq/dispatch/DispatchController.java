package com.logistiq.dispatch;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dispatch")
@RequiredArgsConstructor
@Tag(name = "Dispatch", description = "Conflict-free vehicle and driver allocation")
public class DispatchController {

    private final DispatchService dispatchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public List<DispatchAssignment> listAll() {
        return dispatchService.listActive();
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public List<DispatchAssignment> active() {
        return dispatchService.listActive();
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','DISPATCHER')")
    public ResponseEntity<DispatchAssignment> assign(@Valid @RequestBody DispatchService.AssignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dispatchService.assign(request));
    }
}
