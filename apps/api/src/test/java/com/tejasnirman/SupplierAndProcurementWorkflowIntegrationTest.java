package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class SupplierAndProcurementWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";
    private static final String CEMENT_CATEGORY_ID = "44444444-4444-4444-8444-444444440001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlatformAuthorizationService platformAuthorizationService;

    @Test
    void fullManualSupplierOnboardingDocumentSecurityAndEndToEndProcurementWorkflow() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // 1. Register Buyer, Supplier 1, Unapproved Supplier 2, and Platform Reviewer
        var buyerAuth = registerAndCreateOrg("Deccan Builders " + suffix, "BUILDER_DEVELOPER", "buyer." + suffix + "@tejas.in");
        var supplierAuth = registerAndCreateOrg("Apex Cement Supply " + suffix, "SUPPLIER", "supplier1." + suffix + "@tejas.in");
        var unapprovedAuth = registerAndCreateOrg("Unverified Traders " + suffix, "SUPPLIER", "supplier2." + suffix + "@tejas.in");
        var reviewer = registerUser("Platform Reviewer", "reviewer." + suffix + "@tejas.in");
        platformAuthorizationService.grantRole(reviewer.userId(), "SUPPLIER_REVIEWER");

        // 2. Supplier 1 creates profile draft, uploads GST PDF, and creates unapproved Supplier 2 draft
        mockMvc.perform(put("/api/v1/supplier/profile")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "legalName", "Apex Cement Supply Pvt Ltd",
                                "tradeName", "Apex Cement",
                                "gstin", "36AAACA9999F1Z5",
                                "pan", "AAACA9999F",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "contactEmail", "sales@apexcement.in",
                                "contactPhone", "9876543210",
                                "description", "OPC 53 Grade & RMC supplier in Hyderabad"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("DRAFT"));

        MockMultipartFile gstPdf = new MockMultipartFile(
                "file",
                "gst-certificate.pdf",
                "application/pdf",
                "%PDF-1.4 sample gst document".getBytes(StandardCharsets.UTF_8)
        );
        MvcResult uploadRes = mockMvc.perform(multipart("/api/v1/documents")
                        .file(gstPdf)
                        .param("visibility", "SUPPLIER_ONBOARDING")
                        .cookie(supplierAuth.cookies()))
                .andExpect(status().isCreated())
                .andReturn();
        String fileId = objectMapper.readTree(uploadRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // ACCEPTANCE TEST #8: Unauthorized user (buyer) CANNOT download restricted supplier onboarding document
        mockMvc.perform(get("/api/v1/documents/" + fileId + "/download").cookie(buyerAuth.cookies()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // Supplier attaches document & submits application
        mockMvc.perform(post("/api/v1/supplier/documents")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "documentType", "GST_CERTIFICATE",
                                "fileId", fileId
                        ))))
                .andExpect(status().isCreated());

        MvcResult submitRes = mockMvc.perform(post("/api/v1/supplier/submit")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("summaryNotes", "Initial submission"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("SUBMITTED"))
                .andReturn();
        String supplierProfileId = objectMapper.readTree(submitRes.getResponse().getContentAsString())
                .path("data").path("profile").path("id").asText();

        // Create unapproved Supplier 2 profile in DRAFT
        MvcResult unapprovedProfileRes = mockMvc.perform(put("/api/v1/supplier/profile")
                        .cookie(unapprovedAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "legalName", "Unverified Traders",
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "contactEmail", "unverified@traders.in"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String unapprovedSupplierId = objectMapper.readTree(unapprovedProfileRes.getResponse().getContentAsString())
                .path("data").path("profile").path("id").asText();

        // ACCEPTANCE TEST #2: Unapproved supplier CANNOT publish catalog products
        mockMvc.perform(post("/api/v1/supplier/catalog/products")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "categoryId", CEMENT_CATEGORY_ID,
                                "sku", "OPC53-BAG",
                                "name", "Ultra OPC 53 Cement",
                                "uomCode", "BAG",
                                "gstRate", 28.00,
                                "variants", List.of(Map.of(
                                        "variantSku", "OPC53-50KG",
                                        "unitPrice", 420.00,
                                        "minOrderQty", 50,
                                        "leadTimeDays", 2
                                ))
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SUPPLIER_NOT_APPROVED"));

        // Non-admin user cannot access admin review queue
        mockMvc.perform(get("/api/v1/admin/suppliers").cookie(buyerAuth.cookies()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("PERMISSION_DENIED"));

        // Platform Reviewer can download document, claims review, and requests corrections
        mockMvc.perform(get("/api/v1/documents/" + fileId + "/download").cookie(reviewer.cookies()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/admin/suppliers/" + supplierProfileId + "/claim-review")
                        .cookie(reviewer.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("UNDER_REVIEW"));

        mockMvc.perform(post("/api/v1/admin/suppliers/" + supplierProfileId + "/decision")
                        .cookie(reviewer.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "REQUEST_CORRECTIONS",
                                "checklist", Map.of(
                                        "gstinVerified", true,
                                        "panVerified", false,
                                        "addressVerified", true,
                                        "bankProofVerified", false,
                                        "tradeLicenseVerified", false,
                                        "documentsLegible", true
                                ),
                                "comments", "Please confirm PAN details and resubmit."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("CORRECTIONS_REQUIRED"));

        // Supplier resubmits and Reviewer approves
        mockMvc.perform(post("/api/v1/supplier/submit")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("summaryNotes", "Corrected and resubmitted"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("SUBMITTED"));

        mockMvc.perform(post("/api/v1/admin/suppliers/" + supplierProfileId + "/decision")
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
                                "comments", "All KYC documents verified."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.onboardingStatus").value("APPROVED"));

        // Approved supplier creates & publishes product, price list, warehouse & inventory
        MvcResult prodRes = mockMvc.perform(post("/api/v1/supplier/catalog/products")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "categoryId", CEMENT_CATEGORY_ID,
                                "sku", "OPC53-BAG",
                                "name", "Ultra OPC 53 Cement",
                                "uomCode", "BAG",
                                "gstRate", 18.00,
                                "variants", List.of(Map.of(
                                        "variantSku", "OPC53-50KG",
                                        "unitPrice", 420.00,
                                        "minOrderQty", 50,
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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));

        mockMvc.perform(post("/api/v1/supplier/price-lists")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "cityId", HYDERABAD_CITY_ID,
                                "name", "Hyderabad Q4 Contractor Rate",
                                "validFrom", LocalDate.now().toString(),
                                "items", List.of(Map.of(
                                        "productVariantId", variantId,
                                        "unitPrice", 410.00,
                                        "bulkThresholdQty", 500,
                                        "bulkUnitPrice", 395.00
                                ))
                        ))))
                .andExpect(status().isCreated());

        MvcResult whRes = mockMvc.perform(post("/api/v1/supplier/warehouses")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "cityId", HYDERABAD_CITY_ID,
                                "name", "Patancheru Depot",
                                "addressLine1", "IDA Patancheru, Phase II",
                                "pincode", "502319"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String warehouseId = objectMapper.readTree(whRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(put("/api/v1/supplier/inventory")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "warehouseId", warehouseId,
                                "productVariantId", variantId,
                                "availableQty", 2500.0000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.availableQty").value(2500.0));

        // 3. Buyer creates Project -> BOQ -> edits BOQ qty (auditable!) -> locks BOQ
        MvcResult projRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/projects")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "HYD-PRJ-01",
                                "name", "Kokapet Residential Tower",
                                "cityId", HYDERABAD_CITY_ID,
                                "siteAddress", "Plot 18, Kokapet SEZ Road",
                                "totalBudget", 25000000.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String projectId = objectMapper.readTree(projRes.getResponse().getContentAsString()).path("data").path("id").asText();

        MvcResult boqRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/projects/" + projectId + "/boqs")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Structural Concrete & Masonry BOQ",
                                "sections", List.of(Map.of(
                                        "code", "SEC-STR",
                                        "title", "Substructure & Superstructure",
                                        "items", List.of(Map.of(
                                                "itemCode", "CEM-001",
                                                "description", "OPC 53 Grade Cement Bags",
                                                "categoryId", CEMENT_CATEGORY_ID,
                                                "uomCode", "BAG",
                                                "estimatedQty", 100.0000,
                                                "wastagePercent", 2.00,
                                                "targetUnitRate", 430.00
                                        ))
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode boqNode = objectMapper.readTree(boqRes.getResponse().getContentAsString()).path("data");
        String boqId = boqNode.path("id").asText();
        String boqItemId = boqNode.path("sections").get(0).path("items").get(0).path("id").asText();

        // ACCEPTANCE TEST #7: BOQ quantity changes are auditable
        mockMvc.perform(patch("/api/v1/orgs/" + buyerAuth.orgId() + "/boqs/" + boqId + "/items/" + boqItemId)
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "estimatedQty", 200.0000,
                                "wastagePercent", 3.00,
                                "targetUnitRate", 425.00
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estimatedQty").value(200.0));

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/boqs/" + boqId + "/lock")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("LOCKED"));

        // 4. Buyer creates RFQ: inviting unapproved supplier fails; inviting approved supplier succeeds
        String deadline = OffsetDateTime.now().plusDays(5).toString();
        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/rfqs")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "projectId", projectId,
                                "boqId", boqId,
                                "title", "Cement Supply Tender Batch 1",
                                "submissionDeadline", deadline,
                                "boqItemIds", List.of(boqItemId),
                                "supplierProfileIds", List.of(unapprovedSupplierId)
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SUPPLIER_NOT_APPROVED"));

        MvcResult rfqRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/rfqs")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "projectId", projectId,
                                "boqId", boqId,
                                "title", "Cement Supply Tender Batch 1",
                                "submissionDeadline", deadline,
                                "boqItemIds", List.of(boqItemId),
                                "supplierProfileIds", List.of(supplierProfileId)
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode rfqNode = objectMapper.readTree(rfqRes.getResponse().getContentAsString()).path("data");
        String rfqId = rfqNode.path("id").asText();
        String rfqItemId = rfqNode.path("items").get(0).path("id").asText();

        // Unapproved supplier CANNOT submit quotation
        mockMvc.perform(post("/api/v1/supplier/rfqs/" + rfqId + "/quotations")
                        .cookie(unapprovedAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "validUntil", LocalDate.now().plusDays(15).toString(),
                                "leadTimeDays", 2,
                                "shippingAmount", 1000.00,
                                "items", List.of(Map.of(
                                        "rfqItemId", rfqItemId,
                                        "unitPrice", 390.00,
                                        "taxRate", 18.00,
                                        "quotedQty", 200.0000
                                ))
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SUPPLIER_NOT_APPROVED"));

        // Approved supplier submits Quotation: 200 * 400 = 80,000 + 18% GST (14,400) + 1,600 shipping = 96,000.0000
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/supplier/rfqs/" + rfqId + "/quotations")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "validUntil", LocalDate.now().plusDays(15).toString(),
                                "leadTimeDays", 2,
                                "shippingAmount", 1600.00,
                                "items", List.of(Map.of(
                                        "rfqItemId", rfqItemId,
                                        "productVariantId", variantId,
                                        "unitPrice", 400.00,
                                        "taxRate", 18.00,
                                        "quotedQty", 200.0000
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalAmount").value(96000.0))
                .andReturn();
        String quotationId = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Buyer compares quotes
        mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/rfqs/" + rfqId + "/compare")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].totalAmount").value(96000.0));

        // 5. Buyer creates PO Draft -> ACCEPTANCE TEST #3: Cannot issue PO without required approval
        MvcResult poRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quotationId", quotationId))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode poNode = objectMapper.readTree(poRes.getResponse().getContentAsString()).path("data");
        String poId = poNode.path("id").asText();
        String poItemId = poNode.path("items").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/issue")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("PO_APPROVAL_REQUIRED"));

        // Submit PO for approval -> Approve -> Issue PO
        MvcResult submitPoRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/submit-for-approval")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"))
                .andReturn();
        String approvalId = objectMapper.readTree(submitPoRes.getResponse().getContentAsString())
                .path("data").path("approvalRequestId").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/approvals/" + approvalId + "/decide")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "APPROVE",
                                "comments", "Approved for Kokapet Phase 1 concrete pour"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/issue")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ISSUED"));

        // Verify PO Revision resets approval and enforces re-approval before re-issue
        MvcResult reviseRes = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/revise")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "items", List.of(Map.of(
                                        "poItemId", poItemId,
                                        "orderedQty", 200.0000,
                                        "unitPrice", 400.00
                                )),
                                "shippingAmount", 1600.00,
                                "reason", "Confirming batch 1 delivery terms"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.revisionNumber").value(2))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn();
        assertEquals("DRAFT", objectMapper.readTree(reviseRes.getResponse().getContentAsString()).path("data").path("status").asText());

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/issue")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("PO_APPROVAL_REQUIRED"));

        MvcResult submitPoRev2Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/submit-for-approval")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andReturn();
        String rev2ApprovalId = objectMapper.readTree(submitPoRev2Res.getResponse().getContentAsString())
                .path("data").path("approvalRequestId").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/approvals/" + rev2ApprovalId + "/decide")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "APPROVE",
                                "comments", "Approved revision 2"
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/issue")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ISSUED"));

        // Supplier sees issued PO
        mockMvc.perform(get("/api/v1/supplier/orders").cookie(supplierAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(poId));

        // 6. Partial delivery (120 delivered, 100 accepted + 20 rejected) -> Inspect -> Remaining delivery (100 delivered, 100 accepted)
        MvcResult del1Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/deliveries")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "deliveryNoteNumber", "DN-HYD-101",
                                "items", List.of(Map.of(
                                        "purchaseOrderItemId", poItemId,
                                        "deliveredQty", 120.0000
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode del1Node = objectMapper.readTree(del1Res.getResponse().getContentAsString()).path("data");
        String del1Id = del1Node.path("id").asText();
        String del1ItemId = del1Node.path("items").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/deliveries/" + del1Id + "/inspect")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "notes", "20 bags damaged by moisture",
                                "items", List.of(Map.of(
                                        "deliveryItemId", del1ItemId,
                                        "acceptedQty", 100.0000,
                                        "rejectedQty", 20.0000,
                                        "rejectionReason", "Damaged packaging"
                                ))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inspection.status").value("PARTIAL"));

        MvcResult del2Res = mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/purchase-orders/" + poId + "/deliveries")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "deliveryNoteNumber", "DN-HYD-102",
                                "items", List.of(Map.of(
                                        "purchaseOrderItemId", poItemId,
                                        "deliveredQty", 100.0000
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode del2Node = objectMapper.readTree(del2Res.getResponse().getContentAsString()).path("data");
        String del2Id = del2Node.path("id").asText();
        String del2ItemId = del2Node.path("items").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/deliveries/" + del2Id + "/inspect")
                        .cookie(buyerAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "notes", "All 100 bags intact",
                                "items", List.of(Map.of(
                                        "deliveryItemId", del2ItemId,
                                        "acceptedQty", 100.0000,
                                        "rejectedQty", 0.0000
                                ))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inspection.status").value("PASSED"));

        // 7. Supplier submits Invoice -> Buyer reconciles 3-way match (81,600 subtotal+shipping? Wait: 80,000 + 1,600 = 81,600 + 14,400 tax = 96,000)
        MvcResult invRes = mockMvc.perform(post("/api/v1/supplier/orders/" + poId + "/invoices")
                        .cookie(supplierAuth.cookies())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceNumber", "INV-APEX-" + suffix,
                                "invoiceDate", LocalDate.now().toString(),
                                "subtotalAmount", 81600.00,
                                "taxAmount", 14400.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String invoiceId = objectMapper.readTree(invRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + buyerAuth.orgId() + "/invoices/" + invoiceId + "/reconcile")
                        .cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reconciliationStatus").value("APPROVED_FOR_PAYMENT"));

        // Verify Buyer Audit Log captured BOQ edits, PO approval & issuance, deliveries, inspections, and invoice reconciliation
        mockMvc.perform(get("/api/v1/orgs/" + buyerAuth.orgId() + "/audit-events?size=50").cookie(buyerAuth.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].action", hasItems(
                        "BOQ_CREATED",
                        "BOQ_ITEM_UPDATED",
                        "BOQ_LOCKED",
                        "RFQ_CREATED",
                        "PO_DRAFT_CREATED",
                        "PO_SUBMITTED_FOR_APPROVAL",
                        "PO_APPROVAL_DECIDED",
                        "PO_ISSUED",
                        "DELIVERY_RECORDED",
                        "DELIVERY_INSPECTED",
                        "INVOICE_SUBMITTED",
                        "INVOICE_RECONCILED"
                )));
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
        UUID userId = UUID.fromString(objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("id").asText());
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
        UUID orgId = UUID.fromString(objectMapper.readTree(orgRes.getResponse().getContentAsString())
                .path("data").path("id").asText());
        Cookie[] refreshedCookies = orgRes.getResponse().getCookies();
        return new RegisteredOrg(u.userId(), orgId, refreshedCookies.length > 0 ? refreshedCookies : u.cookies());
    }

    private record RegisteredUser(UUID userId, Cookie[] cookies) {}
    private record RegisteredOrg(UUID userId, UUID orgId, Cookie[] cookies) {}
}
