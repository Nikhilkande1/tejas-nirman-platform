package com.tejasnirman.procurement;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.catalog.CategoryEntity;
import com.tejasnirman.catalog.CategoryRepository;
import com.tejasnirman.catalog.UnitOfMeasureRepository;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.organization.OrganizationMembershipEntity;
import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderItemEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderItemRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProcurementService {
    private final BoqRepository boqRepository;
    private final BoqSectionRepository sectionRepository;
    private final BoqItemRepository boqItemRepository;
    private final RfqRepository rfqRepository;
    private final RfqItemRepository rfqItemRepository;
    private final RfqInvitationRepository rfqInvitationRepository;
    private final ProjectRepository projectRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final CategoryRepository categoryRepository;
    private final UnitOfMeasureRepository uomRepository;
    private final SupplierProfileRepository supplierProfileRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final TenantAuthorizationService tenantAuth;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public ProcurementService(
            BoqRepository boqRepository,
            BoqSectionRepository sectionRepository,
            BoqItemRepository boqItemRepository,
            RfqRepository rfqRepository,
            RfqItemRepository rfqItemRepository,
            RfqInvitationRepository rfqInvitationRepository,
            ProjectRepository projectRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            CategoryRepository categoryRepository,
            UnitOfMeasureRepository uomRepository,
            SupplierProfileRepository supplierProfileRepository,
            OrganizationMembershipRepository membershipRepository,
            TenantAuthorizationService tenantAuth,
            NotificationService notificationService,
            AuditService auditService
    ) {
        this.boqRepository = boqRepository;
        this.sectionRepository = sectionRepository;
        this.boqItemRepository = boqItemRepository;
        this.rfqRepository = rfqRepository;
        this.rfqItemRepository = rfqItemRepository;
        this.rfqInvitationRepository = rfqInvitationRepository;
        this.projectRepository = projectRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.categoryRepository = categoryRepository;
        this.uomRepository = uomRepository;
        this.supplierProfileRepository = supplierProfileRepository;
        this.membershipRepository = membershipRepository;
        this.tenantAuth = tenantAuth;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ProcurementDtos.BoqView> listBoqs(UUID actorUserId, UUID orgId, UUID projectId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        List<BoqEntity> boqs = projectId != null
                ? boqRepository.findByOrganizationIdAndProjectIdOrderByVersionNumberDesc(orgId, projectId)
                : boqRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        return boqs.stream().map(this::toBoqView).toList();
    }

    @Transactional
    public ProcurementDtos.BoqView createBoq(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID projectId,
            ProcurementDtos.CreateBoqRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        ProjectEntity project = projectRepository.findByIdAndOrganizationId(projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in organization"));

        int nextVersion = boqRepository.findTopByProjectIdOrderByVersionNumberDesc(projectId)
                .map(b -> b.getVersionNumber() + 1)
                .orElse(1);

        OffsetDateTime now = OffsetDateTime.now();
        BoqEntity boq = new BoqEntity();
        boq.setId(UUID.randomUUID());
        boq.setProjectId(project.getId());
        boq.setOrganizationId(orgId);
        boq.setTitle(req.title().trim());
        boq.setVersionNumber(nextVersion);
        boq.setStatus("DRAFT");
        boq.setNotes(req.notes() != null ? req.notes().trim() : null);
        boq.setCreatedByUserId(actorUserId);
        boq.setCreatedAt(now);
        boq.setUpdatedAt(now);
        boqRepository.save(boq);

        int sort = 1;
        int totalItems = 0;
        for (ProcurementDtos.BoqSectionInput secInput : req.sections()) {
            BoqSectionEntity section = new BoqSectionEntity();
            section.setId(UUID.randomUUID());
            section.setBoqId(boq.getId());
            section.setOrganizationId(orgId);
            section.setCode(secInput.code().trim().toUpperCase());
            section.setTitle(secInput.title().trim());
            section.setSortOrder(sort++);
            sectionRepository.save(section);

            for (ProcurementDtos.BoqItemInput itemInput : secInput.items()) {
                if (!categoryRepository.existsById(itemInput.categoryId())) {
                    throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid BOQ item category");
                }
                String uomCode = itemInput.uomCode().trim().toUpperCase();
                if (!uomRepository.existsById(uomCode)) {
                    throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid unit of measure: " + uomCode);
                }
                BoqItemEntity item = new BoqItemEntity();
                item.setId(UUID.randomUUID());
                item.setBoqSectionId(section.getId());
                item.setOrganizationId(orgId);
                item.setItemCode(itemInput.itemCode().trim().toUpperCase());
                item.setDescription(itemInput.description().trim());
                item.setCategoryId(itemInput.categoryId());
                item.setUomCode(uomCode);
                item.setEstimatedQty(itemInput.estimatedQty());
                item.setWastagePercent(itemInput.wastagePercent());
                item.setTargetUnitRate(itemInput.targetUnitRate());
                item.setEstimate(true);
                boqItemRepository.save(item);
                totalItems++;
            }
        }

        auditService.record(
                orgId, actorUserId, actorEmail, "BOQ_CREATED", "BOQ", boq.getId().toString(),
                ipAddress, Map.of("projectId", projectId.toString(), "versionNumber", nextVersion, "items", totalItems)
        );
        return toBoqView(boq);
    }

    @Transactional
    public ProcurementDtos.BoqItemView updateBoqItem(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID boqId,
            UUID itemId,
            ProcurementDtos.UpdateBoqItemRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        BoqEntity boq = boqRepository.findByIdAndOrganizationId(boqId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ not found"));
        if (!"DRAFT".equals(boq.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Locked BOQ items cannot be edited; create a new BOQ version");
        }
        BoqItemEntity item = boqItemRepository.findByIdAndOrganizationId(itemId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ item not found"));
        BoqSectionEntity section = sectionRepository.findById(item.getBoqSectionId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ section not found"));
        if (!section.getBoqId().equals(boq.getId())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "BOQ item does not belong to the specified draft BOQ");
        }

        BigDecimal previousQty = item.getEstimatedQty();
        BigDecimal previousRate = item.getTargetUnitRate();
        item.setEstimatedQty(req.estimatedQty());
        item.setWastagePercent(req.wastagePercent());
        item.setTargetUnitRate(req.targetUnitRate());
        boqItemRepository.save(item);

        auditService.record(
                orgId, actorUserId, actorEmail, "BOQ_ITEM_UPDATED", "BOQ_ITEM", item.getId().toString(),
                ipAddress, Map.of(
                        "boqId", boqId.toString(),
                        "previousQty", previousQty,
                        "newQty", req.estimatedQty(),
                        "previousRate", previousRate,
                        "newRate", req.targetUnitRate()
                )
        );
        String catName = categoryRepository.findById(item.getCategoryId()).map(CategoryEntity::getName).orElse("Material");
        return new ProcurementDtos.BoqItemView(
                item.getId(), item.getItemCode(), item.getDescription(), item.getCategoryId(), catName,
                item.getUomCode(), item.getEstimatedQty(), item.getWastagePercent(), item.getTargetUnitRate(),
                item.isEstimate(), item.getSourceComponentKey(), item.getMappedProductId()
        );
    }

    @Transactional
    public ProcurementDtos.BoqView addBoqItem(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID boqId,
            ProcurementDtos.AddBoqItemRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        BoqEntity boq = boqRepository.findByIdAndOrganizationId(boqId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ not found"));
        if (!"DRAFT".equals(boq.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Locked BOQ cannot receive new lines; create a new BOQ version");
        }
        if (!categoryRepository.existsById(req.categoryId())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid BOQ item category");
        }
        String uomCode = req.uomCode().trim().toUpperCase();
        if (!uomRepository.existsById(uomCode)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid unit of measure: " + uomCode);
        }

        String secCode = req.sectionCode().trim().toUpperCase();
        BoqSectionEntity section = sectionRepository.findByBoqIdAndCodeIgnoreCase(boq.getId(), secCode)
                .orElseGet(() -> {
                    int nextOrder = sectionRepository.findByBoqIdOrderBySortOrderAsc(boq.getId()).size() + 1;
                    BoqSectionEntity createdSec = new BoqSectionEntity();
                    createdSec.setId(UUID.randomUUID());
                    createdSec.setBoqId(boq.getId());
                    createdSec.setOrganizationId(orgId);
                    createdSec.setCode(secCode);
                    createdSec.setTitle(req.sectionTitle().trim());
                    createdSec.setSortOrder(nextOrder);
                    return sectionRepository.save(createdSec);
                });

        BoqItemEntity item = new BoqItemEntity();
        item.setId(UUID.randomUUID());
        item.setBoqSectionId(section.getId());
        item.setOrganizationId(orgId);
        item.setItemCode(req.itemCode().trim().toUpperCase());
        item.setDescription(req.description().trim());
        item.setCategoryId(req.categoryId());
        item.setUomCode(uomCode);
        item.setEstimatedQty(req.estimatedQty());
        item.setWastagePercent(req.wastagePercent());
        item.setTargetUnitRate(req.targetUnitRate());
        item.setEstimate(true);
        boqItemRepository.save(item);

        boq.setUpdatedAt(OffsetDateTime.now());
        boqRepository.save(boq);

        auditService.record(
                orgId, actorUserId, actorEmail, "BOQ_ITEM_ADDED", "BOQ_ITEM", item.getId().toString(),
                ipAddress, Map.of("boqId", boqId.toString(), "itemCode", item.getItemCode(), "qty", req.estimatedQty())
        );
        return toBoqView(boq);
    }

    @Transactional
    public void deleteBoqItem(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID boqId,
            UUID itemId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        BoqEntity boq = boqRepository.findByIdAndOrganizationId(boqId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ not found"));
        if (!"DRAFT".equals(boq.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Locked BOQ items cannot be deleted; create a new BOQ version");
        }
        BoqItemEntity item = boqItemRepository.findByIdAndOrganizationId(itemId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ item not found"));
        BoqSectionEntity section = sectionRepository.findById(item.getBoqSectionId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ section not found"));
        if (!section.getBoqId().equals(boq.getId())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "BOQ item does not belong to the specified draft BOQ");
        }
        boqItemRepository.delete(item);
        auditService.record(
                orgId, actorUserId, actorEmail, "BOQ_ITEM_DELETED", "BOQ_ITEM", item.getId().toString(),
                ipAddress, Map.of("boqId", boqId.toString(), "itemCode", item.getItemCode())
        );
    }

    @Transactional(readOnly = true)
    public List<ProcurementDtos.QuantityLedgerRow> getProjectQuantityLedger(UUID actorUserId, UUID orgId, UUID projectId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        projectRepository.findByIdAndOrganizationId(projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));

        List<BoqEntity> boqs = boqRepository.findByOrganizationIdAndProjectIdOrderByVersionNumberDesc(orgId, projectId);
        if (boqs.isEmpty()) return List.of();

        List<PurchaseOrderEntity> pos = purchaseOrderRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId);
        List<PurchaseOrderItemEntity> poItems = pos.isEmpty()
                ? List.of()
                : purchaseOrderItemRepository.findByPurchaseOrderIdIn(pos.stream().map(PurchaseOrderEntity::getId).toList());

        Map<UUID, BigDecimal> orderedByBoqItem = new HashMap<>();
        Map<UUID, BigDecimal> deliveredByBoqItem = new HashMap<>();
        Map<UUID, BigDecimal> rejectedByBoqItem = new HashMap<>();
        for (PurchaseOrderItemEntity poi : poItems) {
            if (poi.getBoqItemId() != null) {
                orderedByBoqItem.merge(poi.getBoqItemId(), poi.getOrderedQty(), BigDecimal::add);
                deliveredByBoqItem.merge(poi.getBoqItemId(), poi.getReceivedQty(), BigDecimal::add);
                rejectedByBoqItem.merge(poi.getBoqItemId(), poi.getRejectedQty(), BigDecimal::add);
            }
        }

        List<ProcurementDtos.QuantityLedgerRow> rows = new ArrayList<>();
        for (BoqEntity boq : boqs) {
            List<BoqSectionEntity> sections = sectionRepository.findByBoqIdOrderBySortOrderAsc(boq.getId());
            if (sections.isEmpty()) continue;
            List<BoqItemEntity> items = boqItemRepository.findByBoqSectionIdIn(sections.stream().map(BoqSectionEntity::getId).toList());
            for (BoqItemEntity item : items) {
                BigDecimal estimated = item.getEstimatedQty();
                BigDecimal approved = "LOCKED".equals(boq.getStatus()) ? estimated : BigDecimal.ZERO;
                BigDecimal ordered = orderedByBoqItem.getOrDefault(item.getId(), BigDecimal.ZERO);
                BigDecimal delivered = deliveredByBoqItem.getOrDefault(item.getId(), BigDecimal.ZERO);
                BigDecimal wastedAllowance = estimated.multiply(item.getWastagePercent())
                        .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                BigDecimal rejected = rejectedByBoqItem.getOrDefault(item.getId(), BigDecimal.ZERO);
                BigDecimal wasted = wastedAllowance.add(rejected);
                BigDecimal consumed = BigDecimal.ZERO; // Populated once site daily consumption log increments are added
                BigDecimal baseline = approved.compareTo(BigDecimal.ZERO) > 0 ? approved : estimated;
                BigDecimal remaining = baseline.subtract(ordered).max(BigDecimal.ZERO);
                rows.add(new ProcurementDtos.QuantityLedgerRow(
                        boq.getId(), boq.getTitle(), boq.getStatus(),
                        item.getId(), item.getItemCode(), item.getDescription(), item.getUomCode(),
                        estimated, approved, ordered, delivered, consumed, wasted, remaining, item.getTargetUnitRate()
                ));
            }
        }
        return rows;
    }

    @Transactional
    public ProcurementDtos.BoqView lockBoq(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID boqId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        BoqEntity boq = boqRepository.findByIdAndOrganizationId(boqId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ not found"));
        if (!"DRAFT".equals(boq.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "BOQ is already " + boq.getStatus());
        }
        boq.setStatus("LOCKED");
        boq.setUpdatedAt(OffsetDateTime.now());
        boqRepository.save(boq);

        auditService.record(
                orgId, actorUserId, actorEmail, "BOQ_LOCKED", "BOQ", boq.getId().toString(),
                ipAddress, Map.of("versionNumber", boq.getVersionNumber())
        );
        return toBoqView(boq);
    }

    @Transactional(readOnly = true)
    public List<ProcurementDtos.RfqView> listRfqs(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:read");
        return rfqRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .map(this::toRfqView)
                .toList();
    }

    @Transactional
    public ProcurementDtos.RfqView createRfq(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            ProcurementDtos.CreateRfqRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");
        if (req.submissionDeadline().isBefore(OffsetDateTime.now())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "RFQ submission deadline must be in the future");
        }
        ProjectEntity project = projectRepository.findByIdAndOrganizationId(req.projectId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
        BoqEntity boq = boqRepository.findByIdAndOrganizationId(req.boqId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "BOQ not found"));
        if (!boq.getProjectId().equals(project.getId())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "BOQ does not belong to the selected project");
        }

        List<BoqSectionEntity> sections = sectionRepository.findByBoqIdOrderBySortOrderAsc(boq.getId());
        Map<UUID, BoqItemEntity> boqItemMap = sections.isEmpty()
                ? Map.of()
                : boqItemRepository.findByBoqSectionIdIn(sections.stream().map(BoqSectionEntity::getId).toList())
                        .stream()
                        .collect(Collectors.toMap(BoqItemEntity::getId, i -> i));

        List<BoqItemEntity> selectedItems = new ArrayList<>();
        for (UUID itemId : req.boqItemIds()) {
            BoqItemEntity item = boqItemMap.get(itemId);
            if (item == null) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "BOQ item " + itemId + " does not belong to BOQ");
            }
            selectedItems.add(item);
        }

        List<SupplierProfileEntity> suppliers = supplierProfileRepository.findAllById(req.supplierProfileIds());
        if (suppliers.size() != new HashSet<>(req.supplierProfileIds()).size()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "One or more selected suppliers were not found");
        }
        for (SupplierProfileEntity supplier : suppliers) {
            if (!"APPROVED".equals(supplier.getOnboardingStatus())) {
                throw new DomainException(
                        ErrorCode.SUPPLIER_NOT_APPROVED,
                        "Cannot invite unapproved supplier: " + supplier.getLegalName()
                );
            }
        }

        OffsetDateTime now = OffsetDateTime.now();
        RfqEntity rfq = new RfqEntity();
        rfq.setId(UUID.randomUUID());
        rfq.setProjectId(project.getId());
        rfq.setOrganizationId(orgId);
        rfq.setBoqId(boq.getId());
        rfq.setSourceDesignId(boq.getSourceDesignId());
        rfq.setRfqNumber("RFQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        rfq.setTitle(req.title().trim());
        rfq.setSubmissionDeadline(req.submissionDeadline());
        rfq.setStatus("OPEN");
        rfq.setCreatedByUserId(actorUserId);
        rfq.setCreatedAt(now);
        rfqRepository.save(rfq);

        for (BoqItemEntity boqItem : selectedItems) {
            RfqItemEntity rfqItem = new RfqItemEntity();
            rfqItem.setId(UUID.randomUUID());
            rfqItem.setRfqId(rfq.getId());
            rfqItem.setBoqItemId(boqItem.getId());
            rfqItem.setDescription(boqItem.getDescription());
            rfqItem.setUomCode(boqItem.getUomCode());
            rfqItem.setRequestedQty(boqItem.getEstimatedQty());
            rfqItemRepository.save(rfqItem);
        }

        for (SupplierProfileEntity supplier : suppliers) {
            RfqInvitationEntity inv = new RfqInvitationEntity();
            inv.setId(UUID.randomUUID());
            inv.setRfqId(rfq.getId());
            inv.setSupplierProfileId(supplier.getId());
            inv.setStatus("INVITED");
            inv.setInvitedAt(now);
            rfqInvitationRepository.save(inv);

            for (OrganizationMembershipEntity m : membershipRepository
                    .findByOrganizationIdAndStatusOrderByJoinedAtAsc(supplier.getOrganizationId(), "ACTIVE")) {
                notificationService.notifyInApp(
                        m.getUserId(),
                        supplier.getOrganizationId(),
                        "New RFQ Invitation: " + rfq.getRfqNumber(),
                        rfq.getTitle() + " (Deadline: " + rfq.getSubmissionDeadline() + ")",
                        "/supplier/rfqs"
                );
            }
        }

        auditService.record(
                orgId, actorUserId, actorEmail, "RFQ_CREATED", "RFQ", rfq.getId().toString(),
                ipAddress, Map.of("rfqNumber", rfq.getRfqNumber(), "invitedSuppliers", suppliers.size())
        );

        return toRfqView(rfq);
    }

    public ProcurementDtos.RfqView toRfqView(RfqEntity rfq) {
        String projectName = projectRepository.findById(rfq.getProjectId()).map(ProjectEntity::getName).orElse("Project");
        List<ProcurementDtos.RfqItemView> items = rfqItemRepository.findByRfqId(rfq.getId()).stream()
                .map(i -> new ProcurementDtos.RfqItemView(i.getId(), i.getBoqItemId(), i.getDescription(), i.getUomCode(), i.getRequestedQty()))
                .toList();
        List<RfqInvitationEntity> invitations = rfqInvitationRepository.findByRfqId(rfq.getId());
        Map<UUID, String> supplierNames = supplierProfileRepository
                .findAllById(invitations.stream().map(RfqInvitationEntity::getSupplierProfileId).toList())
                .stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));

        List<ProcurementDtos.RfqInvitationView> invViews = invitations.stream()
                .map(inv -> new ProcurementDtos.RfqInvitationView(
                        inv.getId(),
                        inv.getSupplierProfileId(),
                        supplierNames.getOrDefault(inv.getSupplierProfileId(), "Supplier"),
                        inv.getStatus(),
                        inv.getInvitedAt(),
                        inv.getRespondedAt()
                ))
                .toList();
        return new ProcurementDtos.RfqView(
                rfq.getId(), rfq.getProjectId(), projectName, rfq.getBoqId(),
                rfq.getRfqNumber(), rfq.getTitle(), rfq.getSubmissionDeadline(),
                rfq.getStatus(), rfq.getCreatedAt(), items, invViews
        );
    }

    public ProcurementDtos.BoqView toBoqView(BoqEntity boq) {
        String projectName = projectRepository.findById(boq.getProjectId()).map(ProjectEntity::getName).orElse("Project");
        List<BoqSectionEntity> sections = sectionRepository.findByBoqIdOrderBySortOrderAsc(boq.getId());
        List<BoqItemEntity> allItems = sections.isEmpty()
                ? List.of()
                : boqItemRepository.findByBoqSectionIdIn(sections.stream().map(BoqSectionEntity::getId).toList());
        Map<UUID, String> catNames = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(CategoryEntity::getId, CategoryEntity::getName));
        Map<UUID, List<ProcurementDtos.BoqItemView>> bySection = new HashMap<>();
        for (BoqItemEntity i : allItems) {
            bySection.computeIfAbsent(i.getBoqSectionId(), k -> new ArrayList<>())
                    .add(new ProcurementDtos.BoqItemView(
                            i.getId(), i.getItemCode(), i.getDescription(), i.getCategoryId(),
                            catNames.getOrDefault(i.getCategoryId(), "Material"),
                            i.getUomCode(), i.getEstimatedQty(), i.getWastagePercent(),
                            i.getTargetUnitRate(), i.isEstimate(),
                            i.getSourceComponentKey(), i.getMappedProductId()
                    ));
        }
        List<ProcurementDtos.BoqSectionView> secViews = sections.stream()
                .map(s -> new ProcurementDtos.BoqSectionView(
                        s.getId(), s.getCode(), s.getTitle(), s.getSortOrder(),
                        bySection.getOrDefault(s.getId(), List.of())
                ))
                .toList();
        return new ProcurementDtos.BoqView(
                boq.getId(), boq.getProjectId(), projectName, boq.getTitle(),
                boq.getVersionNumber(), boq.getStatus(), boq.getNotes(), boq.getVersion(),
                boq.getCreatedAt(), boq.getSourceDesignId(), boq.getSourceDesignVersionNumber(), secViews
        );
    }
}
