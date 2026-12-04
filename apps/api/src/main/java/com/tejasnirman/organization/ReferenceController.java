package com.tejasnirman.organization;

import com.tejasnirman.shared.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reference")
public class ReferenceController {
    private final OrganizationService organizationService;

    public ReferenceController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/cities")
    public ApiResponse<List<OrganizationDtos.CityResponse>> listCities() {
        return ApiResponse.ok(organizationService.listActiveCities());
    }
}
