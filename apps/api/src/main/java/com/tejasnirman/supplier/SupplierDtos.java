package com.tejasnirman.supplier;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class SupplierDtos {
    private SupplierDtos() {}

    public record UpsertSupplierProfileRequest(
            @NotBlank @Size(min = 2, max = 180) String legalName,
            @Size(max = 180) String tradeName,
            @Pattern(regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = "Invalid GSTIN")
            String gstin,
            @Pattern(regexp = "^$|^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Invalid PAN")
            String pan,
            @NotNull UUID primaryCityId,
            @NotBlank @Email String contactEmail,
            @Pattern(regexp = "^$|^(\\+91)?[6-9]\\d{9}$", message = "Invalid Indian mobile number")
            String contactPhone,
            @Size(max = 2000) String description
    ) {}

    public record AttachSupplierDocumentRequest(
            @NotBlank
            @Pattern(regexp = "^(GST_CERTIFICATE|PAN_CARD|INCORPORATION_CERT|BANK_PROOF|TRADE_LICENSE)$")
            String documentType,
            @NotNull UUID fileId
    ) {}

    public record SubmitApplicationRequest(
            @Size(max = 1000) String summaryNotes
    ) {}

    public record ReviewChecklist(
            boolean gstinVerified,
            boolean panVerified,
            boolean addressVerified,
            boolean bankProofVerified,
            boolean tradeLicenseVerified,
            boolean documentsLegible
    ) {}

    public record DocumentReviewNote(
            @NotNull UUID documentId,
            @NotBlank @Pattern(regexp = "^(PENDING|VERIFIED|NEEDS_CORRECTION|REJECTED)$") String verificationStatus,
            @Size(max = 500) String note
    ) {}

    public record ReviewDecisionRequest(
            @NotBlank @Pattern(regexp = "^(REQUEST_CORRECTIONS|APPROVE|REJECT)$") String decision,
            @NotNull @Valid ReviewChecklist checklist,
            @Size(max = 2000) String comments,
            List<@Valid DocumentReviewNote> documentNotes
    ) {}

    public record SupplierDocumentView(
            UUID id,
            String documentType,
            UUID fileId,
            String originalFilename,
            String contentType,
            long byteSize,
            String verificationStatus,
            String reviewerNote,
            OffsetDateTime uploadedAt
    ) {}

    public record SupplierApplicationView(
            UUID id,
            int versionNum,
            String status,
            UUID submittedByUserId,
            OffsetDateTime submittedAt,
            String summaryNotes
    ) {}

    public record SupplierReviewView(
            UUID id,
            UUID supplierApplicationId,
            UUID reviewerUserId,
            String reviewerEmail,
            String decision,
            String checklistJson,
            String comments,
            OffsetDateTime decidedAt
    ) {}

    public record SupplierSummaryView(
            UUID id,
            UUID organizationId,
            String legalName,
            String tradeName,
            String gstin,
            String pan,
            UUID primaryCityId,
            String primaryCityName,
            String contactEmail,
            String contactPhone,
            String description,
            String onboardingStatus,
            OffsetDateTime approvedAt,
            OffsetDateTime updatedAt
    ) {}

    public record SupplierDetailView(
            SupplierSummaryView profile,
            List<SupplierDocumentView> documents,
            List<SupplierApplicationView> applications,
            List<SupplierReviewView> reviews
    ) {}
}
