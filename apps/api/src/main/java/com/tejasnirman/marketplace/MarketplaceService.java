package com.tejasnirman.marketplace;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.catalog.*;
import com.tejasnirman.document.FileEntity;
import com.tejasnirman.document.FileRepository;
import com.tejasnirman.organization.CityEntity;
import com.tejasnirman.organization.CityRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class MarketplaceService {
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    private final HomeDesignStyleRepository styleRepo;
    private final HomeDesignRepository designRepo;
    private final PropertyRepository propertyRepo;
    private final PropertyEnquiryRepository propertyEnquiryRepo;
    private final BusinessCategoryRepository businessCategoryRepo;
    private final BusinessProfileRepository businessProfileRepo;
    private final BusinessVerificationDocRepository businessDocRepo;
    private final ConstructionServiceOfferingRepository serviceRepo;
    private final CityRepository cityRepo;
    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final CategoryRepository categoryRepo;
    private final SupplierProfileRepository supplierProfileRepo;
    private final FileRepository fileRepo;
    private final AuditService auditService;
    private final PlatformAuthorizationService platformAuth;
    private final TenantAuthorizationService tenantAuth;
    private final ObjectMapper objectMapper;

    public MarketplaceService(
            HomeDesignStyleRepository styleRepo,
            HomeDesignRepository designRepo,
            PropertyRepository propertyRepo,
            PropertyEnquiryRepository propertyEnquiryRepo,
            BusinessCategoryRepository businessCategoryRepo,
            BusinessProfileRepository businessProfileRepo,
            BusinessVerificationDocRepository businessDocRepo,
            ConstructionServiceOfferingRepository serviceRepo,
            CityRepository cityRepo,
            ProductRepository productRepo,
            ProductVariantRepository variantRepo,
            CategoryRepository categoryRepo,
            SupplierProfileRepository supplierProfileRepo,
            FileRepository fileRepo,
            AuditService auditService,
            PlatformAuthorizationService platformAuth,
            TenantAuthorizationService tenantAuth,
            ObjectMapper objectMapper
    ) {
        this.styleRepo = styleRepo;
        this.designRepo = designRepo;
        this.propertyRepo = propertyRepo;
        this.propertyEnquiryRepo = propertyEnquiryRepo;
        this.businessCategoryRepo = businessCategoryRepo;
        this.businessProfileRepo = businessProfileRepo;
        this.businessDocRepo = businessDocRepo;
        this.serviceRepo = serviceRepo;
        this.cityRepo = cityRepo;
        this.productRepo = productRepo;
        this.variantRepo = variantRepo;
        this.categoryRepo = categoryRepo;
        this.supplierProfileRepo = supplierProfileRepo;
        this.fileRepo = fileRepo;
        this.auditService = auditService;
        this.platformAuth = platformAuth;
        this.tenantAuth = tenantAuth;
        this.objectMapper = objectMapper;
    }

    public List<MarketplaceDtos.HomeDesignStyleView> listHomeStyles() {
        return styleRepo.findAllByOrderBySortOrderAsc().stream()
                .map(s -> new MarketplaceDtos.HomeDesignStyleView(
                        s.getId(),
                        s.getSlug(),
                        s.getName(),
                        s.getDescription(),
                        parseList(s.getCharacteristicsJson()),
                        s.getTypicalPlotDimensions(),
                        s.getTypicalBuiltupAreaSqft(),
                        s.getIndicativeCostMinInr(),
                        s.getIndicativeCostMaxInr(),
                        s.getHeroImageUrl(),
                        s.getSortOrder(),
                        s.isDemo()
                ))
                .toList();
    }

    public List<MarketplaceDtos.HomeDesignView> listHomeDesigns(
            String styleSlug,
            String search,
            BigDecimal maxBudgetInr,
            Integer minBuiltUpSqft,
            Integer bedrooms,
            Integer floors
    ) {
        Map<UUID, HomeDesignStyleEntity> stylesById = new HashMap<>();
        styleRepo.findAll().forEach(s -> stylesById.put(s.getId(), s));
        Map<UUID, String> cityNames = cityNameMap();

        String q = search == null ? "" : search.trim().toLowerCase();
        return designRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(d -> {
                    HomeDesignStyleEntity st = stylesById.get(d.getStyleId());
                    if (styleSlug != null && !styleSlug.isBlank()) {
                        if (st == null || !st.getSlug().equalsIgnoreCase(styleSlug.trim())) return false;
                    }
                    if (!q.isBlank()) {
                        String hay = (d.getTitle() + " " + d.getArchitecturalStyle() + " " + d.getSummary() + " " + d.getPlotDimensions()).toLowerCase();
                        if (!hay.contains(q)) return false;
                    }
                    if (maxBudgetInr != null && d.getEstimatedCostMinInr().compareTo(maxBudgetInr) > 0) return false;
                    if (minBuiltUpSqft != null && d.getBuiltUpAreaSqft() < minBuiltUpSqft) return false;
                    if (bedrooms != null && d.getBedrooms() < bedrooms) return false;
                    if (floors != null && d.getFloors() != floors) return false;
                    return true;
                })
                .map(d -> toDesignView(d, stylesById.get(d.getStyleId()), cityNames))
                .toList();
    }

    public MarketplaceDtos.HomeDesignView getHomeDesign(String slug) {
        HomeDesignEntity d = designRepo.findBySlug(slug)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Home design not found"));
        HomeDesignStyleEntity style = styleRepo.findById(d.getStyleId()).orElse(null);
        return toDesignView(d, style, cityNameMap());
    }

    public List<MarketplaceDtos.PropertyView> listProperties(
            String listingMode,
            String propertyType,
            String locality,
            BigDecimal maxPriceInr,
            Integer minBedrooms,
            String search
    ) {
        Map<UUID, String> cityNames = cityNameMap();
        String q = search == null ? "" : search.trim().toLowerCase();
        return propertyRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(p -> {
                    if (listingMode != null && !listingMode.isBlank() && !p.getListingMode().equalsIgnoreCase(listingMode.trim())) return false;
                    if (propertyType != null && !propertyType.isBlank() && !p.getPropertyType().equalsIgnoreCase(propertyType.trim())) return false;
                    if (locality != null && !locality.isBlank() && !p.getLocality().toLowerCase().contains(locality.trim().toLowerCase())) return false;
                    if (maxPriceInr != null && p.getPriceInr().compareTo(maxPriceInr) > 0) return false;
                    if (minBedrooms != null && p.getBedrooms() < minBedrooms) return false;
                    if (!q.isBlank()) {
                        String hay = (p.getTitle() + " " + p.getLocality() + " " + p.getAddressSummary() + " " + p.getHighlights()).toLowerCase();
                        if (!hay.contains(q)) return false;
                    }
                    return true;
                })
                .map(p -> toPropertyView(p, cityNames))
                .toList();
    }

    public MarketplaceDtos.PropertyView getProperty(String slug) {
        PropertyEntity p = propertyRepo.findBySlug(slug)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Property not found"));
        return toPropertyView(p, cityNameMap());
    }

    @Transactional
    public MarketplaceDtos.PropertyEnquiryView createPropertyEnquiry(
            UUID propertyId,
            UUID userId,
            MarketplaceDtos.PropertyEnquiryRequest req,
            String ipAddress
    ) {
        PropertyEntity prop = propertyRepo.findById(propertyId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Property listing not found"));
        PropertyEnquiryEntity enq = new PropertyEnquiryEntity();
        enq.setId(UUID.randomUUID());
        enq.setPropertyId(prop.getId());
        enq.setRequesterUserId(userId);
        enq.setFullName(req.fullName().trim());
        enq.setEmail(req.email().trim().toLowerCase());
        enq.setPhone(req.phone().trim());
        enq.setPreferredVisitDate(req.preferredVisitDate());
        enq.setMessage(req.message().trim());
        enq.setStatus("SUBMITTED");
        enq.setCreatedAt(OffsetDateTime.now());
        propertyEnquiryRepo.save(enq);

        auditService.record(
                prop.getListedByOrgId(),
                userId,
                req.email().trim().toLowerCase(),
                "PROPERTY_ENQUIRY_CREATED",
                "PROPERTY_ENQUIRY",
                enq.getId().toString(),
                ipAddress,
                Map.of("propertyId", prop.getId().toString(), "propertyTitle", prop.getTitle())
        );

        return new MarketplaceDtos.PropertyEnquiryView(
                enq.getId(),
                prop.getId(),
                prop.getTitle(),
                enq.getFullName(),
                enq.getEmail(),
                enq.getPhone(),
                enq.getPreferredVisitDate(),
                enq.getMessage(),
                enq.getStatus(),
                enq.getCreatedAt()
        );
    }

    public List<MarketplaceDtos.ConstructionServiceView> listConstructionServices() {
        return serviceRepo.findAllByOrderBySortOrderAsc().stream()
                .map(s -> new MarketplaceDtos.ConstructionServiceView(
                        s.getId(),
                        s.getSlug(),
                        s.getCategoryCode(),
                        s.getTitle(),
                        s.getDescription(),
                        s.getIndicativeRateLabel(),
                        s.getImageUrl(),
                        s.isDemo()
                ))
                .toList();
    }

    public List<MarketplaceDtos.MarketplaceMaterialView> listPublishedMaterials(
            String categorySlug,
            String search
    ) {
        List<SupplierProfileEntity> approved = supplierProfileRepo.findByOnboardingStatusOrderByUpdatedAtDesc("APPROVED");
        if (approved.isEmpty()) return List.of();
        Map<UUID, SupplierProfileEntity> supplierMap = new HashMap<>();
        approved.forEach(sp -> supplierMap.put(sp.getId(), sp));
        Map<UUID, CategoryEntity> catMap = new HashMap<>();
        categoryRepo.findAll().forEach(c -> catMap.put(c.getId(), c));

        List<ProductEntity> products = productRepo.findByStatusAndSupplierProfileIdInOrderByCreatedAtDesc("PUBLISHED", supplierMap.keySet());
        if (products.isEmpty()) return List.of();
        Map<UUID, List<ProductVariantEntity>> variantsByProd = new HashMap<>();
        variantRepo.findByProductIdIn(products.stream().map(ProductEntity::getId).toList())
                .forEach(v -> variantsByProd.computeIfAbsent(v.getProductId(), k -> new ArrayList<>()).add(v));

        String q = search == null ? "" : search.trim().toLowerCase();
        return products.stream()
                .filter(p -> {
                    CategoryEntity cat = catMap.get(p.getCategoryId());
                    if (categorySlug != null && !categorySlug.isBlank()) {
                        if (cat == null || !cat.getSlug().equalsIgnoreCase(categorySlug.trim())) return false;
                    }
                    if (!q.isBlank()) {
                        String hay = (p.getName() + " " + p.getSku() + " " + (p.getDescription() == null ? "" : p.getDescription())).toLowerCase();
                        if (!hay.contains(q)) return false;
                    }
                    return true;
                })
                .map(p -> {
                    CategoryEntity cat = catMap.get(p.getCategoryId());
                    SupplierProfileEntity sp = supplierMap.get(p.getSupplierProfileId());
                    ProductVariantEntity firstVar = variantsByProd.getOrDefault(p.getId(), List.of()).stream().findFirst().orElse(null);
                    return new MarketplaceDtos.MarketplaceMaterialView(
                            p.getId(),
                            p.getSku(),
                            p.getName(),
                            p.getDescription(),
                            p.getCategoryId(),
                            cat != null ? cat.getSlug() : "general",
                            cat != null ? cat.getName() : "Building Material",
                            p.getUomCode(),
                            p.getGstRate(),
                            firstVar != null ? firstVar.getUnitPrice() : BigDecimal.ZERO,
                            firstVar != null ? firstVar.getMinOrderQty() : BigDecimal.ONE,
                            firstVar != null ? firstVar.getLeadTimeDays() : 3,
                            p.getSupplierProfileId(),
                            sp != null ? sp.getLegalName() : "Approved Supplier",
                            p.getImageUrl() != null ? p.getImageUrl() : "/images/materials/materials-depot-showcase.jpg",
                            p.isDemo()
                    );
                })
                .toList();
    }

    public List<MarketplaceDtos.BusinessCategoryView> listBusinessCategories() {
        return businessCategoryRepo.findAllByOrderBySortOrderAsc().stream()
                .map(c -> new MarketplaceDtos.BusinessCategoryView(c.getCode(), c.getName(), c.getDescription()))
                .toList();
    }

    public List<MarketplaceDtos.BusinessProfileView> listPublicApprovedBusinesses(
            String category,
            String search
    ) {
        Map<String, String> catMap = categoryNameMap();
        Map<UUID, String> cityMap = cityNameMap();
        String q = search == null ? "" : search.trim().toLowerCase();
        // Public marketplace ONLY publishes APPROVED profiles
        return businessProfileRepo.findByVerificationStatusOrderByCreatedAtDesc("APPROVED").stream()
                .filter(bp -> {
                    if (category != null && !category.isBlank() && !bp.getBusinessCategory().equalsIgnoreCase(category.trim())) return false;
                    if (!q.isBlank()) {
                        String hay = (bp.getBusinessName() + " " + bp.getSpecialties() + " " + bp.getServiceAreasText()).toLowerCase();
                        if (!hay.contains(q)) return false;
                    }
                    return true;
                })
                .map(bp -> toBusinessView(bp, catMap, cityMap, List.of()))
                .toList();
    }

    public List<MarketplaceDtos.BusinessProfileView> listMyBusinesses(UUID userId) {
        Map<String, String> catMap = categoryNameMap();
        Map<UUID, String> cityMap = cityNameMap();
        return businessProfileRepo.findByOwnerUserIdOrderByCreatedAtDesc(userId).stream()
                .map(bp -> toBusinessView(bp, catMap, cityMap, loadDocs(bp.getId())))
                .toList();
    }

    @Transactional
    public MarketplaceDtos.BusinessProfileView registerBusiness(
            UUID userId,
            String userEmail,
            MarketplaceDtos.RegisterBusinessRequest req,
            String ipAddress
    ) {
        if (req.organizationId() != null) {
            tenantAuth.requireMembership(userId, req.organizationId());
        }
        if (!businessCategoryRepo.existsById(req.businessCategory().trim().toUpperCase())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported business category");
        }
        CityEntity city = cityRepo.findById(req.cityId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "City not found"));

        BusinessProfileEntity bp = new BusinessProfileEntity();
        bp.setId(UUID.randomUUID());
        bp.setOrganizationId(req.organizationId());
        bp.setOwnerUserId(userId);
        bp.setBusinessName(req.businessName().trim());
        String baseSlug = req.businessName().trim().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        bp.setSlug(baseSlug + "-" + bp.getId().toString().substring(0, 6));
        bp.setBusinessCategory(req.businessCategory().trim().toUpperCase());
        bp.setRegistrationNumber(req.registrationNumber() != null ? req.registrationNumber().trim() : null);
        bp.setCityId(city.getId());
        bp.setServiceAreasText(req.serviceAreasText().trim());
        bp.setAddressLine1(req.addressLine1().trim());
        bp.setPincode(req.pincode().trim());
        bp.setContactName(req.contactName().trim());
        bp.setContactEmail(req.contactEmail().trim().toLowerCase());
        bp.setContactPhone(req.contactPhone().trim());
        bp.setSpecialties(req.specialties().trim());
        bp.setPortfolioSummary(req.portfolioSummary());
        bp.setImageUrl(defaultImageForCategory(bp.getBusinessCategory()));
        bp.setVerificationStatus("PENDING");
        bp.setDemo(false);
        OffsetDateTime now = OffsetDateTime.now();
        bp.setCreatedAt(now);
        bp.setUpdatedAt(now);
        businessProfileRepo.save(bp);

        auditService.record(
                req.organizationId(),
                userId,
                userEmail,
                "BUSINESS_REGISTERED_FOR_VERIFICATION",
                "BUSINESS_PROFILE",
                bp.getId().toString(),
                ipAddress,
                Map.of("category", bp.getBusinessCategory(), "status", "PENDING")
        );

        return toBusinessView(bp, categoryNameMap(), cityNameMap(), List.of());
    }

    @Transactional
    public MarketplaceDtos.BusinessProfileView attachDocument(
            UUID userId,
            String userEmail,
            UUID businessId,
            MarketplaceDtos.AttachBusinessDocRequest req,
            String ipAddress
    ) {
        BusinessProfileEntity bp = businessProfileRepo.findById(businessId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Business profile not found"));
        if (!Objects.equals(bp.getOwnerUserId(), userId)) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Only the business applicant can attach verification documents");
        }
        FileEntity file = fileRepo.findById(req.fileId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Uploaded document not found"));
        if (!Objects.equals(file.getOwnerUserId(), userId)) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Document belongs to a different user");
        }
        BusinessVerificationDocEntity doc = new BusinessVerificationDocEntity();
        doc.setId(UUID.randomUUID());
        doc.setBusinessProfileId(bp.getId());
        doc.setFileId(file.getId());
        doc.setDocType(req.docType().trim());
        doc.setUploadedBy(userId);
        doc.setCreatedAt(OffsetDateTime.now());
        businessDocRepo.save(doc);

        auditService.record(bp.getOrganizationId(), userId, userEmail, "BUSINESS_DOC_ATTACHED", "BUSINESS_PROFILE", bp.getId().toString(), ipAddress, Map.of("docType", req.docType()));
        return toBusinessView(bp, categoryNameMap(), cityNameMap(), loadDocs(bp.getId()));
    }

    public List<MarketplaceDtos.BusinessProfileView> adminListAllBusinesses(UUID userId) {
        platformAuth.requirePlatformRole(userId, "PLATFORM_ADMIN");
        Map<String, String> catMap = categoryNameMap();
        Map<UUID, String> cityMap = cityNameMap();
        return businessProfileRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(bp -> toBusinessView(bp, catMap, cityMap, loadDocs(bp.getId())))
                .toList();
    }

    @Transactional
    public MarketplaceDtos.BusinessProfileView adminReviewBusiness(
            UUID adminUserId,
            String adminEmail,
            UUID businessId,
            MarketplaceDtos.ReviewBusinessRequest req,
            String ipAddress
    ) {
        platformAuth.requirePlatformRole(adminUserId, "PLATFORM_ADMIN");
        BusinessProfileEntity bp = businessProfileRepo.findById(businessId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Business profile not found"));
        String oldStatus = bp.getVerificationStatus();
        bp.setVerificationStatus(req.verificationStatus());
        bp.setReviewerNotes(req.reviewerNotes());
        bp.setReviewedBy(adminUserId);
        bp.setReviewedAt(OffsetDateTime.now());
        bp.setUpdatedAt(OffsetDateTime.now());
        businessProfileRepo.save(bp);

        auditService.record(
                bp.getOrganizationId(),
                adminUserId,
                adminEmail,
                "BUSINESS_VERIFICATION_REVIEWED",
                "BUSINESS_PROFILE",
                bp.getId().toString(),
                ipAddress,
                Map.of("from", oldStatus, "to", bp.getVerificationStatus())
        );

        return toBusinessView(bp, categoryNameMap(), cityNameMap(), loadDocs(bp.getId()));
    }

    private List<MarketplaceDtos.BusinessDocView> loadDocs(UUID businessProfileId) {
        return businessDocRepo.findByBusinessProfileIdOrderByCreatedAtDesc(businessProfileId).stream()
                .map(d -> new MarketplaceDtos.BusinessDocView(d.getId(), d.getFileId(), d.getDocType(), d.getCreatedAt()))
                .toList();
    }

    private MarketplaceDtos.HomeDesignView toDesignView(HomeDesignEntity d, HomeDesignStyleEntity st, Map<UUID, String> cityMap) {
        return new MarketplaceDtos.HomeDesignView(
                d.getId(),
                d.getStyleId(),
                st != null ? st.getSlug() : "modern-contemporary",
                d.getSlug(),
                d.getTitle(),
                d.getSummary(),
                d.getArchitecturalStyle(),
                d.getFloors(),
                d.getBedrooms(),
                d.getBathrooms(),
                d.getBuiltUpAreaSqft(),
                d.getPlotDimensions(),
                d.getPlotAreaSqYds(),
                d.getParkingInfo(),
                d.getGardenBalconyDetails(),
                d.getEstimatedCostMinInr(),
                d.getEstimatedCostMaxInr(),
                d.getMaterialsOverview(),
                parseList(d.getCustomizationOptionsJson()),
                d.getExteriorImageUrl(),
                parseList(d.getInteriorImagesJson()),
                d.getCityId(),
                d.getCityId() != null ? cityMap.getOrDefault(d.getCityId(), "Hyderabad") : "India-wide",
                d.isHasParametric3dTemplate(),
                d.getParametricTemplateCode(),
                d.isDemo()
        );
    }

    private MarketplaceDtos.PropertyView toPropertyView(PropertyEntity p, Map<UUID, String> cityMap) {
        return new MarketplaceDtos.PropertyView(
                p.getId(),
                p.getSlug(),
                p.getTitle(),
                p.getListingMode(),
                p.getPropertyType(),
                p.getCityId(),
                cityMap.getOrDefault(p.getCityId(), "Hyderabad"),
                p.getLocality(),
                p.getAddressSummary(),
                p.getPriceInr(),
                p.getMonthlyRentInr(),
                p.getAreaSqft(),
                p.getPlotAreaSqYds(),
                p.getBedrooms(),
                p.getBathrooms(),
                p.getFacing(),
                p.getVerificationStatus(),
                p.getPrimaryImageUrl(),
                parseList(p.getGalleryImagesJson()),
                p.getHighlights(),
                p.isDemo(),
                p.getCreatedAt()
        );
    }

    private MarketplaceDtos.BusinessProfileView toBusinessView(
            BusinessProfileEntity bp,
            Map<String, String> catMap,
            Map<UUID, String> cityMap,
            List<MarketplaceDtos.BusinessDocView> docs
    ) {
        return new MarketplaceDtos.BusinessProfileView(
                bp.getId(),
                bp.getOrganizationId(),
                bp.getBusinessName(),
                bp.getSlug(),
                bp.getBusinessCategory(),
                catMap.getOrDefault(bp.getBusinessCategory(), bp.getBusinessCategory()),
                bp.getRegistrationNumber(),
                bp.getCityId(),
                cityMap.getOrDefault(bp.getCityId(), "Hyderabad"),
                bp.getServiceAreasText(),
                bp.getAddressLine1(),
                bp.getPincode(),
                bp.getContactName(),
                bp.getContactEmail(),
                bp.getContactPhone(),
                bp.getSpecialties(),
                bp.getPortfolioSummary(),
                bp.getImageUrl(),
                bp.getVerificationStatus(),
                bp.getReviewerNotes(),
                bp.isDemo(),
                bp.getCreatedAt(),
                docs
        );
    }

    private String defaultImageForCategory(String category) {
        return switch (category) {
            case "MANUFACTURER", "MATERIAL_DEALER", "DISTRIBUTOR" -> "/images/materials/materials-depot-showcase.jpg";
            case "ARCHITECT", "INTERIOR_DESIGNER" -> "/images/interiors/luxury-living-kitchen.jpg";
            case "PROPERTY_DEVELOPER" -> "/images/properties/gated-community-villas.jpg";
            case "FINANCE_PARTNER" -> "/images/hero/hero-luxury-residence.jpg";
            default -> "/images/construction/rcc-steel-site.jpg";
        };
    }

    private Map<UUID, String> cityNameMap() {
        Map<UUID, String> map = new HashMap<>();
        cityRepo.findAll().forEach(c -> map.put(c.getId(), c.getName()));
        return map;
    }

    private Map<String, String> categoryNameMap() {
        Map<String, String> map = new HashMap<>();
        businessCategoryRepo.findAll().forEach(c -> map.put(c.getCode(), c.getName()));
        return map;
    }

    private List<String> parseList(String json) {
        try {
            return objectMapper.readValue(json == null || json.isBlank() ? "[]" : json, STRING_LIST_TYPE);
        } catch (Exception ex) {
            return List.of();
        }
    }
}
