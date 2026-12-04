package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class TenantIsolationAndEnterpriseWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullAuthSessionLifecycleAndPasswordRecovery() throws Exception {
        String email = "vikram." + UUID.randomUUID().toString().substring(0, 8) + "@deccanbuilders.in";
        Cookie[] sessionCookies = registerUser("Vikram Rao", email, "StrongPass123!");

        // Authenticated /me succeeds
        mockMvc.perform(get("/api/v1/auth/me").cookie(sessionCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value(email));

        // Logout revokes session in PostgreSQL so even replaying old JWT cookie fails
        mockMvc.perform(post("/api/v1/auth/logout").cookie(sessionCookies))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auth/me").cookie(sessionCookies))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("AUTHENTICATION_REQUIRED"));

        // Request password reset
        MvcResult forgotRes = mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andReturn();
        String resetToken = objectMapper.readTree(forgotRes.getResponse().getContentAsString())
                .path("data").path("devResetToken").asText();
        assertFalse(resetToken.isBlank());

        // Complete password reset
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "token", resetToken,
                                "newPassword", "UpdatedPass456!"
                        ))))
                .andExpect(status().isOk());

        // Old password fails
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", "StrongPass123!"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));

        // New password succeeds
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", "UpdatedPass456!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(email));
    }

    @Test
    void enforcesStrictTenantIsolationBetweenTwoOrganizations() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String ownerAEmail = "owner.alpha." + suffix + "@tejasnirman.in";
        String ownerBEmail = "owner.beta." + suffix + "@tejasnirman.in";
        String memberCEmail = "viewer.alpha." + suffix + "@tejasnirman.in";

        Cookie[] ownerACookies = registerUser("Ananya Reddy", ownerAEmail, "AlphaPass123!");
        Cookie[] ownerBCookies = registerUser("Karthik Nair", ownerBEmail, "BetaPass123!");
        Cookie[] memberCCookies = registerUser("Sneha Kulkarni", memberCEmail, "ViewerPass123!");

        // Owner A creates Organization Alpha
        MvcResult orgARes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Alpha Infra Hyderabad " + suffix,
                                "orgType", "BUILDER_DEVELOPER",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "gstin", "36AAACA1234F1Z5",
                                "pan", "AAACA1234F",
                                "hqBranchName", "Banjara Hills HQ",
                                "addressLine1", "Road No 12, Banjara Hills",
                                "pincode", "500034"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.primaryCityName").value("Hyderabad"))
                .andReturn();
        String orgAId = objectMapper.readTree(orgARes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Owner B creates Organization Beta
        MvcResult orgBRes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(ownerBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Beta Builders Secunderabad " + suffix,
                                "orgType", "CONTRACTOR",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "hqBranchName", "Secunderabad HQ",
                                "addressLine1", "SD Road, Secunderabad",
                                "pincode", "500003"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String orgBId = objectMapper.readTree(orgBRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Owner A creates a team & custom role in Alpha
        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/teams")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "MEP & Structural",
                                "description", "Structural and MEP procurement"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/roles")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "SITE_COORDINATOR",
                                "name", "Site Coordinator",
                                "description", "Reads org & teams",
                                "permissionCodes", List.of("org:read", "team:read")
                        ))))
                .andExpect(status().isCreated());

        // Fetch Org A members so we have a real membershipId
        MvcResult membersRes = mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/members").cookie(ownerACookies))
                .andExpect(status().isOk())
                .andReturn();
        String ownerAMembershipId = objectMapper.readTree(membersRes.getResponse().getContentAsString())
                .path("data").get(0).path("membershipId").asText();

        // CROSS-TENANT ISOLATION CHECKS: Owner B (Org Beta) cannot read, switch, create, update, or delete Org Alpha records
        mockMvc.perform(get("/api/v1/orgs/" + orgAId).cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/dashboard").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/members").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/teams").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/roles").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/audit-events").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/switch").cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(patch("/api/v1/orgs/" + orgAId)
                        .cookie(ownerBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Hijacked Org",
                                "orgType", "CONTRACTOR",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "version", 0
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/teams")
                        .cookie(ownerBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Rogue Team"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(delete("/api/v1/orgs/" + orgAId + "/members/" + ownerAMembershipId)
                        .cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // Verify Org B still works cleanly for Owner B
        mockMvc.perform(get("/api/v1/orgs/" + orgBId + "/dashboard").cookie(ownerBCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.organizationId").value(orgBId));

        // Invitation & RBAC Permission Gate: Owner A invites Member C with VIEWER role
        String viewerRoleId = "33333333-3333-4333-8333-333333330007";
        MvcResult inviteRes = mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/invitations")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", memberCEmail,
                                "roleId", viewerRoleId
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String inviteToken = objectMapper.readTree(inviteRes.getResponse().getContentAsString())
                .path("data").path("previewToken").asText();

        // Member C accepts invitation
        mockMvc.perform(post("/api/v1/invitations/accept")
                        .cookie(memberCCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", inviteToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeOrganizationId").value(orgAId));

        // Member C (VIEWER) can read dashboard, but cannot create teams or update org settings
        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/dashboard").cookie(memberCCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.memberCount").value(2));

        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/teams")
                        .cookie(memberCCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Unauthorized Team"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("PERMISSION_DENIED"));

        // Audit trail captured org creation, team creation, role creation, invitation & acceptance
        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/audit-events").cookie(ownerACookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].action", hasItems(
                        "ORGANIZATION_CREATED",
                        "TEAM_CREATED",
                        "ROLE_CREATED",
                        "MEMBER_INVITED",
                        "INVITATION_ACCEPTED"
                )));
    }

    @Test
    void optimisticLockingBranchesProfileAndLastOwnerProtection() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Cookie[] cookies = registerUser("Rohan Deshmukh", "rohan." + suffix + "@tejasnirman.in", "RohanPass123!");

        MvcResult orgRes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Deshmukh Constructions " + suffix,
                                "orgType", "CONTRACTOR",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "hqBranchName", "Madhapur HQ",
                                "addressLine1", "Hitec City Main Rd",
                                "pincode", "500081"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String orgId = objectMapper.readTree(orgRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Update org with version 0 -> succeeds and bumps version to 1
        mockMvc.perform(patch("/api/v1/orgs/" + orgId)
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Deshmukh Infra Ltd " + suffix,
                                "orgType", "BUILDER_DEVELOPER",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "version", 0
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value(1));

        // Stale version 0 -> returns 409 CONFLICT_OPTIMISTIC_LOCK
        mockMvc.perform(patch("/api/v1/orgs/" + orgId)
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Stale Update",
                                "orgType", "CONTRACTOR",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "version", 0
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("CONFLICT_OPTIMISTIC_LOCK"));

        // Add branch
        mockMvc.perform(post("/api/v1/orgs/" + orgId + "/branches")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Gachibowli Site Office",
                                "cityId", HYDERABAD_CITY_ID,
                                "addressLine1", "Financial District",
                                "pincode", "500032",
                                "isHeadquarters", false
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.cityName").value("Hyderabad"));

        // Sole owner cannot be removed
        MvcResult membersRes = mockMvc.perform(get("/api/v1/orgs/" + orgId + "/members").cookie(cookies))
                .andExpect(status().isOk())
                .andReturn();
        String soleOwnerMembershipId = objectMapper.readTree(membersRes.getResponse().getContentAsString())
                .path("data").get(0).path("membershipId").asText();

        mockMvc.perform(delete("/api/v1/orgs/" + orgId + "/members/" + soleOwnerMembershipId).cookie(cookies))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("RESOURCE_CONFLICT"));

        // Update profile preferences
        mockMvc.perform(patch("/api/v1/profile")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Rohan V Deshmukh",
                                "phone", "9876543211",
                                "preferredUnitSystem", "IMPERIAL_FT_IN"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.preferredUnitSystem").value("IMPERIAL_FT_IN"));
    }

    private Cookie[] registerUser(String fullName, String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", fullName,
                                "email", email,
                                "phone", "9876543210",
                                "password", password
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Cookie[] cookies = res.getResponse().getCookies();
        assertTrue(cookies.length >= 2, "Expected access and refresh HttpOnly cookies");
        return cookies;
    }
}
