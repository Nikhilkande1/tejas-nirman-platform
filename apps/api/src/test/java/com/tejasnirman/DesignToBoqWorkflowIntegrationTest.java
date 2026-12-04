package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tejasnirman.authorization.PlatformAuthorizationService;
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
import java.time.OffsetDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class DesignToBoqWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";
    private static final String MASONRY_CATEGORY_ID = "44444444-4444-4444-8444-444444440004";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlatformAuthorizationService platformAuthorizationService;

    @Test
    void full3DToBoqMappingSyncPreservesApprovedBoqsAndPurchaseOrders() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // 1. Setup Buyer, Approved Supplier (with published AAC Block product), Reviewer & Project
        var buyerAuth = registerAndCreateOrg("Nirman Estates " + suffix, "BUILDER_DEVELOPER", "buyer.boq." + suffix + "@tejas.in");
        var supplierAuth = registerAndCreateOrg("Deccan Blocks " + suffix, "SUPPLIER", "sup.boq." + suffix + "@tejas.in");
        var reviewer = registerUser("Reviewer BOQ", "rev.boq." + suffix + "@tejas.in");
        platformAuthorizationService.grantRole(reviewer.userId(), "SUPPLIER_REVIEWER");

        var approvedSupplier = approveSupplierWithCatalogProduct(supplierAuth, reviewer, suffix);

        MvcResult projRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/projects")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "PRJ-3D-" + suffix.toUpperCase(),
                                "name", "Kokapet Residence 3D-to-BOQ",
                                "cityId", HYDERABAD_CITY_ID,
                                "siteAddress", "Plot 19, Kokapet, Hyderabad",
                                "totalBudget", 12000000.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String projectId = objectMapper.readTree(projRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // 2. Create Starter 3D Design linked to Project
        Map<String, Object> starterPayload = buildDesignPayload("Kokapet Villa Model", approvedSupplier.productId(), "mat_aac_block", null);
        MvcResult designRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/designs")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Kokapet Villa Model",
                                "projectId", projectId,
                                "plotWidthMm", 12000,
                                "plotDepthMm", 15000,
                                "initialModel", starterPayload
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode designData = objectMapper.readTree(designRes.getResponse().getContentAsString()).path("data");
        String designId = designData.path("id").asText();
        long designLockVersion = designData.path("version").asLong();

        // 3. Initial 3D-to-BOQ Takeoff Sync (Masonry Walls, RCC Slab, Door, Fixture with wastage & unit)
        Map<String, Object> syncReqV1 = Map.of(
                "projectId", projectId,
                "boqTitle", "Kokapet 3D Takeoff",
                "triggerReason", "INITIAL_TAKEOFF",
                "createNewBoqVersion", false,
                "lines", List.of(
                        Map.ofEntries(
                                Map.entry("sourceKey", "masonry"),
                                Map.entry("sectionCode", "SEC-MAS"),
                                Map.entry("sectionTitle", "Masonry & Partitions"),
                                Map.entry("itemCode", "DES-MAS-01"),
                                Map.entry("description", "Indicative Net AAC Wall Masonry (from 3D Model v1)"),
                                Map.entry("categorySlug", "masonry-blocks"),
                                Map.entry("uomCode", "SQM"),
                                Map.entry("estimatedQty", 25.0000),
                                Map.entry("wastagePercent", 5.00),
                                Map.entry("targetUnitRate", 1450.00),
                                Map.entry("mappedProductId", approvedSupplier.productId()),
                                Map.entry("sourceComponentIds", List.of("wall-north"))
                        ),
                        Map.ofEntries(
                                Map.entry("sourceKey", "fixture-san"),
                                Map.entry("sectionCode", "SEC-FIX"),
                                Map.entry("sectionTitle", "Configured Fixtures"),
                                Map.entry("itemCode", "DES-FIX-01"),
                                Map.entry("description", "Indicative Sanitary Fixture Pack"),
                                Map.entry("categorySlug", "plumbing-sanitary"),
                                Map.entry("uomCode", "UNIT"),
                                Map.entry("estimatedQty", 2.0000),
                                Map.entry("wastagePercent", 2.00),
                                Map.entry("targetUnitRate", 12500.00),
                                Map.entry("sourceComponentIds", List.of("fix-wc-1"))
                        )
                )
        );

        MvcResult boqSyncV1Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/designs/" + designId + "/boq-sync")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(syncReqV1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.versionNumber").value(1))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.sourceDesignId").value(designId))
                .andExpect(jsonPath("$.data.sourceDesignVersionNumber").value(1))
                .andExpect(jsonPath("$.data.notes", containsString("Indicative estimate only")))
                .andExpect(jsonPath("$.data.sections[*].items[*].estimate", everyItem(is(true))))
                .andReturn();

        JsonNode boqV1 = objectMapper.readTree(boqSyncV1Res.getResponse().getContentAsString()).path("data");
        String boqV1Id = boqV1.path("id").asText();
        String masonryBoqV1ItemId = boqV1.path("sections").get(0).path("items").get(0).path("id").asText();
        assertEquals(approvedSupplier.productId(), boqV1.path("sections").get(0).path("items").get(0).path("mappedProductId").asText());

        // 4. Lock/Approve BOQ v1, Issue RFQ from selected line (masonry only), Quote, Approve & Issue PO 1
        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/boqs/" + boqV1Id + "/lock")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("LOCKED"));

        MvcResult rfq1Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/rfqs")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "projectId", projectId,
                                "boqId", boqV1Id,
                                "title", "Masonry Tender From 3D BOQ v1",
                                "submissionDeadline", OffsetDateTime.now().plusDays(5).toString(),
                                "boqItemIds", List.of(masonryBoqV1ItemId),
                                "supplierProfileIds", List.of(approvedSupplier.profileId())
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andReturn();
        JsonNode rfq1Node = objectMapper.readTree(rfq1Res.getResponse().getContentAsString()).path("data");
        String rfq1Id = rfq1Node.path("id").asText();
        String rfq1ItemId = rfq1Node.path("items").get(0).path("id").asText();

        MvcResult quote1Res = mockMvc.perform(post("/api/v1/supplier/rfqs/" + rfq1Id + "/quotations")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "validUntil", LocalDate.now().plusDays(14).toString(),
                                "leadTimeDays", 3,
                                "shippingAmount", 500.00,
                                "items", List.of(Map.of(
                                        "rfqItemId", rfq1ItemId,
                                        "productVariantId", approvedSupplier.variantId(),
                                        "unitPrice", 1400.00,
                                        "taxRate", 18.00,
                                        "quotedQty", 25.0000
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String quote1Id = objectMapper.readTree(quote1Res.getResponse().getContentAsString()).path("data").path("id").asText();

        MvcResult po1Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quotationId", quote1Id))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode po1Node = objectMapper.readTree(po1Res.getResponse().getContentAsString()).path("data");
        String po1Id = po1Node.path("id").asText();
        double po1Total = po1Node.path("totalAmount").asDouble();

        MvcResult submitPoRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + po1Id + "/submit-for-approval")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andReturn();
        String approvalId = objectMapper.readTree(submitPoRes.getResponse().getContentAsString())
                .path("data").path("approvalRequestId").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/approvals/" + approvalId + "/decide")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "APPROVE",
                                "comments", "Approved masonry batch from BOQ v1"
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + po1Id + "/issue")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ISSUED"));

        // 5. Modify wall material & BOQ item mapping in 3D Design, snapshot Design v2, and trigger recalculation sync
        ObjectNode updatedDesignPayload = objectMapper.valueToTree(
                buildDesignPayload("Kokapet Villa Model", approvedSupplier.productId(), "mat_brick_masonry", masonryBoqV1ItemId)
        );
        updatedDesignPayload.put("version", designLockVersion);
        ((ObjectNode) updatedDesignPayload.path("components").get(1).path("dimensionsMm")).put("width", 12000);

        mockMvc.perform(put("/api/v1/orgs/" + buyerAuth.orgId() + "/designs/" + designId)
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDesignPayload)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/designs/" + designId + "/versions")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("label", "Wider North Wall + Brick Change"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value(2));

        // Recalculated quantities synced -> MUST create BOQ v2 and leave BOQ v1 + PO 1 completely preserved
        Map<String, Object> syncReqV2 = Map.of(
                "projectId", projectId,
                "boqTitle", "Kokapet 3D Takeoff",
                "triggerReason", "RECALCULATION",
                "createNewBoqVersion", false,
                "lines", List.of(
                        Map.ofEntries(
                                Map.entry("sourceKey", "masonry"),
                                Map.entry("sectionCode", "SEC-MAS"),
                                Map.entry("sectionTitle", "Masonry & Partitions"),
                                Map.entry("itemCode", "DES-MAS-01"),
                                Map.entry("description", "Indicative Net Clay Brick Masonry (from 3D Model v2)"),
                                Map.entry("categorySlug", "masonry-blocks"),
                                Map.entry("uomCode", "SQM"),
                                Map.entry("estimatedQty", 37.5000),
                                Map.entry("wastagePercent", 8.00),
                                Map.entry("targetUnitRate", 1650.00),
                                Map.entry("mappedProductId", approvedSupplier.productId()),
                                Map.entry("sourceComponentIds", List.of("wall-north"))
                        )
                )
        );

        MvcResult boqSyncV2Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/designs/" + designId + "/boq-sync")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(syncReqV2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.versionNumber").value(2))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.sourceDesignVersionNumber").value(2))
                .andExpect(jsonPath("$.data.sections[0].items[0].estimatedQty").value(37.5))
                .andReturn();
        String boqV2Id = objectMapper.readTree(boqSyncV2Res.getResponse().getContentAsString()).path("data").path("id").asText();
        assertNotEquals(boqV1Id, boqV2Id);

        // 6. Verify Previous Approved BOQ v1 & PO 1 were NOT corrupted
        MvcResult allBoqsRes = mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/boqs?projectId=" + projectId)
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andReturn();
        JsonNode boqsList = objectMapper.readTree(allBoqsRes.getResponse().getContentAsString()).path("data");
        JsonNode reloadedV1 = boqsList.get(1);
        assertEquals(1, reloadedV1.path("versionNumber").asInt());
        assertEquals("LOCKED", reloadedV1.path("status").asText());
        assertEquals(25.0, reloadedV1.path("sections").get(0).path("items").get(0).path("estimatedQty").asDouble(), 0.001);

        mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id=='" + po1Id + "')].status", hasItem("ISSUED")))
                .andExpect(jsonPath("$.data[?(@.id=='" + po1Id + "')].totalAmount", hasItem(po1Total)))
                .andExpect(jsonPath("$.data[?(@.id=='" + po1Id + "')].items[0].orderedQty", hasItem(25.0)));

        // 7. Verify Sync History and Audit Events tracked design version, material change, mapping change & sync
        mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/designs/" + designId + "/boq-sync-history")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].triggerReason").value("RECALCULATION"))
                .andExpect(jsonPath("$.data[0].boqVersionNumber").value(2))
                .andExpect(jsonPath("$.data[1].boqVersionNumber").value(1));

        mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/audit-events?size=50").cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].action", hasItems(
                        "DESIGN_COMPONENT_MATERIAL_CHANGED",
                        "DESIGN_COMPONENT_MAPPING_CHANGED",
                        "DESIGN_BOQ_SYNCED"
                )));
    }

    private Map<String, Object> buildDesignPayload(
            String title,
            String mappedProductId,
            String wallMaterialId,
            String mappedBoqItemId
    ) {
        List<Map<String, Object>> floors = List.of(
                Map.of("id", "floor-gf", "name", "Ground Floor", "levelIndex", 0, "elevationMm", 0, "floorToFloorHeightMm", 3200, "slabThicknessMm", 200)
        );
        List<Map<String, Object>> layers = List.of(
                Map.of("id", "layer-slab", "layerKey", "slabs", "name", "Slabs", "parentLayerKey", "floors", "sortOrder", 1, "visible", true, "locked", false),
                Map.of("id", "layer-wall", "layerKey", "external_walls", "name", "External Walls", "parentLayerKey", "floors", "sortOrder", 2, "visible", true, "locked", false),
                Map.of("id", "layer-plumb", "layerKey", "plumbing", "name", "Plumbing Components", "parentLayerKey", "floors", "sortOrder", 3, "visible", true, "locked", false)
        );

        Map<String, Object> wallMeta = new LinkedHashMap<>();
        wallMeta.put("wastagePercent", 5.0);
        wallMeta.put("mappedCatalogCategorySlug", "masonry-blocks");
        wallMeta.put("mappedCatalogProductId", mappedProductId);
        wallMeta.put("mappedCatalogProductName", "Apex AAC Block 200mm");
        if (mappedBoqItemId != null) {
            wallMeta.put("mappedBoqItemId", mappedBoqItemId);
            wallMeta.put("mappedBoqItemCode", "DES-MAS-01");
        }
        wallMeta.put("unitOverride", "SQM");

        List<Map<String, Object>> components = List.of(
                Map.ofEntries(
                        Map.entry("id", "slab-gf"),
                        Map.entry("name", "Plinth Slab"),
                        Map.entry("componentType", "SLAB"),
                        Map.entry("layerKey", "slabs"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 8000, "height", 200, "depth", 9000)),
                        Map.entry("materialId", "mat_concrete_m25"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("attachedToFloorElevation", true)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 3.0))
                ),
                Map.ofEntries(
                        Map.entry("id", "wall-north"),
                        Map.entry("name", "North Wall"),
                        Map.entry("componentType", "WALL"),
                        Map.entry("layerKey", "external_walls"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 0, "y", 200, "z", -4500)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 8000, "height", 3000, "depth", 230)),
                        Map.entry("materialId", wallMaterialId),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("attachedToFloorElevation", true)),
                        Map.entry("quantityMetadata", wallMeta)
                ),
                Map.ofEntries(
                        Map.entry("id", "fix-wc-1"),
                        Map.entry("name", "Sanitary Fixture"),
                        Map.entry("componentType", "FIXTURE"),
                        Map.entry("layerKey", "plumbing"),
                        Map.entry("floorId", "floor-gf"),
                        Map.entry("positionMm", Map.of("x", 1000, "y", 200, "z", 1000)),
                        Map.entry("rotationDeg", Map.of("x", 0, "y", 0, "z", 0)),
                        Map.entry("dimensionsMm", Map.of("width", 650, "height", 800, "depth", 550)),
                        Map.entry("materialId", "mat_sanitary_ceramic"),
                        Map.entry("visible", true),
                        Map.entry("locked", false),
                        Map.entry("schemaVersion", 1),
                        Map.entry("constraints", Map.of("attachedToFloorElevation", true)),
                        Map.entry("quantityMetadata", Map.of("wastagePercent", 2.0, "unitOverride", "UNIT"))
                )
        );

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("title", title);
        map.put("schemaVersion", 1);
        map.put("plotWidthMm", 12000);
        map.put("plotDepthMm", 15000);
        map.put("gridSpacingMm", 500);
        map.put("snapEnabled", true);
        map.put("gridVisible", true);
        map.put("floors", floors);
        map.put("layers", layers);
        map.put("components", components);
        map.put("rooms", List.of());
        return map;
    }

    private ApprovedSupplierInfo approveSupplierWithCatalogProduct(
            RegisteredOrg supplierAuth,
            RegisteredUser reviewer,
            String suffix
    ) throws Exception {
        mockMvc.perform(put("/api/v1/supplier/profile")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "legalName", "Deccan Blocks Pvt Ltd",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "contactEmail", "sales@deccanblocks.in"
                        ))))
                .andExpect(status().isOk());

        MockMultipartFile docFile = new MockMultipartFile(
                "file", "license.pdf", "application/pdf", "%PDF-1.4 sample".getBytes(StandardCharsets.UTF_8)
        );
        MvcResult upRes = mockMvc.perform(multipart("/api/v1/documents")
                        .file(docFile)
                        .param("visibility", "SUPPLIER_ONBOARDING")
                        .cookie(supplierAuth.cookies()))
                .andExpect(status().isCreated())
                .andReturn();
        String fileId = objectMapper.readTree(upRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/supplier/documents")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("documentType", "GST_CERTIFICATE", "fileId", fileId))))
                .andExpect(status().isCreated());

        MvcResult subRes = mockMvc.perform(post("/api/v1/supplier/submit")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("summaryNotes", "Ready for approval"))))
                .andExpect(status().isOk())
                .andReturn();
        String profileId = objectMapper.readTree(subRes.getResponse().getContentAsString()).path("data").path("profile").path("id").asText();

        mockMvc.perform(post("/api/v1/admin/suppliers/" + profileId + "/claim-review").cookie(reviewer.cookies()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/admin/suppliers/" + profileId + "/decision")
                        .cookie(reviewer.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "APPROVE",
                                "checklist", Map.of(
                                        "gstinVerified", true,
                                        "panVerified", true,
                                        "addressVerified", true,
                                        "bankProofVerified", true,
                                        "tradeLicenseVerified", true,
                                        "documentsLegible", true
                                ),
                                "comments", "Approved for Hyderabad masonry supply"
                        ))))
                .andExpect(status().isOk());

        MvcResult prodRes = mockMvc.perform(post("/api/v1/supplier/catalog/products")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "categoryId", MASONRY_CATEGORY_ID,
                                "sku", "AAC-200-" + suffix,
                                "name", "Apex AAC Block 200mm",
                                "uomCode", "SQM",
                                "gstRate", 18.00,
                                "variants", List.of(Map.of(
                                        "variantSku", "AAC-200-V1",
                                        "unitPrice", 1400.00,
                                        "minOrderQty", 1,
                                        "leadTimeDays", 2
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode prodNode = objectMapper.readTree(prodRes.getResponse().getContentAsString()).path("data");
        String productId = prodNode.path("id").asText();
        String variantId = prodNode.path("variants").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/supplier/catalog/products/" + productId + "/publish")
                        .cookie(supplierAuth.cookies()))
                .andExpect(status().isOk());

        return new ApprovedSupplierInfo(profileId, productId, variantId);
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
        return new RegisteredUser(userId, res.getResponse().getCookies());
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

    private record RegisteredUser(UUID userId, Cookie[] cookies) {}
    private record RegisteredOrg(UUID userId, UUID orgId, Cookie[] cookies) {}
    private record ApprovedSupplierInfo(String profileId, String productId, String variantId) {}
}
