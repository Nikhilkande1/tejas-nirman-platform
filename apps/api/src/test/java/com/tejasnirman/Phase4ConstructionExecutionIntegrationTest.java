package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.notification.OutboxEventRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class Phase4ConstructionExecutionIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void phase4LandDrawingsWbsConsumptionRaBillingWorkforceSafetyQualityContractsAndTenantIsolation() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        var builderA = registerAndCreateOrg("Builder Alpha " + suffix, "BUILDER_DEVELOPER", "p4.alpha." + suffix + "@tejas.in");
        var builderB = registerAndCreateOrg("Builder Beta " + suffix, "CONTRACTOR", "p4.beta." + suffix + "@tejas.in");

        // Create Project under Org A
        MvcResult projRes = mockMvc.perform(post("/api/v1/orgs/" + builderA.orgId() + "/projects")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "HYD-P4-" + suffix,
                                "name", "Tellapur Courtyard Residence",
                                "cityId", HYDERABAD_CITY_ID,
                                "siteAddress", "Survey 214, Tellapur, Hyderabad",
                                "totalBudget", 18000000
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String projectId = objectMapper.readTree(projRes.getResponse().getContentAsString()).path("data").path("id").asText();
        String baseUrl = "/api/v1/orgs/" + builderA.orgId() + "/projects/" + projectId + "/execution";

        // 1. Cross-tenant access must be blocked (403 TENANT_ACCESS_DENIED)
        mockMvc.perform(get(baseUrl + "/overview").cookie(builderB.cookies()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // 2. Register & Verify Land + Soil + Permit
        MvcResult landRes = mockMvc.perform(post(baseUrl + "/land-records")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("surveyNumber", "Sy. No. 214/A"),
                                Map.entry("plotAreaSqYards", 400),
                                Map.entry("facing", "NORTH"),
                                Map.entry("zoningType", "R1 Residential"),
                                Map.entry("waterSourceStatus", "HMWS&SB Line Available"),
                                Map.entry("powerConnectionStatus", "TSSPDCL 3-Phase"),
                                Map.entry("drainageStatus", "Storm Sewer"),
                                Map.entry("floodZoneStatus", "LOW_RISK"),
                                Map.entry("soilType", "Weathered Granite"),
                                Map.entry("bearingCapacityKpa", 250)
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.legalTitleStatus").value("PENDING"))
                .andReturn();
        String landId = objectMapper.readTree(landRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post(baseUrl + "/land-records/" + landId + "/verify")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "legalTitleStatus", "VERIFIED",
                                "permitStatus", "APPROVED",
                                "permitNumber", "HMDA-2026-9911"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.legalTitleStatus").value("VERIFIED"))
                .andExpect(jsonPath("$.data.permitStatus").value("APPROVED"));

        // 3. Engineering Drawing Register -> Approve GFC + verify OutboxEvent queued
        MvcResult dwgRes = mockMvc.perform(post(baseUrl + "/drawings")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "drawingNumber", "STR-" + suffix,
                                "discipline", "STRUCTURAL",
                                "title", "Slab & Column Centerline Grid",
                                "engineerName", "Er. Madhavi Latha"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("ISSUED_FOR_REVIEW"))
                .andReturn();
        UUID dwgId = UUID.fromString(objectMapper.readTree(dwgRes.getResponse().getContentAsString()).path("data").path("id").asText());

        mockMvc.perform(post(baseUrl + "/drawings/" + dwgId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "APPROVED_FOR_CONSTRUCTION",
                                "revisionCode", "R1"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED_FOR_CONSTRUCTION"))
                .andExpect(jsonPath("$.data.revisionCode").value("R1"));
        assertTrue(outboxEventRepository.findByStatusOrderByCreatedAtAsc("PENDING").stream()
                .anyMatch(e -> "ENGINEERING_DRAWING".equals(e.getAggregateType()) && dwgId.equals(e.getAggregateId())));

        // 4. WBS Task & Daily Site Consumption Log
        MvcResult wbsRes = mockMvc.perform(post(baseUrl + "/wbs-tasks")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "wbsCode", "WBS-01",
                                "stageName", "Substructure",
                                "title", "Footing & Plinth Concreting",
                                "discipline", "RCC",
                                "plannedStartDate", LocalDate.now().toString(),
                                "plannedEndDate", LocalDate.now().plusDays(14).toString(),
                                "assignedContractorName", "Deccan RCC Crew"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String wbsId = objectMapper.readTree(wbsRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post(baseUrl + "/wbs-tasks/" + wbsId + "/progress")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS", "progressPercent", 60))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.progressPercent").value(60));

        mockMvc.perform(post(baseUrl + "/daily-logs")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "wbsTaskId", wbsId,
                                "logDate", LocalDate.now().toString(),
                                "weatherCondition", "CLEAR",
                                "materialName", "OPC 53 Cement",
                                "consumedQty", 35,
                                "uom", "BAG",
                                "workDoneSummary", "Concreted 6 plinth beam spans."
                        ))))
                .andExpect(status().isCreated());

        // 5. Contractor MB & RA Bill Calculation (Retention 5%, TDS 2%) & State Machine
        MvcResult raRes = mockMvc.perform(post(baseUrl + "/ra-bills")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("billNumber", "RA-" + suffix),
                                Map.entry("mbBookRef", "MB-09/P2"),
                                Map.entry("contractorName", "Sri Sai Earthworks"),
                                Map.entry("workPackage", "Footing RCC"),
                                Map.entry("periodFrom", LocalDate.now().minusDays(10).toString()),
                                Map.entry("periodTo", LocalDate.now().toString()),
                                Map.entry("measuredQty", 1000),
                                Map.entry("uom", "SQFT"),
                                Map.entry("unitRate", 300),
                                Map.entry("retentionPct", 5),
                                Map.entry("tdsPct", 2)
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.grossAmount").value(300000.00))
                .andExpect(jsonPath("$.data.retentionAmount").value(15000.00))
                .andExpect(jsonPath("$.data.tdsAmount").value(6000.00))
                .andExpect(jsonPath("$.data.netPayableAmount").value(279000.00))
                .andReturn();
        String raId = objectMapper.readTree(raRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Cannot jump straight from DRAFT to APPROVED_FOR_PAYMENT without QS certification
        mockMvc.perform(post(baseUrl + "/ra-bills/" + raId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "APPROVED_FOR_PAYMENT"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_WORKFLOW_STATE"));

        mockMvc.perform(post(baseUrl + "/ra-bills/" + raId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CERTIFIED_BY_QS"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CERTIFIED_BY_QS"));

        mockMvc.perform(post(baseUrl + "/ra-bills/" + raId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "APPROVED_FOR_PAYMENT"))))
                .andExpect(status().isOk());

        mockMvc.perform(post(baseUrl + "/ra-bills/" + raId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "PAID"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        // 6. Workforce Wages, Safety, Quality Snag & Legal Contract
        mockMvc.perform(post(baseUrl + "/workforce-logs")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "logDate", LocalDate.now().toString(),
                                "tradeRole", "MASON",
                                "workerCount", 12,
                                "shiftHours", 8,
                                "dailyWageRate", 900,
                                "contractorName", "Sri Sai Earthworks",
                                "ppeComplianceOk", true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalWageCost").value(10800.00));

        mockMvc.perform(post(baseUrl + "/safety-records")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "recordType", "PPE_AUDIT",
                                "title", "Harness & Helmet Check",
                                "severity", "LOW",
                                "status", "CLOSED",
                                "checklistScore", 98
                        ))))
                .andExpect(status().isCreated());

        MvcResult qaRes = mockMvc.perform(post(baseUrl + "/quality-inspections")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "inspectionType", "SNAG_LIST",
                                "locationZone", "North-East Balcony",
                                "title", "Slope gradient waterproofing test",
                                "defectSeverity", "MAJOR",
                                "inspectorName", "QA Engineer"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String qaId = objectMapper.readTree(qaRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post(baseUrl + "/quality-inspections/" + qaId + "/status")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "PASSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PASSED"));

        mockMvc.perform(post(baseUrl + "/contracts")
                        .cookie(builderA.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractNumber", "CNT-" + suffix,
                                "contractType", "CONTRACTOR_WORK_ORDER",
                                "counterpartyName", "Sri Sai Earthworks",
                                "contractValue", 4200000,
                                "creditDays", 15,
                                "startDate", LocalDate.now().toString(),
                                "endDate", LocalDate.now().plusDays(180).toString(),
                                "esignStatus", "SIGNED"
                        ))))
                .andExpect(status().isCreated());

        // 7. Overview Cost-Variance Check verifies RA Bill Payout incremented actualSpend to 279000 & aggregated WBS progress = 60%
        MvcResult ovRes = mockMvc.perform(get(baseUrl + "/overview").cookie(builderA.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.actualSpend").value(279000.00))
                .andExpect(jsonPath("$.data.summary.approvedRaBillsNet").value(279000.00))
                .andExpect(jsonPath("$.data.summary.totalWagesIncurred").value(10800.00))
                .andExpect(jsonPath("$.data.summary.overallWbsProgressPercent").value(60))
                .andExpect(jsonPath("$.data.summary.approvedDrawingsCount").value(1))
                .andExpect(jsonPath("$.data.summary.openQualitySnagsCount").value(0))
                .andReturn();
        JsonNode ovData = objectMapper.readTree(ovRes.getResponse().getContentAsString()).path("data");
        assertEquals(1, ovData.path("contracts").size());
        assertEquals(1, ovData.path("landRecords").size());
    }

    private RegisteredOrg registerAndCreateOrg(String orgName, String orgType, String email) throws Exception {
        MvcResult uRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", orgName + " Admin",
                                "email", email,
                                "phone", "9876543210",
                                "password", "StrongPass123!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID userId = UUID.fromString(objectMapper.readTree(uRes.getResponse().getContentAsString()).path("data").path("id").asText());
        Cookie[] userCookies = uRes.getResponse().getCookies();

        MvcResult orgRes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(userCookies)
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
        return new RegisteredOrg(userId, orgId, refreshed.length > 0 ? refreshed : userCookies);
    }

    private record RegisteredOrg(UUID userId, UUID orgId, Cookie[] cookies) {}
}
