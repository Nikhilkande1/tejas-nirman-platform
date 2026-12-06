package com.tejasnirman.execution;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.execution.ExecutionDtos.*;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/projects/{projectId}/execution")
public class ExecutionController {
    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @GetMapping("/overview")
    public ApiResponse<ProjectExecutionOverview> overview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId
    ) {
        return ApiResponse.ok(executionService.getOverview(user.userId(), orgId, projectId));
    }

    @PostMapping("/land-records")
    public ResponseEntity<ApiResponse<LandRecordView>> createLandRecord(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateLandRecordRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createLandRecord(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/land-records/{recordId}/verify")
    public ApiResponse<LandRecordView> verifyLandRecord(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID recordId,
            @Valid @RequestBody VerifyLandRecordRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(executionService.verifyLandRecord(
                user.userId(), user.email(), orgId, projectId, recordId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/drawings")
    public ResponseEntity<ApiResponse<DrawingView>> createDrawing(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateDrawingRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createDrawing(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/drawings/{drawingId}/status")
    public ApiResponse<DrawingView> updateDrawingStatus(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID drawingId,
            @Valid @RequestBody UpdateDrawingStatusRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(executionService.updateDrawingStatus(
                user.userId(), user.email(), orgId, projectId, drawingId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/wbs-tasks")
    public ResponseEntity<ApiResponse<WbsTaskView>> createWbsTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateWbsTaskRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createWbsTask(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/wbs-tasks/{taskId}/progress")
    public ApiResponse<WbsTaskView> updateWbsProgress(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateWbsProgressRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(executionService.updateWbsProgress(
                user.userId(), user.email(), orgId, projectId, taskId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/daily-logs")
    public ResponseEntity<ApiResponse<DailyLogView>> createDailyLog(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateDailyLogRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createDailyLog(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/ra-bills")
    public ResponseEntity<ApiResponse<RaBillView>> createRaBill(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateRaBillRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createRaBill(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/ra-bills/{billId}/status")
    public ApiResponse<RaBillView> transitionRaBill(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID billId,
            @Valid @RequestBody TransitionRaBillRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(executionService.transitionRaBill(
                user.userId(), user.email(), orgId, projectId, billId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/workforce-logs")
    public ResponseEntity<ApiResponse<WorkforceLogView>> createWorkforceLog(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateWorkforceLogRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createWorkforceLog(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/safety-records")
    public ResponseEntity<ApiResponse<SafetyRecordView>> createSafetyRecord(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateSafetyRecordRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createSafetyRecord(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/quality-inspections")
    public ResponseEntity<ApiResponse<QualityInspectionView>> createQualityInspection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateQualityInspectionRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createQualityInspection(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }

    @PostMapping("/quality-inspections/{inspectionId}/status")
    public ApiResponse<QualityInspectionView> transitionQualityInspection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID inspectionId,
            @Valid @RequestBody TransitionQualityInspectionRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(executionService.transitionQualityInspection(
                user.userId(), user.email(), orgId, projectId, inspectionId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/contracts")
    public ResponseEntity<ApiResponse<ContractView>> createContract(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateContractRequest req,
            HttpServletRequest httpReq
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                executionService.createContract(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr())));
    }
}
