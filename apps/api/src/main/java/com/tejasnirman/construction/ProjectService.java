package com.tejasnirman.construction;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.organization.CityEntity;
import com.tejasnirman.organization.CityRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final CityRepository cityRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public ProjectService(
            ProjectRepository projectRepository,
            CityRepository cityRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.projectRepository = projectRepository;
        this.cityRepository = cityRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ProjectView> listProjects(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:read");
        Map<UUID, String> cities = cityRepository.findAll().stream()
                .collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
        return projectRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .map(p -> toView(p, cities.getOrDefault(p.getCityId(), "City")))
                .toList();
    }

    @Transactional
    public ProjectView createProject(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            CreateProjectRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        String code = req.code().trim().toUpperCase();
        if (projectRepository.existsByOrganizationIdAndCodeIgnoreCase(orgId, code)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Project code already exists: " + code);
        }
        CityEntity city = cityRepository.findById(req.cityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid city"));

        OffsetDateTime now = OffsetDateTime.now();
        ProjectEntity project = new ProjectEntity();
        project.setId(UUID.randomUUID());
        project.setOrganizationId(orgId);
        project.setCode(code);
        project.setName(req.name().trim());
        project.setCityId(city.getId());
        project.setSiteAddress(req.siteAddress().trim());
        project.setStatus("ACTIVE");
        project.setTotalBudget(req.totalBudget());
        project.setActualSpend(BigDecimal.ZERO);
        project.setCreatedAt(now);
        project.setUpdatedAt(now);
        projectRepository.save(project);

        auditService.record(
                orgId, actorUserId, actorEmail, "PROJECT_CREATED", "PROJECT", project.getId().toString(),
                ipAddress, Map.of("code", code, "name", project.getName(), "budget", req.totalBudget())
        );
        return toView(project, city.getName());
    }

    private ProjectView toView(ProjectEntity p, String cityName) {
        return new ProjectView(
                p.getId(),
                p.getOrganizationId(),
                p.getCode(),
                p.getName(),
                p.getCityId(),
                cityName,
                p.getSiteAddress(),
                p.getStatus(),
                p.getTotalBudget(),
                p.getActualSpend(),
                p.getCreatedAt()
        );
    }

    public record CreateProjectRequest(
            @NotBlank @Size(min = 2, max = 40) String code,
            @NotBlank @Size(min = 2, max = 180) String name,
            @NotNull UUID cityId,
            @NotBlank @Size(min = 4, max = 250) String siteAddress,
            @NotNull @DecimalMin("0.00") BigDecimal totalBudget
    ) {}

    public record ProjectView(
            UUID id,
            UUID organizationId,
            String code,
            String name,
            UUID cityId,
            String cityName,
            String siteAddress,
            String status,
            BigDecimal totalBudget,
            BigDecimal actualSpend,
            OffsetDateTime createdAt
    ) {}
}
