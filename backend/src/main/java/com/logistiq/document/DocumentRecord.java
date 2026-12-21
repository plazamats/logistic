package com.logistiq.document;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "organisation_id", nullable = false) private UUID organisationId;
    @Column(name = "entity_type", nullable = false, length = 20) private String entityType;
    @Column(name = "entity_id", nullable = false) private UUID entityId;
    @Column(name = "original_name", nullable = false, length = 255) private String originalName;
    @Column(name = "content_type", nullable = false, length = 100) private String contentType;
    @Column(name = "storage_key", nullable = false, unique = true, length = 36) private String storageKey;
    @Column(name = "uploaded_by", nullable = false) private UUID uploadedBy;
    @Column(name = "created_at", nullable = false, updatable = false) @Builder.Default private Instant createdAt = Instant.now();
}
