package com.tejasnirman.execution;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectEntity;
import com.tejasnirman.construction.ProjectRepository;
import com.tejasnirman.execution.ExecutionDtos.*;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.procurement.BoqEntity;
import com.tejasnirman.procurement.BoqItemEntity;
import com.tejasnirman.procurement.BoqItemRepository;
import com.tejasnirman.procurement.BoqRepository;
import com.tejasnirman.procurement.BoqSectionEntity;
import com.tejasnirman.procurement.BoqSectionRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ExecutionService {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final Set<String> LEGAL_TITLE_STATUSES = Set.of("PENDING", "VERIFIED", "FLAGGED");
    private static final Set<String> PERMIT_STATUSES = Set.of("DRAFT", "SUBMITTED", "APPROVED", "EXPIRED");
    private static final Set<String> DRAWING_DISCIPLINES = Set.of(
            "ARCHITECTURAL", "STRUCTURAL", "MEP", "HVAC", "FIRE_SAFETY", "PLUMBING", "LANDSCAPE"
    );
    private static final Set<String> DRAWING_STATUSES = Set.of(
            "DRAFT", "ISSUED_FOR_REVIEW", "APPROVED_FOR_CONSTRUCTION", "SUPERSEDED"
    );
    private static final Set<String> WBS_STATUSES = Set.of(
            "NOT_STARTED", "IN_PROGRESS", "DELAYED", "COMPLETED", "ON_HOLD"
    );
    private static final Set<String> RA_BILL_STATUSES = Set.of(
            "DRAFT", "CERTIFIED_BY_QS", "APPROVED_FOR_PAYMENT", "PAID", "REJECTED"
    );
    private static final Set<String> WORKFORCE_TRADES = Set.of(
            "MASON", "BAR_BENDER", "CARPENTER", "ELECTRICIAN", "PLUMBER", "PAINTER", "HELPER", "SUPERVISOR"
    );
    private static final Set<String> SAFETY_TYPES = Set.of(
            "TOOLBOX_TALK", "PPE_AUDIT", "EQUIPMENT_INSPECTION", "INCIDENT_REPORT"
    );
    private static final Set<String> SAFETY_SEVERITIES = Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final Set<String> SAFETY_STATUSES = Set.of("OPEN", "MITIGATED", "CLOSED");
    private static final Set<String> QUALITY_TYPES = Set.of(
            "SLAB_CHECK", "CUBE_TEST", "PLUMBING_PRESSURE", "ELECTRICAL_MEGGER", "SNAG_LIST", "FINAL_HANDOVER"
    );
    private static final Set<String> QUALITY_STATUSES = Set.of("OPEN", "IN_RECTIFICATION", "PASSED", "FAILED");
    private static final Set<String> QUALITY_SEVERITIES = Set.of("MINOR", "MAJOR", "CRITICAL");
    private static final Set<String> CONTRACT_TYPES = Set.of(
            "BUILDER_AGREEMENT", "CONTRACTOR_WORK_ORDER", "SUPPLIER_RATE_CONTRACT", "ARCHITECT_ENGAGEMENT", "LAND_OWNERSHIP_DEED"
    );
    private static final Set<String> CONTRACT_ESIGN_STATUSES = Set.of("PENDING", "SENT_FOR_SIGN", "SIGNED");

    private final ProjectRepository projectRepository;
    private final ProjectLandRecordRepository landRepository;
    private final EngineeringDrawingRepository drawingRepository;
    private final ConstructionWbsTaskRepository wbsRepository;
    private final SiteDailyLogRepository dailyLogRepository;
    private final ContractorRaBillRepository raBillRepository;
    private final WorkforceLogRepository workforceRepository;
    private final SiteSafetyRecordRepository safetyRepository;
    private final QualityInspectionRepository qualityRepository;
    private final ProjectContractRepository contractRepository;
    private final BoqRepository boqRepository;
    private final BoqSectionRepository boqSectionRepository;
    private final BoqItemRepository boqItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final UserRepository userRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public ExecutionService(
            ProjectRepository projectRepository,
            ProjectLandRecordRepository landRepository,
            EngineeringDrawingRepository drawingRepository,
            ConstructionWbsTaskRepository wbsRepository,
            SiteDailyLogRepository dailyLogRepository,
            ContractorRaBillRepository raBillRepository,
            WorkforceLogRepository workforceRepository,
            SiteSafetyRecordRepository safetyRepository,
            QualityInspectionRepository qualityRepository,
            ProjectContractRepository contractRepository,
            BoqRepository boqRepository,
            BoqSectionRepository boqSectionRepository,
            BoqItemRepository boqItemRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            UserRepository userRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService,
            NotificationService notificationService
    ) {
        this.projectRepository = projectRepository;
        this.landRepository = landRepository;
        this.drawingRepository = drawingRepository;
        this.wbsRepository = wbsRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.raBillRepository = raBillRepository;
        this.workforceRepository = workforceRepository;
        this.safetyRepository = safetyRepository;
        this.qualityRepository = qualityRepository;
        this.contractRepository = contractRepository;
        this.boqRepository = boqRepository;
        this.boqSectionRepository = boqSectionRepository;
        this.boqItemRepository = boqItemRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.userRepository = userRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public ProjectExecutionOverview getOverview(UUID actorUserId, UUID orgId, UUID projectId) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:read");
        ProjectEntity project = requireProject(orgId, projectId);

        List<LandRecordView> landRecords = landRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream().map(this::toLandView).toList();
        List<DrawingView> drawings = drawingRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream().map(this::toDrawingView).toList();
        List<WbsTaskView> wbsTasks = wbsRepository.findByOrganizationIdAndProjectIdOrderBySortOrderAscCreatedAtAsc(orgId, projectId)
                .stream().map(this::toWbsView).toList();
        List<DailyLogView> dailyLogs = dailyLogRepository.findByOrganizationIdAndProjectIdOrderByLogDateDescCreatedAtDesc(orgId, projectId)
                .stream().map(this::toDailyLogView).toList();
        List<RaBillView> raBills = raBillRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream().map(this::toRaBillView).toList();
        List<WorkforceLogView> workforceLogs = workforceRepository.findByOrganizationIdAndProjectIdOrderByLogDateDescCreatedAtDesc(orgId, projectId)
                .stream().map(this::toWorkforceView).toList();
        List<SafetyRecordView> safetyRecords = safetyRepository.findByOrganizationIdAndProjectIdOrderByRecordedAtDesc(orgId, projectId)
                .stream().map(this::toSafetyView).toList();
        List<QualityInspectionView> qualityInspections = qualityRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream().map(this::toQualityView).toList();
        List<ContractView> contracts = contractRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream().map(this::toContractView).toList();

        BigDecimal estimatedBoqValue = computeEstimatedBoqValue(orgId, projectId);
        BigDecimal committedPoValue = purchaseOrderRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(orgId, projectId)
                .stream()
                .filter(po -> !"CANCELLED".equals(po.getStatus()) && !"REJECTED".equals(po.getStatus()))
                .map(PurchaseOrderEntity::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal approvedRaBillsNet = raBills.stream()
                .filter(b -> Set.of("CERTIFIED_BY_QS", "APPROVED_FOR_PAYMENT", "PAID").contains(b.status()))
                .map(RaBillView::netPayableAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalWagesIncurred = workforceLogs.stream()
                .map(WorkforceLogView::totalWageCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualSpend = project.getActualSpend() != null ? project.getActualSpend() : BigDecimal.ZERO;
        BigDecimal totalBudget = project.getTotalBudget() != null ? project.getTotalBudget() : BigDecimal.ZERO;
        BigDecimal budgetVariance = totalBudget.subtract(actualSpend).setScale(2, RoundingMode.HALF_UP);

        int overallProgress = wbsTasks.isEmpty() ? 0
                : (int) Math.round(wbsTasks.stream().mapToInt(WbsTaskView::progressPercent).average().orElse(0.0));
        int openSnags = (int) qualityInspections.stream()
                .filter(q -> "OPEN".equals(q.status()) || "IN_RECTIFICATION".equals(q.status()) || "FAILED".equals(q.status()))
                .count();
        int openSafety = (int) safetyRecords.stream()
                .filter(s -> !"CLOSED".equals(s.status()))
                .count();
        int approvedDrawings = (int) drawings.stream()
                .filter(d -> "APPROVED_FOR_CONSTRUCTION".equals(d.status()))
                .count();

        CostVarianceSummary summary = new CostVarianceSummary(
                project.getId(),
                project.getCode(),
                project.getName(),
                totalBudget.setScale(2, RoundingMode.HALF_UP),
                estimatedBoqValue.setScale(2, RoundingMode.HALF_UP),
                committedPoValue.setScale(2, RoundingMode.HALF_UP),
                approvedRaBillsNet.setScale(2, RoundingMode.HALF_UP),
                totalWagesIncurred.setScale(2, RoundingMode.HALF_UP),
                actualSpend.setScale(2, RoundingMode.HALF_UP),
                budgetVariance,
                overallProgress,
                openSnags,
                openSafety,
                approvedDrawings
        );

        return new ProjectExecutionOverview(
                summary, landRecords, drawings, wbsTasks, dailyLogs,
                raBills, workforceLogs, safetyRecords, qualityInspections, contracts
        );
    }

    @Transactional
    public LandRecordView createLandRecord(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateLandRecordRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        OffsetDateTime now = OffsetDateTime.now();

        ProjectLandRecordEntity e = new ProjectLandRecordEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setSurveyNumber(req.surveyNumber().trim());
        e.setPlotAreaSqYards(req.plotAreaSqYards().setScale(2, RoundingMode.HALF_UP));
        e.setFacing(req.facing().trim().toUpperCase());
        e.setZoningType(req.zoningType().trim());
        e.setFsiAllowed(req.fsiAllowed() != null ? req.fsiAllowed() : new BigDecimal("2.00"));
        e.setSetbackFrontM(req.setbackFrontM() != null ? req.setbackFrontM() : new BigDecimal("3.00"));
        e.setSetbackSidesM(req.setbackSidesM() != null ? req.setbackSidesM() : new BigDecimal("1.50"));
        e.setRoadWidthFt(req.roadWidthFt() != null ? req.roadWidthFt() : new BigDecimal("40.00"));
        e.setBorewellDepthFt(req.borewellDepthFt());
        e.setWaterSourceStatus(req.waterSourceStatus().trim());
        e.setPowerConnectionStatus(req.powerConnectionStatus().trim());
        e.setDrainageStatus(req.drainageStatus().trim());
        e.setFloodZoneStatus(req.floodZoneStatus().trim().toUpperCase());
        e.setSoilType(req.soilType().trim());
        e.setBearingCapacityKpa(req.bearingCapacityKpa().setScale(2, RoundingMode.HALF_UP));
        e.setVastuComplianceNotes(trimOrNull(req.vastuComplianceNotes()));
        e.setLegalTitleStatus("PENDING");
        e.setPermitAuthority(req.permitAuthority() != null && !req.permitAuthority().isBlank() ? req.permitAuthority().trim() : "HMDA / GHMC");
        e.setPermitNumber(trimOrNull(req.permitNumber()));
        e.setPermitStatus("SUBMITTED");
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        landRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "LAND_RECORD_CREATED", "PROJECT_LAND", e.getId().toString(), ip,
                Map.of("surveyNumber", e.getSurveyNumber(), "projectId", projectId));
        return toLandView(e);
    }

    @Transactional
    public LandRecordView verifyLandRecord(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, UUID recordId, VerifyLandRecordRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String legalStatus = normalizeChoice(req.legalTitleStatus(), LEGAL_TITLE_STATUSES, "legalTitleStatus");
        String permitStatus = normalizeChoice(req.permitStatus(), PERMIT_STATUSES, "permitStatus");

        ProjectLandRecordEntity e = landRepository.findByIdAndOrganizationIdAndProjectId(recordId, orgId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Land record not found"));
        e.setLegalTitleStatus(legalStatus);
        e.setPermitStatus(permitStatus);
        if (req.permitNumber() != null && !req.permitNumber().isBlank()) {
            e.setPermitNumber(req.permitNumber().trim());
        }
        e.setUpdatedAt(OffsetDateTime.now());
        landRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "LAND_RECORD_VERIFIED", "PROJECT_LAND", e.getId().toString(), ip,
                Map.of("legalTitleStatus", legalStatus, "permitStatus", permitStatus));
        return toLandView(e);
    }

    @Transactional
    public DrawingView createDrawing(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateDrawingRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String discipline = normalizeChoice(req.discipline(), DRAWING_DISCIPLINES, "discipline");
        OffsetDateTime now = OffsetDateTime.now();

        EngineeringDrawingEntity e = new EngineeringDrawingEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setDrawingNumber(req.drawingNumber().trim().toUpperCase());
        e.setDiscipline(discipline);
        e.setTitle(req.title().trim());
        e.setRevisionCode(req.revisionCode() != null && !req.revisionCode().isBlank() ? req.revisionCode().trim().toUpperCase() : "R0");
        e.setStatus("ISSUED_FOR_REVIEW");
        e.setScaleSpec(req.scaleSpec() != null && !req.scaleSpec().isBlank() ? req.scaleSpec().trim() : "1:100");
        e.setEngineerName(req.engineerName().trim());
        e.setEngineerLicenseNo(trimOrNull(req.engineerLicenseNo()));
        e.setFileReference(trimOrNull(req.fileReference()));
        e.setReviewNotes(trimOrNull(req.reviewNotes()));
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        drawingRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "ENGINEERING_DRAWING_REGISTERED", "DRAWING", e.getId().toString(), ip,
                Map.of("drawingNumber", e.getDrawingNumber(), "revisionCode", e.getRevisionCode()));
        return toDrawingView(e);
    }

    @Transactional
    public DrawingView updateDrawingStatus(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, UUID drawingId, UpdateDrawingStatusRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String nextStatus = normalizeChoice(req.status(), DRAWING_STATUSES, "status");

        EngineeringDrawingEntity e = drawingRepository.findByIdAndOrganizationIdAndProjectId(drawingId, orgId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Drawing not found"));

        if ("SUPERSEDED".equals(e.getStatus()) && !"APPROVED_FOR_CONSTRUCTION".equals(nextStatus)) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Superseded drawings cannot move back to draft/review");
        }
        e.setStatus(nextStatus);
        if (req.revisionCode() != null && !req.revisionCode().isBlank()) {
            e.setRevisionCode(req.revisionCode().trim().toUpperCase());
        }
        if (req.reviewNotes() != null) {
            e.setReviewNotes(req.reviewNotes().trim());
        }
        if ("APPROVED_FOR_CONSTRUCTION".equals(nextStatus)) {
            e.setApprovedByUserId(actorUserId);
            e.setApprovedAt(OffsetDateTime.now());
            notificationService.enqueueOutboxEvent("ENGINEERING_DRAWING", e.getId(), "DRAWING_APPROVED_GFC",
                    Map.of("projectId", projectId, "drawingNumber", e.getDrawingNumber(), "revisionCode", e.getRevisionCode()));
        }
        e.setUpdatedAt(OffsetDateTime.now());
        drawingRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "ENGINEERING_DRAWING_STATUS_UPDATED", "DRAWING", e.getId().toString(), ip,
                Map.of("status", nextStatus, "revisionCode", e.getRevisionCode()));
        return toDrawingView(e);
    }

    @Transactional
    public WbsTaskView createWbsTask(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateWbsTaskRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        if (req.plannedEndDate().isBefore(req.plannedStartDate())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Planned end date must not be before start date");
        }
        OffsetDateTime now = OffsetDateTime.now();

        ConstructionWbsTaskEntity e = new ConstructionWbsTaskEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setWbsCode(req.wbsCode().trim().toUpperCase());
        e.setStageName(req.stageName().trim());
        e.setTitle(req.title().trim());
        e.setDiscipline(req.discipline().trim().toUpperCase());
        e.setStatus("NOT_STARTED");
        e.setPlannedStartDate(req.plannedStartDate());
        e.setPlannedEndDate(req.plannedEndDate());
        e.setProgressPercent(0);
        e.setAssignedContractorName(trimOrNull(req.assignedContractorName()));
        e.setSortOrder(req.sortOrder() != null ? req.sortOrder() : 10);
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        wbsRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "WBS_TASK_CREATED", "WBS_TASK", e.getId().toString(), ip,
                Map.of("wbsCode", e.getWbsCode(), "title", e.getTitle()));
        return toWbsView(e);
    }

    @Transactional
    public WbsTaskView updateWbsProgress(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, UUID taskId, UpdateWbsProgressRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String nextStatus = normalizeChoice(req.status(), WBS_STATUSES, "status");

        ConstructionWbsTaskEntity e = wbsRepository.findByIdAndOrganizationIdAndProjectId(taskId, orgId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "WBS task not found"));
        e.setStatus(nextStatus);
        e.setProgressPercent("COMPLETED".equals(nextStatus) ? 100 : req.progressPercent());
        if (req.actualStartDate() != null) {
            e.setActualStartDate(req.actualStartDate());
        } else if (("IN_PROGRESS".equals(nextStatus) || "COMPLETED".equals(nextStatus)) && e.getActualStartDate() == null) {
            e.setActualStartDate(LocalDate.now());
        }
        if ("COMPLETED".equals(nextStatus) && e.getActualEndDate() == null) {
            e.setActualEndDate(req.actualEndDate() != null ? req.actualEndDate() : LocalDate.now());
        } else if (req.actualEndDate() != null) {
            e.setActualEndDate(req.actualEndDate());
        }
        if (req.delayReason() != null) {
            e.setDelayReason(trimOrNull(req.delayReason()));
        }
        e.setUpdatedAt(OffsetDateTime.now());
        wbsRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "WBS_PROGRESS_UPDATED", "WBS_TASK", e.getId().toString(), ip,
                Map.of("status", e.getStatus(), "progressPercent", e.getProgressPercent()));
        return toWbsView(e);
    }

    @Transactional
    public DailyLogView createDailyLog(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateDailyLogRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        if (req.wbsTaskId() != null) {
            wbsRepository.findByIdAndOrganizationIdAndProjectId(req.wbsTaskId(), orgId, projectId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Referenced WBS task not found"));
        }
        String actorName = resolveActorName(actorUserId, actorEmail);

        SiteDailyLogEntity e = new SiteDailyLogEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setWbsTaskId(req.wbsTaskId());
        e.setLogDate(req.logDate());
        e.setWeatherCondition(req.weatherCondition().trim().toUpperCase());
        e.setMaterialName(trimOrNull(req.materialName()));
        e.setConsumedQty(req.consumedQty() != null ? req.consumedQty() : BigDecimal.ZERO);
        e.setUom(trimOrNull(req.uom()));
        e.setWorkDoneSummary(req.workDoneSummary().trim());
        e.setDelayHours(req.delayHours() != null ? req.delayHours() : BigDecimal.ZERO);
        e.setDelayCause(trimOrNull(req.delayCause()));
        e.setLoggedByUserId(actorUserId);
        e.setLoggedByName(actorName);
        e.setCreatedAt(OffsetDateTime.now());
        dailyLogRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "SITE_DAILY_LOG_CREATED", "SITE_LOG", e.getId().toString(), ip,
                Map.of("logDate", e.getLogDate().toString(), "material", String.valueOf(e.getMaterialName())));
        return toDailyLogView(e);
    }

    @Transactional
    public RaBillView createRaBill(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateRaBillRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String billNo = req.billNumber().trim().toUpperCase();
        if (raBillRepository.existsByOrganizationIdAndBillNumberIgnoreCase(orgId, billNo)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "RA Bill number already exists: " + billNo);
        }
        if (req.periodTo().isBefore(req.periodFrom())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Billing period end date must be on or after start date");
        }

        BigDecimal retentionPct = req.retentionPct() != null ? req.retentionPct() : new BigDecimal("5.00");
        BigDecimal tdsPct = req.tdsPct() != null ? req.tdsPct() : new BigDecimal("2.00");
        BigDecimal gross = req.measuredQty().multiply(req.unitRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal retentionAmt = gross.multiply(retentionPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal tdsAmt = gross.multiply(tdsPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(retentionAmt).subtract(tdsAmt).setScale(2, RoundingMode.HALF_UP);

        OffsetDateTime now = OffsetDateTime.now();
        ContractorRaBillEntity e = new ContractorRaBillEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setBillNumber(billNo);
        e.setMbBookRef(req.mbBookRef().trim());
        e.setContractorName(req.contractorName().trim());
        e.setWorkPackage(req.workPackage().trim());
        e.setPeriodFrom(req.periodFrom());
        e.setPeriodTo(req.periodTo());
        e.setMeasuredQty(req.measuredQty().setScale(4, RoundingMode.HALF_UP));
        e.setUom(req.uom().trim().toUpperCase());
        e.setUnitRate(req.unitRate().setScale(2, RoundingMode.HALF_UP));
        e.setGrossAmount(gross);
        e.setRetentionPct(retentionPct);
        e.setRetentionAmount(retentionAmt);
        e.setTdsPct(tdsPct);
        e.setTdsAmount(tdsAmt);
        e.setNetPayableAmount(net);
        e.setStatus("DRAFT");
        e.setRemarks(trimOrNull(req.remarks()));
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        raBillRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "CONTRACTOR_RA_BILL_CREATED", "RA_BILL", e.getId().toString(), ip,
                Map.of("billNumber", billNo, "gross", gross, "net", net));
        return toRaBillView(e);
    }

    @Transactional
    public RaBillView transitionRaBill(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, UUID billId, TransitionRaBillRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        ProjectEntity project = requireProject(orgId, projectId);
        String nextStatus = normalizeChoice(req.status(), RA_BILL_STATUSES, "status");

        ContractorRaBillEntity e = raBillRepository.findByIdAndOrganizationIdAndProjectId(billId, orgId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "RA Bill not found"));

        if ("PAID".equals(e.getStatus()) || "REJECTED".equals(e.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Terminal RA Bill state cannot be modified: " + e.getStatus());
        }
        if ("APPROVED_FOR_PAYMENT".equals(nextStatus) && "DRAFT".equals(e.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "RA Bill must be certified by QS before approval");
        }
        if ("PAID".equals(nextStatus) && !"APPROVED_FOR_PAYMENT".equals(e.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "RA Bill must be APPROVED_FOR_PAYMENT before marking PAID");
        }

        e.setStatus(nextStatus);
        if ("CERTIFIED_BY_QS".equals(nextStatus) || "APPROVED_FOR_PAYMENT".equals(nextStatus)) {
            e.setCertifiedByName(resolveActorName(actorUserId, actorEmail));
        }
        if (req.remarks() != null && !req.remarks().isBlank()) {
            e.setRemarks(req.remarks().trim());
        }
        if ("PAID".equals(nextStatus)) {
            BigDecimal currentSpend = project.getActualSpend() != null ? project.getActualSpend() : BigDecimal.ZERO;
            project.setActualSpend(currentSpend.add(e.getNetPayableAmount()));
            project.setUpdatedAt(OffsetDateTime.now());
            projectRepository.save(project);
            notificationService.enqueueOutboxEvent("RA_BILL", e.getId(), "CONTRACTOR_RA_BILL_PAID",
                    Map.of("billNumber", e.getBillNumber(), "netPayable", e.getNetPayableAmount(), "projectId", projectId));
        }
        e.setUpdatedAt(OffsetDateTime.now());
        raBillRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "CONTRACTOR_RA_BILL_TRANSITION", "RA_BILL", e.getId().toString(), ip,
                Map.of("billNumber", e.getBillNumber(), "status", nextStatus));
        return toRaBillView(e);
    }

    @Transactional
    public WorkforceLogView createWorkforceLog(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateWorkforceLogRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String trade = normalizeChoice(req.tradeRole(), WORKFORCE_TRADES, "tradeRole");
        BigDecimal hours = req.shiftHours() != null ? req.shiftHours() : new BigDecimal("8.00");
        BigDecimal totalCost = req.dailyWageRate().multiply(BigDecimal.valueOf(req.workerCount())).setScale(2, RoundingMode.HALF_UP);

        WorkforceLogEntity e = new WorkforceLogEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setLogDate(req.logDate());
        e.setTradeRole(trade);
        e.setWorkerCount(req.workerCount());
        e.setShiftHours(hours);
        e.setDailyWageRate(req.dailyWageRate().setScale(2, RoundingMode.HALF_UP));
        e.setTotalWageCost(totalCost);
        e.setContractorName(req.contractorName().trim());
        e.setPpeComplianceOk(req.ppeComplianceOk());
        e.setCreatedAt(OffsetDateTime.now());
        workforceRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "WORKFORCE_LOG_CREATED", "WORKFORCE", e.getId().toString(), ip,
                Map.of("tradeRole", trade, "workerCount", e.getWorkerCount(), "totalWageCost", totalCost));
        return toWorkforceView(e);
    }

    @Transactional
    public SafetyRecordView createSafetyRecord(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateSafetyRecordRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String type = normalizeChoice(req.recordType(), SAFETY_TYPES, "recordType");
        String severity = normalizeChoice(req.severity(), SAFETY_SEVERITIES, "severity");
        String status = normalizeChoice(req.status(), SAFETY_STATUSES, "status");

        SiteSafetyRecordEntity e = new SiteSafetyRecordEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setRecordType(type);
        e.setTitle(req.title().trim());
        e.setSeverity(severity);
        e.setStatus(status);
        e.setChecklistScore(req.checklistScore());
        e.setEmergencyContact(trimOrNull(req.emergencyContact()));
        e.setReportedByName(resolveActorName(actorUserId, actorEmail));
        e.setRecordedAt(OffsetDateTime.now());
        safetyRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "SITE_SAFETY_RECORDED", "SAFETY", e.getId().toString(), ip,
                Map.of("recordType", type, "severity", severity));
        return toSafetyView(e);
    }

    @Transactional
    public QualityInspectionView createQualityInspection(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateQualityInspectionRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String type = normalizeChoice(req.inspectionType(), QUALITY_TYPES, "inspectionType");
        String severity = normalizeChoice(req.defectSeverity(), QUALITY_SEVERITIES, "defectSeverity");

        QualityInspectionEntity e = new QualityInspectionEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setInspectionType(type);
        e.setLocationZone(req.locationZone().trim());
        e.setTitle(req.title().trim());
        e.setStatus("OPEN");
        e.setDefectSeverity(severity);
        e.setInspectorName(req.inspectorName().trim());
        e.setNotes(trimOrNull(req.notes()));
        e.setCreatedAt(OffsetDateTime.now());
        qualityRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "QUALITY_INSPECTION_CREATED", "QUALITY", e.getId().toString(), ip,
                Map.of("inspectionType", type, "zone", e.getLocationZone()));
        return toQualityView(e);
    }

    @Transactional
    public QualityInspectionView transitionQualityInspection(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, UUID inspectionId, TransitionQualityInspectionRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String nextStatus = normalizeChoice(req.status(), QUALITY_STATUSES, "status");

        QualityInspectionEntity e = qualityRepository.findByIdAndOrganizationIdAndProjectId(inspectionId, orgId, projectId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Quality inspection not found"));
        e.setStatus(nextStatus);
        if (req.notes() != null && !req.notes().isBlank()) {
            e.setNotes(req.notes().trim());
        }
        if ("PASSED".equals(nextStatus)) {
            e.setRectifiedAt(OffsetDateTime.now());
        }
        qualityRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "QUALITY_INSPECTION_UPDATED", "QUALITY", e.getId().toString(), ip,
                Map.of("status", nextStatus));
        return toQualityView(e);
    }

    @Transactional
    public ContractView createContract(UUID actorUserId, String actorEmail, UUID orgId, UUID projectId, CreateContractRequest req, String ip) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        requireProject(orgId, projectId);
        String contractNo = req.contractNumber().trim().toUpperCase();
        if (contractRepository.existsByOrganizationIdAndContractNumberIgnoreCase(orgId, contractNo)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Contract number already exists: " + contractNo);
        }
        if (req.endDate().isBefore(req.startDate())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Contract end date must not be before start date");
        }
        String type = normalizeChoice(req.contractType(), CONTRACT_TYPES, "contractType");
        String esign = req.esignStatus() != null && !req.esignStatus().isBlank()
                ? normalizeChoice(req.esignStatus(), CONTRACT_ESIGN_STATUSES, "esignStatus")
                : "PENDING";

        ProjectContractEntity e = new ProjectContractEntity();
        e.setId(UUID.randomUUID());
        e.setOrganizationId(orgId);
        e.setProjectId(projectId);
        e.setContractNumber(contractNo);
        e.setContractType(type);
        e.setCounterpartyName(req.counterpartyName().trim());
        e.setContractValue(req.contractValue().setScale(2, RoundingMode.HALF_UP));
        e.setCreditDays(req.creditDays());
        e.setStartDate(req.startDate());
        e.setEndDate(req.endDate());
        e.setEsignStatus(esign);
        e.setStatus(req.endDate().isBefore(LocalDate.now().plusDays(30)) ? "EXPIRING_SOON" : "ACTIVE");
        e.setDocumentSummary(trimOrNull(req.documentSummary()));
        e.setCreatedAt(OffsetDateTime.now());
        contractRepository.save(e);

        auditService.record(orgId, actorUserId, actorEmail, "PROJECT_CONTRACT_CREATED", "CONTRACT", e.getId().toString(), ip,
                Map.of("contractNumber", contractNo, "contractValue", e.getContractValue()));
        return toContractView(e);
    }

    private ProjectEntity requireProject(UUID orgId, UUID projectId) {
        return projectRepository.findByIdAndOrganizationId(projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in active organization"));
    }

    private BigDecimal computeEstimatedBoqValue(UUID orgId, UUID projectId) {
        List<BoqEntity> boqs = boqRepository.findByOrganizationIdAndProjectIdOrderByVersionNumberDesc(orgId, projectId);
        if (boqs.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BoqEntity active = boqs.stream().filter(b -> "APPROVED".equals(b.getStatus())).findFirst().orElse(boqs.get(0));
        List<BoqSectionEntity> sections = boqSectionRepository.findByBoqIdOrderBySortOrderAsc(active.getId());
        if (sections.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<UUID> secIds = sections.stream().map(BoqSectionEntity::getId).toList();
        List<BoqItemEntity> items = boqItemRepository.findByBoqSectionIdIn(secIds);
        return items.stream()
                .map(it -> {
                    BigDecimal wastageFactor = BigDecimal.ONE.add(
                            (it.getWastagePercent() != null ? it.getWastagePercent() : BigDecimal.ZERO)
                                    .divide(HUNDRED, 4, RoundingMode.HALF_UP));
                    return it.getEstimatedQty().multiply(wastageFactor).multiply(it.getTargetUnitRate());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String resolveActorName(UUID userId, String fallbackEmail) {
        return userRepository.findById(userId).map(UserEntity::getFullName).orElse(fallbackEmail);
    }

    private static String normalizeChoice(String raw, Set<String> allowed, String field) {
        if (raw == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, field + " is required");
        }
        String normalized = raw.trim().toUpperCase();
        if (!allowed.contains(normalized)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid " + field + ": " + raw);
        }
        return normalized;
    }

    private static String trimOrNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private LandRecordView toLandView(ProjectLandRecordEntity e) {
        return new LandRecordView(
                e.getId(), e.getProjectId(), e.getSurveyNumber(), e.getPlotAreaSqYards(),
                e.getFacing(), e.getZoningType(), e.getFsiAllowed(), e.getSetbackFrontM(),
                e.getSetbackSidesM(), e.getRoadWidthFt(), e.getBorewellDepthFt(),
                e.getWaterSourceStatus(), e.getPowerConnectionStatus(), e.getDrainageStatus(),
                e.getFloodZoneStatus(), e.getSoilType(), e.getBearingCapacityKpa(),
                e.getVastuComplianceNotes(), e.getLegalTitleStatus(), e.getPermitAuthority(),
                e.getPermitNumber(), e.getPermitStatus(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private DrawingView toDrawingView(EngineeringDrawingEntity e) {
        return new DrawingView(
                e.getId(), e.getProjectId(), e.getDrawingNumber(), e.getDiscipline(), e.getTitle(),
                e.getRevisionCode(), e.getStatus(), e.getScaleSpec(), e.getEngineerName(),
                e.getEngineerLicenseNo(), e.getFileReference(), e.getReviewNotes(),
                e.getApprovedByUserId(), e.getApprovedAt(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private WbsTaskView toWbsView(ConstructionWbsTaskEntity e) {
        return new WbsTaskView(
                e.getId(), e.getProjectId(), e.getWbsCode(), e.getStageName(), e.getTitle(), e.getDiscipline(),
                e.getStatus(), e.getPlannedStartDate(), e.getPlannedEndDate(), e.getActualStartDate(),
                e.getActualEndDate(), e.getProgressPercent(), e.getAssignedContractorName(),
                e.getDelayReason(), e.getSortOrder()
        );
    }

    private DailyLogView toDailyLogView(SiteDailyLogEntity e) {
        return new DailyLogView(
                e.getId(), e.getProjectId(), e.getWbsTaskId(), e.getLogDate(), e.getWeatherCondition(),
                e.getMaterialName(), e.getConsumedQty(), e.getUom(), e.getWorkDoneSummary(),
                e.getDelayHours(), e.getDelayCause(), e.getLoggedByName(), e.getCreatedAt()
        );
    }

    private RaBillView toRaBillView(ContractorRaBillEntity e) {
        return new RaBillView(
                e.getId(), e.getProjectId(), e.getBillNumber(), e.getMbBookRef(), e.getContractorName(),
                e.getWorkPackage(), e.getPeriodFrom(), e.getPeriodTo(), e.getMeasuredQty(),
                e.getUom(), e.getUnitRate(), e.getGrossAmount(), e.getRetentionPct(),
                e.getRetentionAmount(), e.getTdsPct(), e.getTdsAmount(), e.getNetPayableAmount(),
                e.getStatus(), e.getCertifiedByName(), e.getRemarks(), e.getCreatedAt()
        );
    }

    private WorkforceLogView toWorkforceView(WorkforceLogEntity e) {
        return new WorkforceLogView(
                e.getId(), e.getProjectId(), e.getLogDate(), e.getTradeRole(), e.getWorkerCount(),
                e.getShiftHours(), e.getDailyWageRate(), e.getTotalWageCost(),
                e.getContractorName(), e.isPpeComplianceOk()
        );
    }

    private SafetyRecordView toSafetyView(SiteSafetyRecordEntity e) {
        return new SafetyRecordView(
                e.getId(), e.getProjectId(), e.getRecordType(), e.getTitle(), e.getSeverity(),
                e.getStatus(), e.getChecklistScore(), e.getEmergencyContact(), e.getReportedByName(),
                e.getRecordedAt()
        );
    }

    private QualityInspectionView toQualityView(QualityInspectionEntity e) {
        return new QualityInspectionView(
                e.getId(), e.getProjectId(), e.getInspectionType(), e.getLocationZone(), e.getTitle(),
                e.getStatus(), e.getDefectSeverity(), e.getInspectorName(), e.getNotes(),
                e.getRectifiedAt(), e.getCreatedAt()
        );
    }

    private ContractView toContractView(ProjectContractEntity e) {
        return new ContractView(
                e.getId(), e.getProjectId(), e.getContractNumber(), e.getContractType(), e.getCounterpartyName(),
                e.getContractValue(), e.getCreditDays(), e.getStartDate(), e.getEndDate(),
                e.getEsignStatus(), e.getStatus(), e.getDocumentSummary(), e.getCreatedAt()
        );
    }
}
