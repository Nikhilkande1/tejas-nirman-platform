package com.tejasnirman.catalog;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/catalog/categories")
    public ApiResponse<List<CatalogDtos.CategoryView>> listCategories() {
        return ApiResponse.ok(catalogService.listCategories());
    }

    @GetMapping("/catalog/uoms")
    public ApiResponse<List<CatalogDtos.UomView>> listUoms() {
        return ApiResponse.ok(catalogService.listUoms());
    }

    @GetMapping("/catalog/products")
    public ApiResponse<List<CatalogDtos.ProductView>> listPublishedProducts() {
        return ApiResponse.ok(catalogService.listPublishedCatalogProducts());
    }

    @GetMapping("/catalog/regional-pricing")
    public ApiResponse<List<CatalogDtos.RegionalPricingOfferView>> listRegionalPricing(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID cityId,
            @RequestParam(required = false) String stateCode,
            @RequestParam(required = false) String locality,
            @RequestParam(required = false) String q
    ) {
        return ApiResponse.ok(catalogService.findRegionalPricing(categoryId, cityId, stateCode, locality, q));
    }

    @GetMapping("/supplier/catalog/products")
    public ApiResponse<List<CatalogDtos.ProductView>> listMyProducts(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(catalogService.listSupplierProducts(user.userId(), resolveOrg(user, orgId)));
    }

    @PostMapping("/supplier/catalog/products")
    public ResponseEntity<ApiResponse<CatalogDtos.ProductView>> createProduct(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody CatalogDtos.CreateProductRequest req,
            HttpServletRequest httpReq
    ) {
        var created = catalogService.createProduct(
                user.userId(),
                user.email(),
                resolveOrg(user, orgId),
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/supplier/catalog/products/{productId}/publish")
    public ApiResponse<CatalogDtos.ProductView> publishProduct(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID productId,
            @RequestParam(required = false) UUID orgId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(catalogService.publishProduct(
                user.userId(),
                user.email(),
                resolveOrg(user, orgId),
                productId,
                httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/supplier/price-lists")
    public ApiResponse<List<CatalogDtos.PriceListView>> listPriceLists(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId
    ) {
        return ApiResponse.ok(catalogService.listPriceLists(user.userId(), resolveOrg(user, orgId)));
    }

    @PostMapping("/supplier/price-lists")
    public ResponseEntity<ApiResponse<CatalogDtos.PriceListView>> createPriceList(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) UUID orgId,
            @Valid @RequestBody CatalogDtos.CreatePriceListRequest req,
            HttpServletRequest httpReq
    ) {
        var created = catalogService.createPriceList(
                user.userId(),
                user.email(),
                resolveOrg(user, orgId),
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    private UUID resolveOrg(AuthenticatedUser user, UUID orgId) {
        UUID resolved = orgId != null ? orgId : user.activeOrganizationId();
        if (resolved == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Active organization context is required");
        }
        return resolved;
    }
}
