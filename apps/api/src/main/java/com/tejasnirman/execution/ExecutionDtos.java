package com.tejasnirman.execution;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ExecutionDtos {
    private ExecutionDtos() {}

    public record CostVarianceSummary(
            UUID projectId,
            String projectCode,
            String projectName,
            BigDecimal totalBudget,
            BigDecimal estimatedBoqValue,
            BigDecimal committedPoValue,
            BigDecimal approvedRaBillsNet,
            BigDecimal totalWagesIncurred,
            BigDecimal actualSpend,
            BigDecimal budgetVariance,
            int overallWbsProgressPercent,
            int openQualitySnagsCount,
            int openSafetyCount,
            int approvedDrawingsCount
    ) {}

    public record LandRecordView(
            UUID id, UUID projectId, String surveyNumber, BigDecimal plotAreaSqYards,
            String facing, String zoningType, BigDecimal fsiAllowed, BigDecimal setbackFrontM,
            BigDecimal setbackSidesM, BigDecimal roadWidthFt, Integer borewellDepthFt,
            String waterSourceStatus, String powerConnectionStatus, String drainageStatus,
            String floodZoneStatus, String soilType, BigDecimal bearingCapacityKpa,
            String vastuComplianceNotes, String legalTitleStatus, String permitAuthority,
            String permitNumber, String permitStatus, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}

    public record CreateLandRecordRequest(
            @NotBlank @Size(max = 120) String surveyNumber,
            @NotNull @DecimalMin("1.0") BigDecimal plotAreaSqYards,
            @NotBlank @Size(max = 32) String facing,
            @NotBlank @Size(max = 64) String zoningType,
            @DecimalMin("0.5") BigDecimal fsiAllowed,
            @DecimalMin("0.0") BigDecimal setbackFrontM,
            @DecimalMin("0.0") BigDecimal setbackSidesM,
            @DecimalMin("6.0") BigDecimal roadWidthFt,
            Integer borewellDepthFt,
            @NotBlank @Size(max = 80) String waterSourceStatus,
            @NotBlank @Size(max = 80) String powerConnectionStatus,
            @NotBlank @Size(max = 80) String drainageStatus,
            @NotBlank @Size(max = 64) String floodZoneStatus,
            @NotBlank @Size(max = 120) String soilType,
            @NotNull @DecimalMin("10.0") BigDecimal bearingCapacityKpa,
            String vastuComplianceNotes,
            @Size(max = 80) String permitAuthority,
            @Size(max = 120) String permitNumber
    ) {}

    public record VerifyLandRecordRequest(
            @NotBlank String legalTitleStatus,
            @NotBlank String permitStatus,
            String permitNumber
    ) {}

    public record DrawingView(
            UUID id, UUID projectId, String drawingNumber, String discipline, String title,
            String revisionCode, String status, String scaleSpec, String engineerName,
            String engineerLicenseNo, String fileReference, String reviewNotes,
            UUID approvedByUserId, OffsetDateTime approvedAt, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}

    public record CreateDrawingRequest(
            @NotBlank @Size(max = 80) String drawingNumber,
            @NotBlank String discipline,
            @NotBlank @Size(max = 200) String title,
            @Size(max = 16) String revisionCode,
            @Size(max = 32) String scaleSpec,
            @NotBlank @Size(max = 160) String engineerName,
            @Size(max = 80) String engineerLicenseNo,
            @Size(max = 500) String fileReference,
            String reviewNotes
    ) {}

    public record UpdateDrawingStatusRequest(
            @NotBlank String status,
            String revisionCode,
            String reviewNotes
    ) {}

    public record WbsTaskView(
            UUID id, UUID projectId, String wbsCode, String stageName, String title, String discipline,
            String status, LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate, int progressPercent,
            String assignedContractorName, String delayReason, int sortOrder
    ) {}

    public record CreateWbsTaskRequest(
            @NotBlank @Size(max = 40) String wbsCode,
            @NotBlank @Size(max = 80) String stageName,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 64) String discipline,
            @NotNull LocalDate plannedStartDate,
            @NotNull LocalDate plannedEndDate,
            @Size(max = 160) String assignedContractorName,
            Integer sortOrder
    ) {}

    public record UpdateWbsProgressRequest(
            @NotBlank String status,
            @Min(0) @Max(100) int progressPercent,
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            String delayReason
    ) {}

    public record DailyLogView(
            UUID id, UUID projectId, UUID wbsTaskId, LocalDate logDate, String weatherCondition,
            String materialName, BigDecimal consumedQty, String uom, String workDoneSummary,
            BigDecimal delayHours, String delayCause, String loggedByName, OffsetDateTime createdAt
    ) {}

    public record CreateDailyLogRequest(
            UUID wbsTaskId,
            @NotNull LocalDate logDate,
            @NotBlank @Size(max = 64) String weatherCondition,
            @Size(max = 160) String materialName,
            @DecimalMin("0.0") BigDecimal consumedQty,
            @Size(max = 32) String uom,
            @NotBlank String workDoneSummary,
            @DecimalMin("0.0") BigDecimal delayHours,
            String delayCause
    ) {}

    public record RaBillView(
            UUID id, UUID projectId, String billNumber, String mbBookRef, String contractorName,
            String workPackage, LocalDate periodFrom, LocalDate periodTo, BigDecimal measuredQty,
            String uom, BigDecimal unitRate, BigDecimal grossAmount, BigDecimal retentionPct,
            BigDecimal retentionAmount, BigDecimal tdsPct, BigDecimal tdsAmount, BigDecimal netPayableAmount,
            String status, String certifiedByName, String remarks, OffsetDateTime createdAt
    ) {}

    public record CreateRaBillRequest(
            @NotBlank @Size(max = 64) String billNumber,
            @NotBlank @Size(max = 64) String mbBookRef,
            @NotBlank @Size(max = 180) String contractorName,
            @NotBlank @Size(max = 180) String workPackage,
            @NotNull LocalDate periodFrom,
            @NotNull LocalDate periodTo,
            @NotNull @DecimalMin("0.0001") BigDecimal measuredQty,
            @NotBlank @Size(max = 32) String uom,
            @NotNull @DecimalMin("0.01") BigDecimal unitRate,
            @DecimalMin("0.0") @DecimalMax("25.0") BigDecimal retentionPct,
            @DecimalMin("0.0") @DecimalMax("20.0") BigDecimal tdsPct,
            String remarks
    ) {}

    public record TransitionRaBillRequest(
            @NotBlank String status,
            String remarks
    ) {}

    public record WorkforceLogView(
            UUID id, UUID projectId, LocalDate logDate, String tradeRole, int workerCount,
            BigDecimal shiftHours, BigDecimal dailyWageRate, BigDecimal totalWageCost,
            String contractorName, boolean ppeComplianceOk
    ) {}

    public record CreateWorkforceLogRequest(
            @NotNull LocalDate logDate,
            @NotBlank String tradeRole,
            @Min(1) @Max(2000) int workerCount,
            @DecimalMin("1.0") @DecimalMax("24.0") BigDecimal shiftHours,
            @NotNull @DecimalMin("1.0") BigDecimal dailyWageRate,
            @NotBlank @Size(max = 160) String contractorName,
            boolean ppeComplianceOk
    ) {}

    public record SafetyRecordView(
            UUID id, UUID projectId, String recordType, String title, String severity,
            String status, int checklistScore, String emergencyContact, String reportedByName,
            OffsetDateTime recordedAt
    ) {}

    public record CreateSafetyRecordRequest(
            @NotBlank String recordType,
            @NotBlank @Size(max = 200) String title,
            @NotBlank String severity,
            @NotBlank String status,
            @Min(0) @Max(100) int checklistScore,
            @Size(max = 160) String emergencyContact
    ) {}

    public record QualityInspectionView(
            UUID id, UUID projectId, String inspectionType, String locationZone, String title,
            String status, String defectSeverity, String inspectorName, String notes,
            OffsetDateTime rectifiedAt, OffsetDateTime createdAt
    ) {}

    public record CreateQualityInspectionRequest(
            @NotBlank String inspectionType,
            @NotBlank @Size(max = 120) String locationZone,
            @NotBlank @Size(max = 200) String title,
            @NotBlank String defectSeverity,
            @NotBlank @Size(max = 160) String inspectorName,
            String notes
    ) {}

    public record TransitionQualityInspectionRequest(
            @NotBlank String status,
            String notes
    ) {}

    public record ContractView(
            UUID id, UUID projectId, String contractNumber, String contractType, String counterpartyName,
            BigDecimal contractValue, int creditDays, LocalDate startDate, LocalDate endDate,
            String esignStatus, String status, String documentSummary, OffsetDateTime createdAt
    ) {}

    public record CreateContractRequest(
            @NotBlank @Size(max = 64) String contractNumber,
            @NotBlank String contractType,
            @NotBlank @Size(max = 180) String counterpartyName,
            @NotNull @DecimalMin("1.0") BigDecimal contractValue,
            @Min(0) @Max(365) int creditDays,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            String esignStatus,
            String documentSummary
    ) {}

    public record ProjectExecutionOverview(
            CostVarianceSummary summary,
            List<LandRecordView> landRecords,
            List<DrawingView> drawings,
            List<WbsTaskView> wbsTasks,
            List<DailyLogView> dailyLogs,
            List<RaBillView> raBills,
            List<WorkforceLogView> workforceLogs,
            List<SafetyRecordView> safetyRecords,
            List<QualityInspectionView> qualityInspections,
            List<ContractView> contracts
    ) {}
}
