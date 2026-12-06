package com.tejasnirman.services;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.procurement.ProcurementDtos;
import com.tejasnirman.shared.ApiResponse;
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
public class ServiceCatalogController {
    private final ServiceCatalogService service;

    public ServiceCatalogController(ServiceCatalogService service) {
        this.service = service;
    }

    @GetMapping("/services/categories")
    public ApiResponse<List<ServiceCatalogDtos.ServiceCategoryView>> listCategories() {
        return ApiResponse.ok(service.listCategories());
    }

    @GetMapping("/services/categories/{slug}")
    public ApiResponse<ServiceCatalogDtos.ServiceCategoryDetailView> getCategoryDetail(@PathVariable String slug) {
        return ApiResponse.ok(service.getCategoryDetail(slug));
    }

    @GetMapping("/services")
    public ApiResponse<List<ServiceCatalogDtos.ServiceSummaryView>> searchServices(
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String tier,
            @RequestParam(required = false) String costBucket,
            @RequestParam(required = false) BigDecimal maxPriceInr,
            @RequestParam(required = false) Boolean installationOnly,
            @RequestParam(required = false) Boolean featuredOnly,
            @RequestParam(required = false) Integer limit
    ) {
        return ApiResponse.ok(service.searchServices(
                categorySlug, search, tier, costBucket, maxPriceInr, installationOnly, featuredOnly, limit
        ));
    }

    @GetMapping("/services/{slug}")
    public ApiResponse<ServiceCatalogDtos.ServiceDetailView> getServiceDetail(@PathVariable String slug) {
        return ApiResponse.ok(service.getServiceDetail(slug));
    }

    @PostMapping("/services/{serviceId}/enquiries")
    public ResponseEntity<ApiResponse<ServiceCatalogDtos.ServiceEnquiryView>> submitServiceEnquiry(
            @PathVariable UUID serviceId,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ServiceCatalogDtos.CreateServiceEnquiryRequest req,
            HttpServletRequest httpReq
    ) {
        var created = service.submitEnquiry(serviceId, user != null ? user.userId() : null, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/my/service-enquiries")
    public ApiResponse<List<ServiceCatalogDtos.ServiceEnquiryView>> listMyServiceEnquiries(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(service.listMyEnquiries(user.userId()));
    }

    @GetMapping("/projects/{projectId}/service-selections")
    public ApiResponse<ServiceCatalogDtos.ProjectServiceSummaryResponse> getProjectSelections(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId
    ) {
        return ApiResponse.ok(service.getProjectSelections(user.userId(), projectId));
    }

    @PostMapping("/projects/{projectId}/service-selections")
    public ResponseEntity<ApiResponse<ServiceCatalogDtos.ProjectServiceSummaryResponse>> addServiceToProject(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId,
            @Valid @RequestBody ServiceCatalogDtos.AddProjectServiceSelectionRequest req,
            HttpServletRequest httpReq
    ) {
        var updated = service.addServiceToProject(user.userId(), user.email(), projectId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(updated));
    }

    @DeleteMapping("/projects/{projectId}/service-selections/{selectionId}")
    public ApiResponse<ServiceCatalogDtos.ProjectServiceSummaryResponse> removeProjectSelection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId,
            @PathVariable UUID selectionId
    ) {
        return ApiResponse.ok(service.removeProjectSelection(user.userId(), projectId, selectionId));
    }

    @PostMapping("/projects/{projectId}/service-selections/sync-to-boq")
    public ResponseEntity<ApiResponse<ProcurementDtos.BoqView>> syncSelectionsToBoq(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID projectId,
            HttpServletRequest httpReq
    ) {
        var boq = service.syncSelectionsToBoq(user.userId(), user.email(), projectId, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(boq));
    }

    @PostMapping("/services/{serviceId}/reviews")
    public ResponseEntity<ApiResponse<ServiceCatalogDtos.ServiceReviewView>> submitReview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceCatalogDtos.CreateServiceReviewRequest req
    ) {
        var review = service.submitReview(user.userId(), user.email(), serviceId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(review));
    }

    @PostMapping("/admin/services/categories")
    public ResponseEntity<ApiResponse<ServiceCatalogDtos.ServiceCategoryView>> adminCreateCategory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ServiceCatalogDtos.AdminCreateCategoryRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.adminCreateCategory(user.userId(), user.email(), req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/admin/services")
    public ResponseEntity<ApiResponse<ServiceCatalogDtos.ServiceSummaryView>> adminCreateService(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ServiceCatalogDtos.AdminCreateServiceRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.adminCreateService(user.userId(), user.email(), req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/admin/services/reviews/{reviewId}/moderate")
    public ApiResponse<ServiceCatalogDtos.ServiceReviewView> adminModerateReview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID reviewId,
            @RequestParam String status
    ) {
        return ApiResponse.ok(service.adminModerateReview(user.userId(), reviewId, status));
    }
}
