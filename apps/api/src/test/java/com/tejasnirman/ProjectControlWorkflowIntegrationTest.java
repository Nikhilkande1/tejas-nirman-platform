package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.projectcontrol.ProjectControlCatalog;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class ProjectControlWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlatformAuthorizationService platformAuthorizationService;

    @Test
    void fullProjectControlWorkflowPhasesDependenciesGatesAndAuthorization() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        var ownerA = registerAndCreateOrg("Control Alpha " + suffix, "BUILDER_DEVELOPER", "ctrl.a." + suffix + "@tejas.in");
        var ownerB = registerAndCreateOrg("Control Beta " + suffix, "CONTRACTOR", "ctrl.b." + suffix + "@tejas.in");
        var viewerA = registerUser("Viewer Member", "ctrl.viewer." + suffix + "@tejas.in");

        // Invite and accept Viewer into Org A (Viewer has NO project_control:read or manage permission!)
        inviteAndAcceptViewer(ownerA, viewerA);

        // 1. Verify unauthorized users (Org B & Org A VIEWER) are denied access
        mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/overview").cookie(ownerB.cookies()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/overview").cookie(viewerA.cookies()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("PERMISSION_DENIED"));

        // 2. Owner A loads overview -> auto-provisions all 10 phases, master checklist tasks, blockers, overdue count, QA & gates
        int expectedCatalogCount = ProjectControlCatalog.tasks().size();
        MvcResult overviewRes = mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/overview")
                        .cookie(ownerA.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phases", hasSize(10)))
                .andExpect(jsonPath("$.data.modules", hasSize(ProjectControlCatalog.modules().size())))
                .andExpect(jsonPath("$.data.totalTasks").value(expectedCatalogCount))
                .andExpect(jsonPath("$.data.blockedTasks", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.data.overdueTasks", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data.openBlockersCount", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.data.overallCompletionPercent", greaterThan(0)))
                .andReturn();
        JsonNode overviewData = objectMapper.readTree(overviewRes.getResponse().getContentAsString()).path("data");
        String phase4Id = overviewData.path("phases").get(4).path("id").asText();
        String moduleConstructionId = overviewData.path("modules").get(5).path("id").asText();
        int initialCompleted = overviewData.path("completedTasks").asInt();

        // 3. List persisted tasks and locate TN-P9-22 (depends on TN-P9-21 & TN-P9-01)
        MvcResult tasksRes = mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks")
                        .cookie(ownerA.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(expectedCatalogCount)))
                .andExpect(jsonPath("$.data[*].taskCode", hasItems("TN-P4-19", "TN-P6-31", "TN-P9-24")))
                .andReturn();
        JsonNode tasksArray = objectMapper.readTree(tasksRes.getResponse().getContentAsString()).path("data");
        String deployTaskId = null;
        for (JsonNode t : tasksArray) {
            if ("TN-P9-22".equals(t.path("taskCode").asText())) {
                deployTaskId = t.path("id").asText();
                assertTrue(t.path("hasIncompleteDependencies").asBoolean());
            }
        }
        assertNotNull(deployTaskId);

        // 4. Incomplete dependency blocks naive COMPLETED transition
        mockMvc.perform(patch("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + deployTaskId)
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_WORKFLOW_STATE"));

        // 5. Viewer cannot mutate tasks even if given direct taskId
        mockMvc.perform(patch("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + deployTaskId)
                        .cookie(viewerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS"))))
                .andExpect(status().isForbidden());

        // 6. Create a new custom task with acceptance criterion, assign owner, attach ORG evidence, verify criterion & complete
        MvcResult createTaskRes = mockMvc.perform(post("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks")
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("phaseId", phase4Id),
                                Map.entry("moduleId", moduleConstructionId),
                                Map.entry("title", "Inspect Kokapet Soil Test Evidence"),
                                Map.entry("description", "Verify geotechnical report attached before marking complete."),
                                Map.entry("priority", "CRITICAL"),
                                Map.entry("dueDate", LocalDate.now().plusDays(5).toString()),
                                Map.entry("evidenceRequired", true),
                                Map.entry("assigneeUserIds", List.of(ownerA.userId())),
                                Map.entry("acceptanceCriteria", List.of("Soil bearing capacity >= 250 kN/m2 verified"))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.task.title").value("Inspect Kokapet Soil Test Evidence"))
                .andReturn();
        JsonNode createdTask = objectMapper.readTree(createTaskRes.getResponse().getContentAsString()).path("data");
        String customTaskId = createdTask.path("task").path("id").asText();
        String criterionId = createdTask.path("checklistItems").get(0).path("id").asText();

        // Cannot complete while acceptance criterion & evidence are missing
        mockMvc.perform(patch("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId)
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_WORKFLOW_STATE"));

        // Verify Org B's document CANNOT be attached to Org A's task (tenant isolation)
        MockMultipartFile otherPdf = new MockMultipartFile("file", "orgb.pdf", "application/pdf", "%PDF-1.4 orgb".getBytes(StandardCharsets.UTF_8));
        MvcResult orgBFileRes = mockMvc.perform(multipart("/api/v1/documents").file(otherPdf)
                        .param("organizationId", ownerB.orgId().toString())
                        .param("visibility", "ORG")
                        .cookie(ownerB.cookies()))
                .andExpect(status().isCreated())
                .andReturn();
        String orgBFileId = objectMapper.readTree(orgBFileRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId + "/attachments")
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("fileId", orgBFileId, "caption", "Cross-tenant test"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // Upload real evidence in Org A, attach to task, check criterion, add comment, and mark COMPLETED
        MockMultipartFile soilPdf = new MockMultipartFile("file", "soil-report.pdf", "application/pdf", "%PDF-1.4 soil test".getBytes(StandardCharsets.UTF_8));
        MvcResult fileRes = mockMvc.perform(multipart("/api/v1/documents").file(soilPdf)
                        .param("organizationId", ownerA.orgId().toString())
                        .param("visibility", "ORG")
                        .cookie(ownerA.cookies()))
                .andExpect(status().isCreated())
                .andReturn();
        String fileId = objectMapper.readTree(fileRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId + "/attachments")
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("fileId", fileId, "caption", "Kokapet Geotech Report"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attachments", hasSize(1)));

        mockMvc.perform(patch("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId + "/checklist/" + criterionId)
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("completed", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.checklistItems[0].completed").value(true));

        mockMvc.perform(post("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId + "/comments")
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("body", "Geotech report signed off."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.comments", hasSize(1)));

        mockMvc.perform(patch("/api/v1/orgs/" + ownerA.orgId() + "/project-control/tasks/" + customTaskId)
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "COMPLETED",
                                "completionNotes", "Soil report attached and verified."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.task.status").value("COMPLETED"));

        // 7. Create a Critical Blocker and verify dashboard recalculates totals + notifications + activity events
        mockMvc.perform(post("/api/v1/orgs/" + ownerA.orgId() + "/project-control/blockers")
                        .cookie(ownerA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "taskId", customTaskId,
                                "title", "GHMC Road Cut Permit Delay",
                                "description", "Awaiting municipal utility clearance.",
                                "severity", "CRITICAL"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/overview")
                        .cookie(ownerA.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalTasks").value(expectedCatalogCount + 1))
                .andExpect(jsonPath("$.data.completedTasks").value(initialCompleted + 1))
                .andExpect(jsonPath("$.data.openBlockersCount", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.data.recentActivity", hasSize(greaterThanOrEqualTo(4))));

        // Verify notifications dispatched for task assignment & critical blocker
        mockMvc.perform(get("/api/v1/notifications").cookie(ownerA.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", hasItems(containsString("Task Assigned:"), containsString("Critical Blocker Flagged:"))));

        // Platform Admin access works seamlessly across orgs
        var platformAdmin = registerUser("Platform Admin", "padmin." + suffix + "@tejas.in");
        platformAuthorizationService.grantRole(platformAdmin.userId(), "PLATFORM_ADMIN");
        mockMvc.perform(get("/api/v1/orgs/" + ownerA.orgId() + "/project-control/overview").cookie(platformAdmin.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalTasks").value(expectedCatalogCount + 1));
    }

    private void inviteAndAcceptViewer(RegisteredOrg owner, RegisteredUser viewer) throws Exception {
        MvcResult rolesRes = mockMvc.perform(get("/api/v1/orgs/" + owner.orgId() + "/roles").cookie(owner.cookies()))
                .andExpect(status().isOk())
                .andReturn();
        String viewerRoleId = null;
        for (JsonNode r : objectMapper.readTree(rolesRes.getResponse().getContentAsString()).path("data")) {
            if ("VIEWER".equals(r.path("code").asText())) {
                viewerRoleId = r.path("id").asText();
            }
        }
        assertNotNull(viewerRoleId);

        MvcResult invRes = mockMvc.perform(post("/api/v1/orgs/" + owner.orgId() + "/invitations")
                        .cookie(owner.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", viewer.email(),
                                "roleId", viewerRoleId
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(invRes.getResponse().getContentAsString()).path("data").path("previewToken").asText();

        mockMvc.perform(post("/api/v1/invitations/accept")
                        .cookie(viewer.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", token))))
                .andExpect(status().isOk());
    }

    private RegisteredUser registerUser(String fullName, String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", fullName,
                                "email", email,
                                "phone", "9876543210",
                                "password", "StrongPass123!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID userId = UUID.fromString(objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asText());
        return new RegisteredUser(userId, email, res.getResponse().getCookies());
    }

    private RegisteredOrg registerAndCreateOrg(String orgName, String orgType, String email) throws Exception {
        RegisteredUser u = registerUser(orgName + " Admin", email);
        MvcResult orgRes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(u.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", orgName,
                                "orgType", orgType,
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "hqBranchName", "Hyderabad HQ",
                                "addressLine1", "Road No 36, Jubilee Hills",
                                "pincode", "500033"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID orgId = UUID.fromString(objectMapper.readTree(orgRes.getResponse().getContentAsString()).path("data").path("id").asText());
        Cookie[] refreshed = orgRes.getResponse().getCookies();
        return new RegisteredOrg(u.userId(), orgId, refreshed.length > 0 ? refreshed : u.cookies());
    }

    private record RegisteredUser(UUID userId, String email, Cookie[] cookies) {}
    private record RegisteredOrg(UUID userId, UUID orgId, Cookie[] cookies) {}
}
