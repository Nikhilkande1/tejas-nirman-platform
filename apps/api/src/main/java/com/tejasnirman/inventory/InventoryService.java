package com.tejasnirman.inventory;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.catalog.ProductEntity;
import com.tejasnirman.catalog.ProductRepository;
import com.tejasnirman.catalog.ProductVariantEntity;
import com.tejasnirman.catalog.ProductVariantRepository;
import com.tejasnirman.organization.CityEntity;
import com.tejasnirman.organization.CityRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierService;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    private final WarehouseRepository warehouseRepository;
    private final InventoryBalanceRepository balanceRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final CityRepository cityRepository;
    private final SupplierService supplierService;
    private final AuditService auditService;

    public InventoryService(
            WarehouseRepository warehouseRepository,
            InventoryBalanceRepository balanceRepository,
            ProductVariantRepository variantRepository,
            ProductRepository productRepository,
            CityRepository cityRepository,
            SupplierService supplierService,
            AuditService auditService
    ) {
        this.warehouseRepository = warehouseRepository;
        this.balanceRepository = balanceRepository;
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
        this.cityRepository = cityRepository;
        this.supplierService = supplierService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<WarehouseView> listWarehouses(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        Map<UUID, String> cities = cityRepository.findAll().stream()
                .collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
        return warehouseRepository.findBySupplierProfileIdOrderByNameAsc(supplier.getId()).stream()
                .map(w -> new WarehouseView(w.getId(), w.getName(), w.getCityId(), cities.getOrDefault(w.getCityId(), "City"), w.getAddressLine1(), w.getPincode()))
                .toList();
    }

    @Transactional
    public WarehouseView createWarehouse(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            CreateWarehouseRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        CityEntity city = cityRepository.findById(req.cityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid city"));
        WarehouseEntity wh = new WarehouseEntity();
        wh.setId(UUID.randomUUID());
        wh.setSupplierProfileId(supplier.getId());
        wh.setCityId(city.getId());
        wh.setName(req.name().trim());
        wh.setAddressLine1(req.addressLine1().trim());
        wh.setPincode(req.pincode().trim());
        wh.setCreatedAt(OffsetDateTime.now());
        warehouseRepository.save(wh);

        auditService.record(
                orgId, actorUserId, actorEmail, "WAREHOUSE_CREATED", "WAREHOUSE", wh.getId().toString(),
                ipAddress, Map.of("name", wh.getName())
        );
        return new WarehouseView(wh.getId(), wh.getName(), wh.getCityId(), city.getName(), wh.getAddressLine1(), wh.getPincode());
    }

    @Transactional(readOnly = true)
    public List<InventoryBalanceView> listInventory(UUID actorUserId, UUID orgId) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        List<WarehouseEntity> warehouses = warehouseRepository.findBySupplierProfileIdOrderByNameAsc(supplier.getId());
        if (warehouses.isEmpty()) return List.of();
        Map<UUID, String> whNames = warehouses.stream().collect(Collectors.toMap(WarehouseEntity::getId, WarehouseEntity::getName));
        List<InventoryBalanceEntity> balances = balanceRepository.findByWarehouseIdIn(whNames.keySet());
        Map<UUID, ProductVariantEntity> variants = variantRepository
                .findAllById(balances.stream().map(InventoryBalanceEntity::getProductVariantId).toList())
                .stream()
                .collect(Collectors.toMap(ProductVariantEntity::getId, v -> v));

        return balances.stream().map(b -> {
            ProductVariantEntity v = variants.get(b.getProductVariantId());
            return new InventoryBalanceView(
                    b.getId(),
                    b.getWarehouseId(),
                    whNames.getOrDefault(b.getWarehouseId(), "Warehouse"),
                    b.getProductVariantId(),
                    v != null ? v.getVariantSku() : "UNKNOWN",
                    b.getAvailableQty(),
                    b.getReservedQty(),
                    b.getUpdatedAt()
            );
        }).toList();
    }

    @Transactional
    public InventoryBalanceView upsertInventory(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UpsertInventoryRequest req,
            String ipAddress
    ) {
        SupplierProfileEntity supplier = supplierService.requireApprovedSupplierForOrg(actorUserId, orgId);
        WarehouseEntity wh = warehouseRepository.findByIdAndSupplierProfileId(req.warehouseId(), supplier.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Warehouse not found for supplier"));
        ProductVariantEntity variant = variantRepository.findById(req.productVariantId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Product variant not found"));
        ProductEntity product = productRepository.findByIdAndSupplierProfileId(variant.getProductId(), supplier.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Variant does not belong to supplier"));

        InventoryBalanceEntity balance = balanceRepository
                .findByWarehouseIdAndProductVariantId(wh.getId(), variant.getId())
                .orElseGet(() -> {
                    InventoryBalanceEntity b = new InventoryBalanceEntity();
                    b.setId(UUID.randomUUID());
                    b.setWarehouseId(wh.getId());
                    b.setProductVariantId(variant.getId());
                    b.setReservedQty(BigDecimal.ZERO);
                    return b;
                });

        balance.setAvailableQty(req.availableQty());
        balance.setUpdatedAt(OffsetDateTime.now());
        balanceRepository.save(balance);

        auditService.record(
                orgId, actorUserId, actorEmail, "INVENTORY_UPDATED", "INVENTORY", balance.getId().toString(),
                ipAddress, Map.of("variantSku", variant.getVariantSku(), "availableQty", req.availableQty())
        );

        return new InventoryBalanceView(
                balance.getId(),
                wh.getId(),
                wh.getName(),
                variant.getId(),
                variant.getVariantSku(),
                balance.getAvailableQty(),
                balance.getReservedQty(),
                balance.getUpdatedAt()
        );
    }

    public record CreateWarehouseRequest(
            @NotNull UUID cityId,
            @NotBlank @Size(min = 2, max = 140) String name,
            @NotBlank @Size(min = 4, max = 200) String addressLine1,
            @NotBlank @Pattern(regexp = "^[1-9][0-9]{5}$") String pincode
    ) {}

    public record WarehouseView(UUID id, String name, UUID cityId, String cityName, String addressLine1, String pincode) {}

    public record UpsertInventoryRequest(
            @NotNull UUID warehouseId,
            @NotNull UUID productVariantId,
            @NotNull @DecimalMin("0.0000") BigDecimal availableQty
    ) {}

    public record InventoryBalanceView(
            UUID id,
            UUID warehouseId,
            String warehouseName,
            UUID productVariantId,
            String variantSku,
            BigDecimal availableQty,
            BigDecimal reservedQty,
            OffsetDateTime updatedAt
    ) {}
}
