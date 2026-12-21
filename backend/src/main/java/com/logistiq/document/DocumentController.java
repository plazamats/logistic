package com.logistiq.document;

import com.logistiq.expense.ExpenseRepository;
import com.logistiq.security.SecurityUtils;
import com.logistiq.shipment.ShipmentRepository;
import com.logistiq.vehicle.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final VehicleRepository vehicles;
    private final ExpenseRepository expenses;
    private final ShipmentRepository shipments;
    private final DocumentRepository documents;
    @Value("${logistiq.uploads.dir:/app/uploads}") private String uploadDir;
    private static final Set<String> TYPES = Set.of("application/pdf", "image/jpeg", "image/png", "image/webp");
    public record DocumentInfo(UUID id, String originalName, String contentType, long size, String entityType, UUID entityId, java.time.Instant createdAt) {}

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestParam UUID entityId, @RequestParam String entityType, @RequestPart MultipartFile file) throws IOException {
        UUID org = SecurityUtils.currentOrgId();
        String type = normalizeType(entityType);
        if (type == null || !owns(org, type, entityId)) return ResponseEntity.notFound().build();
        if (file.isEmpty() || file.getSize() > 10L * 1024 * 1024 || file.getContentType() == null || !TYPES.contains(file.getContentType())) return ResponseEntity.badRequest().build();
        String storageKey = UUID.randomUUID().toString();
        Path folder = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(org.toString()).normalize();
        Files.createDirectories(folder);
        Path stored = folder.resolve(storageKey).normalize();
        file.transferTo(stored);
        try {
            String originalName = (file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename()).replace('\\', '/');
            originalName = Path.of(originalName).getFileName().toString().replaceAll("[\\r\\n\\\"]", "_");
            DocumentRecord record = documents.save(DocumentRecord.builder().organisationId(org).entityType(type).entityId(entityId).originalName(originalName).contentType(file.getContentType()).storageKey(storageKey).uploadedBy(SecurityUtils.currentUserId()).build());
            return ResponseEntity.ok(info(record, file.getSize()));
        } catch (RuntimeException error) {
            try { Files.deleteIfExists(stored); } catch (IOException cleanupError) { error.addSuppressed(cleanupError); }
            throw error;
        }
    }

    @GetMapping
    public List<DocumentInfo> list(@RequestParam UUID entityId, @RequestParam String entityType) {
        String type = normalizeType(entityType);
        if (type == null || !owns(SecurityUtils.currentOrgId(), type, entityId)) return List.of();
        return documents.findByOrganisationIdAndEntityTypeAndEntityIdOrderByCreatedAtDesc(SecurityUtils.currentOrgId(), type, entityId).stream().map(d -> info(d, fileSize(d))).toList();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable UUID id) throws IOException {
        DocumentRecord document = documents.findByIdAndOrganisationId(id, SecurityUtils.currentOrgId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!owns(document.getOrganisationId(), document.getEntityType(), document.getEntityId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path path = base.resolve(document.getOrganisationId().toString()).resolve(document.getStorageKey()).normalize();
        if (!path.startsWith(base) || !Files.isRegularFile(path)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getOriginalName().replace("\"", "_") + "\"").contentType(MediaType.parseMediaType(document.getContentType())).contentLength(Files.size(path)).body(new InputStreamResource(Files.newInputStream(path)));
    }

    private String normalizeType(String type) { return switch (type.toLowerCase()) { case "vehicle", "expense", "shipment" -> type.toLowerCase(); default -> null; }; }
    private boolean owns(UUID org, String type, UUID id) {
        return switch (type) {
            case "vehicle" -> vehicles.findById(id).filter(v -> org.equals(v.getOrganisationId())).isPresent();
            case "expense" -> expenses.findById(id).filter(e -> org.equals(e.getOrganisationId())).isPresent();
            case "shipment" -> shipments.findById(id).filter(s -> org.equals(s.getOrganisationId())).isPresent();
            default -> false;
        };
    }
    private long fileSize(DocumentRecord d) { try { return Files.size(Paths.get(uploadDir).toAbsolutePath().normalize().resolve(d.getOrganisationId().toString()).resolve(d.getStorageKey()).normalize()); } catch (IOException e) { return 0; } }
    private DocumentInfo info(DocumentRecord d, long size) { return new DocumentInfo(d.getId(), d.getOriginalName(), d.getContentType(), size, d.getEntityType(), d.getEntityId(), d.getCreatedAt()); }
}
