package com.logistiq.maintenance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, UUID> {
    Page<MaintenanceRecord> findByOrganisationIdOrderByServiceDateDesc(UUID organisationId, Pageable pageable);
    List<MaintenanceRecord> findByOrganisationIdAndNextServiceDateLessThanEqualAndStatusNot(UUID orgId, LocalDate threshold, String status);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.organisationId = :orgId")
    BigDecimal sumCostByOrganisation(@Param("orgId") UUID orgId);
}
