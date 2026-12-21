package com.logistiq.vehicle;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {

    @Query("""
        SELECT v FROM Vehicle v
        WHERE v.organisationId = :orgId AND v.archived = false
          AND (:status IS NULL OR v.status = :status)
          AND (:search IS NULL OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(v.make) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(v.model) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Vehicle> search(
            @Param("orgId") UUID orgId,
            @Param("status") Vehicle.Status status,
            @Param("search") String search,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.id = :id AND v.organisationId = :orgId")
    Optional<Vehicle> findByIdForUpdate(@Param("id") UUID id, @Param("orgId") UUID orgId);

    long countByOrganisationIdAndArchivedFalse(UUID organisationId);
    long countByOrganisationIdAndStatusAndArchivedFalse(UUID organisationId, Vehicle.Status status);
    List<Vehicle> findByOrganisationIdAndStatusAndArchivedFalse(UUID organisationId, Vehicle.Status status);
    boolean existsByOrganisationIdAndRegistrationNumberIgnoreCase(UUID organisationId, String registrationNumber);

    @Query("""
        SELECT v FROM Vehicle v WHERE v.organisationId = :orgId AND v.archived = false
        AND (v.insuranceExpiry <= :threshold OR v.licenceExpiry <= :threshold)
        """)
    List<Vehicle> findExpiringDocuments(@Param("orgId") UUID orgId, @Param("threshold") LocalDate threshold);
}
