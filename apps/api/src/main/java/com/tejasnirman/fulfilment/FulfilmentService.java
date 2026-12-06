package com.tejasnirman.fulfilment;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderItemEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderItemRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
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
public class FulfilmentService {
    private static final BigDecimal RECONCILIATION_TOLERANCE = new BigDecimal("1.0000");

    private final DeliveryRepository deliveryRepository;
    private final DeliveryItemRepository deliveryItemRepository;
    private final InspectionRepository inspectionRepository;
    private final SupplierInvoiceRepository invoiceRepository;
    private final PurchaseOrderRepository poRepository;
    private final PurchaseOrderItemRepository poItemRepository;
    private final ProjectRepository projectRepository;
    private final SupplierProfileRepository supplierProfileRepository;
    private final SupplierService supplierService;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public FulfilmentService(
            DeliveryRepository deliveryRepository,
            DeliveryItemRepository deliveryItemRepository,
            InspectionRepository inspectionRepository,
            SupplierInvoiceRepository invoiceRepository,
            PurchaseOrderRepository poRepository,
            PurchaseOrderItemRepository poItemRepository,
            ProjectRepository projectRepository,
            SupplierProfileRepository supplierProfileRepository,
            SupplierService supplierService,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryItemRepository = deliveryItemRepository;
        this.inspectionRepository = inspectionRepository;
        this.invoiceRepository = invoiceRepository;
        this.poRepository = poRepository;
        this.poItemRepository = poItemRepository;
        this.projectRepository = projectRepository;
        this.supplierProfileRepository = supplierProfileRepository;
        this.supplierService = supplierService;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<FulfilmentDtos.DeliveryView> listOrgDeliveries(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return mapDeliveries(deliveryRepository.findByOrganizationIdOrderByReceivedAtDesc(orgId));
    }

    @Transactional
    public FulfilmentDtos.DeliveryView recordDelivery(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID poId,
            FulfilmentDtos.RecordDeliveryRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(poId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Purchase order not found"));
        if (!Set.of("ISSUED", "PARTIALLY_DELIVERED").contains(po.getStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Deliveries can only be recorded for ISSUED or PARTIALLY_DELIVERED POs"
            );
        }

        Map<UUID, PurchaseOrderItemEntity> poItems = poItemRepository.findByPurchaseOrderId(poId).stream()
                .collect(Collectors.toMap(PurchaseOrderItemEntity::getId, i -> i));

        OffsetDateTime now = OffsetDateTime.now();
        DeliveryEntity delivery = new DeliveryEntity();
        delivery.setId(UUID.randomUUID());
        delivery.setPurchaseOrderId(poId);
        delivery.setOrganizationId(orgId);
        delivery.setDeliveryNoteNumber(req.deliveryNoteNumber().trim());
        delivery.setReceivedByUserId(actorUserId);
        delivery.setReceivedAt(now);
        delivery.setStatus("RECORDED");
        deliveryRepository.save(delivery);

        for (FulfilmentDtos.DeliveryItemInput input : req.items()) {
            PurchaseOrderItemEntity poi = poItems.get(input.purchaseOrderItemId());
            if (poi == null) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "PO item not found: " + input.purchaseOrderItemId());
            }
            BigDecimal remaining = poi.getOrderedQty().subtract(poi.getReceivedQty());
            if (input.deliveredQty().compareTo(remaining) > 0) {
                throw new DomainException(
                        ErrorCode.VALIDATION_FAILED,
                        "Delivered quantity exceeds remaining ordered quantity for " + poi.getDescription()
                );
            }
            DeliveryItemEntity di = new DeliveryItemEntity();
            di.setId(UUID.randomUUID());
            di.setDeliveryId(delivery.getId());
            di.setPurchaseOrderItemId(poi.getId());
            di.setDeliveredQty(input.deliveredQty().setScale(4, RoundingMode.HALF_UP));
            di.setAcceptedQty(BigDecimal.ZERO);
            di.setRejectedQty(BigDecimal.ZERO);
            deliveryItemRepository.save(di);
        }

        auditService.record(
                orgId, actorUserId, actorEmail, "DELIVERY_RECORDED", "DELIVERY", delivery.getId().toString(),
                ipAddress, Map.of("poNumber", po.getPoNumber(), "deliveryNote", delivery.getDeliveryNoteNumber())
        );
        return mapDeliveries(List.of(delivery)).get(0);
    }

    @Transactional
    public FulfilmentDtos.DeliveryView inspectDelivery(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID deliveryId,
            FulfilmentDtos.InspectDeliveryRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        DeliveryEntity delivery = deliveryRepository.findByIdAndOrganizationId(deliveryId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Delivery not found"));
        if (!"RECORDED".equals(delivery.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Delivery has already been inspected");
        }

        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(delivery.getPurchaseOrderId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "PO not found"));

        Map<UUID, DeliveryItemEntity> diMap = deliveryItemRepository.findByDeliveryId(deliveryId).stream()
                .collect(Collectors.toMap(DeliveryItemEntity::getId, d -> d));
        Map<UUID, PurchaseOrderItemEntity> poiMap = poItemRepository.findByPurchaseOrderId(po.getId()).stream()
                .collect(Collectors.toMap(PurchaseOrderItemEntity::getId, i -> i));

        boolean anyRejected = false;
        boolean anyAccepted = false;
        for (FulfilmentDtos.InspectItemInput input : req.items()) {
            DeliveryItemEntity di = diMap.get(input.deliveryItemId());
            if (di == null) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "Delivery item not found");
            }
            BigDecimal sum = input.acceptedQty().add(input.rejectedQty()).setScale(4, RoundingMode.HALF_UP);
            if (sum.compareTo(di.getDeliveredQty()) != 0) {
                throw new DomainException(
                        ErrorCode.VALIDATION_FAILED,
                        "Accepted + Rejected quantities must equal delivered quantity (" + di.getDeliveredQty() + ")"
                );
            }
            di.setAcceptedQty(input.acceptedQty().setScale(4, RoundingMode.HALF_UP));
            di.setRejectedQty(input.rejectedQty().setScale(4, RoundingMode.HALF_UP));
            di.setRejectionReason(input.rejectionReason() != null ? input.rejectionReason().trim() : null);
            deliveryItemRepository.save(di);

            if (input.rejectedQty().compareTo(BigDecimal.ZERO) > 0) anyRejected = true;
            if (input.acceptedQty().compareTo(BigDecimal.ZERO) > 0) anyAccepted = true;

            PurchaseOrderItemEntity poi = poiMap.get(di.getPurchaseOrderItemId());
            if (poi != null) {
                poi.setReceivedQty(poi.getReceivedQty().add(di.getAcceptedQty()));
                poi.setRejectedQty(poi.getRejectedQty().add(di.getRejectedQty()));
                poItemRepository.save(poi);
            }
        }

        String inspectionStatus = !anyAccepted ? "FAILED" : (anyRejected ? "PARTIAL" : "PASSED");
        InspectionEntity inspection = new InspectionEntity();
        inspection.setId(UUID.randomUUID());
        inspection.setDeliveryId(delivery.getId());
        inspection.setOrganizationId(orgId);
        inspection.setInspectorUserId(actorUserId);
        inspection.setStatus(inspectionStatus);
        inspection.setNotes(req.notes() != null ? req.notes().trim() : null);
        inspection.setInspectedAt(OffsetDateTime.now());
        inspectionRepository.save(inspection);

        delivery.setStatus("INSPECTED");
        deliveryRepository.save(delivery);

        boolean allFulfilled = poiMap.values().stream()
                .allMatch(item -> item.getReceivedQty().compareTo(item.getOrderedQty()) >= 0);
        po.setStatus(allFulfilled ? "COMPLETED" : "PARTIALLY_DELIVERED");
        poRepository.save(po);

        auditService.record(
                orgId, actorUserId, actorEmail, "DELIVERY_INSPECTED", "DELIVERY", delivery.getId().toString(),
                ipAddress, Map.of("inspectionStatus", inspectionStatus, "poStatus", po.getStatus())
        );

        return mapDeliveries(List.of(delivery)).get(0);
    }

    @Transactional
    public FulfilmentDtos.SupplierInvoiceView submitSupplierInvoice(
            UUID actorUserId,
            String actorEmail,
            UUID supplierOrgId,
            UUID poId,
            FulfilmentDtos.SubmitInvoiceRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, supplierOrgId);
        PurchaseOrderEntity po = poRepository.findByIdAndSupplierProfileId(poId, supplier.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Purchase order not found for supplier"));

        if (!Set.of("ISSUED", "PARTIALLY_DELIVERED", "COMPLETED").contains(po.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Invoices can only be submitted against issued POs");
        }
        String invNumber = req.invoiceNumber().trim().toUpperCase();
        if (invoiceRepository.existsBySupplierProfileIdAndInvoiceNumberIgnoreCase(supplier.getId(), invNumber)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Duplicate invoice number: " + invNumber);
        }

        BigDecimal subtotal = req.subtotalAmount().setScale(4, RoundingMode.HALF_UP);
        BigDecimal tax = req.taxAmount().setScale(4, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax).setScale(4, RoundingMode.HALF_UP);

        SupplierInvoiceEntity inv = new SupplierInvoiceEntity();
        inv.setId(UUID.randomUUID());
        inv.setPurchaseOrderId(po.getId());
        inv.setSupplierProfileId(supplier.getId());
        inv.setOrganizationId(po.getOrganizationId());
        inv.setInvoiceNumber(invNumber);
        inv.setInvoiceDate(req.invoiceDate());
        inv.setSubtotalAmount(subtotal);
        inv.setTaxAmount(tax);
        inv.setTotalAmount(total);
        inv.setReconciliationStatus("SUBMITTED");
        inv.setFileId(req.fileId());
        inv.setCreatedAt(OffsetDateTime.now());
        invoiceRepository.save(inv);

        auditService.record(
                po.getOrganizationId(), actorUserId, actorEmail, "INVOICE_SUBMITTED", "SUPPLIER_INVOICE", inv.getId().toString(),
                ipAddress, Map.of("invoiceNumber", invNumber, "totalAmount", total, "poNumber", po.getPoNumber())
        );

        return mapInvoices(List.of(inv)).get(0);
    }

    @Transactional
    public FulfilmentDtos.SupplierInvoiceView reconcileInvoice(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID invoiceId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "po:approve");
        SupplierInvoiceEntity inv = invoiceRepository.findByIdAndOrganizationId(invoiceId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Invoice not found"));
        if ("APPROVED_FOR_PAYMENT".equals(inv.getReconciliationStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Invoice is already approved for payment and cannot be reconciled again");
        }
        PurchaseOrderEntity po = poRepository.findByIdAndOrganizationId(inv.getPurchaseOrderId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "PO not found"));

        List<PurchaseOrderItemEntity> poItems = poItemRepository.findByPurchaseOrderId(po.getId());
        BigDecimal acceptedValue = BigDecimal.ZERO;
        for (PurchaseOrderItemEntity item : poItems) {
            BigDecimal net = item.getUnitPrice().multiply(item.getReceivedQty());
            BigDecimal tax = net.multiply(item.getTaxRate()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            acceptedValue = acceptedValue.add(net).add(tax);
        }
        acceptedValue = acceptedValue.add(po.getShippingAmount()).setScale(4, RoundingMode.HALF_UP);

        BigDecimal variance = inv.getTotalAmount().subtract(acceptedValue).abs();
        boolean matched = acceptedValue.compareTo(BigDecimal.ZERO) > 0
                && variance.compareTo(RECONCILIATION_TOLERANCE) <= 0;

        if (matched) {
            inv.setReconciliationStatus("APPROVED_FOR_PAYMENT");
            inv.setReconciliationNotes("3-way match passed (accepted goods + shipping value: INR " + acceptedValue + ")");
            ProjectEntity project = projectRepository.findByIdAndOrganizationId(po.getProjectId(), orgId).orElse(null);
            if (project != null) {
                project.setActualSpend(project.getActualSpend().add(inv.getTotalAmount()));
                projectRepository.save(project);
            }
        } else {
            inv.setReconciliationStatus("DISCREPANCY");
            inv.setReconciliationNotes(
                    "Invoice INR " + inv.getTotalAmount() + " differs from accepted inspection value INR " + acceptedValue
            );
        }
        invoiceRepository.save(inv);

        auditService.record(
                orgId, actorUserId, actorEmail, "INVOICE_RECONCILED", "SUPPLIER_INVOICE", inv.getId().toString(),
                ipAddress, Map.of("status", inv.getReconciliationStatus(), "acceptedValue", acceptedValue, "invoiceTotal", inv.getTotalAmount())
        );

        return mapInvoices(List.of(inv)).get(0);
    }

    @Transactional(readOnly = true)
    public List<FulfilmentDtos.SupplierInvoiceView> listOrgInvoices(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return mapInvoices(invoiceRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId));
    }

    @Transactional(readOnly = true)
    public List<FulfilmentDtos.SupplierInvoiceView> listSupplierInvoices(UUID actorUserId, UUID supplierOrgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, supplierOrgId);
        return mapInvoices(invoiceRepository.findBySupplierProfileIdOrderByCreatedAtDesc(supplier.getId()));
    }

    private List<FulfilmentDtos.DeliveryView> mapDeliveries(List<DeliveryEntity> deliveries) {
        if (deliveries.isEmpty()) return List.of();
        List<UUID> deliveryIds = deliveries.stream().map(DeliveryEntity::getId).toList();
        Map<UUID, PurchaseOrderEntity> pos = poRepository
                .findAllById(deliveries.stream().map(DeliveryEntity::getPurchaseOrderId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(PurchaseOrderEntity::getId, p -> p));
        List<DeliveryItemEntity> items = deliveryItemRepository.findByDeliveryIdIn(deliveryIds);
        Map<UUID, PurchaseOrderItemEntity> poItems = poItemRepository
                .findAllById(items.stream().map(DeliveryItemEntity::getPurchaseOrderItemId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(PurchaseOrderItemEntity::getId, i -> i));
        Map<UUID, InspectionEntity> inspections = inspectionRepository.findByDeliveryIdIn(deliveryIds).stream()
                .collect(Collectors.toMap(InspectionEntity::getDeliveryId, i -> i));

        Map<UUID, List<FulfilmentDtos.DeliveryItemView>> itemsByDelivery = new HashMap<>();
        for (DeliveryItemEntity di : items) {
            PurchaseOrderItemEntity poi = poItems.get(di.getPurchaseOrderItemId());
            itemsByDelivery.computeIfAbsent(di.getDeliveryId(), k -> new ArrayList<>())
                    .add(new FulfilmentDtos.DeliveryItemView(
                            di.getId(),
                            di.getPurchaseOrderItemId(),
                            poi != null ? poi.getDescription() : "Item",
                            poi != null ? poi.getUomCode() : "UNIT",
                            di.getDeliveredQty(),
                            di.getAcceptedQty(),
                            di.getRejectedQty(),
                            di.getRejectionReason()
                    ));
        }

        return deliveries.stream().map(d -> {
            PurchaseOrderEntity po = pos.get(d.getPurchaseOrderId());
            InspectionEntity insp = inspections.get(d.getId());
            FulfilmentDtos.InspectionView inspView = insp == null ? null : new FulfilmentDtos.InspectionView(
                    insp.getId(), insp.getInspectorUserId(), insp.getStatus(), insp.getNotes(), insp.getInspectedAt());
            return new FulfilmentDtos.DeliveryView(
                    d.getId(),
                    d.getPurchaseOrderId(),
                    po != null ? po.getPoNumber() : "PO",
                    d.getDeliveryNoteNumber(),
                    d.getReceivedAt(),
                    d.getStatus(),
                    itemsByDelivery.getOrDefault(d.getId(), List.of()),
                    inspView
            );
        }).toList();
    }

    private List<FulfilmentDtos.SupplierInvoiceView> mapInvoices(List<SupplierInvoiceEntity> invoices) {
        if (invoices.isEmpty()) return List.of();
        Map<UUID, String> poNumbers = poRepository
                .findAllById(invoices.stream().map(SupplierInvoiceEntity::getPurchaseOrderId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(PurchaseOrderEntity::getId, PurchaseOrderEntity::getPoNumber));
        Map<UUID, String> supplierNames = supplierProfileRepository
                .findAllById(invoices.stream().map(SupplierInvoiceEntity::getSupplierProfileId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));

        return invoices.stream().map(inv -> new FulfilmentDtos.SupplierInvoiceView(
                inv.getId(),
                inv.getPurchaseOrderId(),
                poNumbers.getOrDefault(inv.getPurchaseOrderId(), "PO"),
                inv.getSupplierProfileId(),
                supplierNames.getOrDefault(inv.getSupplierProfileId(), "Supplier"),
                inv.getInvoiceNumber(),
                inv.getInvoiceDate(),
                inv.getSubtotalAmount(),
                inv.getTaxAmount(),
                inv.getTotalAmount(),
                inv.getReconciliationStatus(),
                inv.getReconciliationNotes(),
                inv.getFileId(),
                inv.getCreatedAt()
        )).toList();
    }
}
