package com.tejasnirman;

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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class BoqCalculationApiIntegrationTest extends PostgresTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void servesVersionedFormulasAndEvaluatesSampleHouseScenarios() throws Exception {
        // Public versioned formulas & consumption registry from V14 migration
        mockMvc.perform(get("/api/v1/boq/formulas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].formulaCode", hasItems("CONCRETE_NOMINAL_MIX", "MASONRY_BRICK_MORTAR", "STEEL_BBS_WEIGHT")));

        mockMvc.perform(get("/api/v1/boq/material-consumption"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].ruleCode", hasItem("MODULAR_BRICK_500_PER_CUM")));

        mockMvc.perform(get("/api/v1/boq/masonry-specs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].specCode", hasItems("MODULAR_CLAY_190", "AAC_600_200_200")));

        // Calculation POST endpoints enforce authentication
        mockMvc.perform(post("/api/v1/calculations/convert-units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("value", 10, "fromUnit", "CUM", "toUnit", "CFT"))))
                .andExpect(status().isUnauthorized());

        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "builder@deccanhomes.in", "password", "TejasDemo@123!"))))
                .andExpect(status().isOk())
                .andReturn();
        Cookie[] cookies = loginRes.getResponse().getCookies();

        // 4 Standard Test Project Scenarios (1,000 sqft; 1,500 sqft; 3,000 sqft G+1; 5,000 sqft premium)
        double[] builtUpAreasSqFt = {1000.0, 1500.0, 3000.0, 5000.0};
        for (double areaSqFt : builtUpAreasSqFt) {
            mockMvc.perform(post("/api/v1/calculations/finishing")
                            .cookie(cookies)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "grossArea", areaSqFt,
                                    "areaUnit", "SQFT",
                                    "openings", List.of(),
                                    "plasterThicknessMm", 12,
                                    "plasterMortarRatio", "1:5",
                                    "paintCoverageSqMPerLitre", 11.15,
                                    "paintCoats", 2,
                                    "tileWidthMm", 600,
                                    "tileHeightMm", 600,
                                    "tileWastagePercent", 7.0
                            ))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.purchaseTileCount", greaterThan(200)))
                    .andExpect(jsonPath("$.data.paintPurchaseLitres", greaterThan(10)));
        }

        // Masonry using seeded AAC_600_200_200 manufacturer spec
        mockMvc.perform(post("/api/v1/calculations/masonry")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "wallLength", 30,
                                "wallHeight", 10,
                                "wallThickness", 0.656,
                                "dimensionUnit", "FT",
                                "masonrySpecCode", "AAC_600_200_200",
                                "openings", List.of(Map.of("label", "Window", "width", 5, "height", 4, "dimensionUnit", "FT", "count", 2))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.masonrySpecUsed", containsString("AAC Block 200mm")))
                .andExpect(jsonPath("$.data.purchaseBrickCount", greaterThan(150)));
    }
}
