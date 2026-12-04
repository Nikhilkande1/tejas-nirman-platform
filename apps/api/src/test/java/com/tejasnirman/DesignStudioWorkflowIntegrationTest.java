package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
class DesignStudioWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void parametricDesignLifecycleValidationTenantIsolationAndVersionRestore() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Cookie[] ownerACookies = registerUser("Studio Architect A", "arch.a." + suffix + "@tejasnirman.in", "ArchPass123!");
        Cookie[] ownerBCookies = registerUser("Studio Architect B", "arch.b." + suffix + "@tejasnirman.in", "ArchPass123!");

        String orgAId = createOrg(ownerACookies, "Nirman Studio Alpha " + suffix);
        String orgBId = createOrg(ownerBCookies, "Nirman Studio Beta " + suffix);

        // 1. Create starter design in Org A
        Map<String, Object> starterPayload = buildStarterSavePayload("G+1 Villa Jubilee Hills", null);
        Map<String, Object> createReq = Map.of(
                "title", "G+1 Villa Jubilee Hills",
                "plotWidthMm", 12000,
                "plotDepthMm", 18000,
                "initialModel", starterPayload
        );

        MvcResult createRes = mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/designs")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("G+1 Villa Jubilee Hills"))
                .andExpect(jsonPath("$.data.floors", hasSize(2)))
                .andExpect(jsonPath("$.data.layers", hasSize(4)))
                .andExpect(jsonPath("$.data.components", hasSize(4)))
                .andExpect(jsonPath("$.data.rooms", hasSize(1)))
                .andExpect(jsonPath("$.data.versions", hasSize(1)))
                .andReturn();

        JsonNode createdData = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("data");
        String designId = createdData.path("id").asText();
        long initialLockVersion = createdData.path("version").asLong();

        // 2. Enforce strict tenant isolation: Org B cannot read, save, version, or restore Org A's design
        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/designs/" + designId).cookie(ownerBCookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        mockMvc.perform(get("/api/v1/orgs/" + orgBId + "/designs/" + designId).cookie(ownerBCookies))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildStarterSavePayload("Hijack Attempt", initialLockVersion))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // 3. Reject invalid geometry server-side: component width <= 0
        ObjectNode invalidWidthPayload = objectMapper.valueToTree(buildStarterSavePayload("Invalid Width", initialLockVersion));
        ((ObjectNode) invalidWidthPayload.path("components").get(0).path("dimensionsMm")).put("width", 0);
        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidWidthPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));

        // 4. Reject invalid geometry server-side: overlapping floor elevations
        ObjectNode overlapFloorPayload = objectMapper.valueToTree(buildStarterSavePayload("Overlap Floor", initialLockVersion));
        ((ObjectNode) overlapFloorPayload.path("floors").get(1)).put("elevationMm", 2000);
        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overlapFloorPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));

        // 5. Reject invalid geometry server-side: door exceeding host wall width
        ObjectNode doorBoundsPayload = objectMapper.valueToTree(buildStarterSavePayload("Door Out Of Bounds", initialLockVersion));
        ((ObjectNode) doorBoundsPayload.path("components").get(2).path("constraints")).put("offsetAlongWallMm", 8500);
        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doorBoundsPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));

        // 6. Save valid updated model and verify persistence on reopen
        ObjectNode validUpdatePayload = objectMapper.valueToTree(buildStarterSavePayload("G+1 Villa Jubilee Hills Rev A", initialLockVersion));
        ((ObjectNode) validUpdatePayload.path("components").get(1).path("dimensionsMm")).put("width", 9600);
        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validUpdatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("G+1 Villa Jubilee Hills Rev A"))
                .andExpect(jsonPath("$.data.components[1].dimensionsMm.width").value(9600));

        MvcResult reopenedRes = mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.components", hasSize(4)))
                .andExpect(jsonPath("$.data.components[?(@.id=='wall-front')].dimensionsMm.width", hasItem(9600)))
                .andReturn();
        long updatedLockVersion = objectMapper.readTree(reopenedRes.getResponse().getContentAsString())
                .path("data").path("version").asLong();

        // 7. Create a named version snapshot, modify the model (add column & drop door), then restore snapshot
        MvcResult versionRes = mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/designs/" + designId + "/versions")
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("label", "Baseline Permit Package"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.label").value("Baseline Permit Package"))
                .andExpect(jsonPath("$.data.versionNumber").value(2))
                .andReturn();
        String baselineVersionId = objectMapper.readTree(versionRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult postVersionGet = mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies))
                .andExpect(status().isOk())
                .andReturn();
        long postVersionLock = objectMapper.readTree(postVersionGet.getResponse().getContentAsString())
                .path("data").path("version").asLong();

        ObjectNode modifiedAfterSnapshot = objectMapper.valueToTree(buildStarterSavePayload("Post-Snapshot Draft", postVersionLock));
        ArrayNode modComponents = (ArrayNode) modifiedAfterSnapshot.path("components");
        // Remove the window (index 3) and add a new structural column
        modComponents.remove(3);
        ObjectNode extraColumn = objectMapper.createObjectNode();
        extraColumn.put("id", "col-1");
        extraColumn.put("name", "Corner RCC Column");
        extraColumn.put("componentType", "COLUMN");
        extraColumn.put("layerKey", "structure.slabs");
        extraColumn.put("floorId", "floor-gf");
        extraColumn.set("positionMm", objectMapper.valueToTree(Map.of("x", 0, "y", 200, "z", 0)));
        extraColumn.set("rotationDeg", objectMapper.valueToTree(Map.of("x", 0, "y", 0, "z", 0)));
        extraColumn.set("dimensionsMm", objectMapper.valueToTree(Map.of("width", 300, "height", 3000, "depth", 300)));
        extraColumn.put("materialId", "mat-rcc");
        extraColumn.put("visible", true);
        extraColumn.put("locked", false);
        extraColumn.put("schemaVersion", 1);
        extraColumn.set("constraints", objectMapper.valueToTree(Map.of("attachedToFloorElevation", true)));
        extraColumn.set("quantityMetadata", objectMapper.valueToTree(Map.of("wastagePercent", 5.0)));
        modComponents.add(extraColumn);

        mockMvc.perform(put("/api/v1/orgs/" + orgAId + "/designs/" + designId)
                        .cookie(ownerACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(modifiedAfterSnapshot)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.components[?(@.id=='col-1')]", hasSize(1)));

        // Restore Baseline Permit Package version
        mockMvc.perform(post("/api/v1/orgs/" + orgAId + "/designs/" + designId + "/versions/" + baselineVersionId + "/restore")
                        .cookie(ownerACookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("G+1 Villa Jubilee Hills Rev A"))
                .andExpect(jsonPath("$.data.components", hasSize(4)))
                .andExpect(jsonPath("$.data.components[?(@.id=='col-1')]", hasSize(0)))
                .andExpect(jsonPath("$.data.components[?(@.id=='wall-front')].dimensionsMm.width", hasItem(9600)))
                .andExpect(jsonPath("$.data.currentVersionNumber").value(2))
                .andExpect(jsonPath("$.data.versions", hasSize(2)));

        // 8. Verify audit events recorded all design mutations
        mockMvc.perform(get("/api/v1/orgs/" + orgAId + "/audit-events?size=50").cookie(ownerACookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.action=='DESIGN_CREATED')]", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data[?(@.action=='DESIGN_SAVED')]", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data[?(@.action=='DESIGN_VERSION_CREATED')]", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data[?(@.action=='DESIGN_VERSION_RESTORED')]", hasSize(greaterThanOrEqualTo(1))));
    }

    private Map<String, Object> buildStarterSavePayload(String title, Long version) {
        List<Map<String, Object>> floors = List.of(
                Map.of("id", "floor-gf", "name", "Ground Floor", "levelIndex", 0, "elevationMm", 0, "floorToFloorHeightMm", 3200, "slabThicknessMm", 200),
                Map.of("id", "floor-ff", "name", "First Floor", "levelIndex", 1, "elevationMm", 3200, "floorToFloorHeightMm", 3200, "slabThicknessMm", 150)
        );
        List<Map<String, Object>> layers = List.of(
                Map.of("id", "layer-slab", "layerKey", "structure.slabs", "name", "Slabs", "parentLayerKey", "structure", "sortOrder", 1, "visible", true, "locked", false),
                Map.of("id", "layer-ext", "layerKey", "walls.exterior", "name", "Exterior Walls", "parentLayerKey", "walls", "sortOrder", 2, "visible", true, "locked", false),
                Map.of("id", "layer-doors", "layerKey", "openings.doors", "name", "Doors", "parentLayerKey", "openings", "sortOrder", 3, "visible", true, "locked", false),
                Map.of("id", "layer-win", "layerKey", "openings.windows", "name", "Windows", "parentLayerKey", "openings", "sortOrder", 4, "visible", true, "locked", false)
        );
        List<Map<String, Object>> components = List.of(
                Map.ofEntries(
                        Map.entry("id", "slab-gf"),
                        Map.entry("name", "Ground Floor Plinth Slab"),
                        Map.entry("componentType", "SLAB"),
                        Map.entry("layerKey", "structure.slabs"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 9000, "height", 200, "depth", 11000)),
                        Map.entry("materialId", "mat-rcc"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("attachedToFloorElevation", true)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 5.0))
                ),
                Map.ofEntries(
                        Map.entry("id", "wall-front"),
                        Map.entry("name", "North Exterior Wall"),
                        Map.entry("componentType", "WALL"),
                        Map.entry("layerKey", "walls.exterior"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 200, "z", -5385)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 9000, "height", 3000, "depth", 230)),
                        Map.entry("materialId", "mat-brick"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("attachedToFloorElevation", true)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 8.0))
                ),
                Map.ofEntries(
                        Map.entry("id", "door-main"),
                        Map.entry("name", "Main Teak Door"),
                        Map.entry("componentType", "DOOR"),
                        Map.entry("layerKey", "openings.doors"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 200, "z", -5385)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 1200, "height", 2100, "depth", 120)),
                        Map.entry("materialId", "mat-teak"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("hostWallId", "wall-front", "offsetAlongWallMm", 2000, "sillHeightMm", 0)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 0.0))
                ),
                Map.ofEntries(
                        Map.entry("id", "win-living"),
                        Map.entry("name", "Living Room UPVC Window"),
                        Map.entry("componentType", "WINDOW"),
                        Map.entry("layerKey", "openings.windows"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 1100, "z", -5385)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 1500, "height", 1200, "depth", 100)),
                        Map.entry("materialId", "mat-upvc"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("hostWallId", "wall-front", "offsetAlongWallMm", 4500, "sillHeightMm", 900)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 2.0))
                )
        );
        List<Map<String, Object>> rooms = List.of(
                Map.ofEntries(
                        Map.entry("id", "room-living"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("name", "Living Lounge"),
                        Map.entry("roomType", "LIVING"),
                        Map.entry("xMm", 0),
                        Map.entry("zMm", -2000),
                        Map.entry("widthMm", 4800),
                        Map.entry("depthMm", 5200),
                        Map.entry("areaSqMm", 24960000L),
                        Map.entry("floorMaterialId", "mat-tile"),
                        Map.entry("wallFinishMaterialId", "mat-paint")
                )
        );

        Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("title", title);
        map.put("schemaVersion", 1);
        map.put("plotWidthMm", 12000);
        map.put("plotDepthMm", 18000);
        map.put("gridSpacingMm", 250);
        map.put("snapEnabled", true);
        map.put("gridVisible", true);
        map.put("floors", floors);
        map.put("layers", layers);
        map.put("components", components);
        map.put("rooms", rooms);
        if (version != null) {
            map.put("version", version);
        }
        return map;
    }

    private String createOrg(Cookie[] cookies, String name) throws Exception {
        MvcResult orgRes = mockMvc.perform(post("/api/v1/orgs")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "orgType", "BUILDER_DEVELOPER",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "hqBranchName", "HQ Branch",
                                "addressLine1", "Road No 10, Jubilee Hills",
                                "pincode", "500033"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(orgRes.getResponse().getContentAsString()).path("data").path("id").asText();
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
        return res.getResponse().getCookies();
    }
}
