package com.logistiq.notification;

import com.logistiq.common.PageResponse;
import com.logistiq.exception.AppException;
import com.logistiq.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository repository;

    @GetMapping
    public PageResponse<Notification> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID orgId = SecurityUtils.currentOrgId();
        return PageResponse.from(repository.findByOrganisationIdOrderByCreatedAtDesc(orgId, PageRequest.of(page, size)));
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", repository.countByOrganisationIdAndReadFlagFalse(SecurityUtils.currentOrgId()));
    }

    @PatchMapping("/{id}/read")
    public Notification markRead(@PathVariable UUID id) {
        Notification n = repository.findById(id).orElseThrow(() -> AppException.notFound("Notification", id));
        SecurityUtils.verifyOrganisationAccess(n.getOrganisationId());
        n.setReadFlag(true);
        return repository.save(n);
    }
}
