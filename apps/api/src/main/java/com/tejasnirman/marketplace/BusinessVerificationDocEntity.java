package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "business_verification_documents")
public class BusinessVerificationDocEntity {
    @Id
    private UUID id;
    @Column(name = "business_profile_id", nullable = false)
    private UUID businessProfileId;
    @Column(name = "file_id", nullable = false)
    private UUID fileId;
    @Column(name = "doc_type", nullable = false, length = 64)
    private String docType;
    @Column(name = "uploaded_by")
    private UUID uploadedBy;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getBusinessProfileId() { return businessProfileId; }
    public void setBusinessProfileId(UUID businessProfileId) { this.businessProfileId = businessProfileId; }
    public UUID getFileId() { return fileId; }
    public void setFileId(UUID fileId) { this.fileId = fileId; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public UUID getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(UUID uploadedBy) { this.uploadedBy = uploadedBy; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
