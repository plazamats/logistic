package com.logistiq.dashboard;

import com.logistiq.driver.DriverRepository;
import com.logistiq.expense.ExpenseRepository;
import com.logistiq.maintenance.MaintenanceRepository;
import com.logistiq.security.SecurityUtils;
import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Executive fleet and logistics metrics")
public class DashboardController {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final ShipmentRepository shipmentRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ExpenseRepository expenseRepository;

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        UUID orgId = SecurityUtils.currentOrgId();

        long totalVehicles = vehicleRepository.countByOrganisationIdAndArchivedFalse(orgId);
        long availableVehicles = vehicleRepository.countByOrganisationIdAndStatusAndArchivedFalse(orgId, Vehicle.Status.AVAILABLE);
        long inTransitVehicles = vehicleRepository.countByOrganisationIdAndStatusAndArchivedFalse(orgId, Vehicle.Status.IN_TRANSIT);
        long maintenanceVehicles = vehicleRepository.countByOrganisationIdAndStatusAndArchivedFalse(orgId, Vehicle.Status.MAINTENANCE);
        long activeDrivers = driverRepository.countByOrganisationIdAndEmploymentStatus(orgId, "ACTIVE");

        long totalShipments = shipmentRepository.countByOrganisationId(orgId);
        long pendingShipments = shipmentRepository.countByOrganisationIdAndStatus(orgId, Shipment.Status.PENDING);
        long completedDeliveries = shipmentRepository.countByOrganisationIdAndStatus(orgId, Shipment.Status.DELIVERED);
        long delayedDeliveries = shipmentRepository.countByOrganisationIdAndStatus(orgId, Shipment.Status.DELAYED);

        int maintenanceAlerts = maintenanceRepository
                .findByOrganisationIdAndNextServiceDateLessThanEqualAndStatusNot(orgId, LocalDate.now().plusDays(14), "COMPLETED")
                .size() + vehicleRepository.findExpiringDocuments(orgId, LocalDate.now().plusDays(30)).size();

        BigDecimal totalExpenses = expenseRepository.sumByOrganisation(orgId);
        BigDecimal maintenanceCost = maintenanceRepository.sumCostByOrganisation(orgId);
        BigDecimal totalOperationalCosts = totalExpenses.add(maintenanceCost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRevenue = shipmentRepository.sumDeliveredRevenue(orgId).setScale(2, RoundingMode.HALF_UP);

        return Map.ofEntries(
                Map.entry("currency", "ZAR"),
                Map.entry("totalVehicles", totalVehicles),
                Map.entry("availableVehicles", availableVehicles),
                Map.entry("vehiclesOnDelivery", inTransitVehicles),
                Map.entry("vehiclesInMaintenance", maintenanceVehicles),
                Map.entry("activeDrivers", activeDrivers),
                Map.entry("totalShipments", totalShipments),
                Map.entry("pendingShipments", pendingShipments),
                Map.entry("completedDeliveries", completedDeliveries),
                Map.entry("delayedDeliveries", delayedDeliveries),
                Map.entry("maintenanceAlerts", maintenanceAlerts),
                Map.entry("monthlyOperationalCosts", totalOperationalCosts),
                Map.entry("deliveredRevenue", totalRevenue)
        );
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        UUID orgId = SecurityUtils.currentOrgId();
        long total = shipmentRepository.countByOrganisationId(orgId);
        long delivered = shipmentRepository.countByOrganisationIdAndStatus(orgId, Shipment.Status.DELIVERED);
        long delayed = shipmentRepository.countByOrganisationIdAndStatus(orgId, Shipment.Status.DELAYED);

        double completionRate = total == 0 ? 0.0 : (delivered * 100.0) / total;
        double onTimeRate = delivered == 0 ? 0.0 : ((delivered - Math.min(delayed, delivered)) * 100.0) / delivered;

        BigDecimal fuelCost = expenseRepository.sumByOrganisationAndCategory(orgId, "FUEL");
        BigDecimal tollsCost = expenseRepository.sumByOrganisationAndCategory(orgId, "TOLLS");
        BigDecimal maintenanceCost = maintenanceRepository.sumCostByOrganisation(orgId);

        return Map.of(
                "deliveryCompletionRate", Math.round(completionRate * 10.0) / 10.0,
                "onTimeDeliveryRate", Math.round(onTimeRate * 10.0) / 10.0,
                "fuelExpenditure", fuelCost,
                "tollsExpenditure", tollsCost,
                "maintenanceExpenditure", maintenanceCost
        );
    }
}
