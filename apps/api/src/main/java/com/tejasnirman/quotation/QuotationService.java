package com.tejasnirman.quotation;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.inventory.InventoryBalanceEntity;
import com.tejasnirman.inventory.InventoryBalanceRepository;
import com.tejasnirman.inventory.WarehouseEntity;
import com.tejasnirman.inventory.WarehouseRepository;
import com.tejasnirman.procurement.*;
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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuotationService {
    private final QuotationRepository quotationRepository;
    private final QuotationItemRepository quotationItemRepository;
    private final RfqRepository rfqRepository;
    private final RfqItemRepository rfqItemRepository;
    private final RfqInvitationRepository invitationRepository;
    private final SupplierProfileRepository supplierProfileRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierService supplierService;
    private final ProcurementService procurementService;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public QuotationService(
            QuotationRepository quotationRepository,
            QuotationItemRepository quotationItemRepository,
            RfqRepository rfqRepository,
            RfqItemRepository rfqItemRepository,
            RfqInvitationRepository invitationRepository,
            SupplierProfileRepository supplierProfileRepository,
            WarehouseRepository warehouseRepository,
            InventoryBalanceRepository inventoryBalanceRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            SupplierService supplierService,
            ProcurementService procurementService,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.quotationRepository = quotationRepository;
        this.quotationItemRepository = quotationItemRepository;
        this.rfqRepository = rfqRepository;
        this.rfqItemRepository = rfqItemRepository;
        this.invitationRepository = invitationRepository;
        this.supplierProfileRepository = supplierProfileRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryBalanceRepository = inventoryBalanceRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.supplierService = supplierService;
        this.procurementService = procurementService;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ProcurementDtos.RfqView> listInvitedRfqsForSupplier(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        List<RfqInvitationEntity> invitations = invitationRepository
                .findBySupplierProfileIdOrderByInvitedAtDesc(supplier.getId());
        if (invitations.isEmpty()) return List.of();
        List<RfqEntity> rfqs = rfqRepository.findAllById(
                invitations.stream().map(RfqInvitationEntity::getRfqId).toList());
        return rfqs.stream().map(procurementService::toRfqView).toList();
    }

    @Transactional(readOnly = true)
    public List<QuotationDtos.QuotationView> listSupplierQuotations(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        List<QuotationEntity> quotes = quotationRepository.findBySupplierProfileIdOrderBySubmittedAtDesc(supplier.getId());
        return mapViews(quotes);
    }

    @Transactional
    public QuotationDtos.QuotationView submitQuotation(
            UUID actorUserId,
            String actorEmail,
            UUID supplierOrgId,
            UUID rfqId,
            QuotationDtos.SubmitQuotationRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, supplierOrgId);

        if (req.validUntil().isBefore(LocalDate.now())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Quotation validUntil date cannot be in the past");
        }

        RfqEntity rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "RFQ not found"));
        if (!"OPEN".equals(rfq.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "RFQ is not open for quotations");
        }
        if (rfq.getSubmissionDeadline().isBefore(OffsetDateTime.now())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "RFQ submission deadline has passed");
        }

        RfqInvitationEntity invitation = invitationRepository
                .findByRfqIdAndSupplierProfileId(rfqId, supplier.getId())
                .orElseThrow(() -> new DomainException(
                        ErrorCode.PERMISSION_DENIED,
                        "Supplier was not invited to this RFQ"
                ));

        if (quotationRepository.existsByRfqIdAndSupplierProfileId(rfqId, supplier.getId())) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Supplier has already submitted a quotation for this RFQ");
        }

        Map<UUID, RfqItemEntity> rfqItems = rfqItemRepository.findByRfqId(rfqId).stream()
                .collect(Collectors.toMap(RfqItemEntity::getId, i -> i));

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        List<QuotationItemEntity> itemsToSave = new ArrayList<>();

        UUID quoteId = UUID.randomUUID();
        for (QuotationDtos.QuotationItemInput input : req.items()) {
            RfqItemEntity rfqItem = rfqItems.get(input.rfqItemId());
            if (rfqItem == null) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "RFQ item not found: " + input.rfqItemId());
            }
            BigDecimal lineNet = input.unitPrice().multiply(input.quotedQty()).setScale(4, RoundingMode.HALF_UP);
            BigDecimal lineTax = lineNet.multiply(input.taxRate())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineNet.add(lineTax).setScale(4, RoundingMode.HALF_UP);

            subtotal = subtotal.add(lineNet);
            totalTax = totalTax.add(lineTax);

            QuotationItemEntity qi = new QuotationItemEntity();
            qi.setId(UUID.randomUUID());
            qi.setQuotationId(quoteId);
            qi.setRfqItemId(rfqItem.getId());
            qi.setProductVariantId(input.productVariantId());
            qi.setUnitPrice(input.unitPrice().setScale(4, RoundingMode.HALF_UP));
            qi.setTaxRate(input.taxRate().setScale(2, RoundingMode.HALF_UP));
            qi.setQuotedQty(input.quotedQty().setScale(4, RoundingMode.HALF_UP));
            qi.setLineTotal(lineTotal);
            qi.setRemarks(input.remarks() != null ? input.remarks().trim() : null);
            itemsToSave.add(qi);
        }

        BigDecimal shipping = req.shippingAmount().setScale(4, RoundingMode.HALF_UP);
        BigDecimal grandTotal = subtotal.add(totalTax).add(shipping).setScale(4, RoundingMode.HALF_UP);
        OffsetDateTime now = OffsetDateTime.now();

        QuotationEntity quote = new QuotationEntity();
        quote.setId(quoteId);
        quote.setRfqId(rfqId);
        quote.setSupplierProfileId(supplier.getId());
        quote.setOrganizationId(rfq.getOrganizationId());
        quote.setQuoteNumber("QT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        quote.setValidUntil(req.validUntil());
        quote.setLeadTimeDays(req.leadTimeDays());
        quote.setSubtotalAmount(subtotal.setScale(4, RoundingMode.HALF_UP));
        quote.setTaxAmount(totalTax.setScale(4, RoundingMode.HALF_UP));
        quote.setShippingAmount(shipping);
        quote.setTotalAmount(grandTotal);
        quote.setStatus("SUBMITTED");
        quote.setSubmittedAt(now);
        quotationRepository.save(quote);

        quotationItemRepository.saveAll(itemsToSave);

        invitation.setStatus("QUOTED");
        invitation.setRespondedAt(now);
        invitationRepository.save(invitation);

        auditService.record(
                rfq.getOrganizationId(),
                actorUserId,
                actorEmail,
                "QUOTATION_SUBMITTED",
                "QUOTATION",
                quote.getId().toString(),
                ipAddress,
                Map.of("rfqId", rfqId.toString(), "totalAmount", grandTotal, "leadTimeDays", req.leadTimeDays())
        );

        return mapViews(List.of(quote)).get(0);
    }

    @Transactional(readOnly = true)
    public List<QuotationDtos.QuotationView> compareQuotationsForRfq(UUID actorUserId, UUID orgId, UUID rfqId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        rfqRepository.findByIdAndOrganizationId(rfqId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "RFQ not found"));
        List<QuotationEntity> quotes = quotationRepository.findByRfqIdOrderByTotalAmountAscLeadTimeDaysAsc(rfqId);
        return mapViews(quotes);
    }

    @Transactional(readOnly = true)
    public List<QuotationDtos.QuotationView> listOrgQuotations(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return mapViews(quotationRepository.findByOrganizationIdOrderBySubmittedAtDesc(orgId));
    }

    private List<QuotationDtos.QuotationView> mapViews(List<QuotationEntity> quotes) {
        if (quotes.isEmpty()) return List.of();
        Map<UUID, RfqEntity> rfqs = rfqRepository
                .findAllById(quotes.stream().map(QuotationEntity::getRfqId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(RfqEntity::getId, r -> r));
        Map<UUID, String> supplierNames = supplierProfileRepository
                .findAllById(quotes.stream().map(QuotationEntity::getSupplierProfileId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));

        List<QuotationItemEntity> allItems = quotationItemRepository.findByQuotationIdIn(
                quotes.stream().map(QuotationEntity::getId).toList());
        Map<UUID, RfqItemEntity> rfqItems = rfqItemRepository
                .findAllById(allItems.stream().map(QuotationItemEntity::getRfqItemId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(RfqItemEntity::getId, i -> i));

        Map<UUID, List<QuotationDtos.QuotationItemView>> itemsByQuote = new HashMap<>();
        for (QuotationItemEntity qi : allItems) {
            RfqItemEntity ri = rfqItems.get(qi.getRfqItemId());
            itemsByQuote.computeIfAbsent(qi.getQuotationId(), k -> new ArrayList<>())
                    .add(new QuotationDtos.QuotationItemView(
                            qi.getId(),
                            qi.getRfqItemId(),
                            ri != null ? ri.getDescription() : "Item",
                            ri != null ? ri.getUomCode() : "UNIT",
                            qi.getProductVariantId(),
                            qi.getUnitPrice(),
                            qi.getTaxRate(),
                            qi.getQuotedQty(),
                            qi.getLineTotal(),
                            qi.getRemarks()
                    ));
        }

        BigDecimal minTotal = quotes.stream().map(QuotationEntity::getTotalAmount).min(Comparator.naturalOrder()).orElse(BigDecimal.ONE);
        int minLead = quotes.stream().mapToInt(QuotationEntity::getLeadTimeDays).min().orElse(1);
        Set<UUID> supplierIds = quotes.stream().map(QuotationEntity::getSupplierProfileId).collect(Collectors.toSet());

        Map<UUID, BigDecimal> stockBySupplier = new HashMap<>();
        Map<UUID, Integer> reliabilityBySupplier = new HashMap<>();
        for (UUID supId : supplierIds) {
            List<WarehouseEntity> whs = warehouseRepository.findBySupplierProfileIdOrderByNameAsc(supId);
            BigDecimal totalAvail = BigDecimal.ZERO;
            if (!whs.isEmpty()) {
                for (InventoryBalanceEntity ib : inventoryBalanceRepository.findByWarehouseIdIn(whs.stream().map(WarehouseEntity::getId).toList())) {
                    totalAvail = totalAvail.add(ib.getAvailableQty());
                }
            }
            stockBySupplier.put(supId, totalAvail);

            List<PurchaseOrderEntity> supPos = purchaseOrderRepository.findBySupplierProfileIdAndStatusInOrderByCreatedAtDesc(
                    supId, List.of("ISSUED", "PARTIALLY_DELIVERED", "COMPLETED"));
            if (supPos.isEmpty()) {
                reliabilityBySupplier.put(supId, 80); // Baseline score for newly onboarded verified suppliers
            } else {
                List<PurchaseOrderItemEntity> items = purchaseOrderItemRepository.findByPurchaseOrderIdIn(
                        supPos.stream().map(PurchaseOrderEntity::getId).toList());
                BigDecimal rec = items.stream().map(PurchaseOrderItemEntity::getReceivedQty).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal rej = items.stream().map(PurchaseOrderItemEntity::getRejectedQty).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal denom = rec.add(rej);
                int score = denom.compareTo(BigDecimal.ZERO) > 0
                        ? rec.multiply(BigDecimal.valueOf(100)).divide(denom, 0, RoundingMode.HALF_UP).intValue()
                        : 85;
                reliabilityBySupplier.put(supId, Math.max(40, Math.min(100, score)));
            }
        }

        List<QuotationDtos.QuotationView> scored = new ArrayList<>();
        for (QuotationEntity q : quotes) {
            RfqEntity rfq = rfqs.get(q.getRfqId());
            BigDecimal availStock = stockBySupplier.getOrDefault(q.getSupplierProfileId(), BigDecimal.ZERO);
            int relScore = reliabilityBySupplier.getOrDefault(q.getSupplierProfileId(), 80);
            double priceRatio = q.getTotalAmount().compareTo(BigDecimal.ZERO) > 0
                    ? minTotal.divide(q.getTotalAmount(), 4, RoundingMode.HALF_UP).doubleValue()
                    : 1.0;
            double leadRatio = q.getLeadTimeDays() > 0 ? Math.min(1.0, (double) minLead / q.getLeadTimeDays()) : 1.0;
            double stockRatio = availStock.compareTo(BigDecimal.ZERO) > 0 ? 1.0 : 0.4;
            int weightedScore = (int) Math.round(priceRatio * 50.0 + leadRatio * 20.0 + (relScore / 100.0) * 20.0 + stockRatio * 10.0);

            String tag;
            if (weightedScore >= 85 && q.getTotalAmount().compareTo(minTotal) == 0) {
                tag = "BALANCED_AND_LOWEST";
            } else if (q.getTotalAmount().compareTo(minTotal) == 0) {
                tag = "LOWEST_LANDED_COST";
            } else if (q.getLeadTimeDays() == minLead) {
                tag = "FASTEST_DELIVERY";
            } else {
                tag = weightedScore >= 75 ? "BALANCED_RECOMMENDATION" : "ALTERNATIVE";
            }

            scored.add(new QuotationDtos.QuotationView(
                    q.getId(),
                    q.getRfqId(),
                    rfq != null ? rfq.getRfqNumber() : "RFQ",
                    rfq != null ? rfq.getTitle() : "RFQ",
                    q.getSupplierProfileId(),
                    supplierNames.getOrDefault(q.getSupplierProfileId(), "Supplier"),
                    q.getQuoteNumber(),
                    q.getValidUntil(),
                    q.getLeadTimeDays(),
                    q.getSubtotalAmount(),
                    q.getTaxAmount(),
                    q.getShippingAmount(),
                    q.getTotalAmount(),
                    q.getStatus(),
                    q.getSubmittedAt(),
                    itemsByQuote.getOrDefault(q.getId(), List.of()),
                    availStock,
                    relScore,
                    weightedScore,
                    tag
            ));
        }
        scored.sort(Comparator.comparingInt(QuotationDtos.QuotationView::weightedScore).reversed()
                .thenComparing(QuotationDtos.QuotationView::totalAmount));
        return scored;
    }
}
