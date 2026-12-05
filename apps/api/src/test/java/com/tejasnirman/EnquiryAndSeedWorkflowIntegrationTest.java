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

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class EnquiryAndSeedWorkflowIntegrationTest extends PostgresTestBase {

    private static final String DEMO_BUYER_ORG_ID = "91000000-0000-4000-8000-000000000001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicEnquirySubmissionSeededDemoLoginAndEnquiryManagementWorkEndToEnd() throws Exception {
        // 1. Public visitor submits a requirement / enquiry without login
        MvcResult createRes = mockMvc.perform(post("/api/v1/public/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("fullName", "Karthikeya Reddy"),
                                Map.entry("companyName", "Miyapur Developers"),
                                Map.entry("email", "karthik@miyapurdev.in"),
                                Map.entry("phone", "9849077889"),
                                Map.entry("cityName", "Hyderabad"),
                                Map.entry("enquiryType", "B2B_PROCUREMENT"),
                                Map.entry("plotSizeSqft", "5400 sq ft"),
                                Map.entry("budgetRange", "INR 2.2 Cr"),
                                Map.entry("requirementsText", "Need OPC 53 cement, 200mm AAC blocks, and 3D-to-BOQ setup for 6 duplex villas."),
                                Map.entry("preferredContactWindow", "10:00 AM - 1:00 PM IST")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.referenceCode", startsWith("ENQ-")))
                .andExpect(jsonPath("$.data.status").value("NEW"))
                .andReturn();
        JsonNode createdEnq = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("data");
        String enquiryId = createdEnq.path("id").asText();

        // 2. Unauthenticated access to org enquiry management endpoint is blocked
        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries"))
                .andExpect(status().isUnauthorized());

        // 3. Seeded demo builder signs in via real Spring Security BCrypt pipeline
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "builder@deccanhomes.in",
                                "password", "TejasDemo@123!"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeOrganizationId").value(DEMO_BUYER_ORG_ID))
                .andReturn();
        Cookie[] demoCookies = loginRes.getResponse().getCookies();

        // 4. Seeded demo builder sees seeded projects, 3D parametric design, and customer enquiries
        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects").cookie(demoCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].code", hasItem("HYD-JUB-101")));

        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/designs").cookie(demoCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", hasItem("Jubilee Ridge G+1 Parametric Villa")));

        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries").cookie(demoCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].referenceCode", hasItems("ENQ-HYD-1001", createdEnq.path("referenceCode").asText())));

        // 5. Demo builder updates enquiry status and follow-up notes
        mockMvc.perform(patch("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries/" + enquiryId)
                        .cookie(demoCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "IN_PROGRESS",
                                "followUpNotes", "Scheduled Hyderabad site consultation for Friday."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }
}
