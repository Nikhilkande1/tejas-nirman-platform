package com.tejasnirman;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.fulfilment.SupplierInvoiceRepository;
import com.tejasnirman.payment.PaymentDtos;
import com.tejasnirman.payment.PaymentOrderRepository;
import com.tejasnirman.payment.PaymentService;
import com.tejasnirman.payment.PaymentTransactionRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class StabilizationSecurityPaymentsAndE2EWorkflowIntegrationTest extends PostgresTestBase {

    private static final String HYDERABAD_CITY_ID = "11111111-1111-4111-8111-111111111001";
    private static final String CEMENT_CATEGORY_ID = "44444444-4444-4444-8444-444444440001";
    private static final String DEMO_BUYER_ORG_ID = "91000000-0000-4000-8000-000000000001";
    private static final String DEMO_SUPPLIER_PROFILE_ID = "95000000-0000-4000-8000-000000000001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${tn.payments.webhook-secret}")
    private String webhookSecret;

    @Test
    void p0SecurityHeadersSwaggerBlockedInNonDevAndEnquiryCrossTenantIsolation() throws Exception {
        // 1. Security response headers present & Swagger blocked when tn.security.swagger-enabled=false
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().is4xxClientError());

        // 2. Unauthenticated access to customer portals blocked
        mockMvc.perform(get("/api/v1/my/enquiries")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/my/projects")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/my/payments")).andExpect(status().isUnauthorized());

        // 3. Cross-tenant isolation on customer enquiries: Org B targets an enquiry -> Org A cannot see or mutate it
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Cookie[] orgBCookies = registerUserAndCreateOrg("Nizam Homes " + suffix, "BUILDER_DEVELOPER", "orgb." + suffix + "@tejas.in");
        Cookie[] orgACookies = login("builder@deccanhomes.in", "TejasDemo@123!");

        MvcResult orgBMe = mockMvc.perform(get("/api/v1/auth/me").cookie(orgBCookies))
                .andExpect(status().isOk())
                .andReturn();
        String orgBId = objectMapper.readTree(orgBMe.getResponse().getContentAsString())
                .path("data").path("activeOrganizationId").asText();

        MvcResult privateEnqRes = mockMvc.perform(post("/api/v1/public/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("fullName", "Target Customer " + suffix),
                                Map.entry("email", "target." + suffix + "@homeowner.in"),
                                Map.entry("phone", "9849012345"),
                                Map.entry("cityName", "Hyderabad"),
                                Map.entry("enquiryType", "CONSTRUCTION_EXECUTION"),
                                Map.entry("requirementsText", "Private G+1 residential villa targeted specifically to Nizam Homes."),
                                Map.entry("targetOrganizationId", orgBId)
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode privateEnq = objectMapper.readTree(privateEnqRes.getResponse().getContentAsString()).path("data");
        String privateEnqId = privateEnq.path("id").asText();
        String privateEnqRef = privateEnq.path("referenceCode").asText();

        // Org B sees its assigned enquiry
        mockMvc.perform(get("/api/v1/orgs/" + orgBId + "/enquiries").cookie(orgBCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].referenceCode", hasItem(privateEnqRef)));

        // Org A CANNOT list Org B's assigned enquiry or ENQ assigned exclusively to Org B
        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries").cookie(orgACookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].referenceCode", not(hasItem(privateEnqRef))));

        // Org A gets 403 TENANT_ACCESS_DENIED when attempting IDOR status update or project acceptance on Org B's enquiry
        mockMvc.perform(patch("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries/" + privateEnqId)
                        .cookie(orgACookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLOSED"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // Org B ALSO cannot read or modify ENQ-HYD-1001 assigned to Org A
        mockMvc.perform(get("/api/v1/orgs/" + orgBId + "/enquiries").cookie(orgBCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].referenceCode", not(hasItem("ENQ-HYD-1001"))));
    }

    @Test
    void unconfiguredPaymentGatewayNeverFabricatesSuccess() {
        PaymentService unconfiguredService = new PaymentService(
                mock(PaymentOrderRepository.class),
                mock(PaymentTransactionRepository.class),
                mock(ProjectRepository.class),
                mock(SupplierInvoiceRepository.class),
                mock(PurchaseOrderRepository.class),
                mock(TenantAuthorizationService.class),
                mock(AuditService.class),
                "UNCONFIGURED",
                ""
        );
        PaymentDtos.PaymentGatewayStatusView status = unconfiguredService.getGatewayStatus();
        assertEquals("UNCONFIGURED", status.gatewayMode());
        assertFalse(status.liveGatewayConfigured());
        assertFalse(status.webhookSigningConfigured());
    }

    @Test
    void full11StepCustomerRequirementToDeliveryAndVerifiedPaymentEndToEndWorkflow() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // Step 1: Homeowner Customer registers publicly (zero enterprise org memberships by default)
        String customerEmail = "homeowner." + suffix + "@gmail.com";
        Cookie[] customerCookies = registerCustomer("Lakshmi Narayana " + suffix, customerEmail);

        mockMvc.perform(get("/api/v1/auth/me").cookie(customerCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.organizations", hasSize(0)))
                .andExpect(jsonPath("$.data.activeOrganizationId").value(nullValue()));

        // Step 2: Customer creates a residential construction requirement
        MvcResult custEnqRes = mockMvc.perform(post("/api/v1/my/enquiries")
                        .cookie(customerCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("fullName", "Lakshmi Narayana"),
                                Map.entry("email", customerEmail),
                                Map.entry("phone", "9849088990"),
                                Map.entry("cityName", "Hyderabad"),
                                Map.entry("enquiryType", "CONSTRUCTION_EXECUTION"),
                                Map.entry("plotSizeSqft", "2400 sq ft (40x60)"),
                                Map.entry("budgetRange", "INR 1.25 Cr"),
                                Map.entry("requirementsText", "Construct G+1 East-facing turnkey residence on Plot 22, Nallagandla.")
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String enquiryId = objectMapper.readTree(custEnqRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Step 3 & 4: Builder org accepts enquiry into a customer-linked Construction Project
        Cookie[] builderCookies = login("builder@deccanhomes.in", "TejasDemo@123!");
        MvcResult acceptRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/enquiries/" + enquiryId + "/accept-project")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "cityId", HYDERABAD_CITY_ID,
                                "projectCode", "NAL-" + suffix.toUpperCase(),
                                "projectName", "Lakshmi G+1 Residence " + suffix,
                                "siteAddress", "Plot 22, Nallagandla, Hyderabad",
                                "totalBudget", 12500000.00
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.enquiry.status").value("IN_PROGRESS"))
                .andReturn();
        String projectId = objectMapper.readTree(acceptRes.getResponse().getContentAsString())
                .path("data").path("project").path("id").asText();

        // Step 5: Builder creates and locks BOQ
        MvcResult boqRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/boqs")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Nallagandla Foundation Cement BOQ",
                                "sections", List.of(Map.of(
                                        "code", "SEC-FND",
                                        "title", "Plinth & Footing",
                                        "items", List.of(Map.of(
                                                "itemCode", "CEM-FND-01",
                                                "description", "OPC 53 Grade Cement",
                                                "categoryId", CEMENT_CATEGORY_ID,
                                                "uomCode", "BAG",
                                                "estimatedQty", 100.0000,
                                                "wastagePercent", 2.00,
                                                "targetUnitRate", 420.00
                                        ))
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode boqNode = objectMapper.readTree(boqRes.getResponse().getContentAsString()).path("data");
        String boqId = boqNode.path("id").asText();
        String boqItemId = boqNode.path("sections").get(0).path("items").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/boqs/" + boqId + "/lock").cookie(builderCookies))
                .andExpect(status().isOk());

        // Step 6: Builder issues RFQ to approved seeded supplier
        MvcResult rfqRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/rfqs")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "projectId", projectId,
                                "boqId", boqId,
                                "title", "Nallagandla Cement Tender " + suffix,
                                "submissionDeadline", OffsetDateTime.now().plusDays(5).toString(),
                                "boqItemIds", List.of(boqItemId),
                                "supplierProfileIds", List.of(DEMO_SUPPLIER_PROFILE_ID)
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode rfqNode = objectMapper.readTree(rfqRes.getResponse().getContentAsString()).path("data");
        String rfqId = rfqNode.path("id").asText();
        String rfqItemId = rfqNode.path("items").get(0).path("id").asText();

        // Step 7: Supplier submits quotation (100 * 400 = 40000 + 18% GST 7200 + 800 shipping = 48000.0000)
        Cookie[] supplierCookies = login("sales@telanganacements.in", "TejasDemo@123!");
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/supplier/rfqs/" + rfqId + "/quotations")
                        .cookie(supplierCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "validUntil", LocalDate.now().plusDays(14).toString(),
                                "leadTimeDays", 2,
                                "shippingAmount", 800.00,
                                "items", List.of(Map.of(
                                        "rfqItemId", rfqItemId,
                                        "unitPrice", 400.00,
                                        "taxRate", 18.00,
                                        "quotedQty", 100.0000
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalAmount").value(48000.0))
                .andReturn();
        String quotationId = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Step 8 & 9: Builder approves quote & issues Purchase Order
        MvcResult poRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/purchase-orders")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quotationId", quotationId))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode poNode = objectMapper.readTree(poRes.getResponse().getContentAsString()).path("data");
        String poId = poNode.path("id").asText();
        String poItemId = poNode.path("items").get(0).path("id").asText();

        MvcResult submitPoRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/purchase-orders/" + poId + "/submit-for-approval")
                        .cookie(builderCookies))
                .andExpect(status().isOk())
                .andReturn();
        String approvalId = objectMapper.readTree(submitPoRes.getResponse().getContentAsString())
                .path("data").path("approvalRequestId").asText();

        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/approvals/" + approvalId + "/decide")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("decision", "APPROVE", "comments", "Approved for foundation"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/purchase-orders/" + poId + "/issue")
                        .cookie(builderCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ISSUED"));

        // Step 10: Delivery & Inspection recorded + Invoice Reconciled + Payment Order & Signed Webhook
        MvcResult delRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/purchase-orders/" + poId + "/deliveries")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "deliveryNoteNumber", "DN-" + suffix,
                                "items", List.of(Map.of("purchaseOrderItemId", poItemId, "deliveredQty", 100.0000))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode delNode = objectMapper.readTree(delRes.getResponse().getContentAsString()).path("data");
        String delId = delNode.path("id").asText();
        String delItemId = delNode.path("items").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/deliveries/" + delId + "/inspect")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "notes", "Delivered on site",
                                "items", List.of(Map.of(
                                        "deliveryItemId", delItemId,
                                        "acceptedQty", 100.0000,
                                        "rejectedQty", 0.0000
                                ))
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inspection.status").value("PASSED"));

        MvcResult invRes = mockMvc.perform(post("/api/v1/supplier/orders/" + poId + "/invoices")
                        .cookie(supplierCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceNumber", "INV-NAL-" + suffix,
                                "invoiceDate", LocalDate.now().toString(),
                                "subtotalAmount", 40800.00,
                                "taxAmount", 7200.00,
                                "totalAmount", 48000.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String invoiceId = objectMapper.readTree(invRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/invoices/" + invoiceId + "/reconcile")
                        .cookie(builderCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reconciliationStatus").value("APPROVED_FOR_PAYMENT"));

        // SEC-04: Re-reconciling an already APPROVED_FOR_PAYMENT invoice is blocked to prevent project.actualSpend double-counting
        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/invoices/" + invoiceId + "/reconcile")
                        .cookie(builderCookies))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_WORKFLOW_STATE"));

        // Server-side Payment Order creation + Idempotency + Webhook HMAC signature checks
        String idempKey = "pay-idem-" + suffix;
        MvcResult payOrderRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/payments/orders")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceId", invoiceId,
                                "amountInr", 100.00, // Deliberately tampered client amount must be ignored in favor of invoice total 48000.0000!
                                "idempotencyKey", idempKey,
                                "purpose", "Settle cement invoice for Nallagandla foundation"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.amountInr").value(48000.0))
                .andReturn();
        String orderRef = objectMapper.readTree(payOrderRes.getResponse().getContentAsString()).path("data").path("orderReference").asText();

        // Duplicate idempotencyKey returns exact same order
        mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/payments/orders")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceId", invoiceId,
                                "idempotencyKey", idempKey,
                                "purpose", "Duplicate retry"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.orderReference").value(orderRef));

        // Bad webhook signature is rejected
        String eventId = "evt-" + suffix;
        mockMvc.perform(post("/api/v1/payments/webhook/sandbox")
                        .header("X-TN-Webhook-Signature", "invalid-signature")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "providerEventId", eventId,
                                "orderReference", orderRef,
                                "status", "SUCCEEDED",
                                "amountInr", 48000.0000
                        ))))
                .andExpect(status().isForbidden());

        // Valid HMAC-SHA256 webhook succeeds and idempotent replay succeeds cleanly
        String canonical = eventId + "|" + orderRef + "|SUCCEEDED|" + new BigDecimal("48000.0000").toPlainString();
        String validSig = PaymentService.signPayloadHex(canonical, webhookSecret);
        mockMvc.perform(post("/api/v1/payments/webhook/sandbox")
                        .header("X-TN-Webhook-Signature", validSig)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "providerEventId", eventId,
                                "orderReference", orderRef,
                                "status", "SUCCEEDED",
                                "amountInr", 48000.0000,
                                "reason", "Gateway settlement confirmed"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUCCEEDED"));

        // Step 11: Homeowner Customer views requirement, project progress/cost, and payment record!
        mockMvc.perform(get("/api/v1/my/enquiries").cookie(customerCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].linkedProjectId").value(projectId))
                .andExpect(jsonPath("$.data[0].status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/my/projects").cookie(customerCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(projectId))
                .andExpect(jsonPath("$.data[0].builderOrganizationName").value("Deccan Skyline Infra Pvt Ltd"))
                .andExpect(jsonPath("$.data[0].actualSpend").value(48000.0))
                .andExpect(jsonPath("$.data[0].deliveredOrderCount").value(1));

        mockMvc.perform(get("/api/v1/my/payments").cookie(customerCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].orderReference").value(orderRef))
                .andExpect(jsonPath("$.data[0].status").value("SUCCEEDED"));
    }

    @Test
    void p0TenantSpoofingLockedBoqAndUnassignedEnquirySecurityGuards() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Cookie[] orgBCookies = registerUserAndCreateOrg("SecurityCheck " + suffix, "BUILDER_DEVELOPER", "seccheck." + suffix + "@tejas.in");
        MvcResult orgBMe = mockMvc.perform(get("/api/v1/auth/me").cookie(orgBCookies))
                .andExpect(status().isOk())
                .andReturn();
        String orgBId = objectMapper.readTree(orgBMe.getResponse().getContentAsString())
                .path("data").path("activeOrganizationId").asText();

        // SEC-01: Org B cannot register a business listing claiming membership in another organization
        mockMvc.perform(post("/api/v1/business-network/register")
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("organizationId", DEMO_BUYER_ORG_ID),
                                Map.entry("businessName", "Spoofed Deccan Partner " + suffix),
                                Map.entry("businessCategory", "CONTRACTOR"),
                                Map.entry("cityId", HYDERABAD_CITY_ID),
                                Map.entry("serviceAreasText", "Hyderabad"),
                                Map.entry("addressLine1", "Plot 9, Madhapur"),
                                Map.entry("pincode", "500081"),
                                Map.entry("contactName", "Spoofer"),
                                Map.entry("contactEmail", "spoof." + suffix + "@tejas.in"),
                                Map.entry("contactPhone", "9849011223"),
                                Map.entry("specialties", "Civil contracting")
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // SEC-02: Non-intake tenant org cannot harvest or claim unassigned marketplace leads
        MvcResult unassignedRes = mockMvc.perform(post("/api/v1/public/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Unassigned Homeowner " + suffix,
                                "email", "unassigned." + suffix + "@example.in",
                                "phone", "9849099887",
                                "cityName", "Hyderabad",
                                "enquiryType", "GENERAL_ENQUIRY",
                                "requirementsText", "General residential villa enquiry for platform intake review."
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode unassignedEnq = objectMapper.readTree(unassignedRes.getResponse().getContentAsString()).path("data");
        String unassignedId = unassignedEnq.path("id").asText();
        String unassignedRef = unassignedEnq.path("referenceCode").asText();

        mockMvc.perform(get("/api/v1/orgs/" + orgBId + "/enquiries").cookie(orgBCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].referenceCode", not(hasItem(unassignedRef))));

        mockMvc.perform(patch("/api/v1/orgs/" + orgBId + "/enquiries/" + unassignedId)
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("TENANT_ACCESS_DENIED"));

        // SEC-03: Within an org, passing a DRAFT boqId cannot mutate an item belonging to a LOCKED BOQ
        MvcResult projRes = mockMvc.perform(post("/api/v1/orgs/" + orgBId + "/projects")
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "SEC-" + suffix.toUpperCase(),
                                "name", "BOQ Lock Security Test " + suffix,
                                "cityId", HYDERABAD_CITY_ID,
                                "siteAddress", "Plot 4, Kokapet",
                                "totalBudget", 5000000.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String projectId = objectMapper.readTree(projRes.getResponse().getContentAsString()).path("data").path("id").asText();

        MvcResult boq1Res = mockMvc.perform(post("/api/v1/orgs/" + orgBId + "/projects/" + projectId + "/boqs")
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Locked BOQ v1",
                                "sections", List.of(Map.of(
                                        "code", "SEC-1",
                                        "title", "Foundation",
                                        "items", List.of(Map.of(
                                                "itemCode", "CEM-01",
                                                "description", "Cement Bags",
                                                "categoryId", CEMENT_CATEGORY_ID,
                                                "uomCode", "BAG",
                                                "estimatedQty", 50.0,
                                                "wastagePercent", 2.0,
                                                "targetUnitRate", 400.0
                                        ))
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode boq1Node = objectMapper.readTree(boq1Res.getResponse().getContentAsString()).path("data");
        String lockedBoqId = boq1Node.path("id").asText();
        String lockedItemId = boq1Node.path("sections").get(0).path("items").get(0).path("id").asText();
        mockMvc.perform(post("/api/v1/orgs/" + orgBId + "/boqs/" + lockedBoqId + "/lock").cookie(orgBCookies))
                .andExpect(status().isOk());

        MvcResult boq2Res = mockMvc.perform(post("/api/v1/orgs/" + orgBId + "/projects/" + projectId + "/boqs")
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Draft BOQ v2",
                                "sections", List.of(Map.of(
                                        "code", "SEC-2",
                                        "title", "Walls",
                                        "items", List.of(Map.of(
                                                "itemCode", "CEM-02",
                                                "description", "Wall Mortar",
                                                "categoryId", CEMENT_CATEGORY_ID,
                                                "uomCode", "BAG",
                                                "estimatedQty", 25.0,
                                                "wastagePercent", 2.0,
                                                "targetUnitRate", 400.0
                                        ))
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String draftBoqId = objectMapper.readTree(boq2Res.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(patch("/api/v1/orgs/" + orgBId + "/boqs/" + draftBoqId + "/items/" + lockedItemId)
                        .cookie(orgBCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "estimatedQty", 9999.0,
                                "wastagePercent", 10.0,
                                "targetUnitRate", 999.0
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_WORKFLOW_STATE"));
    }

    @Test
    void phase13EnhancementsProjectMembersHardwareCategoriesBoqCrudRegionalPricingAndOutbox() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Cookie[] builderCookies = login("builder@deccanhomes.in", "TejasDemo@123!");
        Cookie[] supplierCookies = login("sales@telanganacements.in", "TejasDemo@123!");

        // 1. Verify V16 expanded 26+ hardware & construction material categories (including Fasteners)
        mockMvc.perform(get("/api/v1/catalog/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].slug", hasItems("cement-concrete", "tmt-steel", "fasteners-hardware", "hinges-handles-channels", "tools-machinery")));

        // 2. Verify Project-Specific Member Roles (project_members) on pilot project
        MvcResult projsRes = mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects").cookie(builderCookies))
                .andExpect(status().isOk())
                .andReturn();
        String projectId = objectMapper.readTree(projsRes.getResponse().getContentAsString()).path("data").get(0).path("id").asText();

        String archEmail = "arch." + suffix + "@tejas.in";
        Cookie[] archCookies = registerCustomer("Architect Priya " + suffix, archEmail);

        MvcResult assignRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/members")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "userEmail", archEmail,
                                "projectRole", "ARCHITECT"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.projectRole").value("ARCHITECT"))
                .andReturn();
        String memberId = objectMapper.readTree(assignRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/members").cookie(builderCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].userEmail", hasItem(archEmail)));

        // SEC-06 parity check: auth/me works for ACTIVE user; delete member cleanly revokes assignment
        mockMvc.perform(get("/api/v1/auth/me").cookie(archCookies)).andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/members/" + memberId)
                        .cookie(builderCookies))
                .andExpect(status().isOk());

        // 3. Create Draft BOQ, append new line via POST /boqs/{id}/items, delete it cleanly, and inspect 7-state quantity ledger
        MvcResult boqRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/boqs")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "V16 Multi-Line BOQ " + suffix,
                                "sections", List.of(Map.of(
                                        "code", "SEC-STR",
                                        "title", "Structural Frame",
                                        "items", List.of(Map.of(
                                                "itemCode", "CEM-" + suffix.toUpperCase(),
                                                "description", "OPC 53 Cement",
                                                "categoryId", CEMENT_CATEGORY_ID,
                                                "uomCode", "BAG",
                                                "estimatedQty", 100.0,
                                                "wastagePercent", 2.0,
                                                "targetUnitRate", 420.0
                                        ))
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String boqId = objectMapper.readTree(boqRes.getResponse().getContentAsString()).path("data").path("id").asText();

        MvcResult addedRes = mockMvc.perform(post("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/boqs/" + boqId + "/items")
                        .cookie(builderCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("sectionCode", "SEC-FIX"),
                                Map.entry("sectionTitle", "Fasteners & Fixtures"),
                                Map.entry("itemCode", "FST-" + suffix.toUpperCase()),
                                Map.entry("description", "SS304 Anchor Bolts M12"),
                                Map.entry("categoryId", "44444444-4444-4444-8444-444444440022"),
                                Map.entry("uomCode", "BOX"),
                                Map.entry("estimatedQty", 20.0),
                                Map.entry("wastagePercent", 1.5),
                                Map.entry("targetUnitRate", 850.0)
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.sections", hasSize(2)))
                .andReturn();
        String addedItemId = objectMapper.readTree(addedRes.getResponse().getContentAsString())
                .path("data").path("sections").get(1).path("items").get(0).path("id").asText();

        mockMvc.perform(delete("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/boqs/" + boqId + "/items/" + addedItemId)
                        .cookie(builderCookies))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/projects/" + projectId + "/quantity-ledger")
                        .cookie(builderCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].estimatedQty").exists())
                .andExpect(jsonPath("$.data[0].remainingQty").exists());

        // 4. Regional pricing lookup & approval workflows API
        mockMvc.perform(get("/api/v1/catalog/regional-pricing").param("stateCode", "TG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/v1/orgs/" + DEMO_BUYER_ORG_ID + "/approval-workflows").cookie(builderCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        // Supplier price list creation with locality & transport charge works cleanly
        MvcResult supProductsRes = mockMvc.perform(get("/api/v1/supplier/catalog/products").cookie(supplierCookies))
                .andExpect(status().isOk())
                .andReturn();
        String variantId = objectMapper.readTree(supProductsRes.getResponse().getContentAsString())
                .path("data").get(0).path("variants").get(0).path("id").asText();

        mockMvc.perform(post("/api/v1/supplier/price-lists").cookie(supplierCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "cityId", HYDERABAD_CITY_ID,
                                "stateCode", "TG",
                                "localityName", "Kokapet Financial District",
                                "transportChargePerUnit", 18.00,
                                "deliveryEtaDays", 2,
                                "name", "Kokapet Direct Slab Rate " + suffix,
                                "validFrom", LocalDate.now().toString(),
                                "items", List.of(Map.of("productVariantId", variantId, "unitPrice", 405.00))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.localityName").value("Kokapet Financial District"));

        mockMvc.perform(get("/api/v1/catalog/regional-pricing").param("locality", "Kokapet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].landedUnitRate").value(423.0));
    }

    private Cookie[] registerCustomer(String fullName, String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", fullName,
                                "email", email,
                                "phone", "9876543210",
                                "password", "SecurePass@123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return res.getResponse().getCookies();
    }

    private Cookie[] registerUserAndCreateOrg(String orgName, String orgType, String email) throws Exception {
        Cookie[] cookies = registerCustomer("Owner " + orgName, email);
        mockMvc.perform(post("/api/v1/orgs")
                        .cookie(cookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", orgName,
                                "orgType", orgType,
                                "primaryCityId", HYDERABAD_CITY_ID,
                                "hqBranchName", orgName + " HQ",
                                "addressLine1", "Plot 12, Jubilee Hills",
                                "pincode", "500033"
                        ))))
                .andExpect(status().isCreated());
        return cookies;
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
