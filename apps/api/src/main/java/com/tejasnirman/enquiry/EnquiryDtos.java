package com.tejasnirman.enquiry;

import com.tejasnirman.construction.ProjectService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class EnquiryDtos {
    private EnquiryDtos() {}

    public record CreateEnquiryRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @Size(max = 160) String companyName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number") String phone,
            @NotBlank @Size(min = 2, max = 80) String cityName,
            @NotBlank @Size(max = 48) String enquiryType,
            @Size(max = 60) String plotSizeSqft,
            @Size(max = 80) String budgetRange,
            @NotBlank @Size(min = 10, max = 3000) String requirementsText,
            @Size(max = 80) String preferredContactWindow,
            UUID targetOrganizationId
    ) {}

    public record UpdateEnquiryStatusRequest(
            @NotBlank @Pattern(regexp = "^(NEW|IN_PROGRESS|CONTACTED|CLOSED)$", message = "Invalid enquiry status") String status,
            @Size(max = 2000) String followUpNotes
    ) {}

    public record AcceptEnquiryAsProjectRequest(
            @NotNull UUID cityId,
            @NotBlank @Size(min = 2, max = 40) String projectCode,
            @NotBlank @Size(min = 2, max = 180) String projectName,
            @NotBlank @Size(min = 3, max = 250) String siteAddress,
            @NotNull @DecimalMin("1.00") BigDecimal totalBudget
    ) {}

    public record AcceptEnquiryAsProjectResponse(
            EnquiryView enquiry,
            ProjectService.ProjectView project
    ) {}

    public record EnquiryView(
            UUID id,
            String referenceCode,
            String fullName,
            String companyName,
            String email,
            String phone,
            String cityName,
            String enquiryType,
            String plotSizeSqft,
            String budgetRange,
            String requirementsText,
            String preferredContactWindow,
            String status,
            String followUpNotes,
            UUID assignedOrganizationId,
            UUID linkedProjectId,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}
}
