package com.logistiq.shipment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByTrackingNumberIgnoreCase(String trackingNumber);

    @Query("""
        SELECT s FROM Shipment s
        WHERE s.organisationId = :orgId
          AND (:status IS NULL OR s.status = :status)
          AND (:search IS NULL OR LOWER(s.trackingNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(s.recipientName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(s.senderName) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Shipment> search(
            @Param("orgId") UUID orgId,
            @Param("status") Shipment.Status status,
            @Param("search") String search,
            Pageable pageable
    );

    long countByOrganisationId(UUID organisationId);
    long countByOrganisationIdAndStatus(UUID organisationId, Shipment.Status status);

    @Query("SELECT COALESCE(SUM(s.quotedRevenue), 0) FROM Shipment s WHERE s.organisationId = :orgId AND s.status = 'DELIVERED'")
    BigDecimal sumDeliveredRevenue(@Param("orgId") UUID orgId);
}
