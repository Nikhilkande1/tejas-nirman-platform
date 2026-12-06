package com.tejasnirman.catalog;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.inventory.InventoryBalanceEntity;
import com.tejasnirman.inventory.InventoryBalanceRepository;
import com.tejasnirman.inventory.WarehouseEntity;
import com.tejasnirman.inventory.WarehouseRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierProfileRepository;
import com.tejasnirman.supplier.SupplierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final UnitOfMeasureRepository uomRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final PriceListRepository priceListRepository;
    private final PriceListItemRepository priceListItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final SupplierProfileRepository supplierProfileRepository;
    private final SupplierService supplierService;
    private final AuditService auditService;

    public CatalogService(
            CategoryRepository categoryRepository,
            UnitOfMeasureRepository uomRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            PriceListRepository priceListRepository,
            PriceListItemRepository priceListItemRepository,
            WarehouseRepository warehouseRepository,
            InventoryBalanceRepository inventoryBalanceRepository,
            SupplierProfileRepository supplierProfileRepository,
            SupplierService supplierService,
            AuditService auditService
    ) {
        this.categoryRepository = categoryRepository;
        this.uomRepository = uomRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.priceListRepository = priceListRepository;
        this.priceListItemRepository = priceListItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryBalanceRepository = inventoryBalanceRepository;
        this.supplierProfileRepository = supplierProfileRepository;
        this.supplierService = supplierService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.CategoryView> listCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> new CatalogDtos.CategoryView(c.getId(), c.getSlug(), c.getName(), c.getDefaultHsnCode()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.UomView> listUoms() {
        return uomRepository.findAllByOrderByCodeAsc().stream()
                .map(u -> new CatalogDtos.UomView(u.getCode(), u.getName(), u.getDimensionType()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.ProductView> listPublishedCatalogProducts() {
        List<SupplierProfileEntity> approvedSuppliers = supplierProfileRepository
                .findByOnboardingStatusOrderByUpdatedAtDesc("APPROVED");
        if (approvedSuppliers.isEmpty()) {
            return List.of();
        }
        Map<UUID, String> supplierNames = approvedSuppliers.stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));
        List<ProductEntity> products = productRepository.findByStatusAndSupplierProfileIdInOrderByCreatedAtDesc(
                "PUBLISHED", supplierNames.keySet());
        return mapProductViews(products, supplierNames);
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.ProductView> listSupplierProducts(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        List<ProductEntity> products = productRepository.findBySupplierProfileIdOrderByCreatedAtDesc(supplier.getId());
        return mapProductViews(products, Map.of(supplier.getId(), supplier.getLegalName()));
    }

    @Transactional
    public CatalogDtos.ProductView createProduct(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            CatalogDtos.CreateProductRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);

        CategoryEntity category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid category"));
        UnitOfMeasureEntity uom = uomRepository.findById(req.uomCode().trim().toUpperCase())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid unit of measure"));

        String sku = req.sku().trim().toUpperCase();
        if (productRepository.existsBySupplierProfileIdAndSkuIgnoreCase(supplier.getId(), sku)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Product SKU already exists: " + sku);
        }

        OffsetDateTime now = OffsetDateTime.now();
        ProductEntity product = new ProductEntity();
        product.setId(UUID.randomUUID());
        product.setSupplierProfileId(supplier.getId());
        product.setCategoryId(category.getId());
        product.setSku(sku);
        product.setName(req.name().trim());
        product.setDescription(req.description() != null ? req.description().trim() : null);
        product.setUomCode(uom.getCode());
        product.setGstRate(req.gstRate());
        product.setStatus("DRAFT");
        product.setBrandName(req.brandName() != null ? req.brandName().trim() : null);
        product.setManufacturerName(req.manufacturerName() != null ? req.manufacturerName().trim() : null);
        product.setDatasheetUrl(req.datasheetUrl() != null ? req.datasheetUrl().trim() : null);
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        productRepository.save(product);

        List<ProductVariantEntity> variants = new ArrayList<>();
        for (CatalogDtos.CreateVariantInput v : req.variants()) {
            ProductVariantEntity ve = new ProductVariantEntity();
            ve.setId(UUID.randomUUID());
            ve.setProductId(product.getId());
            ve.setVariantSku(v.variantSku().trim().toUpperCase());
            ve.setAttributesJson(v.attributesJson());
            ve.setUnitPrice(v.unitPrice());
            ve.setMinOrderQty(v.minOrderQty());
            ve.setLeadTimeDays(v.leadTimeDays());
            ve.setGradeSpec(v.gradeSpec() != null ? v.gradeSpec().trim() : null);
            ve.setSizeSpec(v.sizeSpec() != null ? v.sizeSpec().trim() : null);
            ve.setWarrantyMonths(v.warrantyMonths());
            ve.setActive(true);
            variants.add(variantRepository.save(ve));
        }

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "CATALOG_PRODUCT_CREATED",
                "PRODUCT",
                product.getId().toString(),
                ipAddress,
                Map.of("sku", sku, "variantCount", variants.size())
        );

        return mapProductViews(List.of(product), Map.of(supplier.getId(), supplier.getLegalName())).get(0);
    }

    @Transactional
    public CatalogDtos.ProductView publishProduct(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID productId,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        ProductEntity product = productRepository.findByIdAndSupplierProfileId(productId, supplier.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));
        product.setStatus("PUBLISHED");
        product.setUpdatedAt(OffsetDateTime.now());
        productRepository.save(product);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "CATALOG_PRODUCT_PUBLISHED",
                "PRODUCT",
                product.getId().toString(),
                ipAddress,
                Map.of("sku", product.getSku())
        );
        return mapProductViews(List.of(product), Map.of(supplier.getId(), supplier.getLegalName())).get(0);
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.PriceListView> listPriceLists(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        List<PriceListEntity> lists = priceListRepository.findBySupplierProfileIdOrderByCreatedAtDesc(supplier.getId());
        if (lists.isEmpty()) return List.of();
        List<PriceListItemEntity> items = priceListItemRepository.findByPriceListIdIn(
                lists.stream().map(PriceListEntity::getId).toList());
        Map<UUID, ProductVariantEntity> variants = variantRepository
                .findAllById(items.stream().map(PriceListItemEntity::getProductVariantId).toList())
                .stream()
                .collect(Collectors.toMap(ProductVariantEntity::getId, v -> v));

        Map<UUID, List<CatalogDtos.PriceListItemView>> itemsByList = new HashMap<>();
        for (PriceListItemEntity item : items) {
            ProductVariantEntity v = variants.get(item.getProductVariantId());
            itemsByList.computeIfAbsent(item.getPriceListId(), k -> new ArrayList<>())
                    .add(new CatalogDtos.PriceListItemView(
                            item.getId(),
                            item.getProductVariantId(),
                            v != null ? v.getVariantSku() : "UNKNOWN",
                            item.getUnitPrice(),
                            item.getBulkThresholdQty(),
                            item.getBulkUnitPrice()
                    ));
        }

        return lists.stream().map(pl -> new CatalogDtos.PriceListView(
                pl.getId(),
                pl.getCityId(),
                pl.getStateCode(),
                pl.getLocalityName(),
                pl.getTransportChargePerUnit(),
                pl.getDeliveryEtaDays(),
                pl.getName(),
                pl.getValidFrom(),
                pl.getValidTo(),
                pl.isActive(),
                itemsByList.getOrDefault(pl.getId(), List.of())
        )).toList();
    }

    @Transactional
    public CatalogDtos.PriceListView createPriceList(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            CatalogDtos.CreatePriceListRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        PriceListEntity pl = new PriceListEntity();
        pl.setId(UUID.randomUUID());
        pl.setSupplierProfileId(supplier.getId());
        pl.setCityId(req.cityId());
        pl.setStateCode(req.stateCode() != null && !req.stateCode().isBlank() ? req.stateCode().trim().toUpperCase() : "TG");
        pl.setLocalityName(req.localityName() != null && !req.localityName().isBlank() ? req.localityName().trim() : null);
        pl.setTransportChargePerUnit(req.transportChargePerUnit() != null ? req.transportChargePerUnit() : BigDecimal.ZERO);
        pl.setDeliveryEtaDays(req.deliveryEtaDays() != null ? req.deliveryEtaDays() : 3);
        pl.setName(req.name().trim());
        pl.setValidFrom(req.validFrom());
        pl.setValidTo(req.validTo());
        pl.setActive(true);
        pl.setCreatedAt(OffsetDateTime.now());
        priceListRepository.save(pl);

        List<CatalogDtos.PriceListItemView> itemViews = new ArrayList<>();
        for (CatalogDtos.PriceListItemInput itemInput : req.items()) {
            ProductVariantEntity variant = variantRepository.findById(itemInput.productVariantId())
                    .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Variant not found"));
            productRepository.findByIdAndSupplierProfileId(variant.getProductId(), supplier.getId())
                    .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Variant does not belong to supplier"));

            PriceListItemEntity entity = new PriceListItemEntity();
            entity.setId(UUID.randomUUID());
            entity.setPriceListId(pl.getId());
            entity.setProductVariantId(variant.getId());
            entity.setUnitPrice(itemInput.unitPrice());
            entity.setBulkThresholdQty(itemInput.bulkThresholdQty());
            entity.setBulkUnitPrice(itemInput.bulkUnitPrice());
            priceListItemRepository.save(entity);

            itemViews.add(new CatalogDtos.PriceListItemView(
                    entity.getId(),
                    variant.getId(),
                    variant.getVariantSku(),
                    entity.getUnitPrice(),
                    entity.getBulkThresholdQty(),
                    entity.getBulkUnitPrice()
            ));
        }

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "PRICE_LIST_CREATED",
                "PRICE_LIST",
                pl.getId().toString(),
                ipAddress,
                Map.of("name", pl.getName(), "itemCount", itemViews.size())
        );

        return new CatalogDtos.PriceListView(
                pl.getId(),
                pl.getCityId(),
                pl.getStateCode(),
                pl.getLocalityName(),
                pl.getTransportChargePerUnit(),
                pl.getDeliveryEtaDays(),
                pl.getName(),
                pl.getValidFrom(),
                pl.getValidTo(),
                pl.isActive(),
                itemViews
        );
    }

    @Transactional(readOnly = true)
    public List<CatalogDtos.RegionalPricingOfferView> findRegionalPricing(
            UUID categoryId,
            UUID cityId,
            String stateCode,
            String locality,
            String brandOrGrade
    ) {
        List<SupplierProfileEntity> approved = supplierProfileRepository.findByOnboardingStatusOrderByUpdatedAtDesc("APPROVED");
        if (approved.isEmpty()) return List.of();
        Map<UUID, String> supplierNames = approved.stream()
                .collect(Collectors.toMap(SupplierProfileEntity::getId, SupplierProfileEntity::getLegalName));
        List<ProductEntity> published = productRepository.findByStatusAndSupplierProfileIdInOrderByCreatedAtDesc("PUBLISHED", supplierNames.keySet());
        if (published.isEmpty()) return List.of();

        Map<UUID, ProductEntity> prodById = published.stream().collect(Collectors.toMap(ProductEntity::getId, p -> p));
        Map<UUID, String> catNames = categoryRepository.findAll().stream().collect(Collectors.toMap(CategoryEntity::getId, CategoryEntity::getName));
        List<ProductVariantEntity> variants = variantRepository.findByProductIdIn(prodById.keySet().stream().toList());
        Map<UUID, ProductVariantEntity> variantById = variants.stream().collect(Collectors.toMap(ProductVariantEntity::getId, v -> v));

        Map<UUID, BigDecimal> stockByVariant = new HashMap<>();
        for (SupplierProfileEntity sup : approved) {
            List<WarehouseEntity> whs = warehouseRepository.findBySupplierProfileIdOrderByNameAsc(sup.getId());
            if (!whs.isEmpty()) {
                for (InventoryBalanceEntity ib : inventoryBalanceRepository.findByWarehouseIdIn(whs.stream().map(WarehouseEntity::getId).toList())) {
                    stockByVariant.merge(ib.getProductVariantId(), ib.getAvailableQty(), BigDecimal::add);
                }
            }
        }

        LocalDate today = LocalDate.now();
        String normState = stateCode != null && !stateCode.isBlank() ? stateCode.trim().toUpperCase() : null;
        String normLoc = locality != null && !locality.isBlank() ? locality.trim().toLowerCase() : null;
        String normQuery = brandOrGrade != null && !brandOrGrade.isBlank() ? brandOrGrade.trim().toLowerCase() : null;

        List<CatalogDtos.RegionalPricingOfferView> offers = new ArrayList<>();
        for (SupplierProfileEntity sup : approved) {
            for (PriceListEntity pl : priceListRepository.findBySupplierProfileIdOrderByCreatedAtDesc(sup.getId())) {
                if (!pl.isActive() || pl.getValidFrom().isAfter(today) || (pl.getValidTo() != null && pl.getValidTo().isBefore(today))) {
                    continue;
                }
                if (cityId != null && pl.getCityId() != null && !cityId.equals(pl.getCityId())) continue;
                if (normState != null && !normState.equalsIgnoreCase(pl.getStateCode())) continue;
                if (normLoc != null && (pl.getLocalityName() == null || !pl.getLocalityName().toLowerCase().contains(normLoc))) continue;

                for (PriceListItemEntity item : priceListItemRepository.findByPriceListIdIn(List.of(pl.getId()))) {
                    ProductVariantEntity v = variantById.get(item.getProductVariantId());
                    if (v == null || !v.isActive()) continue;
                    ProductEntity p = prodById.get(v.getProductId());
                    if (p == null) continue;
                    if (categoryId != null && !categoryId.equals(p.getCategoryId())) continue;
                    if (normQuery != null) {
                        String blob = (p.getName() + " " + Optional.ofNullable(p.getBrandName()).orElse("") + " "
                                + Optional.ofNullable(p.getManufacturerName()).orElse("") + " " + Optional.ofNullable(v.getGradeSpec()).orElse("")).toLowerCase();
                        if (!blob.contains(normQuery)) continue;
                    }
                    BigDecimal transport = pl.getTransportChargePerUnit() != null ? pl.getTransportChargePerUnit() : BigDecimal.ZERO;
                    offers.add(new CatalogDtos.RegionalPricingOfferView(
                            pl.getId(), sup.getId(), sup.getLegalName(),
                            p.getCategoryId(), catNames.getOrDefault(p.getCategoryId(), "Material"),
                            p.getId(), p.getName(), p.getBrandName(), p.getManufacturerName(),
                            v.getId(), v.getVariantSku(), v.getGradeSpec(), v.getSizeSpec(),
                            p.getUomCode(), pl.getStateCode(), pl.getCityId(), pl.getLocalityName(),
                            item.getUnitPrice(), transport, item.getUnitPrice().add(transport),
                            p.getGstRate(), item.getBulkThresholdQty(), item.getBulkUnitPrice(),
                            pl.getDeliveryEtaDays(), stockByVariant.getOrDefault(v.getId(), BigDecimal.ZERO)
                    ));
                }
            }
        }
        offers.sort(Comparator.comparing(CatalogDtos.RegionalPricingOfferView::landedUnitRate));
        return offers;
    }

    private List<CatalogDtos.ProductView> mapProductViews(
            List<ProductEntity> products,
            Map<UUID, String> supplierNames
    ) {
        if (products.isEmpty()) return List.of();
        Map<UUID, String> categoryNames = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(CategoryEntity::getId, CategoryEntity::getName));
        List<ProductVariantEntity> allVariants = variantRepository.findByProductIdIn(
                products.stream().map(ProductEntity::getId).toList());
        Map<UUID, List<CatalogDtos.ProductVariantView>> variantsByProduct = new HashMap<>();
        for (ProductVariantEntity v : allVariants) {
            variantsByProduct.computeIfAbsent(v.getProductId(), k -> new ArrayList<>())
                    .add(new CatalogDtos.ProductVariantView(
                            v.getId(),
                            v.getVariantSku(),
                            v.getAttributesJson(),
                            v.getUnitPrice(),
                            v.getMinOrderQty(),
                            v.getLeadTimeDays(),
                            v.isActive(),
                            v.getGradeSpec(),
                            v.getSizeSpec(),
                            v.getWarrantyMonths()
                    ));
        }
        return products.stream().map(p -> new CatalogDtos.ProductView(
                p.getId(),
                p.getSupplierProfileId(),
                supplierNames.getOrDefault(p.getSupplierProfileId(), "Approved Supplier"),
                p.getCategoryId(),
                categoryNames.getOrDefault(p.getCategoryId(), "Material"),
                p.getSku(),
                p.getName(),
                p.getDescription(),
                p.getUomCode(),
                p.getGstRate(),
                p.getStatus(),
                p.getBrandName(),
                p.getManufacturerName(),
                p.getDatasheetUrl(),
                variantsByProduct.getOrDefault(p.getId(), List.of()),
                p.getCreatedAt()
        )).toList();
    }
}
