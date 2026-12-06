package com.tejasnirman.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.catalog.CategoryEntity;
import com.tejasnirman.catalog.CategoryRepository;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.procurement.*;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ServiceCatalogService {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final Set<String> CORE_BUCKETS = Set.of("CORE_CONSTRUCTION", "ESSENTIAL_SERVICES");
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    private final ServiceCategoryRepository categoryRepo;
    private final ServiceSubcategoryRepository subcategoryRepo;
    private final ServiceItemRepository serviceRepo;
    private final ServiceVariantRepository variantRepo;
    private final ServiceBomTemplateRepository bomRepo;
    private final ServiceSupplierRepository supplierLinkRepo;
    private final ServiceEnquiryRepository enquiryRepo;
    private final ProjectServiceSelectionRepository selectionRepo;
    private final ServiceReviewRepository reviewRepo;
    private final ProjectRepository projectRepo;
    private final BoqRepository boqRepo;
    private final BoqSectionRepository boqSectionRepo;
    private final BoqItemRepository boqItemRepo;
    private final CategoryRepository materialCategoryRepo;
    private final ProcurementService procurementService;
    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public ServiceCatalogService(
            ServiceCategoryRepository categoryRepo,
            ServiceSubcategoryRepository subcategoryRepo,
            ServiceItemRepository serviceRepo,
            ServiceVariantRepository variantRepo,
            ServiceBomTemplateRepository bomRepo,
            ServiceSupplierRepository supplierLinkRepo,
            ServiceEnquiryRepository enquiryRepo,
            ProjectServiceSelectionRepository selectionRepo,
            ServiceReviewRepository reviewRepo,
            ProjectRepository projectRepo,
            BoqRepository boqRepo,
            BoqSectionRepository boqSectionRepo,
            BoqItemRepository boqItemRepo,
            CategoryRepository materialCategoryRepo,
            ProcurementService procurementService,
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.categoryRepo = categoryRepo;
        this.subcategoryRepo = subcategoryRepo;
        this.serviceRepo = serviceRepo;
        this.variantRepo = variantRepo;
        this.bomRepo = bomRepo;
        this.supplierLinkRepo = supplierLinkRepo;
        this.enquiryRepo = enquiryRepo;
        this.selectionRepo = selectionRepo;
        this.reviewRepo = reviewRepo;
        this.projectRepo = projectRepo;
        this.boqRepo = boqRepo;
        this.boqSectionRepo = boqSectionRepo;
        this.boqItemRepo = boqItemRepo;
        this.materialCategoryRepo = materialCategoryRepo;
        this.procurementService = procurementService;
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<ServiceCatalogDtos.ServiceCategoryView> listCategories() {
        return categoryRepo.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(c -> toCategoryView(c, serviceRepo.countByCategoryIdAndActiveTrue(c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceCatalogDtos.ServiceCategoryDetailView getCategoryDetail(String slug) {
        ServiceCategoryEntity cat = categoryRepo.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Service category not found: " + slug));
        List<ServiceItemEntity> items = serviceRepo.findByCategoryIdAndActiveTrueOrderBySortOrderAsc(cat.getId());
        List<ServiceCatalogDtos.ServiceSubcategoryView> subs = subcategoryRepo
                .findByCategoryIdAndActiveTrueOrderBySortOrderAsc(cat.getId()).stream()
                .map(s -> new ServiceCatalogDtos.ServiceSubcategoryView(s.getId(), s.getSlug(), s.getName(), s.getDescription(), s.getImageUrl()))
                .toList();
        return new ServiceCatalogDtos.ServiceCategoryDetailView(
                toCategoryView(cat, items.size()),
                subs,
                items.stream().map(s -> toServiceSummary(s, cat)).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<ServiceCatalogDtos.ServiceSummaryView> searchServices(
            String categorySlug,
            String search,
            String tier,
            String costBucket,
            BigDecimal maxPriceInr,
            Boolean installationOnly,
            Boolean featuredOnly,
            Integer limit
    ) {
        Map<UUID, ServiceCategoryEntity> catMap = categoryRepo.findByActiveTrueOrderBySortOrderAsc().stream()
                .collect(Collectors.toMap(ServiceCategoryEntity::getId, c -> c));

        String q = search != null ? search.trim().toLowerCase(Locale.ROOT) : "";
        String t = tier != null ? tier.trim().toUpperCase(Locale.ROOT) : "";
        String cb = costBucket != null ? costBucket.trim().toUpperCase(Locale.ROOT) : "";
        String cSlug = categorySlug != null ? categorySlug.trim().toLowerCase(Locale.ROOT) : "";
        int maxRows = (limit != null && limit > 0) ? Math.min(limit, 600) : 200;

        return serviceRepo.findByActiveTrueOrderBySortOrderAscNameAsc().stream()
                .filter(s -> {
                    ServiceCategoryEntity cat = catMap.get(s.getCategoryId());
                    if (cat == null) return false;
                    if (!cSlug.isEmpty() && !cat.getSlug().equalsIgnoreCase(cSlug)) return false;
                    if (!t.isEmpty() && !s.getServiceTier().equalsIgnoreCase(t)) return false;
                    if (!cb.isEmpty() && !cat.getCostBucket().equalsIgnoreCase(cb)) return false;
                    if (Boolean.TRUE.equals(installationOnly) && !s.isInstallationAvailable()) return false;
                    if (Boolean.TRUE.equals(featuredOnly) && !s.isFeatured()) return false;
                    if (maxPriceInr != null && s.getIndicativePriceMinInr() != null
                            && s.getIndicativePriceMinInr().compareTo(maxPriceInr) > 0) {
                        return false;
                    }
                    if (!q.isEmpty()) {
                        String haystack = (s.getName() + " " + s.getShortDescription() + " " + cat.getName() + " " + s.getVastuGuidance())
                                .toLowerCase(Locale.ROOT);
                        return haystack.contains(q);
                    }
                    return true;
                })
                .limit(maxRows)
                .map(s -> toServiceSummary(s, catMap.get(s.getCategoryId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceCatalogDtos.ServiceDetailView getServiceDetail(String slug) {
        ServiceItemEntity s = serviceRepo.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Service not found: " + slug));
        ServiceCategoryEntity cat = categoryRepo.findById(s.getCategoryId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));

        List<ServiceCatalogDtos.ServiceVariantView> variants = variantRepo
                .findByServiceIdOrderByIndicativePriceInrAsc(s.getId()).stream()
                .map(v -> new ServiceCatalogDtos.ServiceVariantView(
                        v.getId(), v.getVariantName(), v.getSizeSpec(), v.getSpecificationsJson(),
                        v.getIndicativePriceInr(), v.getUnitCode(), v.isSampleData()
                ))
                .toList();

        List<ServiceCatalogDtos.ServiceBomTemplateView> boms = bomRepo
                .findByServiceIdOrderBySortOrderAsc(s.getId()).stream()
                .map(b -> new ServiceCatalogDtos.ServiceBomTemplateView(
                        b.getId(), b.getItemCode(), b.getMaterialName(), b.getWorkCategory(),
                        b.getUnitCode(), b.getFormulaExpression(), b.getDefaultQtyPerUnit(),
                        b.getDefaultWastagePercent(), b.getDefaultMaterialRateInr(),
                        b.getDefaultLabourRateInr(), b.getDefaultInstallationChargeInr()
                ))
                .toList();

        List<ServiceCatalogDtos.ServiceSupplierOfferView> offers = supplierLinkRepo
                .findByServiceIdAndActiveTrueOrderByUnitPriceInrAsc(s.getId()).stream()
                .map(o -> {
                    BigDecimal subtotal = o.getUnitPriceInr().add(o.getInstallationChargeInr()).add(o.getDeliveryChargeInr());
                    BigDecimal tax = subtotal.multiply(o.getGstRate()).divide(HUNDRED, 2, RoundingMode.HALF_UP);
                    BigDecimal landed = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);
                    return new ServiceCatalogDtos.ServiceSupplierOfferView(
                            o.getId(), o.getSupplierProfileId(), o.getBusinessProfileId(),
                            o.getSupplierDisplayName(), o.getBrandName(), o.getManufacturerName(),
                            o.getServiceCity(), o.getUnitPriceInr(), o.getInstallationChargeInr(),
                            o.getDeliveryChargeInr(), o.getGstRate(), landed,
                            o.getLeadTimeDays(), o.getWarrantyYears(), o.isSampleData(), o.isVerified()
                    );
                })
                .toList();

        List<ServiceCatalogDtos.ServiceReviewView> reviews = reviewRepo
                .findByServiceIdAndApprovalStatusOrderByCreatedAtDesc(s.getId(), "APPROVED").stream()
                .map(r -> new ServiceCatalogDtos.ServiceReviewView(
                        r.getId(), r.getReviewerName(), r.getRating(), r.getComment(),
                        r.getApprovalStatus(), r.isVerifiedCompletion(), r.getCreatedAt()
                ))
                .toList();

        return new ServiceCatalogDtos.ServiceDetailView(
                toServiceSummary(s, cat),
                toCategoryView(cat, serviceRepo.countByCategoryIdAndActiveTrue(cat.getId())),
                s.getDetailedDescription(),
                s.getVedicArcheologyFactor(),
                s.getWarrantySummary(),
                s.getMaintenanceRequirements(),
                parseGallery(s.getGalleryImagesJson(), s.getImageUrl()),
                variants,
                boms,
                offers,
                reviews
        );
    }

    @Transactional
    public ServiceCatalogDtos.ServiceEnquiryView submitEnquiry(
            UUID serviceId,
            UUID requesterUserId,
            ServiceCatalogDtos.CreateServiceEnquiryRequest req,
            String ipAddress
    ) {
        ServiceItemEntity service = serviceRepo.findById(serviceId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Service not found"));
        if (req.projectId() != null && requesterUserId != null) {
            ProjectEntity project = projectRepo.findById(req.projectId())
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
            enforceProjectReadAccess(requesterUserId, project);
        }

        OffsetDateTime now = OffsetDateTime.now();
        ServiceEnquiryEntity enq = new ServiceEnquiryEntity();
        enq.setId(UUID.randomUUID());
        enq.setReferenceCode("SVC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        enq.setServiceId(service.getId());
        enq.setProjectId(req.projectId());
        enq.setRequesterUserId(requesterUserId);
        enq.setFullName(req.fullName().trim());
        enq.setEmail(req.email().trim().toLowerCase(Locale.ROOT));
        enq.setPhone(req.phone().trim());
        enq.setCityName(req.cityName().trim());
        enq.setPreferredVisitDate(req.preferredVisitDate());
        enq.setEnquiryKind(req.enquiryKind().trim().toUpperCase(Locale.ROOT));
        enq.setConfiguredOptionsJson(req.configuredOptionsJson() != null && !req.configuredOptionsJson().isBlank()
                ? req.configuredOptionsJson() : "{}");
        enq.setNotes(req.notes() != null ? req.notes().trim() : null);
        enq.setStatus("NEW");
        enq.setCreatedAt(now);
        enq.setUpdatedAt(now);
        enquiryRepo.save(enq);

        auditService.record(
                null, requesterUserId, enq.getEmail(),
                "SERVICE_ENQUIRY_SUBMITTED", "SERVICE_ENQUIRY", enq.getId().toString(),
                ipAddress, Map.of("serviceSlug", service.getSlug(), "kind", enq.getEnquiryKind())
        );
        return toEnquiryView(enq, service.getName());
    }

    @Transactional(readOnly = true)
    public List<ServiceCatalogDtos.ServiceEnquiryView> listMyEnquiries(UUID userId) {
        List<ServiceEnquiryEntity> list = enquiryRepo.findByRequesterUserIdOrderByCreatedAtDesc(userId);
        Map<UUID, String> names = resolveServiceNames(list.stream().map(ServiceEnquiryEntity::getServiceId).collect(Collectors.toSet()));
        return list.stream().map(e -> toEnquiryView(e, names.getOrDefault(e.getServiceId(), "Service"))).toList();
    }

    @Transactional(readOnly = true)
    public ServiceCatalogDtos.ProjectServiceSummaryResponse getProjectSelections(UUID actorUserId, UUID projectId) {
        ProjectEntity project = projectRepo.findById(projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
        enforceProjectReadAccess(actorUserId, project);
        return buildProjectSelectionSummary(projectId);
    }

    @Transactional
    public ServiceCatalogDtos.ProjectServiceSummaryResponse addServiceToProject(
            UUID actorUserId,
            String actorEmail,
            UUID projectId,
            ServiceCatalogDtos.AddProjectServiceSelectionRequest req,
            String ipAddress
    ) {
        ProjectEntity project = projectRepo.findById(projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
        enforceProjectWriteAccess(actorUserId, project);

        ServiceItemEntity service = serviceRepo.findById(req.serviceId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Service not found"));
        ServiceCategoryEntity category = categoryRepo.findById(service.getCategoryId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));

        BigDecimal materialCost = BigDecimal.ZERO;
        BigDecimal installCost = BigDecimal.ZERO;

        List<ServiceBomTemplateEntity> boms = bomRepo.findByServiceIdOrderBySortOrderAsc(service.getId());
        if (req.selectedSupplierId() != null) {
            ServiceSupplierEntity sup = supplierLinkRepo.findById(req.selectedSupplierId())
                    .filter(s -> s.getServiceId().equals(service.getId()))
                    .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Supplier offer does not match selected service"));
            materialCost = sup.getUnitPriceInr().multiply(req.quantity());
            installCost = sup.getInstallationChargeInr().add(sup.getDeliveryChargeInr()).multiply(req.quantity());
        } else if (!boms.isEmpty()) {
            for (ServiceBomTemplateEntity b : boms) {
                BigDecimal grossQty = b.getDefaultQtyPerUnit()
                        .multiply(req.quantity())
                        .multiply(BigDecimal.ONE.add(b.getDefaultWastagePercent().divide(HUNDRED, 6, RoundingMode.HALF_UP)));
                materialCost = materialCost.add(grossQty.multiply(b.getDefaultMaterialRateInr()));
                installCost = installCost.add(
                        grossQty.multiply(b.getDefaultLabourRateInr()).add(b.getDefaultInstallationChargeInr().multiply(req.quantity()))
                );
            }
        } else if (req.serviceVariantId() != null) {
            ServiceVariantEntity var = variantRepo.findById(req.serviceVariantId())
                    .filter(v -> v.getServiceId().equals(service.getId()))
                    .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Variant does not match selected service"));
            materialCost = var.getIndicativePriceInr().multiply(req.quantity());
        } else if (service.getIndicativePriceMinInr() != null) {
            materialCost = service.getIndicativePriceMinInr().multiply(req.quantity());
        }

        materialCost = materialCost.setScale(2, RoundingMode.HALF_UP);
        installCost = installCost.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = materialCost.add(installCost).setScale(2, RoundingMode.HALF_UP);

        OffsetDateTime now = OffsetDateTime.now();
        ProjectServiceSelectionEntity sel = new ProjectServiceSelectionEntity();
        sel.setId(UUID.randomUUID());
        sel.setProjectId(project.getId());
        sel.setOrganizationId(project.getOrganizationId());
        sel.setCustomerUserId(project.getCustomerUserId());
        sel.setServiceId(service.getId());
        sel.setServiceVariantId(req.serviceVariantId());
        sel.setSelectedSupplierId(req.selectedSupplierId());
        sel.setConfiguredDimensionsJson(req.configuredDimensionsJson() != null && !req.configuredDimensionsJson().isBlank()
                ? req.configuredDimensionsJson() : "{}");
        sel.setQuantity(req.quantity());
        sel.setEstimatedMaterialCostInr(materialCost);
        sel.setEstimatedInstallationCostInr(installCost);
        sel.setEstimatedTotalCostInr(totalCost);
        sel.setCostBucket(category.getCostBucket());
        sel.setNotes(req.notes() != null ? req.notes().trim() : null);
        sel.setCreatedAt(now);
        sel.setUpdatedAt(now);
        selectionRepo.save(sel);

        auditService.record(
                project.getOrganizationId(), actorUserId, actorEmail,
                "PROJECT_SERVICE_SELECTED", "PROJECT", project.getId().toString(),
                ipAddress, Map.of("serviceSlug", service.getSlug(), "totalInr", totalCost)
        );
        return buildProjectSelectionSummary(projectId);
    }

    @Transactional
    public ServiceCatalogDtos.ProjectServiceSummaryResponse removeProjectSelection(
            UUID actorUserId,
            UUID projectId,
            UUID selectionId
    ) {
        ProjectEntity project = projectRepo.findById(projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
        enforceProjectWriteAccess(actorUserId, project);
        ProjectServiceSelectionEntity sel = selectionRepo.findByIdAndProjectId(selectionId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Selection not found"));
        selectionRepo.delete(sel);
        return buildProjectSelectionSummary(projectId);
    }

    @Transactional
    public ProcurementDtos.BoqView syncSelectionsToBoq(
            UUID actorUserId,
            String actorEmail,
            UUID projectId,
            String ipAddress
    ) {
        ProjectEntity project = projectRepo.findById(projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found"));
        tenantAuth.requirePermission(actorUserId, project.getOrganizationId(), "procurement:manage");

        List<ProjectServiceSelectionEntity> selections = selectionRepo.findByProjectIdOrderByCreatedAtDesc(projectId);
        if (selections.isEmpty()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Add at least one construction or luxury service before generating a BOQ");
        }

        UUID fallbackCategoryId = materialCategoryRepo.findAll().stream()
                .map(CategoryEntity::getId)
                .findFirst()
                .orElseThrow(() -> new DomainException(ErrorCode.INTERNAL_ERROR, "No material categories configured"));

        int nextVersion = boqRepo.findTopByProjectIdOrderByVersionNumberDesc(projectId)
                .map(b -> b.getVersionNumber() + 1)
                .orElse(1);

        OffsetDateTime now = OffsetDateTime.now();
        BoqEntity boq = new BoqEntity();
        boq.setId(UUID.randomUUID());
        boq.setProjectId(projectId);
        boq.setOrganizationId(project.getOrganizationId());
        boq.setTitle("Home Construction & Custom Services BOQ (v" + nextVersion + ")");
        boq.setVersionNumber(nextVersion);
        boq.setStatus("DRAFT");
        boq.setNotes("Generated from selected services & BOM templates. Verify against engineer-approved quantities prior to tender.");
        boq.setCreatedByUserId(actorUserId);
        boq.setCreatedAt(now);
        boq.setUpdatedAt(now);
        boqRepo.save(boq);

        Map<String, BoqSectionEntity> sectionsByBucket = new LinkedHashMap<>();
        int secOrder = 1;
        Map<UUID, ServiceItemEntity> svcMap = serviceRepo.findAllById(
                selections.stream().map(ProjectServiceSelectionEntity::getServiceId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ServiceItemEntity::getId, s -> s));

        for (ProjectServiceSelectionEntity sel : selections) {
            ServiceItemEntity svc = svcMap.get(sel.getServiceId());
            if (svc == null) continue;
            BoqSectionEntity section = sectionsByBucket.get(sel.getCostBucket());
            if (section == null) {
                section = new BoqSectionEntity();
                section.setId(UUID.randomUUID());
                section.setBoqId(boq.getId());
                section.setOrganizationId(project.getOrganizationId());
                section.setCode("SEC-" + sel.getCostBucket().substring(0, Math.min(8, sel.getCostBucket().length())));
                section.setTitle(sel.getCostBucket().replace('_', ' '));
                section.setSortOrder(secOrder++);
                boqSectionRepo.save(section);
                sectionsByBucket.put(sel.getCostBucket(), section);
            }

            List<ServiceBomTemplateEntity> boms = bomRepo.findByServiceIdOrderBySortOrderAsc(svc.getId());
            if (boms.isEmpty()) {
                BoqItemEntity item = new BoqItemEntity();
                item.setId(UUID.randomUUID());
                item.setBoqSectionId(section.getId());
                item.setOrganizationId(project.getOrganizationId());
                item.setItemCode("SVC-" + svc.getSlug().substring(0, Math.min(10, svc.getSlug().length())).toUpperCase(Locale.ROOT));
                item.setDescription(svc.getName() + " (Turnkey / Indicative Package)");
                item.setCategoryId(fallbackCategoryId);
                item.setUomCode("UNIT");
                item.setEstimatedQty(sel.getQuantity());
                item.setWastagePercent(BigDecimal.ZERO);
                item.setTargetUnitRate(sel.getEstimatedTotalCostInr().divide(sel.getQuantity(), 2, RoundingMode.HALF_UP));
                item.setEstimate(true);
                boqItemRepo.save(item);
            } else {
                for (ServiceBomTemplateEntity b : boms) {
                    BoqItemEntity item = new BoqItemEntity();
                    item.setId(UUID.randomUUID());
                    item.setBoqSectionId(section.getId());
                    item.setOrganizationId(project.getOrganizationId());
                    item.setItemCode(b.getItemCode());
                    item.setDescription(svc.getName() + " — " + b.getMaterialName());
                    item.setCategoryId(fallbackCategoryId);
                    item.setUomCode(b.getUnitCode());
                    item.setEstimatedQty(b.getDefaultQtyPerUnit().multiply(sel.getQuantity()).setScale(4, RoundingMode.HALF_UP));
                    item.setWastagePercent(b.getDefaultWastagePercent());
                    item.setTargetUnitRate(b.getDefaultMaterialRateInr().add(b.getDefaultLabourRateInr()));
                    item.setEstimate(true);
                    boqItemRepo.save(item);
                }
            }
        }

        auditService.record(
                project.getOrganizationId(), actorUserId, actorEmail,
                "SERVICE_SELECTIONS_SYNCED_TO_BOQ", "BOQ", boq.getId().toString(),
                ipAddress, Map.of("projectId", projectId.toString(), "selectionCount", selections.size())
        );

        return procurementService.toBoqView(boq);
    }

    @Transactional
    public ServiceCatalogDtos.ServiceReviewView submitReview(
            UUID userId,
            String reviewerName,
            UUID serviceId,
            ServiceCatalogDtos.CreateServiceReviewRequest req
    ) {
        if (!serviceRepo.existsById(serviceId)) {
            throw new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Service not found");
        }
        ServiceReviewEntity r = new ServiceReviewEntity();
        r.setId(UUID.randomUUID());
        r.setServiceId(serviceId);
        r.setReviewerUserId(userId);
        r.setReviewerName(maskReviewerDisplayName(reviewerName));
        r.setRating(req.rating());
        r.setComment(req.comment().trim());
        r.setApprovalStatus("PENDING");
        r.setVerifiedCompletion(false);
        r.setCreatedAt(OffsetDateTime.now());
        reviewRepo.save(r);
        return new ServiceCatalogDtos.ServiceReviewView(
                r.getId(), r.getReviewerName(), r.getRating(), r.getComment(),
                r.getApprovalStatus(), r.isVerifiedCompletion(), r.getCreatedAt()
        );
    }

    @Transactional
    public ServiceCatalogDtos.ServiceCategoryView adminCreateCategory(
            UUID actorUserId,
            String actorEmail,
            ServiceCatalogDtos.AdminCreateCategoryRequest req,
            String ipAddress
    ) {
        platformAuth.requirePlatformRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN");
        if (categoryRepo.existsBySlugIgnoreCase(req.slug().trim()) || categoryRepo.existsByCodeIgnoreCase(req.code().trim())) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Category slug or code already exists");
        }
        OffsetDateTime now = OffsetDateTime.now();
        ServiceCategoryEntity cat = new ServiceCategoryEntity();
        cat.setId(UUID.randomUUID());
        cat.setCode(req.code().trim().toUpperCase(Locale.ROOT));
        cat.setSlug(req.slug().trim().toLowerCase(Locale.ROOT));
        cat.setName(req.name().trim());
        cat.setDescription(req.description().trim());
        cat.setImageUrl(req.imageUrl().trim());
        cat.setIconKey(req.iconKey().trim());
        cat.setVastuZone(req.vastuZone().trim());
        cat.setVedicArcheologyNote(req.vedicArcheologyNote().trim());
        cat.setCostBucket(req.costBucket().trim().toUpperCase(Locale.ROOT));
        cat.setSortOrder(req.sortOrder());
        cat.setFeatured(req.featured());
        cat.setActive(true);
        cat.setSampleData(false);
        cat.setCreatedAt(now);
        cat.setUpdatedAt(now);
        categoryRepo.save(cat);

        auditService.record(null, actorUserId, actorEmail, "ADMIN_SERVICE_CATEGORY_CREATED", "SERVICE_CATEGORY",
                cat.getId().toString(), ipAddress, Map.of("slug", cat.getSlug()));
        return toCategoryView(cat, 0);
    }

    @Transactional
    public ServiceCatalogDtos.ServiceSummaryView adminCreateService(
            UUID actorUserId,
            String actorEmail,
            ServiceCatalogDtos.AdminCreateServiceRequest req,
            String ipAddress
    ) {
        platformAuth.requirePlatformRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN");
        ServiceCategoryEntity cat = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));
        if (serviceRepo.existsBySlugIgnoreCase(req.slug().trim())) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Service slug already exists");
        }
        OffsetDateTime now = OffsetDateTime.now();
        ServiceItemEntity svc = new ServiceItemEntity();
        svc.setId(UUID.randomUUID());
        svc.setCategoryId(cat.getId());
        svc.setSlug(req.slug().trim().toLowerCase(Locale.ROOT));
        svc.setName(req.name().trim());
        svc.setShortDescription(req.shortDescription().trim());
        svc.setDetailedDescription(req.detailedDescription().trim());
        svc.setImageUrl(req.imageUrl().trim());
        svc.setGalleryImagesJson("[\"" + req.imageUrl().trim() + "\"]");
        svc.setServiceTier(req.serviceTier().trim().toUpperCase(Locale.ROOT));
        svc.setVastuGuidance(req.vastuGuidance().trim());
        svc.setVedicArcheologyFactor(req.vedicArcheologyFactor().trim());
        svc.setInstallationAvailable(req.installationAvailable());
        svc.setEstimatedDurationLabel(req.estimatedDurationLabel().trim());
        svc.setWarrantySummary(req.warrantySummary().trim());
        svc.setMaintenanceRequirements(req.maintenanceRequirements().trim());
        svc.setIndicativePriceMinInr(req.indicativePriceMinInr());
        svc.setIndicativePriceMaxInr(req.indicativePriceMaxInr());
        svc.setPriceUnitLabel(req.priceUnitLabel().trim());
        svc.setPriceVisible(req.priceVisible());
        svc.setFeatured(req.featured());
        svc.setSampleData(false);
        svc.setActive(true);
        svc.setSortOrder(100);
        svc.setCreatedAt(now);
        svc.setUpdatedAt(now);
        serviceRepo.save(svc);

        auditService.record(null, actorUserId, actorEmail, "ADMIN_SERVICE_CREATED", "SERVICE",
                svc.getId().toString(), ipAddress, Map.of("slug", svc.getSlug()));
        return toServiceSummary(svc, cat);
    }

    @Transactional
    public ServiceCatalogDtos.ServiceReviewView adminModerateReview(UUID actorUserId, UUID reviewId, String status) {
        platformAuth.requirePlatformRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN");
        ServiceReviewEntity r = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Review not found"));
        String next = status.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("APPROVED", "REJECTED", "PENDING").contains(next)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid moderation status");
        }
        r.setApprovalStatus(next);
        reviewRepo.save(r);
        return new ServiceCatalogDtos.ServiceReviewView(
                r.getId(), r.getReviewerName(), r.getRating(), r.getComment(),
                r.getApprovalStatus(), r.isVerifiedCompletion(), r.getCreatedAt()
        );
    }

    private ServiceCatalogDtos.ProjectServiceSummaryResponse buildProjectSelectionSummary(UUID projectId) {
        List<ProjectServiceSelectionEntity> selections = selectionRepo.findByProjectIdOrderByCreatedAtDesc(projectId);
        Map<UUID, ServiceItemEntity> svcMap = selections.isEmpty()
                ? Map.of()
                : serviceRepo.findAllById(selections.stream().map(ProjectServiceSelectionEntity::getServiceId).collect(Collectors.toSet()))
                        .stream().collect(Collectors.toMap(ServiceItemEntity::getId, s -> s));
        Map<UUID, ServiceCategoryEntity> catMap = categoryRepo.findAll().stream()
                .collect(Collectors.toMap(ServiceCategoryEntity::getId, c -> c));

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal coreTotal = BigDecimal.ZERO;
        BigDecimal luxuryTotal = BigDecimal.ZERO;
        Map<String, BigDecimal> bucketTotals = new LinkedHashMap<>();
        Map<String, Integer> bucketCounts = new LinkedHashMap<>();
        List<ServiceCatalogDtos.ProjectServiceSelectionView> views = new ArrayList<>();

        for (ProjectServiceSelectionEntity sel : selections) {
            ServiceItemEntity svc = svcMap.get(sel.getServiceId());
            ServiceCategoryEntity cat = svc != null ? catMap.get(svc.getCategoryId()) : null;
            BigDecimal rowTotal = sel.getEstimatedTotalCostInr();
            total = total.add(rowTotal);
            if (CORE_BUCKETS.contains(sel.getCostBucket())) {
                coreTotal = coreTotal.add(rowTotal);
            } else {
                luxuryTotal = luxuryTotal.add(rowTotal);
            }
            bucketTotals.merge(sel.getCostBucket(), rowTotal, BigDecimal::add);
            bucketCounts.merge(sel.getCostBucket(), 1, Integer::sum);

            views.add(new ServiceCatalogDtos.ProjectServiceSelectionView(
                    sel.getId(),
                    sel.getProjectId(),
                    sel.getServiceId(),
                    svc != null ? svc.getSlug() : "",
                    svc != null ? svc.getName() : "Service",
                    cat != null ? cat.getName() : "General",
                    svc != null ? svc.getImageUrl() : "/images/hero/hero-luxury-residence.jpg",
                    sel.getCostBucket(),
                    sel.getQuantity(),
                    sel.getEstimatedMaterialCostInr(),
                    sel.getEstimatedInstallationCostInr(),
                    rowTotal,
                    sel.getConfiguredDimensionsJson(),
                    sel.getNotes(),
                    sel.getCreatedAt()
            ));
        }

        List<ServiceCatalogDtos.CostBucketSummary> breakdown = bucketTotals.entrySet().stream()
                .map(e -> new ServiceCatalogDtos.CostBucketSummary(e.getKey(), e.getValue(), bucketCounts.get(e.getKey())))
                .toList();

        return new ServiceCatalogDtos.ProjectServiceSummaryResponse(
                projectId, total, coreTotal, luxuryTotal, breakdown, views
        );
    }

    private void enforceProjectReadAccess(UUID actorUserId, ProjectEntity project) {
        if (platformAuth.hasAnyRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN")) return;
        if (project.getCustomerUserId() != null && project.getCustomerUserId().equals(actorUserId)) return;
        if (tenantAuth.hasMembership(actorUserId, project.getOrganizationId())) {
            tenantAuth.requirePermission(actorUserId, project.getOrganizationId(), "project:read");
            return;
        }
        throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "You do not have access to this construction project");
    }

    private void enforceProjectWriteAccess(UUID actorUserId, ProjectEntity project) {
        if (platformAuth.hasAnyRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN")) return;
        if (project.getCustomerUserId() != null && project.getCustomerUserId().equals(actorUserId)) return;
        if (tenantAuth.hasMembership(actorUserId, project.getOrganizationId())) {
            tenantAuth.requirePermission(actorUserId, project.getOrganizationId(), "project:manage");
            return;
        }
        throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "You are not authorized to customize services for this project");
    }

    private ServiceCatalogDtos.ServiceCategoryView toCategoryView(ServiceCategoryEntity c, long serviceCount) {
        return new ServiceCatalogDtos.ServiceCategoryView(
                c.getId(), c.getCode(), c.getSlug(), c.getName(), c.getDescription(),
                c.getImageUrl(), c.getIconKey(), c.getVastuZone(), c.getVedicArcheologyNote(),
                c.getCostBucket(), c.getSortOrder(), c.isFeatured(), c.isSampleData(), serviceCount
        );
    }

    private ServiceCatalogDtos.ServiceSummaryView toServiceSummary(ServiceItemEntity s, ServiceCategoryEntity cat) {
        return new ServiceCatalogDtos.ServiceSummaryView(
                s.getId(), s.getCategoryId(), cat.getCode(), cat.getSlug(), cat.getName(),
                cat.getCostBucket(), s.getSlug(), s.getName(), s.getShortDescription(),
                s.getImageUrl(), s.getServiceTier(), s.getVastuGuidance(),
                s.isInstallationAvailable(), s.getEstimatedDurationLabel(),
                s.isPriceVisible() ? s.getIndicativePriceMinInr() : null,
                s.isPriceVisible() ? s.getIndicativePriceMaxInr() : null,
                s.getPriceUnitLabel(), s.isPriceVisible(), s.isFeatured(), s.isSampleData()
        );
    }

    private ServiceCatalogDtos.ServiceEnquiryView toEnquiryView(ServiceEnquiryEntity e, String serviceName) {
        return new ServiceCatalogDtos.ServiceEnquiryView(
                e.getId(), e.getReferenceCode(), e.getServiceId(), serviceName, e.getProjectId(),
                e.getFullName(), e.getEmail(), e.getPhone(), e.getCityName(),
                e.getPreferredVisitDate(), e.getEnquiryKind(), e.getStatus(), e.getNotes(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private Map<UUID, String> resolveServiceNames(Set<UUID> ids) {
        if (ids.isEmpty()) return Map.of();
        return serviceRepo.findAllById(ids).stream().collect(Collectors.toMap(ServiceItemEntity::getId, ServiceItemEntity::getName));
    }

    private List<String> parseGallery(String json, String primaryImage) {
        try {
            List<String> list = objectMapper.readValue(json, STRING_LIST_TYPE);
            return list != null && !list.isEmpty() ? list : List.of(primaryImage);
        } catch (Exception ignored) {
            return List.of(primaryImage);
        }
    }

    private String maskReviewerDisplayName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Verified Homeowner";
        }
        int atIdx = raw.indexOf('@');
        if (atIdx > 0) {
            String local = raw.substring(0, atIdx);
            String prefix = local.length() > 3 ? local.substring(0, 3) : local.substring(0, 1);
            return "Verified User (" + prefix + "***)";
        }
        return raw.trim();
    }
}
