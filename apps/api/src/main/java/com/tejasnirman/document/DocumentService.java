package com.tejasnirman.document;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {
    private static final long MAX_FILE_BYTES = 10L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "image/png",
            "image/jpeg",
            "image/webp"
    );

    private final FileRepository fileRepository;
    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;
    private final AuditService auditService;
    private final Path storageRoot;

    public DocumentService(
            FileRepository fileRepository,
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth,
            AuditService auditService,
            @Value("${tn.storage.local-dir:${java.io.tmpdir}/tejas-nirman-files}") String storageDir
    ) {
        this.fileRepository = fileRepository;
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
        this.auditService = auditService;
        this.storageRoot = Paths.get(storageDir).toAbsolutePath().normalize();
    }

    @Transactional
    public DocumentDto upload(
            UUID actorUserId,
            String actorEmail,
            UUID organizationId,
            String visibility,
            MultipartFile file,
            String ipAddress
    ) {
        if (file == null || file.isEmpty()) {
            throw new DomainException(ErrorCode.INVALID_FILE_UPLOAD, "Uploaded file cannot be empty");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new DomainException(ErrorCode.INVALID_FILE_UPLOAD, "File exceeds 10 MB size limit");
        }
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        if (!ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new DomainException(
                    ErrorCode.INVALID_FILE_UPLOAD,
                    "Unsupported file type. Allowed: PDF, PNG, JPEG, WEBP"
            );
        }

        String normalizedVisibility = (visibility == null || visibility.isBlank()) ? "ORG" : visibility.trim().toUpperCase();
        if (!Set.of("PRIVATE", "ORG", "SUPPLIER_ONBOARDING").contains(normalizedVisibility)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid document visibility scope");
        }

        if (organizationId != null) {
            tenantAuth.requireMembership(actorUserId, organizationId);
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new DomainException(ErrorCode.INVALID_FILE_UPLOAD, "Unable to read uploaded file");
        }

        UUID fileId = UUID.randomUUID();
        String storageKey = fileId + ".bin";
        Path target = storageRoot.resolve(storageKey).normalize();
        if (!target.startsWith(storageRoot)) {
            throw new DomainException(ErrorCode.INVALID_FILE_UPLOAD, "Invalid storage path");
        }

        try {
            Files.createDirectories(storageRoot);
            Files.write(target, bytes);
        } catch (IOException ex) {
            throw new DomainException(ErrorCode.INTERNAL_ERROR, "Failed to persist uploaded document");
        }

        FileEntity entity = new FileEntity();
        entity.setId(fileId);
        entity.setOrganizationId(organizationId);
        entity.setOwnerUserId(actorUserId);
        entity.setStorageKey(storageKey);
        entity.setOriginalFilename(sanitizeFilename(file.getOriginalFilename()));
        entity.setContentType(contentType);
        entity.setByteSize(bytes.length);
        entity.setSha256Checksum(sha256Hex(bytes));
        entity.setVisibility(normalizedVisibility);
        entity.setCreatedAt(OffsetDateTime.now());
        fileRepository.save(entity);

        auditService.record(
                organizationId,
                actorUserId,
                actorEmail,
                "DOCUMENT_UPLOADED",
                "FILE",
                fileId.toString(),
                ipAddress,
                Map.of("filename", entity.getOriginalFilename(), "visibility", normalizedVisibility, "bytes", bytes.length)
        );

        return DocumentDto.from(entity);
    }

    public LoadedDocument loadForDownload(UUID fileId, UUID actorUserId, String actorEmail, String ipAddress) {
        FileEntity entity = fileRepository.findById(fileId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Document not found"));

        boolean allowed = entity.getOwnerUserId().equals(actorUserId);
        if (!allowed && entity.getOrganizationId() != null) {
            allowed = tenantAuth.hasMembership(actorUserId, entity.getOrganizationId());
        }
        if (!allowed && "SUPPLIER_ONBOARDING".equals(entity.getVisibility())) {
            allowed = platformAuth.hasAnyRole(actorUserId, "SUPPLIER_REVIEWER", "PLATFORM_SUPER_ADMIN");
        }

        if (!allowed) {
            auditService.record(
                    entity.getOrganizationId(),
                    actorUserId,
                    actorEmail,
                    "DOCUMENT_ACCESS_DENIED",
                    "FILE",
                    fileId.toString(),
                    ipAddress,
                    Map.of()
            );
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "You are not authorized to access this document");
        }

        Path target = storageRoot.resolve(entity.getStorageKey()).normalize();
        if (!Files.exists(target)) {
            throw new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Document payload missing in storage");
        }
        return new LoadedDocument(entity, new FileSystemResource(target));
    }

    private String sanitizeFilename(String raw) {
        if (raw == null || raw.isBlank()) return "document.bin";
        return raw.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String sha256Hex(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    public record LoadedDocument(FileEntity metadata, Resource resource) {}
}
