package com.tejasnirman.document;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentDto(
        UUID id,
        UUID organizationId,
        String originalFilename,
        String contentType,
        long byteSize,
        String sha256Checksum,
        String visibility,
        OffsetDateTime createdAt
) {
    public static DocumentDto from(FileEntity f) {
        return new DocumentDto(
                f.getId(),
                f.getOrganizationId(),
                f.getOriginalFilename(),
                f.getContentType(),
                f.getByteSize(),
                f.getSha256Checksum(),
                f.getVisibility(),
                f.getCreatedAt()
        );
    }
}
