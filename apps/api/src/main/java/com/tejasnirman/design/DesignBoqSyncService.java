package com.tejasnirman.design;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.catalog.CategoryEntity;
import com.tejasnirman.catalog.CategoryRepository;
import com.tejasnirman.catalog.ProductRepository;
import com.tejasnirman.catalog.UnitOfMeasureRepository;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.procurement.*;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class DesignBoqSyncService {
    private final DesignProjectRepository designRepository;
    private final DesignBoqSyncRepository syncRepository;
    private final ProjectRepository projectRepository;
    private final BoqRepository boqRepository;
    private final BoqSectionRepository sectionRepository;
    private final BoqItemRepository boqItemRepository;
    private final RfqRepository rfqRepository;
    private final CategoryRepository categoryRepository;
    private final UnitOfMeasureRepository uomRepository;
    private final ProductRepository productRepository;
    private final ProcurementService procurementService;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public DesignBoqSyncService(
            DesignProjectRepository designRepository,
            DesignBoqSyncRepository syncRepository,
            ProjectRepository projectRepository,
            BoqRepository boqRepository,
            BoqSectionRepository sectionRepository,
            BoqItemRepository boqItemRepository,
            RfqRepository rfqRepository,
            CategoryRepository categoryRepository,
            UnitOfMeasureRepository uomRepository,
            ProductRepository productRepository,
            ProcurementService procurementService,
            TenantAuthorizationService tenantAuth,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.designRepository = designRepository;
        this.syncRepository = syncRepository;
        this.projectRepository = projectRepository;
        this.boqRepository = boqRepository;
        this.sectionRepository = sectionRepository;
        this.boqItemRepository = boqItemRepository;
        this.rfqRepository = rfqRepository;
        this.categoryRepository = categoryRepository;
        this.uomRepository = uomRepository;
        this.productRepository = productRepository;
        this.procurementService = procurementService;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<DesignDtos.DesignBoqSyncLogView> listSyncHistory(UUID actorUserId, UUID orgId, UUID designId) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:read");
        DesignProjectEntity design = designRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));
        return syncRepository.findByDesignProjectIdOrderByCreatedAtDesc(design.getId()).stream()
                .map(s -> new DesignDtos.DesignBoqSyncLogView(
                        s.getId(), s.getDesignProjectId(), s.getDesignVersionNumber(),
                        s.getBoqId(), s.getBoqVersionNumber(), s.getTriggerReason(),
                        s.isEstimate(), s.getCreatedAt(), s.getLinesSummaryJson()
                ))
                .toList();
    }

    @Transactional
    public ProcurementDtos.BoqView syncDesignToBoq(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID designId,
            DesignDtos.SyncDesignToBoqRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:manage");
        tenantAuth.requirePermission(actorUserId, orgId, "procurement:manage");

        DesignProjectEntity design = designRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));
        ProjectEntity project = projectRepository.findByIdAndOrganizationId(req.projectId(), orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in organization"));

        if (!Objects.equals(design.getProjectId(), project.getId())) {
            design.setProjectId(project.getId());
            designRepository.save(design);
        }

        OffsetDateTime now = OffsetDateTime.now();
        Optional<BoqEntity> latestOpt = boqRepository.findTopByProjectIdOrderByVersionNumberDesc(project.getId());

        // Preserve any non-DRAFT BOQ (LOCKED / APPROVED) OR any BOQ already referenced by RFQs by spawning a new version
        boolean mustCreateNewVersion = latestOpt.isEmpty()
                || Boolean.TRUE.equals(req.createNewBoqVersion())
                || !"DRAFT".equalsIgnoreCase(latestOpt.get().getStatus())
                || rfqRepository.existsByBoqId(latestOpt.get().getId());

        BoqEntity targetBoq;
        if (mustCreateNewVersion) {
            int nextVersion = latestOpt.map(b -> b.getVersionNumber() + 1).orElse(1);
            targetBoq = new BoqEntity();
            targetBoq.setId(UUID.randomUUID());
            targetBoq.setProjectId(project.getId());
            targetBoq.setOrganizationId(orgId);
            targetBoq.setTitle(
                    req.boqTitle() != null && !req.boqTitle().isBlank()
                            ? req.boqTitle().trim()
                            : design.getTitle() + " — 3D Takeoff BOQ"
            );
            targetBoq.setVersionNumber(nextVersion);
            targetBoq.setStatus("DRAFT");
            targetBoq.setCreatedByUserId(actorUserId);
            targetBoq.setCreatedAt(now);
        } else {
            targetBoq = latestOpt.get();
            List<BoqSectionEntity> existingSections = sectionRepository.findByBoqIdOrderBySortOrderAsc(targetBoq.getId());
            if (!existingSections.isEmpty()) {
                List<UUID> secIds = existingSections.stream().map(BoqSectionEntity::getId).toList();
                List<BoqItemEntity> oldItems = boqItemRepository.findByBoqSectionIdIn(secIds);
                boqItemRepository.deleteAllInBatch(oldItems);
                sectionRepository.deleteAllInBatch(existingSections);
                boqItemRepository.flush();
            }
        }

        targetBoq.setSourceDesignId(design.getId());
        targetBoq.setSourceDesignVersionNumber(design.getCurrentVersionNumber());
        targetBoq.setNotes(
                "Indicative estimate only — synced from 3D Design v" + design.getCurrentVersionNumber()
                        + " (" + req.triggerReason() + "). Not certified architectural or structural engineering deliverables."
        );
        targetBoq.setUpdatedAt(now);
        boqRepository.saveAndFlush(targetBoq);

        Map<String, CategoryEntity> categoryBySlug = new HashMap<>();
        for (CategoryEntity c : categoryRepository.findAll()) {
            categoryBySlug.put(c.getSlug().toLowerCase(), c);
        }
        CategoryEntity fallbackCat = categoryBySlug.getOrDefault(
                "masonry-blocks",
                categoryBySlug.values().stream().findFirst()
                        .orElseThrow(() -> new DomainException(ErrorCode.INTERNAL_ERROR, "Seed catalog categories missing"))
        );

        Map<String, BoqSectionEntity> sectionMap = new LinkedHashMap<>();
        int sortOrder = 1;
        for (DesignDtos.DesignBoqTakeoffLineRequest line : req.lines()) {
            String uomCode = line.uomCode().trim().toUpperCase();
            if (!uomRepository.existsById(uomCode)) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported unit of measure: " + uomCode);
            }
            if (line.mappedProductId() != null && !productRepository.existsById(line.mappedProductId())) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "Mapped catalog product not found");
            }
            String secCode = line.sectionCode().trim().toUpperCase();
            BoqSectionEntity section = sectionMap.get(secCode);
            if (section == null) {
                section = new BoqSectionEntity();
                section.setId(UUID.randomUUID());
                section.setBoqId(targetBoq.getId());
                section.setOrganizationId(orgId);
                section.setCode(secCode);
                section.setTitle(line.sectionTitle().trim());
                section.setSortOrder(sortOrder++);
                sectionRepository.save(section);
                sectionMap.put(secCode, section);
            }

            CategoryEntity category = categoryBySlug.getOrDefault(line.categorySlug().trim().toLowerCase(), fallbackCat);
            BoqItemEntity item = new BoqItemEntity();
            item.setId(UUID.randomUUID());
            item.setBoqSectionId(section.getId());
            item.setOrganizationId(orgId);
            item.setItemCode(line.itemCode().trim().toUpperCase());
            item.setDescription(line.description().trim());
            item.setCategoryId(category.getId());
            item.setUomCode(uomCode);
            item.setEstimatedQty(line.estimatedQty());
            item.setWastagePercent(line.wastagePercent());
            item.setTargetUnitRate(line.targetUnitRate());
            item.setEstimate(true);
            item.setSourceComponentKey(line.sourceKey().trim());
            item.setMappedProductId(line.mappedProductId());
            item.setMappedComponentIdsJson(writeJson(line.sourceComponentIds()));
            boqItemRepository.save(item);
        }

        DesignBoqSyncEntity log = new DesignBoqSyncEntity();
        log.setId(UUID.randomUUID());
        log.setOrganizationId(orgId);
        log.setDesignProjectId(design.getId());
        log.setDesignVersionNumber(design.getCurrentVersionNumber());
        log.setBoqId(targetBoq.getId());
        log.setBoqVersionNumber(targetBoq.getVersionNumber());
        log.setTriggerReason(req.triggerReason().trim().toUpperCase());
        log.setEstimate(true);
        log.setLinesSummaryJson(writeJson(req.lines()));
        log.setCreatedByUserId(actorUserId);
        log.setCreatedAt(now);
        syncRepository.save(log);

        auditService.record(
                orgId, actorUserId, actorEmail, "DESIGN_BOQ_SYNCED", "BOQ", targetBoq.getId().toString(),
                ipAddress, Map.of(
                        "designId", design.getId().toString(),
                        "designVersionNumber", design.getCurrentVersionNumber(),
                        "boqVersionNumber", targetBoq.getVersionNumber(),
                        "triggerReason", log.getTriggerReason(),
                        "lineCount", req.lines().size()
                )
        );

        return procurementService.toBoqView(targetBoq);
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new DomainException(ErrorCode.INTERNAL_ERROR, "Failed to serialize sync metadata");
        }
    }
}
