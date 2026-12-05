package com.tejasnirman.enquiry;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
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
public class EnquiryController {
    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping("/public/enquiries")
    public ResponseEntity<ApiResponse<EnquiryDtos.EnquiryView>> submitPublicEnquiry(
            @Valid @RequestBody EnquiryDtos.CreateEnquiryRequest req
    ) {
        var created = enquiryService.submitPublicEnquiry(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/orgs/{orgId}/enquiries")
    public ApiResponse<List<EnquiryDtos.EnquiryView>> listEnquiries(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(enquiryService.listEnquiries(user.userId(), orgId));
    }

    @PatchMapping("/orgs/{orgId}/enquiries/{enquiryId}")
    public ApiResponse<EnquiryDtos.EnquiryView> updateEnquiryStatus(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID enquiryId,
            @Valid @RequestBody EnquiryDtos.UpdateEnquiryStatusRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(enquiryService.updateEnquiryStatus(
                user.userId(), user.email(), orgId, enquiryId, req, httpReq.getRemoteAddr()
        ));
    }
}
