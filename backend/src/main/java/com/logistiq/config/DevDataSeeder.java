package com.logistiq.config;

import com.logistiq.driver.Driver;
import com.logistiq.driver.DriverRepository;
import com.logistiq.expense.Expense;
import com.logistiq.expense.ExpenseRepository;
import com.logistiq.maintenance.MaintenanceRecord;
import com.logistiq.maintenance.MaintenanceRepository;
import com.logistiq.notification.Notification;
import com.logistiq.notification.NotificationRepository;
import com.logistiq.organisation.Organisation;
import com.logistiq.organisation.OrganisationRepository;
import com.logistiq.shipment.Shipment;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.shipment.ShipmentStatusHistory;
import com.logistiq.shipment.ShipmentStatusHistoryRepository;
import com.logistiq.user.Role;
import com.logistiq.user.RoleRepository;
import com.logistiq.user.User;
import com.logistiq.user.UserRepository;
import com.logistiq.vehicle.Vehicle;
import com.logistiq.vehicle.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

    private final OrganisationRepository organisationRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository historyRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ExpenseRepository expenseRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (organisationRepository.count() > 0) {
            return;
        }
        log.info("Seeding LOGISTIQ development environment with South African sample data (ZAR)...");

        Organisation org = organisationRepository.save(Organisation.builder()
                .name("Highveld Freight & Logistics (Pty) Ltd")
                .registrationNo("2018/442190/07")
                .taxNumber("4910283741")
                .email("ops@highveldfreight.co.za")
                .phone("+27 12 555 0140")
                .address("142 Pretorius Street, Pretoria Central")
                .city("Pretoria")
                .province("Gauteng")
                .country("South Africa")
                .currency("ZAR")
                .active(true)
                .build());

        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        Role fleetRole = roleRepository.findByName("FLEET_MANAGER").orElseThrow();
        Role dispatchRole = roleRepository.findByName("DISPATCHER").orElseThrow();

        User admin = userRepository.save(User.builder()
                .organisation(org).role(adminRole)
                .firstName("Thabo").lastName("Mokoena")
                .email("admin@logistiq.co.za")
                .passwordHash(passwordEncoder.encode("LogistiqDev!2026"))
                .phone("+27 82 555 0101").active(true).build());

        userRepository.save(User.builder()
                .organisation(org).role(fleetRole)
                .firstName("Annelize").lastName("van der Merwe")
                .email("fleet@logistiq.co.za")
                .passwordHash(passwordEncoder.encode("LogistiqDev!2026"))
                .phone("+27 83 555 0102").active(true).build());

        userRepository.save(User.builder()
                .organisation(org).role(dispatchRole)
                .firstName("Sipho").lastName("Ndlovu")
                .email("dispatch@logistiq.co.za")
                .passwordHash(passwordEncoder.encode("LogistiqDev!2026"))
                .phone("+27 84 555 0103").active(true).build());

        Vehicle v1 = vehicleRepository.save(Vehicle.builder()
                .organisationId(org.getId()).registrationNumber("KZN 482-910 GP")
                .make("Scania").model("R500 V8").year(2023).vehicleType("HEAVY_TRUCK")
                .vin("YS2R6X20005510001").capacityKg(new BigDecimal("28000"))
                .fuelType("DIESEL").currentMileageKm(new BigDecimal("142350"))
                .insuranceExpiry(LocalDate.now().plusMonths(7))
                .licenceExpiry(LocalDate.now().plusMonths(5))
                .status(Vehicle.Status.IN_TRANSIT).build());

        Vehicle v2 = vehicleRepository.save(Vehicle.builder()
                .organisationId(org.getId()).registrationNumber("HB 92 LK GP")
                .make("Mercedes-Benz").model("Actros 2652").year(2022).vehicleType("HEAVY_TRUCK")
                .vin("WDB9634231L998002").capacityKg(new BigDecimal("26000"))
                .fuelType("DIESEL").currentMileageKm(new BigDecimal("198420"))
                .insuranceExpiry(LocalDate.now().plusDays(18))
                .licenceExpiry(LocalDate.now().plusMonths(4))
                .status(Vehicle.Status.AVAILABLE).build());

        Vehicle v3 = vehicleRepository.save(Vehicle.builder()
                .organisationId(org.getId()).registrationNumber("CA 771-204")
                .make("Isuzu").model("NPR 400").year(2024).vehicleType("BOX_TRUCK")
                .vin("JALNPR75L47000003").capacityKg(new BigDecimal("4500"))
                .fuelType("DIESEL").currentMileageKm(new BigDecimal("41200"))
                .insuranceExpiry(LocalDate.now().plusMonths(10))
                .licenceExpiry(LocalDate.now().plusMonths(9))
                .status(Vehicle.Status.AVAILABLE).build());

        vehicleRepository.save(Vehicle.builder()
                .organisationId(org.getId()).registrationNumber("DN 512-880")
                .make("Hino").model("500 1626").year(2021).vehicleType("REFRIGERATED")
                .vin("JHHUFS1H00K000004").capacityKg(new BigDecimal("11000"))
                .fuelType("DIESEL").currentMileageKm(new BigDecimal("264900"))
                .insuranceExpiry(LocalDate.now().plusMonths(3))
                .licenceExpiry(LocalDate.now().plusDays(12))
                .status(Vehicle.Status.MAINTENANCE).build());

        Driver d1 = driverRepository.save(Driver.builder()
                .organisationId(org.getId()).fullName("Kagiso Sithole")
                .email("kagiso.sithole@highveldfreight.co.za").phone("+27 72 555 0211")
                .licenceNumber("GP-EC-884120").licenceCategory("EC1")
                .licenceExpiryDate(LocalDate.now().plusYears(2))
                .employmentStatus("ACTIVE").availabilityStatus("ON_DUTY")
                .assignedVehicleId(v1.getId()).rating(new BigDecimal("4.85")).build());

        Driver d2 = driverRepository.save(Driver.builder()
                .organisationId(org.getId()).fullName("Pieter Botha")
                .email("pieter.botha@highveldfreight.co.za").phone("+27 73 555 0212")
                .licenceNumber("GP-EC-771204").licenceCategory("EC")
                .licenceExpiryDate(LocalDate.now().plusYears(1))
                .employmentStatus("ACTIVE").availabilityStatus("AVAILABLE")
                .rating(new BigDecimal("4.92")).build());

        Shipment s1 = shipmentRepository.save(Shipment.builder()
                .organisationId(org.getId()).trackingNumber("LGQ-2026-104821")
                .senderName("Rosslyn Industrial Supply").recipientName("Cape Peninsula Distributors")
                .pickupAddress("Rosslyn Industrial Park, Pretoria")
                .deliveryAddress("Montague Gardens, Cape Town")
                .description("Palletised automotive components").weightKg(new BigDecimal("14200"))
                .priority("HIGH").status(Shipment.Status.IN_TRANSIT)
                .expectedPickupAt(Instant.now().minus(12, ChronoUnit.HOURS))
                .expectedDeliveryAt(Instant.now().plus(18, ChronoUnit.HOURS))
                .quotedRevenue(new BigDecimal("48500.00"))
                .assignedDriverId(d1.getId()).assignedVehicleId(v1.getId())
                .createdBy(admin.getId()).build());

        historyRepository.save(ShipmentStatusHistory.builder()
                .shipmentId(s1.getId()).status(Shipment.Status.IN_TRANSIT)
                .note("Departed Midrand checkpoint on N1 South").changedBy(admin.getId()).build());

        shipmentRepository.save(Shipment.builder()
                .organisationId(org.getId()).trackingNumber("LGQ-2026-104822")
                .senderName("Centurion Cold Chain").recipientName("Umhlanga Fresh Market")
                .pickupAddress("Highveld Techno Park, Centurion")
                .deliveryAddress("Cornubia Logistics Hub, Durban")
                .description("Temperature-controlled fresh produce").weightKg(new BigDecimal("7800"))
                .priority("URGENT").status(Shipment.Status.PENDING)
                .expectedPickupAt(Instant.now().plus(4, ChronoUnit.HOURS))
                .expectedDeliveryAt(Instant.now().plus(20, ChronoUnit.HOURS))
                .quotedRevenue(new BigDecimal("29750.00"))
                .createdBy(admin.getId()).build());

        shipmentRepository.save(Shipment.builder()
                .organisationId(org.getId()).trackingNumber("LGQ-2026-104809")
                .senderName("Midrand Electronics").recipientName("Sandton Retail Hub")
                .pickupAddress("Samrand Business Park, Centurion")
                .deliveryAddress("Rivonia Road, Sandton")
                .description("Consumer electronics pallets").weightKg(new BigDecimal("2150"))
                .priority("NORMAL").status(Shipment.Status.DELIVERED)
                .actualDeliveryAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .quotedRevenue(new BigDecimal("8400.00"))
                .assignedDriverId(d2.getId()).assignedVehicleId(v3.getId())
                .createdBy(admin.getId()).build());

        maintenanceRepository.save(MaintenanceRecord.builder()
                .organisationId(org.getId()).vehicleId(v1.getId())
                .maintenanceType("SCHEDULED_SERVICE").description("150,000km major service & brake inspection")
                .serviceProvider("Scania Pretoria Workshop").serviceDate(LocalDate.now().minusDays(20))
                .nextServiceDate(LocalDate.now().plusDays(10)).mileageAtService(new BigDecimal("140000"))
                .cost(new BigDecimal("24850.00")).status("COMPLETED").createdBy(admin.getId()).build());

        expenseRepository.save(Expense.builder()
                .organisationId(org.getId()).vehicleId(v1.getId()).driverId(d1.getId())
                .category("FUEL").description("Diesel refill — Engen 1-Stop N1 Kroonstad")
                .amount(new BigDecimal("11420.50")).currency("ZAR")
                .expenseDate(LocalDate.now().minusDays(1)).status("APPROVED").createdBy(admin.getId()).build());

        expenseRepository.save(Expense.builder()
                .organisationId(org.getId()).vehicleId(v1.getId()).driverId(d1.getId())
                .category("TOLLS").description("SANRAL N1 corridor toll fees")
                .amount(new BigDecimal("1890.00")).currency("ZAR")
                .expenseDate(LocalDate.now()).status("PENDING").createdBy(admin.getId()).build());

        notificationRepository.save(Notification.builder()
                .organisationId(org.getId()).type("MAINTENANCE_DUE").severity("WARNING")
                .title("Upcoming service for KZN 482-910 GP")
                .message("Scania R500 V8 is due for scheduled inspection within 10 days.").build());

        notificationRepository.save(Notification.builder()
                .organisationId(org.getId()).type("DOCUMENT_EXPIRY").severity("WARNING")
                .title("Insurance renewal approaching for HB 92 LK GP")
                .message("Mercedes-Benz Actros 2652 insurance expires in 18 days.").build());

        log.info("LOGISTIQ dev seed complete. Login: admin@logistiq.co.za / LogistiqDev!2026");
    }
}
