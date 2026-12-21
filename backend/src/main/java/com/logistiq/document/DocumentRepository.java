package com.logistiq.document;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentRecord, UUID> {
    List<DocumentRecord> findByOrganisationIdAndEntityTypeAndEntityIdOrderByCreatedAtDesc(UUID organisationId, String entityType, UUID entityId);
    java.util.Optional<DocumentRecord> findByIdAndOrganisationId(UUID id, UUID organisationId);
}
