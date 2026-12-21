package com.logistiq.analytics;

import com.logistiq.expense.Expense;
import com.logistiq.expense.ExpenseRepository;
import com.logistiq.security.SecurityUtils;
import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Operational reporting and CSV exports")
public class ReportsController {

    private final ShipmentRepository shipmentRepository;
    private final VehicleRepository vehicleRepository;
    private final ExpenseRepository expenseRepository;

    @GetMapping("/deliveries")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public List<Shipment> deliveriesReport() {
        return shipmentRepository.search(SecurityUtils.currentOrgId(), null, null, PageRequest.of(0, 500)).getContent();
    }

    @GetMapping("/fleet")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public List<Vehicle> fleetReport() {
        return vehicleRepository.search(SecurityUtils.currentOrgId(), null, null, PageRequest.of(0, 500)).getContent();
    }

    @GetMapping("/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER')")
    public List<Expense> expensesReport() {
        return expenseRepository.findByOrganisationIdOrderByExpenseDateDesc(SecurityUtils.currentOrgId(), PageRequest.of(0, 500)).getContent();
    }

    @GetMapping(value = "/deliveries/export", produces = "text/csv")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLEET_MANAGER','DISPATCHER')")
    public ResponseEntity<String> exportDeliveriesCsv() {
        UUID orgId = SecurityUtils.currentOrgId();
        List<Shipment> list = shipmentRepository.search(orgId, null, null, PageRequest.of(0, 1000)).getContent();
        StringBuilder csv = new StringBuilder("TrackingNumber,Sender,Recipient,Status,Priority,WeightKg,RevenueZAR,Pickup,Delivery\n");
        for (Shipment s : list) {
            csv.append(String.join(",",
                    esc(s.getTrackingNumber()),
                    esc(s.getSenderName()),
                    esc(s.getRecipientName()),
                    s.getStatus().name(),
                    esc(s.getPriority()),
                    String.valueOf(s.getWeightKg()),
                    String.valueOf(s.getQuotedRevenue()),
                    esc(s.getPickupAddress()),
                    esc(s.getDeliveryAddress())
            )).append("\n");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"logistiq-deliveries.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    private String esc(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
