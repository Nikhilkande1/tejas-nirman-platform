package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MarketplaceAndFinanceWorkflowIntegrationTest extends PostgresTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullB2cMarketplaceBusinessManualReviewAndConsentBackedLoanWorkflow() throws Exception {
        // 1. Seeded 20 home styles, 20 home designs, 15+ properties, 30+ businesses, 30+ materials, finance partners
        MvcResult stylesRes = mockMvc.perform(get("/api/v1/marketplace/home-styles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(20)))
                .andReturn();
        assertNotNull(stylesRes);

        mockMvc.perform(get("/api/v1/marketplace/home-designs").param("bedrooms", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(8)));

        MvcResult propsRes = mockMvc.perform(get("/api/v1/marketplace/properties").param("locality", "Kokapet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(2)))
                .andReturn();
        String kokapetPropId = objectMapper.readTree(propsRes.getResponse().getContentAsString())
                .path("data").get(0).path("id").asText();

        mockMvc.perform(get("/api/v1/marketplace/materials"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(30)));

        mockMvc.perform(get("/api/v1/marketplace/construction-services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(11)));

        // 2. Public property enquiry persistence
        mockMvc.perform(post("/api/v1/marketplace/properties/" + kokapetPropId + "/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Rohan Deshmukh",
                                "email", "rohan@hydhome.in",
                                "phone", "9849012345",
                                "message", "Interested in scheduling a Saturday morning site visit."
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        // 3. Reducing-balance EMI calculation accuracy: 1,00,00,000 @ 9% for 20 yrs ~= 89,972.60
        mockMvc.perform(post("/api/v1/marketplace/emi-calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "loanAmountInr", 10000000,
                                "annualInterestRate", 9.0,
                                "tenureYears", 20
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.monthlyEmiInr").value(closeTo(89972.60, 0.50)));

        // 4. Loan enquiry requires explicit customer consent
        mockMvc.perform(post("/api/v1/marketplace/loan-enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("financeCategory", "HOME_CONSTRUCTION"),
                                Map.entry("propertyLocation", "Tellapur, Hyderabad"),
                                Map.entry("estimatedPropertyValueInr", 15000000),
                                Map.entry("constructionBudgetInr", 8000000),
                                Map.entry("requestedLoanAmountInr", 9000000),
                                Map.entry("employmentType", "SALARIED"),
                                Map.entry("monthlyIncomeRange", "2L-3L"),
                                Map.entry("existingEmiRange", "0-15K"),
                                Map.entry("applicantName", "Sneha Verma"),
                                Map.entry("applicantEmail", "sneha.verma@example.in"),
                                Map.entry("applicantPhone", "9849088776"),
                                Map.entry("consentAccepted", false),
                                Map.entry("consentText", "Explicit consent declined test")
                        ))))
                .andExpect(status().isBadRequest());

        // 5. Submit consent-backed loan enquiry -> status tracker + Finance Partner workflow + Tenant Isolation
        MvcResult loanRes = mockMvc.perform(post("/api/v1/marketplace/loan-enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("financeCategory", "HOME_CONSTRUCTION"),
                                Map.entry("propertyLocation", "Tellapur, Hyderabad"),
                                Map.entry("estimatedPropertyValueInr", 15000000),
                                Map.entry("constructionBudgetInr", 8000000),
                                Map.entry("requestedLoanAmountInr", 9000000),
                                Map.entry("employmentType", "SALARIED"),
                                Map.entry("monthlyIncomeRange", "2L-3L"),
                                Map.entry("existingEmiRange", "0-15K"),
                                Map.entry("creditScoreRange", "760+"),
                                Map.entry("applicantName", "Sneha Verma"),
                                Map.entry("applicantEmail", "sneha.verma@example.in"),
                                Map.entry("applicantPhone", "9849088776"),
                                Map.entry("consentAccepted", true),
                                Map.entry("consentText", "I authorize Tejas Nirman to share this indicative finance enquiry with the selected lending partner.")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.consentGranted").value(true))
                .andReturn();
        JsonNode loanNode = objectMapper.readTree(loanRes.getResponse().getContentAsString()).path("data");
        String loanId = loanNode.path("id").asText();
        String refCode = loanNode.path("referenceCode").asText();

        mockMvc.perform(get("/api/v1/marketplace/loan-enquiries/track")
                        .param("referenceCode", refCode)
                        .param("email", "sneha.verma@example.in"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        Cookie[] builderCookies = login("builder@deccanhomes.in");
        Cookie[] financeCookies = login("finance@deccanhfc.in");
        Cookie[] adminCookies = login("reviewer@tejasnirman.in");

        // Unrelated builder org cannot access Finance Partner dashboard or mutate loan enquiry
        mockMvc.perform(get("/api/v1/finance-partner/dashboard").cookie(builderCookies))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/finance-partner/enquiries/" + loanId)
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "UNDER_REVIEW"))))
                .andExpect(status().isForbidden());

        // Authorized Finance Partner views dashboard and moves status to DOCUMENTS_REQUESTED
        mockMvc.perform(get("/api/v1/finance-partner/dashboard").cookie(financeCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalEnquiries", greaterThanOrEqualTo(2)));

        mockMvc.perform(patch("/api/v1/finance-partner/enquiries/" + loanId)
                        .cookie(financeCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "DOCUMENTS_REQUESTED",
                                "requestedDocumentsNote", "Sanctioned building plan & last 3 salary slips",
                                "partnerFollowUpNotes", "Spoke to customer for initial KYC walkthrough"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DOCUMENTS_REQUESTED"));

        // 6. Business Network manual verification gate
        String bizName = "Gachibowli Custom Masonry Works";
        MvcResult regBizRes = mockMvc.perform(post("/api/v1/business-network/register")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("businessName", bizName),
                                Map.entry("businessCategory", "CONTRACTOR"),
                                Map.entry("registrationNumber", "36AAACB1234F1Z2"),
                                Map.entry("cityId", "11111111-1111-4111-8111-111111111001"),
                                Map.entry("serviceAreasText", "Gachibowli, Kokapet"),
                                Map.entry("addressLine1", "Plot 21, Gachibowli Main Rd"),
                                Map.entry("pincode", "500032"),
                                Map.entry("contactName", "Mahesh Babu"),
                                Map.entry("contactEmail", "ops@gachibowlimasonry.in"),
                                Map.entry("contactPhone", "9849011999"),
                                Map.entry("specialties", "Exposed RCC, stone cladding & villa framing")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.verificationStatus").value("PENDING"))
                .andReturn();
        String bizId = objectMapper.readTree(regBizRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Pending business must NOT appear publicly
        String publicBizJson = mockMvc.perform(get("/api/v1/marketplace/businesses").param("search", bizName))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(publicBizJson.contains(bizId));

        // Non-admin cannot approve business
        mockMvc.perform(post("/api/v1/admin/businesses/" + bizId + "/review")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("verificationStatus", "APPROVED", "reviewerNotes", "Self"))))
                .andExpect(status().isForbidden());

        // Platform admin approves business -> now visible publicly
        mockMvc.perform(post("/api/v1/admin/businesses/" + bizId + "/review")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("verificationStatus", "APPROVED", "reviewerNotes", "GSTIN and portfolio verified"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("APPROVED"));

        String afterApproveJson = mockMvc.perform(get("/api/v1/marketplace/businesses").param("search", bizName))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(afterApproveJson.contains(bizId));
    }

    private Cookie[] login(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "TejasDemo@123!"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return res.getResponse().getCookies();
    }
}
