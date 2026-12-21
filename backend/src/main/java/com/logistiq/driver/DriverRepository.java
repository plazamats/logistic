package com.logistiq.driver;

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

public interface DriverRepository extends JpaRepository<Driver, UUID> {

    @Query("""
        SELECT d FROM Driver d
        WHERE d.organisationId = :orgId
          AND (:search IS NULL OR LOWER(d.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.licenceNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.email) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Driver> search(@Param("orgId") UUID orgId, @Param("search") String search, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Driver d WHERE d.id = :id AND d.organisationId = :orgId")
    Optional<Driver> findByIdForUpdate(@Param("id") UUID id, @Param("orgId") UUID orgId);

    long countByOrganisationIdAndEmploymentStatus(UUID organisationId, String employmentStatus);
    List<Driver> findByOrganisationIdAndEmploymentStatusAndAvailabilityStatus(UUID organisationId, String employmentStatus, String availabilityStatus);
    List<Driver> findByOrganisationIdAndLicenceExpiryDateLessThanEqual(UUID organisationId, LocalDate threshold);
}
