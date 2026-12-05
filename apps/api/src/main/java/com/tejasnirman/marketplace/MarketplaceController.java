package com.tejasnirman.marketplace;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Marketplace & Business Network", description = "Home styles, home designs, properties, construction services, materials & business verification APIs")
public class MarketplaceController {
    private final MarketplaceService service;

    public MarketplaceController(MarketplaceService service) {
        this.service = service;
    }

    @GetMapping("/marketplace/home-styles")
    @Operation(summary = "List architectural home styles")
    public ApiResponse<List<MarketplaceDtos.HomeDesignStyleView>> listHomeStyles() {
        return ApiResponse.ok(service.listHomeStyles());
    }

    @GetMapping("/marketplace/home-designs")
    @Operation(summary = "Search and filter curated home designs")
    public ApiResponse<List<MarketplaceDtos.HomeDesignView>> listHomeDesigns(
            @RequestParam(required = false) String styleSlug,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal maxBudgetInr,
            @RequestParam(required = false) Integer minBuiltUpSqft,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) Integer floors
    ) {
        return ApiResponse.ok(service.listHomeDesigns(styleSlug, search, maxBudgetInr, minBuiltUpSqft, bedrooms, floors));
    }

    @GetMapping("/marketplace/home-designs/{slug}")
    @Operation(summary = "Get home design detail by slug")
    public ApiResponse<MarketplaceDtos.HomeDesignView> getHomeDesign(@PathVariable String slug) {
        return ApiResponse.ok(service.getHomeDesign(slug));
    }

    @GetMapping("/marketplace/properties")
    @Operation(summary = "Search properties for sale or rent")
    public ApiResponse<List<MarketplaceDtos.PropertyView>> listProperties(
            @RequestParam(required = false) String listingMode,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) String locality,
            @RequestParam(required = false) BigDecimal maxPriceInr,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.ok(service.listProperties(listingMode, propertyType, locality, maxPriceInr, minBedrooms, search));
    }

    @GetMapping("/marketplace/properties/{slug}")
    @Operation(summary = "Get property detail by slug")
    public ApiResponse<MarketplaceDtos.PropertyView> getProperty(@PathVariable String slug) {
        return ApiResponse.ok(service.getProperty(slug));
    }

    @PostMapping("/marketplace/properties/{propertyId}/enquiries")
    @Operation(summary = "Submit property visit or buying enquiry")
    public ResponseEntity<ApiResponse<MarketplaceDtos.PropertyEnquiryView>> createPropertyEnquiry(
            @PathVariable UUID propertyId,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody MarketplaceDtos.PropertyEnquiryRequest req,
            HttpServletRequest httpReq
    ) {
        var created = service.createPropertyEnquiry(
                propertyId,
                user != null ? user.userId() : null,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/marketplace/construction-services")
    @Operation(summary = "List residential construction services")
    public ApiResponse<List<MarketplaceDtos.ConstructionServiceView>> listConstructionServices() {
        return ApiResponse.ok(service.listConstructionServices());
    }

    @GetMapping("/marketplace/materials")
    @Operation(summary = "List published materials from approved suppliers")
    public ApiResponse<List<MarketplaceDtos.MarketplaceMaterialView>> listMaterials(
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.ok(service.listPublishedMaterials(categorySlug, search));
    }

    @GetMapping("/marketplace/business-categories")
    @Operation(summary = "List business network categories")
    public ApiResponse<List<MarketplaceDtos.BusinessCategoryView>> listBusinessCategories() {
        return ApiResponse.ok(service.listBusinessCategories());
    }

    @GetMapping("/marketplace/businesses")
    @Operation(summary = "List publicly approved verified & demo businesses")
    public ApiResponse<List<MarketplaceDtos.BusinessProfileView>> listPublicBusinesses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.ok(service.listPublicApprovedBusinesses(category, search));
    }

    @GetMapping("/business-network/my-profiles")
    @Operation(summary = "List businesses submitted by authenticated user")
    public ApiResponse<List<MarketplaceDtos.BusinessProfileView>> myBusinesses(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(service.listMyBusinesses(user.userId()));
    }

    @PostMapping("/business-network/register")
    @Operation(summary = "Register a construction business for manual admin verification")
    public ResponseEntity<ApiResponse<MarketplaceDtos.BusinessProfileView>> registerBusiness(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody MarketplaceDtos.RegisterBusinessRequest req,
            HttpServletRequest httpReq
    ) {
        var created = service.registerBusiness(user.userId(), user.email(), req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/business-network/my-profiles/{businessId}/documents")
    @Operation(summary = "Attach supporting verification document to business application")
    public ApiResponse<MarketplaceDtos.BusinessProfileView> attachDoc(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID businessId,
            @Valid @RequestBody MarketplaceDtos.AttachBusinessDocRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.attachDocument(user.userId(), user.email(), businessId, req, httpReq.getRemoteAddr()));
    }

    @GetMapping("/admin/businesses")
    @Operation(summary = "Platform admin list of all pending/approved/rejected businesses")
    public ApiResponse<List<MarketplaceDtos.BusinessProfileView>> adminListBusinesses(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(service.adminListAllBusinesses(user.userId()));
    }

    @PostMapping("/admin/businesses/{businessId}/review")
    @Operation(summary = "Platform admin manual review action for business application")
    public ApiResponse<MarketplaceDtos.BusinessProfileView> adminReviewBusiness(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID businessId,
            @Valid @RequestBody MarketplaceDtos.ReviewBusinessRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.adminReviewBusiness(user.userId(), user.email(), businessId, req, httpReq.getRemoteAddr()));
    }
}
