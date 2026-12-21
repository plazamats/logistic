package com.logistiq.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(UUID organisationId, UUID userId, String action, String entityType, String entityId, String details) {
        try {
            auditLogRepository.save(AuditLog.builder()
                    .organisationId(organisationId)
                    .userId(userId)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to persist audit log {}: {}", action, ex.getMessage());
        }
    }
}
