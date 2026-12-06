package com.tejasnirman.purchaseorder;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.organization.OrganizationMembershipEntity;
import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.procurement.RfqEntity;
import com.tejasnirman.procurement.RfqItemEntity;
import com.tejasnirman.procurement.RfqItemRepository;
import com.tejasnirman.procurement.RfqRepository;
import com.tejasnirman.quotation.QuotationEntity;
import com.tejasnirman.quotation.QuotationItemEntity;
import com.tejasnirman.quotation.QuotationItemRepository;
import com.tejasnirman.quotation.QuotationRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierProfileRepository;
import com.tejasnirman.supplier.SupplierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderService {
    private static final List<String> SUPPLIER_VISIBLE_STATUSES =
            List.of("ISSUED", "PARTIALLY_DELIVERED", "COMPLETED");

    private final PurchaseOrderRepository poRepository;
    private final PurchaseOrderItemRepository poItemRepository;
    private final ApprovalWorkflowRepository approvalWorkflowRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApprovalStepRepository approvalStepRepository;
    private final QuotationRepository quotationRepository;
    private final QuotationItemRepository quotationItemRepository;
    private final RfqRepository rfqRepository;
    private final RfqItemRepository rfqItemRepository;
    private final ProjectRepository projectRepository;
    private final SupplierProfileRepository supplierProfileRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final SupplierService supplierService;
    private final TenantAuthorizationService tenantAuth;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public PurchaseOrderService(
            PurchaseOrderRepository poRepository,
            PurchaseOrderItemRepository poItemRepository,
            ApprovalWorkflowRepository approvalWorkflowRepository,
            ApprovalRequestRepository approvalRequestRepository,
            ApprovalStepRepository approvalStepRepository,
            QuotationRepository quotationRepository,
            QuotationItemRepository quotationItemRepository,
            RfqRepository rfqRepository,
            RfqItemRepository rfqItemRepository,
            ProjectRepository projectRepository,
            SupplierProfileRepository supplierProfileRepository,
            OrganizationMembershipRepository membershipRepository,
            SupplierService supplierService,
            TenantAuthorizationService tenantAuth,
            NotificationService notificationService,
            AuditService auditService
    ) {
        this.poRepository = poRepository;
        this.poItemRepository = poItemRepository;
        this.approvalWorkflowRepository = approvalWorkflowRepository;
        this.approvalRequestRepository = approvalRequestRepository;
        this.approvalStepRepository = approvalStepRepository;
        this.quotationRepository = quotationRepository;
        this.quotationItemRepository = quotationItemRepository;
        this.rfqRepository = rfqRepository;
        this.rfqItemRepository = rfqItemRepository;
        this.projectRepository = projectRepository;
        this.supplierProfileRepository = supplierProfileRepository;
        this.membershipRepository = membershipRepository;
        this.supplierService = supplierService;
        this.tenantAuth = tenantAuth;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderDtos.PurchaseOrderView> listOrgPurchaseOrders(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return mapPoViews(poRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId));
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderDtos.PurchaseOrderView> listSupplierPurchaseOrders(UUID actorUserId, UUID supplierOrgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, supplierOrgId);
        return mapPoViews(poRepository.findBySupplierProfileIdAndStatusInOrderByCreatedAtDesc(
                supplier.getId(), SUPPLIER_VISIBLE_STATUSES));
    }

    @Transactional
    public PurchaseOrderDtos.PurchaseOrderView createFromQuotation(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID quotationId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        QuotationEntity quote = quotationRepository.findByIdAndOrganizationId(quotationId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Quotation not found"));
        RfqEntity rfq = rfqRepository.findByIdAndOrganizationId(quote.getRfqId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "RFQ not found"));

        List<QuotationItemEntity> quoteItems = quotationItemRepository.findByQuotationId(quote.getId());
        Map<UUID, RfqItemEntity> rfqItems = rfqItemRepository.findByRfqId(rfq.getId()).stream()
                .collect(Collectors.toMap(RfqItemEntity::getId, i -> i));

        UUID poId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        PurchaseOrderEntity po = new PurchaseOrderEntity();
        po.setId(poId);
        po.setOrganizationId(orgId);
        po.setProjectId(rfq.getProjectId());
        po.setQuotationId(quote.getId());
        po.setSupplierProfileId(quote.getSupplierProfileId());
        po.setPoNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        po.setRevisionNumber(1);
        po.setStatus("DRAFT");
        po.setSubtotalAmount(quote.getSubtotalAmount());
        po.setTaxAmount(quote.getTaxAmount());
        po.setShippingAmount(quote.getShippingAmount());
        po.setTotalAmount(quote.getTotalAmount());
        po.setCreatedAt(now);
        poRepository.save(po);

        for (QuotationItemEntity qi : quoteItems) {
            RfqItemEntity ri = rfqItems.get(qi.getRfqItemId());
            PurchaseOrderItemEntity poi = new PurchaseOrderItemEntity();
            poi.setId(UUID.randomUUID());
            poi.setPurchaseOrderId(poId);
            poi.setBoqItemId(ri != null ? ri.getBoqItemId() : null);
            poi.setProductVariantId(qi.getProductVariantId());
            poi.setDescription(ri != null ? ri.getDescription() : "Material Item");
            poi.setUomCode(ri != null ? ri.getUomCode() : "UNIT");
            poi.setOrderedQty(qi.getQuotedQty());
            poi.setReceivedQty(BigDecimal.ZERO);
            poi.setRejectedQty(BigDecimal.ZERO);
            poi.setUnitPrice(qi.getUnitPrice());
            poi.setTaxRate(qi.getTaxRate());
            poi.setLineTotal(qi.getLineTotal());
            poItemRepository.save(poi);
        }

        auditService.record(
                orgId, actorUserId, actorEmail, "PO_DRAFT_CREATED", "PURCHASE_ORDER", poId.toString(),
                ipAddress, Map.of("poNumber", po.getPoNumber(), "quotationId", quotationId.toString(), "total", po.getTotalAmount())
        );
        return mapPoViews(List.of(po)).get(0);
    }

    @Transactional
    public PurchaseOrderDtos.PurchaseOrderView submitForApproval(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID poId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(poId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Purchase order not found"));
        if (!"DRAFT".equals(po.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Only DRAFT purchase orders can be submitted for approval");
        }

        OffsetDateTime now = OffsetDateTime.now();
        ApprovalRequestEntity ar = new ApprovalRequestEntity();
        ar.setId(UUID.randomUUID());
        ar.setOrganizationId(orgId);
        ar.setResourceType("PURCHASE_ORDER");
        ar.setResourceId(po.getId());
        ar.setRequestedByUserId(actorUserId);
        ar.setAmount(po.getTotalAmount());
        ar.setStatus("PENDING");
        ar.setCreatedAt(now);
        approvalRequestRepository.save(ar);

        List<ApprovalWorkflowEntity> matchingRules = approvalWorkflowRepository
                .findByOrganizationIdAndActiveTrueOrderByMinAmountAsc(orgId)
                .stream()
                .filter(w -> po.getTotalAmount().compareTo(w.getMinAmount()) >= 0
                        && (w.getMaxAmount() == null || po.getTotalAmount().compareTo(w.getMaxAmount()) <= 0))
                .toList();

        int totalSteps = Math.max(1, matchingRules.size());
        for (int idx = 1; idx <= totalSteps; idx++) {
            ApprovalStepEntity step = new ApprovalStepEntity();
            step.setId(UUID.randomUUID());
            step.setApprovalRequestId(ar.getId());
            step.setStepOrder(idx);
            step.setDecision("PENDING");
            approvalStepRepository.save(step);
        }

        po.setApprovalRequestId(ar.getId());
        po.setStatus("PENDING_APPROVAL");
        poRepository.save(po);

        notificationService.enqueueOutboxEvent("PURCHASE_ORDER", po.getId(), "PO_SUBMITTED_FOR_APPROVAL", Map.of(
                "organizationId", orgId.toString(),
                "poNumber", po.getPoNumber(),
                "totalAmount", po.getTotalAmount().toPlainString(),
                "stepsCount", totalSteps
        ));

        auditService.record(
                orgId, actorUserId, actorEmail, "PO_SUBMITTED_FOR_APPROVAL", "PURCHASE_ORDER", po.getId().toString(),
                ipAddress, Map.of("approvalRequestId", ar.getId().toString(), "amount", po.getTotalAmount(), "steps", totalSteps)
        );
        return mapPoViews(List.of(po)).get(0);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderDtos.ApprovalWorkflowView> listApprovalWorkflows(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return approvalWorkflowRepository.findByOrganizationIdAndActiveTrueOrderByMinAmountAsc(orgId).stream()
                .map(w -> new PurchaseOrderDtos.ApprovalWorkflowView(
                        w.getId(), w.getName(), w.getMinAmount(), w.getMaxAmount(), w.getRequiredPermission(), w.isActive()))
                .toList();
    }

    @Transactional
    public PurchaseOrderDtos.ApprovalWorkflowView createApprovalWorkflow(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            PurchaseOrderDtos.CreateApprovalWorkflowRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "po:approve");
        ApprovalWorkflowEntity wf = new ApprovalWorkflowEntity();
        wf.setId(UUID.randomUUID());
        wf.setOrganizationId(orgId);
        wf.setName(req.name().trim());
        wf.setMinAmount(req.minAmount());
        wf.setMaxAmount(req.maxAmount());
        wf.setRequiredPermission(req.requiredPermission().trim());
        wf.setActive(true);
        approvalWorkflowRepository.save(wf);
        auditService.record(orgId, actorUserId, actorEmail, "APPROVAL_WORKFLOW_CREATED", "APPROVAL_WORKFLOW",
                wf.getId().toString(), ipAddress, Map.of("name", wf.getName(), "minAmount", wf.getMinAmount()));
        return new PurchaseOrderDtos.ApprovalWorkflowView(
                wf.getId(), wf.getName(), wf.getMinAmount(), wf.getMaxAmount(), wf.getRequiredPermission(), wf.isActive());
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderDtos.ApprovalRequestView> listApprovalRequests(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return approvalRequestRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .map(ar -> {
                    List<PurchaseOrderDtos.ApprovalStepView> steps = approvalStepRepository
                            .findByApprovalRequestIdOrderByStepOrderAsc(ar.getId())
                            .stream()
                            .map(s -> new PurchaseOrderDtos.ApprovalStepView(
                                    s.getId(), s.getStepOrder(), s.getApproverUserId(),
                                    s.getDelegatedFromUserId(), s.getDecision(), s.getComments(), s.getDecidedAt()
                            ))
                            .toList();
                    return new PurchaseOrderDtos.ApprovalRequestView(
                            ar.getId(), ar.getResourceType(), ar.getResourceId(),
                            ar.getAmount(), ar.getStatus(), ar.getCreatedAt(), ar.getDecidedAt(), steps
                    );
                })
                .toList();
    }

    @Transactional
    public PurchaseOrderDtos.ApprovalRequestView decideApproval(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID approvalRequestId,
            PurchaseOrderDtos.ApprovalDecisionRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "po:approve");
        ApprovalRequestEntity ar = approvalRequestRepository.findByIdAndOrganizationId(approvalRequestId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Approval request not found"));
        if (!"PENDING".equals(ar.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Approval request is already " + ar.getStatus());
        }

        OffsetDateTime now = OffsetDateTime.now();
        String decisionStatus = "APPROVE".equals(req.decision()) ? "APPROVED" : "REJECTED";
        List<ApprovalStepEntity> steps = approvalStepRepository.findByApprovalRequestIdOrderByStepOrderAsc(ar.getId());
        for (ApprovalStepEntity s : steps) {
            if ("PENDING".equals(s.getDecision())) {
                s.setApproverUserId(actorUserId);
                s.setDelegatedFromUserId(req.delegatedFromUserId());
                s.setDecision(decisionStatus);
                s.setComments(req.comments() != null ? req.comments().trim() : null);
                s.setDecidedAt(now);
                approvalStepRepository.save(s);
                break;
            }
        }

        boolean anyPending = steps.stream().anyMatch(s -> "PENDING".equals(s.getDecision()));
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(ar.getResourceId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Linked purchase order not found"));

        if ("REJECT".equals(req.decision())) {
            ar.setStatus("REJECTED");
            ar.setDecidedAt(now);
            po.setStatus("DRAFT");
        } else if (!anyPending) {
            ar.setStatus("APPROVED");
            ar.setDecidedAt(now);
            po.setStatus("APPROVED");
        }
        approvalRequestRepository.save(ar);
        poRepository.save(po);

        auditService.record(
                orgId, actorUserId, actorEmail, "PO_APPROVAL_DECIDED", "PURCHASE_ORDER", po.getId().toString(),
                ipAddress, Map.of("decision", req.decision(), "approvalRequestId", ar.getId().toString())
        );

        List<PurchaseOrderDtos.ApprovalStepView> stepViews = steps.stream()
                .map(s -> new PurchaseOrderDtos.ApprovalStepView(
                        s.getId(), s.getStepOrder(), s.getApproverUserId(),
                        s.getDelegatedFromUserId(), s.getDecision(), s.getComments(), s.getDecidedAt()
                ))
                .toList();
        return new PurchaseOrderDtos.ApprovalRequestView(
                ar.getId(), ar.getResourceType(), ar.getResourceId(),
                ar.getAmount(), ar.getStatus(), ar.getCreatedAt(), ar.getDecidedAt(), stepViews
        );
    }

    @Transactional
    public PurchaseOrderDtos.PurchaseOrderView issuePurchaseOrder(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID poId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(poId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Purchase order not found"));

        if (!"APPROVED".equals(po.getStatus()) || po.getApprovalRequestId() == null) {
            throw new DomainException(
                    ErrorCode.PO_APPROVAL_REQUIRED,
                    "Purchase order cannot be issued without required approval"
            );
        }
        ApprovalRequestEntity ar = approvalRequestRepository.findByIdAndOrganizationId(po.getApprovalRequestId(), orgId)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.PO_APPROVAL_REQUIRED,
                        "Linked approval record not found"
                ));
        if (!"APPROVED".equals(ar.getStatus())) {
            throw new DomainException(
                    ErrorCode.PO_APPROVAL_REQUIRED,
                    "Linked approval request status is " + ar.getStatus()
            );
        }

        OffsetDateTime now = OffsetDateTime.now();
        po.setStatus("ISSUED");
        po.setIssuedAt(now);
        poRepository.save(po);

        if (po.getQuotationId() != null) {
            quotationRepository.findById(po.getQuotationId()).ifPresent(q -> {
                q.setStatus("AWARDED");
                quotationRepository.save(q);
                rfqRepository.findById(q.getRfqId()).ifPresent(rfq -> {
                    rfq.setStatus("AWARDED");
                    rfqRepository.save(rfq);
                });
            });
        }

        supplierProfileRepository.findById(po.getSupplierProfileId()).ifPresent(supplier -> {
            for (OrganizationMembershipEntity m : membershipRepository
                    .findByOrganizationIdAndStatusOrderByJoinedAtAsc(supplier.getOrganizationId(), "ACTIVE")) {
                notificationService.notifyInApp(
                        m.getUserId(),
                        supplier.getOrganizationId(),
                        "Purchase Order Issued: " + po.getPoNumber(),
                        "Rev " + po.getRevisionNumber() + " — Total INR " + po.getTotalAmount(),
                        "/supplier/orders"
                );
            }
        });

        notificationService.enqueueOutboxEvent("PURCHASE_ORDER", po.getId(), "PO_ISSUED", Map.of(
                "organizationId", orgId.toString(),
                "poNumber", po.getPoNumber(),
                "supplierProfileId", po.getSupplierProfileId().toString(),
                "totalAmount", po.getTotalAmount().toPlainString()
        ));

        auditService.record(
                orgId, actorUserId, actorEmail, "PO_ISSUED", "PURCHASE_ORDER", po.getId().toString(),
                ipAddress, Map.of("poNumber", po.getPoNumber(), "revisionNumber", po.getRevisionNumber())
        );
        return mapPoViews(List.of(po)).get(0);
    }

    @Transactional
    public PurchaseOrderDtos.PurchaseOrderView revisePurchaseOrder(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID poId,
            PurchaseOrderDtos.RevisePoRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(poId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Purchase order not found"));
        if ("COMPLETED".equals(po.getStatus()) || "CANCELLED".equals(po.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Completed or cancelled POs cannot be revised");
        }

        Map<UUID, PurchaseOrderItemEntity> itemMap = poItemRepository.findByPurchaseOrderId(poId).stream()
                .collect(Collectors.toMap(PurchaseOrderItemEntity::getId, i -> i));

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        for (PurchaseOrderDtos.RevisePoItemInput input : req.items()) {
            PurchaseOrderItemEntity item = itemMap.get(input.poItemId());
            if (item == null) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "PO item not found: " + input.poItemId());
            }
            if (input.orderedQty().compareTo(item.getReceivedQty()) < 0) {
                throw new DomainException(
                        ErrorCode.VALIDATION_FAILED,
                        "Revised quantity cannot be less than already received quantity"
                );
            }
            BigDecimal net = input.unitPrice().multiply(input.orderedQty()).setScale(4, RoundingMode.HALF_UP);
            BigDecimal tax = net.multiply(item.getTaxRate()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            item.setOrderedQty(input.orderedQty().setScale(4, RoundingMode.HALF_UP));
            item.setUnitPrice(input.unitPrice().setScale(4, RoundingMode.HALF_UP));
            item.setLineTotal(net.add(tax).setScale(4, RoundingMode.HALF_UP));
            poItemRepository.save(item);

            subtotal = subtotal.add(net);
            totalTax = totalTax.add(tax);
        }

        BigDecimal shipping = req.shippingAmount().setScale(4, RoundingMode.HALF_UP);
        po.setRevisionNumber(po.getRevisionNumber() + 1);
        po.setApprovalRequestId(null);
        po.setStatus("DRAFT");
        po.setIssuedAt(null);
        po.setSubtotalAmount(subtotal.setScale(4, RoundingMode.HALF_UP));
        po.setTaxAmount(totalTax.setScale(4, RoundingMode.HALF_UP));
        po.setShippingAmount(shipping);
        po.setTotalAmount(subtotal.add(totalTax).add(shipping).setScale(4, RoundingMode.HALF_UP));
        poRepository.save(po);

        auditService.record(
                orgId, actorUserId, actorEmail, "PO_REVISED", "PURCHASE_ORDER", po.getId().toString(),
                ipAddress, Map.of("revisionNumber", po.getRevisionNumber(), "reason", req.reason() != null ? req.reason() : "")
        );
        return mapPoViews(List.of(po)).get(0);
    }

    public List<PurchaseOrderDtos.PurchaseOrderView> mapPoViews(List<PurchaseOrderEntity> pos) {
        if (pos.isEmpty()) return List.of();
        Map<UUID, String> projectNames = projectRepository
                .findAllById(pos.stream().map(PurchaseOrderEntity::getProjectId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(ProjectEntity::getId, ProjectEntity::getName));
        Map<UUID, String> supplierNames = supplierProfileRepository
                .findAllById(pos.stream().map(PurchaseOrderEntity::getSupplierProfileId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));

        Set<UUID> arIds = pos.stream()
                .map(PurchaseOrderEntity::getApprovalRequestId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<UUID, String> approvalStatuses = arIds.isEmpty()
                ? Map.of()
                : approvalRequestRepository.findAllById(arIds).stream()
                        .collect(Collectors.toMap(ApprovalRequestEntity::getId, ApprovalRequestEntity::getStatus));

        List<PurchaseOrderItemEntity> allItems = poItemRepository.findByPurchaseOrderIdIn(
                pos.stream().map(PurchaseOrderEntity::getId).toList());
        Map<UUID, List<PurchaseOrderDtos.PoItemView>> itemsByPo = new HashMap<>();
        for (PurchaseOrderItemEntity item : allItems) {
            itemsByPo.computeIfAbsent(item.getPurchaseOrderId(), k -> new ArrayList<>())
                    .add(new PurchaseOrderDtos.PoItemView(
                            item.getId(),
                            item.getBoqItemId(),
                            item.getProductVariantId(),
                            item.getDescription(),
                            item.getUomCode(),
                            item.getOrderedQty(),
                            item.getReceivedQty(),
                            item.getRejectedQty(),
                            item.getUnitPrice(),
                            item.getTaxRate(),
                            item.getLineTotal()
                    ));
        }

        return pos.stream().map(po -> new PurchaseOrderDtos.PurchaseOrderView(
                po.getId(),
                po.getOrganizationId(),
                po.getProjectId(),
                projectNames.getOrDefault(po.getProjectId(), "Project"),
                po.getQuotationId(),
                po.getSupplierProfileId(),
                supplierNames.getOrDefault(po.getSupplierProfileId(), "Supplier"),
                po.getPoNumber(),
                po.getRevisionNumber(),
                po.getApprovalRequestId(),
                po.getApprovalRequestId() != null ? approvalStatuses.get(po.getApprovalRequestId()) : null,
                po.getStatus(),
                po.getSubtotalAmount(),
                po.getTaxAmount(),
                po.getShippingAmount(),
                po.getTotalAmount(),
                po.getIssuedAt(),
                po.getCreatedAt(),
                itemsByPo.getOrDefault(po.getId(), List.of())
        )).toList();
    }
}
