package com.tejasnirman.payment;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.fulfilment.SupplierInvoiceEntity;
import com.tejasnirman.fulfilment.SupplierInvoiceRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    private final PaymentOrderRepository orderRepository;
    private final PaymentTransactionRepository txRepository;
    private final ProjectRepository projectRepository;
    private final SupplierInvoiceRepository invoiceRepository;
    private final PurchaseOrderRepository poRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;
    private final String gatewayMode;
    private final String webhookSecret;

    public PaymentService(
            PaymentOrderRepository orderRepository,
            PaymentTransactionRepository txRepository,
            ProjectRepository projectRepository,
            SupplierInvoiceRepository invoiceRepository,
            PurchaseOrderRepository poRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService,
            @Value("${tn.payments.gateway-mode:UNCONFIGURED}") String gatewayMode,
            @Value("${tn.payments.webhook-secret:}") String webhookSecret
    ) {
        this.orderRepository = orderRepository;
        this.txRepository = txRepository;
        this.projectRepository = projectRepository;
        this.invoiceRepository = invoiceRepository;
        this.poRepository = poRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
        this.gatewayMode = normalizeGatewayMode(gatewayMode);
        this.webhookSecret = webhookSecret != null ? webhookSecret.trim() : "";
    }

    public PaymentDtos.PaymentGatewayStatusView getGatewayStatus() {
        boolean webhookConfigured = webhookSecret.length() >= 32;
        boolean liveConfigured = "RAZORPAY".equals(gatewayMode) && webhookConfigured;
        String notice = switch (gatewayMode) {
            case "UNCONFIGURED" ->
                    "No external payment gateway credentials configured. Payment orders are logged as GATEWAY_UNAVAILABLE and will not simulate settlement.";
            case "HMAC_SANDBOX" ->
                    "Signed test-mode ledger active (HMAC-SHA256 webhook verification required). No real bank settlement occurs.";
            default ->
                    "Live payment gateway active with signed webhook verification.";
        };
        return new PaymentDtos.PaymentGatewayStatusView(gatewayMode, liveConfigured, webhookConfigured, notice);
    }

    @Transactional(readOnly = true)
    public List<PaymentDtos.PaymentOrderView> listOrgPaymentOrders(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return mapOrders(orderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId));
    }

    @Transactional(readOnly = true)
    public List<PaymentDtos.PaymentOrderView> listCustomerPaymentOrders(UUID customerUserId) {
        return mapOrders(orderRepository.findByCustomerUserIdOrderByCreatedAtDesc(customerUserId));
    }

    @Transactional
    public PaymentDtos.PaymentOrderView createPaymentOrder(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            PaymentDtos.CreatePaymentOrderRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        String idempotencyKey = req.idempotencyKey().trim();

        Optional<PaymentOrderEntity> existingOpt = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existingOpt.isPresent()) {
            PaymentOrderEntity existing = existingOpt.get();
            if (!existing.getOrganizationId().equals(orgId)) {
                throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Idempotency key belongs to another organization");
            }
            return mapOrders(List.of(existing)).get(0);
        }

        UUID resolvedProjectId = req.projectId();
        UUID resolvedCustomerUserId = null;
        BigDecimal resolvedAmount;

        if (req.invoiceId() != null) {
            SupplierInvoiceEntity invoice = invoiceRepository.findByIdAndOrganizationId(req.invoiceId(), orgId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier invoice not found in organization"));
            if (!"APPROVED_FOR_PAYMENT".equals(invoice.getReconciliationStatus())) {
                throw new DomainException(
                        ErrorCode.INVALID_WORKFLOW_STATE,
                        "Invoice must pass 3-way reconciliation (APPROVED_FOR_PAYMENT) before creating a payment order"
                );
            }
            PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(invoice.getPurchaseOrderId(), orgId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Linked purchase order not found"));
            resolvedProjectId = po.getProjectId();
            resolvedAmount = invoice.getTotalAmount().setScale(4, RoundingMode.HALF_UP);
        } else {
            if (req.amountInr() == null || req.amountInr().compareTo(BigDecimal.ONE) < 0) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "Amount in INR is required when no invoice is selected");
            }
            resolvedAmount = req.amountInr().setScale(4, RoundingMode.HALF_UP);
        }

        if (resolvedProjectId != null) {
            ProjectEntity project = projectRepository.findByIdAndOrganizationId(resolvedProjectId, orgId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in organization"));
            resolvedCustomerUserId = project.getCustomerUserId();
        }

        boolean gatewayReady = !"UNCONFIGURED".equals(gatewayMode) && webhookSecret.length() >= 32;
        OffsetDateTime now = OffsetDateTime.now();

        PaymentOrderEntity order = new PaymentOrderEntity();
        order.setId(UUID.randomUUID());
        order.setOrderReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setOrganizationId(orgId);
        order.setProjectId(resolvedProjectId);
        order.setInvoiceId(req.invoiceId());
        order.setCustomerUserId(resolvedCustomerUserId);
        order.setCreatedByUserId(actorUserId);
        order.setGatewayMode(gatewayMode);
        order.setGatewayOrderId(gatewayReady ? "gw_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16) : null);
        order.setCurrency("INR");
        order.setAmountInr(resolvedAmount);
        order.setStatus(gatewayReady ? "PENDING" : "GATEWAY_UNAVAILABLE");
        order.setIdempotencyKey(idempotencyKey);
        order.setPurpose(req.purpose().trim());
        order.setFailureReason(gatewayReady ? null : "External payment gateway is not configured on this server.");
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderRepository.save(order);

        PaymentTransactionEntity tx = new PaymentTransactionEntity();
        tx.setId(UUID.randomUUID());
        tx.setPaymentOrderId(order.getId());
        tx.setOrganizationId(orgId);
        tx.setEventType("ORDER_INITIALIZED");
        tx.setProviderEventId("init_" + order.getId());
        tx.setStatus(order.getStatus());
        tx.setAmountInr(resolvedAmount);
        tx.setSignatureVerified(true);
        tx.setPayloadSummary(gatewayReady ? "Server order initialized awaiting signed gateway webhook" : "Gateway unconfigured");
        tx.setCreatedAt(now);
        txRepository.save(tx);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "PAYMENT_ORDER_CREATED",
                "PAYMENT_ORDER",
                order.getId().toString(),
                ipAddress,
                Map.of("orderReference", order.getOrderReference(), "status", order.getStatus(), "amountInr", resolvedAmount)
        );
        return mapOrders(List.of(order)).get(0);
    }

    @Transactional
    public PaymentDtos.PaymentOrderView processWebhook(
            String provider,
            String signatureHeader,
            PaymentDtos.PaymentWebhookRequest req,
            String ipAddress
    ) {
        if ("UNCONFIGURED".equals(gatewayMode) || webhookSecret.length() < 32) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Payment webhook endpoint is disabled because gateway signing is not configured"
            );
        }

        String normalizedStatus = req.status().trim().toUpperCase();
        BigDecimal webhookAmount = req.amountInr() != null
                ? req.amountInr().setScale(4, RoundingMode.HALF_UP)
                : null;
        if (webhookAmount == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "amountInr is required on payment webhook");
        }

        String canonicalPayload = req.providerEventId().trim()
                + "|" + req.orderReference().trim()
                + "|" + normalizedStatus
                + "|" + webhookAmount.toPlainString();
        if (!verifyHmacSignature(canonicalPayload, signatureHeader)) {
            throw new DomainException(ErrorCode.PERMISSION_DENIED, "Invalid payment webhook signature");
        }

        PaymentOrderEntity order = orderRepository.findByOrderReference(req.orderReference().trim())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Payment order not found"));

        Optional<PaymentTransactionEntity> existingEvent = txRepository.findByProviderEventId(req.providerEventId().trim());
        if (existingEvent.isPresent()) {
            return mapOrders(List.of(order)).get(0);
        }

        if (order.getAmountInr().compareTo(webhookAmount) != 0) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Webhook amount does not match server order amount");
        }

        validateOrderTransition(order.getStatus(), normalizedStatus);

        OffsetDateTime now = OffsetDateTime.now();
        order.setStatus(normalizedStatus);
        if ("FAILED".equals(normalizedStatus) || "REFUNDED".equals(normalizedStatus)) {
            order.setFailureReason(req.reason() != null && !req.reason().isBlank() ? req.reason().trim() : normalizedStatus);
        } else {
            order.setFailureReason(null);
        }
        order.setUpdatedAt(now);
        orderRepository.save(order);

        PaymentTransactionEntity tx = new PaymentTransactionEntity();
        tx.setId(UUID.randomUUID());
        tx.setPaymentOrderId(order.getId());
        tx.setOrganizationId(order.getOrganizationId());
        tx.setEventType("WEBHOOK_" + provider.trim().toUpperCase() + "_" + normalizedStatus);
        tx.setProviderEventId(req.providerEventId().trim());
        tx.setStatus(normalizedStatus);
        tx.setAmountInr(webhookAmount);
        tx.setSignatureVerified(true);
        tx.setPayloadSummary(req.reason());
        tx.setCreatedAt(now);
        txRepository.save(tx);

        auditService.record(
                order.getOrganizationId(),
                null,
                "webhook:" + provider.trim().toLowerCase(),
                "PAYMENT_WEBHOOK_VERIFIED",
                "PAYMENT_ORDER",
                order.getId().toString(),
                ipAddress,
                Map.of("orderReference", order.getOrderReference(), "status", normalizedStatus, "eventId", req.providerEventId())
        );

        return mapOrders(List.of(order)).get(0);
    }

    public static String signPayloadHex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256", ex);
        }
    }

    private boolean verifyHmacSignature(String canonicalPayload, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            return false;
        }
        String expected = signPayloadHex(canonicalPayload, webhookSecret);
        return MessageDigest.isEqual(
                expected.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                signatureHeader.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );
    }

    private void validateOrderTransition(String currentStatus, String nextStatus) {
        boolean valid = ("PENDING".equals(currentStatus) && ("SUCCEEDED".equals(nextStatus) || "FAILED".equals(nextStatus)))
                || ("SUCCEEDED".equals(currentStatus) && "REFUNDED".equals(nextStatus));
        if (!valid) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Invalid payment state transition from " + currentStatus + " to " + nextStatus
            );
        }
    }

    private List<PaymentDtos.PaymentOrderView> mapOrders(List<PaymentOrderEntity> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        List<UUID> orderIds = orders.stream().map(PaymentOrderEntity::getId).toList();
        Map<UUID, List<PaymentDtos.PaymentTransactionView>> txMap = txRepository
                .findByPaymentOrderIdInOrderByCreatedAtDesc(orderIds)
                .stream()
                .collect(Collectors.groupingBy(
                        PaymentTransactionEntity::getPaymentOrderId,
                        Collectors.mapping(
                                tx -> new PaymentDtos.PaymentTransactionView(
                                        tx.getId(),
                                        tx.getPaymentOrderId(),
                                        tx.getEventType(),
                                        tx.getProviderEventId(),
                                        tx.getStatus(),
                                        tx.getAmountInr(),
                                        tx.isSignatureVerified(),
                                        tx.getPayloadSummary(),
                                        tx.getCreatedAt()
                                ),
                                Collectors.toList()
                        )
                ));

        Set<UUID> projectIds = orders.stream().map(PaymentOrderEntity::getProjectId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<UUID, String> projectCodes = projectIds.isEmpty()
                ? Map.of()
                : projectRepository.findAllById(projectIds).stream()
                        .collect(Collectors.toMap(ProjectEntity::getId, ProjectEntity::getCode));

        Set<UUID> invoiceIds = orders.stream().map(PaymentOrderEntity::getInvoiceId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<UUID, String> invoiceNumbers = invoiceIds.isEmpty()
                ? Map.of()
                : invoiceRepository.findAllById(invoiceIds).stream()
                        .collect(Collectors.toMap(SupplierInvoiceEntity::getId, SupplierInvoiceEntity::getInvoiceNumber));

        return orders.stream()
                .map(o -> new PaymentDtos.PaymentOrderView(
                        o.getId(),
                        o.getOrderReference(),
                        o.getOrganizationId(),
                        o.getProjectId(),
                        o.getProjectId() != null ? projectCodes.get(o.getProjectId()) : null,
                        o.getInvoiceId(),
                        o.getInvoiceId() != null ? invoiceNumbers.get(o.getInvoiceId()) : null,
                        o.getCustomerUserId(),
                        o.getGatewayMode(),
                        o.getGatewayOrderId(),
                        o.getCurrency(),
                        o.getAmountInr(),
                        o.getStatus(),
                        o.getIdempotencyKey(),
                        o.getPurpose(),
                        o.getFailureReason(),
                        o.getCreatedAt(),
                        o.getUpdatedAt(),
                        txMap.getOrDefault(o.getId(), List.of())
                ))
                .toList();
    }

    private String normalizeGatewayMode(String mode) {
        if (mode == null || mode.isBlank()) return "UNCONFIGURED";
        String m = mode.trim().toUpperCase(Locale.ROOT);
        return Set.of("UNCONFIGURED", "HMAC_SANDBOX", "RAZORPAY").contains(m) ? m : "UNCONFIGURED";
    }
}
