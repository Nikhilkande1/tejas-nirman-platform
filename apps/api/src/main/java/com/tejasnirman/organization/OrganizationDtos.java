package com.tejasnirman.organization;

import com.tejasnirman.audit.AuditEventDto;
import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class OrganizationDtos {
    private OrganizationDtos() {}

    public record CityResponse(
            UUID id,
            String name,
            String stateCode,
            String countryCode,
            boolean isPilot
    ) {
        public static CityResponse from(CityEntity c) {
            return new CityResponse(c.getId(), c.getName(), c.getStateCode(), c.getCountryCode(), c.isPilot());
        }
    }

    public record CreateOrganizationRequest(
            @NotBlank @Size(min = 2, max = 160) String name,
            @NotBlank @Pattern(regexp = "^(BUILDER_DEVELOPER|CONTRACTOR|ARCHITECT_FIRM|SUPPLIER|ENTERPRISE_BUYER|FINANCE_PARTNER|MANUFACTURER|MATERIAL_DEALER|DISTRIBUTOR|CONSTRUCTION_SERVICE|INTERIOR_DESIGNER|STRUCTURAL_ENGINEER|PROPERTY_DEVELOPER)$")
            String orgType,
            @NotNull UUID primaryCityId,
            @Pattern(regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = "Invalid GSTIN")
            String gstin,
            @Pattern(regexp = "^$|^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Invalid PAN")
            String pan,
            @NotBlank @Size(min = 2, max = 120) String hqBranchName,
            @NotBlank @Size(min = 4, max = 200) String addressLine1,
            @Size(max = 200) String addressLine2,
            @NotBlank @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid Indian pincode")
            String pincode
    ) {}

    public record UpdateOrganizationRequest(
            @NotBlank @Size(min = 2, max = 160) String name,
            @NotBlank @Pattern(regexp = "^(BUILDER_DEVELOPER|CONTRACTOR|ARCHITECT_FIRM|SUPPLIER|ENTERPRISE_BUYER|FINANCE_PARTNER|MANUFACTURER|MATERIAL_DEALER|DISTRIBUTOR|CONSTRUCTION_SERVICE|INTERIOR_DESIGNER|STRUCTURAL_ENGINEER|PROPERTY_DEVELOPER)$")
            String orgType,
            @NotNull UUID primaryCityId,
            @Pattern(regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = "Invalid GSTIN")
            String gstin,
            @Pattern(regexp = "^$|^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Invalid PAN")
            String pan,
            @NotNull Long version
    ) {}

    public record OrganizationResponse(
            UUID id,
            String name,
            String slug,
            String orgType,
            String gstin,
            String pan,
            String status,
            UUID primaryCityId,
            String primaryCityName,
            long version,
            OffsetDateTime createdAt
    ) {}

    public record CreateBranchRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @NotNull UUID cityId,
            @NotBlank @Size(min = 4, max = 200) String addressLine1,
            @Size(max = 200) String addressLine2,
            @NotBlank @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid Indian pincode")
            String pincode,
            boolean isHeadquarters
    ) {}

    public record BranchResponse(
            UUID id,
            String name,
            UUID cityId,
            String cityName,
            String addressLine1,
            String addressLine2,
            String pincode,
            boolean isHeadquarters
    ) {}

    public record CreateTeamRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @Size(max = 300) String description
    ) {}

    public record AddTeamMemberRequest(
            @NotNull UUID userId
    ) {}

    public record TeamMemberItem(
            UUID userId,
            String fullName,
            String email,
            String roleCode
    ) {}

    public record TeamResponse(
            UUID id,
            String name,
            String description,
            int memberCount,
            List<TeamMemberItem> members,
            OffsetDateTime createdAt
    ) {}

    public record MemberResponse(
            UUID membershipId,
            UUID userId,
            String fullName,
            String email,
            String phone,
            UUID roleId,
            String roleCode,
            String roleName,
            String status,
            OffsetDateTime joinedAt
    ) {}

    public record UpdateMemberRoleRequest(
            @NotNull UUID roleId
    ) {}

    public record InviteMemberRequest(
            @NotBlank @Email String email,
            @NotNull UUID roleId
    ) {}

    public record InvitationResponse(
            UUID id,
            String email,
            UUID roleId,
            String roleCode,
            String roleName,
            String status,
            String invitedByName,
            OffsetDateTime expiresAt,
            OffsetDateTime createdAt,
            String previewToken
    ) {}

    public record AcceptInvitationRequest(
            @NotBlank String token
    ) {}

    public record DashboardResponse(
            UUID organizationId,
            String organizationName,
            long memberCount,
            long pendingInvitationCount,
            long teamCount,
            long branchCount,
            List<AuditEventDto> recentAuditEvents
    ) {}
}
