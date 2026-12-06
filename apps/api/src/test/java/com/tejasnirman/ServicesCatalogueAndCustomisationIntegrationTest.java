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
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class ServicesCatalogueAndCustomisationIntegrationTest extends PostgresTestBase {

    private static final String DEMO_PROJECT_ID = "97000000-0000-4000-8000-000000000001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loadsAll24VastuCategoriesBomTemplatesSupplierOffersCustomisationAndAdminGuards() throws Exception {
        // 1. All 24 Categories loaded with Vastu & Vedic Archeology fields
        mockMvc.perform(get("/api/v1/services/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(24)))
                .andExpect(jsonPath("$.data[*].slug", hasItems(
                        "complete-home-construction",
                        "elevators-and-vertical-transport",
                        "swimming-pools-and-water-features",
                        "home-theatre-and-entertainment",
                        "solar-power-and-energy",
                        "project-management-and-professional-services"
                )))
                .andExpect(jsonPath("$.data[0].vastuZone", not(emptyOrNullString())));

        // 2. Service Search & Filtering
        mockMvc.perform(get("/api/v1/services").param("search", "swimming pool").param("tier", "LUXURY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].slug", hasItem("outdoor-swimming-pools")));

        // 3. Detailed Service Page includes BOM templates, Vastu guidance, and Supplier Landed Price
        MvcResult poolDetailRes = mockMvc.perform(get("/api/v1/services/outdoor-swimming-pools"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bomTemplates", hasSize(6)))
                .andExpect(jsonPath("$.data.supplierOffers", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.supplierOffers[0].estimatedLandedCostInr").exists())
                .andExpect(jsonPath("$.data.vedicArcheologyFactor", containsString("Ishanya")))
                .andReturn();
        JsonNode poolNode = objectMapper.readTree(poolDetailRes.getResponse().getContentAsString()).path("data");
        String poolServiceId = poolNode.path("service").path("id").asText();

        MvcResult elevatorDetailRes = mockMvc.perform(get("/api/v1/services/residential-passenger-elevators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bomTemplates", hasSize(3)))
                .andReturn();
        String elevatorServiceId = objectMapper.readTree(elevatorDetailRes.getResponse().getContentAsString())
                .path("data").path("service").path("id").asText();

        MvcResult constructionRes = mockMvc.perform(get("/api/v1/services/complete-house-construction"))
                .andExpect(status().isOk())
                .andReturn();
        String coreServiceId = objectMapper.readTree(constructionRes.getResponse().getContentAsString())
                .path("data").path("service").path("id").asText();

        // 4. Customer submits service enquiry (remains NEW, never auto-confirmed booking)
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        mockMvc.perform(post("/api/v1/services/" + poolServiceId + "/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Raghavendra Rao",
                                "email", "raghav." + suffix + "@home.in",
                                "phone", "9849099112",
                                "cityName", "Hyderabad",
                                "enquiryKind", "QUOTATION_REQUEST",
                                "notes", "North-East garden pool 8m x 4m Vastu aligned"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.referenceCode", startsWith("SVC-")))
                .andExpect(jsonPath("$.data.status").value("NEW"));

        // 5. Non-admin builder CANNOT create catalog categories or services
        Cookie[] builderCookies = login("builder@deccanhomes.in", "TejasDemo@123!");
        mockMvc.perform(post("/api/v1/admin/services/categories")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("code", "CAT-99"),
                                Map.entry("slug", "unauthorized-cat-" + suffix),
                                Map.entry("name", "Unauthorized"),
                                Map.entry("description", "Test"),
                                Map.entry("imageUrl", "/images/hero/hero-luxury-residence.jpg"),
                                Map.entry("iconKey", "Home"),
                                Map.entry("vastuZone", "North"),
                                Map.entry("vedicArcheologyNote", "Note"),
                                Map.entry("costBucket", "CORE_CONSTRUCTION"),
                                Map.entry("sortOrder", 99),
                                Map.entry("featured", false)
                        ))))
                .andExpect(status().isForbidden());

        // 6. Home Customisation separates Core Construction vs Luxury Features & syncs BOMs into a versioned BOQ
        mockMvc.perform(post("/api/v1/projects/" + DEMO_PROJECT_ID + "/service-selections")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serviceId", coreServiceId,
                                "quantity", 2000,
                                "notes", "G+1 Vastu villa base build"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.coreAndEssentialCostInr", greaterThan(0.0)));

        mockMvc.perform(post("/api/v1/projects/" + DEMO_PROJECT_ID + "/service-selections")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serviceId", elevatorServiceId,
                                "quantity", 1,
                                "notes", "SW zone glass elevator"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.luxuryAndOptionalCostInr", greaterThan(0.0)))
                .andExpect(jsonPath("$.data.coreAndEssentialCostInr", greaterThan(0.0)));

        mockMvc.perform(post("/api/v1/projects/" + DEMO_PROJECT_ID + "/service-selections/sync-to-boq")
                        .cookie(builderCookies))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title", containsString("Services BOQ")));

        // 7. Unrelated supplier user CANNOT read or modify another org's project customisations
        Cookie[] otherCookies = login("sales@telanganacements.in", "TejasDemo@123!");
        mockMvc.perform(get("/api/v1/projects/" + DEMO_PROJECT_ID + "/service-selections").cookie(otherCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // 8. Platform Admin CAN publish new service category cleanly
        Cookie[] adminCookies = login("reviewer@tejasnirman.in", "TejasDemo@123!");
        mockMvc.perform(post("/api/v1/admin/services/categories")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("code", "CAT-AD-" + suffix.toUpperCase()),
                                Map.entry("slug", "heritage-courtyard-" + suffix),
                                Map.entry("name", "Heritage Vastu Manduva Upgrades"),
                                Map.entry("description", "Custom sculpted stone courtyard pavilions"),
                                Map.entry("imageUrl", "/images/services/vedic-vastu-courtyard-home.jpg"),
                                Map.entry("iconKey", "Compass"),
                                Map.entry("vastuZone", "Brahmasthan Center"),
                                Map.entry("vedicArcheologyNote", "Classical pillar geometry"),
                                Map.entry("costBucket", "OPTIONAL_UPGRADES"),
                                Map.entry("sortOrder", 25),
                                Map.entry("featured", false)
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code", startsWith("CAT-AD-")));
    }

    private Cookie[] login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return res.getResponse().getCookies();
    }
}
