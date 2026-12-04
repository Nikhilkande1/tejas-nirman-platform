package com.tejasnirman.design;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DesignService {
    private final DesignProjectRepository projectRepository;
    private final DesignFloorRepository floorRepository;
    private final DesignLayerRepository layerRepository;
    private final DesignComponentRepository componentRepository;
    private final DesignRoomRepository roomRepository;
    private final DesignVersionRepository versionRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public DesignService(
            DesignProjectRepository projectRepository,
            DesignFloorRepository floorRepository,
            DesignLayerRepository layerRepository,
            DesignComponentRepository componentRepository,
            DesignRoomRepository roomRepository,
            DesignVersionRepository versionRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.projectRepository = projectRepository;
        this.floorRepository = floorRepository;
        this.layerRepository = layerRepository;
        this.componentRepository = componentRepository;
        this.roomRepository = roomRepository;
        this.versionRepository = versionRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<DesignDtos.DesignSummaryView> listDesigns(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:read");
        return projectRepository.findByOrganizationIdOrderByUpdatedAtDesc(orgId).stream()
                .map(d -> new DesignDtos.DesignSummaryView(
                        d.getId(), d.getOrganizationId(), d.getProjectId(), d.getTitle(),
                        d.getPlotWidthMm(), d.getPlotDepthMm(), d.getCurrentVersionNumber(),
                        d.getVersion(), d.getUpdatedAt()
                ))
                .toList();
    }

    @Transactional
    public DesignDtos.DesignDetailView createDesign(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            DesignDtos.CreateDesignRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:manage");
        DesignGeometryValidator.validateOrThrow(req.initialModel());

        OffsetDateTime now = OffsetDateTime.now();
        DesignProjectEntity design = new DesignProjectEntity();
        design.setId(UUID.randomUUID());
        design.setOrganizationId(orgId);
        design.setProjectId(req.projectId());
        design.setOwnerUserId(actorUserId);
        design.setTitle(req.title().trim());
        design.setPlotWidthMm(req.plotWidthMm());
        design.setPlotDepthMm(req.plotDepthMm());
        design.setGridSpacingMm(req.initialModel().gridSpacingMm());
        design.setSnapEnabled(req.initialModel().snapEnabled());
        design.setGridVisible(req.initialModel().gridVisible());
        design.setSchemaVersion(1);
        design.setCurrentVersionNumber(1);
        design.setStatus("ACTIVE");
        design.setCreatedAt(now);
        design.setUpdatedAt(now);
        projectRepository.save(design);

        replaceNormalizedState(design.getId(), req.initialModel());
        createVersionEntity(design, "Initial Baseline", req.initialModel(), actorUserId, 1, now);

        auditService.record(
                orgId, actorUserId, actorEmail, "DESIGN_CREATED", "DESIGN_PROJECT", design.getId().toString(),
                ipAddress, Map.of("title", design.getTitle(), "components", req.initialModel().components().size())
        );

        return loadDetail(design);
    }

    @Transactional(readOnly = true)
    public DesignDtos.DesignDetailView getDesign(UUID actorUserId, UUID orgId, UUID designId) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:read");
        DesignProjectEntity design = projectRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));
        return loadDetail(design);
    }

    @Transactional
    public DesignDtos.DesignDetailView saveDesign(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID designId,
            DesignDtos.SaveDesignPayload payload,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:manage");
        DesignGeometryValidator.validateOrThrow(payload);

        DesignProjectEntity design = projectRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));
        if (payload.version() != null && design.getVersion() != payload.version()) {
            throw new DomainException(
                    ErrorCode.CONFLICT_OPTIMISTIC_LOCK,
                    "Design was modified elsewhere. Reload latest version."
            );
        }

        List<DesignComponentEntity> existingComps = componentRepository.findByDesignProjectId(design.getId());
        recordMaterialAndMappingChanges(orgId, actorUserId, actorEmail, design, existingComps, payload.components(), ipAddress);

        design.setTitle(payload.title().trim());
        design.setPlotWidthMm(payload.plotWidthMm());
        design.setPlotDepthMm(payload.plotDepthMm());
        design.setGridSpacingMm(payload.gridSpacingMm());
        design.setSnapEnabled(payload.snapEnabled());
        design.setGridVisible(payload.gridVisible());
        design.setUpdatedAt(OffsetDateTime.now());
        projectRepository.saveAndFlush(design);

        replaceNormalizedState(design.getId(), payload);

        auditService.record(
                orgId, actorUserId, actorEmail, "DESIGN_SAVED", "DESIGN_PROJECT", design.getId().toString(),
                ipAddress, Map.of("components", payload.components().size(), "floors", payload.floors().size())
        );
        return loadDetail(design);
    }

    @Transactional
    public DesignDtos.DesignVersionSummary createVersionSnapshot(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID designId,
            DesignDtos.CreateVersionRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:manage");
        DesignProjectEntity design = projectRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));

        DesignDtos.DesignDetailView current = loadDetail(design);
        DesignDtos.SaveDesignPayload snapshotPayload = new DesignDtos.SaveDesignPayload(
                current.title(),
                current.schemaVersion(),
                current.plotWidthMm(),
                current.plotDepthMm(),
                current.gridSpacingMm(),
                current.snapEnabled(),
                current.gridVisible(),
                current.floors(),
                current.layers(),
                current.components(),
                current.rooms(),
                current.version()
        );

        int nextVersionNum = versionRepository.findTopByDesignProjectIdOrderByVersionNumberDesc(designId)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        OffsetDateTime now = OffsetDateTime.now();
        DesignVersionEntity saved = createVersionEntity(
                design, req.label().trim(), snapshotPayload, actorUserId, nextVersionNum, now);

        design.setCurrentVersionNumber(nextVersionNum);
        design.setUpdatedAt(now);
        projectRepository.save(design);

        auditService.record(
                orgId, actorUserId, actorEmail, "DESIGN_VERSION_CREATED", "DESIGN_VERSION", saved.getId().toString(),
                ipAddress, Map.of("designId", designId.toString(), "versionNumber", nextVersionNum, "label", saved.getLabel())
        );
        return new DesignDtos.DesignVersionSummary(
                saved.getId(), saved.getVersionNumber(), saved.getLabel(), saved.getCreatedByUserId(), saved.getCreatedAt());
    }

    @Transactional
    public DesignDtos.DesignDetailView restoreVersion(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID designId,
            UUID versionId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "design:manage");
        DesignProjectEntity design = projectRepository.findByIdAndOrganizationId(designId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design not found"));
        DesignVersionEntity version = versionRepository.findByIdAndDesignProjectId(versionId, designId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Design version not found"));

        DesignDtos.SaveDesignPayload restored;
        try {
            restored = objectMapper.readValue(version.getSnapshotJson(), DesignDtos.SaveDesignPayload.class);
        } catch (JsonProcessingException ex) {
            throw new DomainException(ErrorCode.INTERNAL_ERROR, "Unable to parse saved design snapshot");
        }
        DesignGeometryValidator.validateOrThrow(restored);

        design.setTitle(restored.title());
        design.setPlotWidthMm(restored.plotWidthMm());
        design.setPlotDepthMm(restored.plotDepthMm());
        design.setGridSpacingMm(restored.gridSpacingMm());
        design.setSnapEnabled(restored.snapEnabled());
        design.setGridVisible(restored.gridVisible());
        design.setCurrentVersionNumber(version.getVersionNumber());
        design.setUpdatedAt(OffsetDateTime.now());
        projectRepository.saveAndFlush(design);

        replaceNormalizedState(design.getId(), restored);

        auditService.record(
                orgId, actorUserId, actorEmail, "DESIGN_VERSION_RESTORED", "DESIGN_PROJECT", design.getId().toString(),
                ipAddress, Map.of("restoredVersion", version.getVersionNumber(), "label", version.getLabel())
        );

        return loadDetail(design);
    }

    private void replaceNormalizedState(UUID designId, DesignDtos.SaveDesignPayload model) {
        floorRepository.deleteByDesignProjectId(designId);
        layerRepository.deleteByDesignProjectId(designId);
        componentRepository.deleteByDesignProjectId(designId);
        roomRepository.deleteByDesignProjectId(designId);
        floorRepository.flush();

        for (DesignDtos.FloorDto f : model.floors()) {
            DesignFloorEntity fe = new DesignFloorEntity();
            fe.setId(UUID.randomUUID());
            fe.setDesignProjectId(designId);
            fe.setClientKey(f.id());
            fe.setName(f.name());
            fe.setLevelIndex(f.levelIndex());
            fe.setElevationMm(f.elevationMm());
            fe.setFloorToFloorHeightMm(f.floorToFloorHeightMm());
            fe.setSlabThicknessMm(f.slabThicknessMm());
            floorRepository.save(fe);
        }

        for (DesignDtos.LayerDto l : model.layers()) {
            DesignLayerEntity le = new DesignLayerEntity();
            le.setId(UUID.randomUUID());
            le.setDesignProjectId(designId);
            le.setLayerKey(l.layerKey());
            le.setName(l.name());
            le.setParentLayerKey(l.parentLayerKey());
            le.setSortOrder(l.sortOrder());
            le.setVisible(l.visible());
            le.setLocked(l.locked());
            layerRepository.save(le);
        }

        for (DesignDtos.ComponentDto c : model.components()) {
            DesignComponentEntity ce = new DesignComponentEntity();
            ce.setId(UUID.randomUUID());
            ce.setDesignProjectId(designId);
            ce.setClientKey(c.id());
            ce.setFloorClientKey(c.floorId());
            ce.setLayerKey(c.layerKey());
            ce.setComponentType(c.componentType());
            ce.setName(c.name());
            ce.setPosXMm(c.positionMm().x());
            ce.setPosYMm(c.positionMm().y());
            ce.setPosZMm(c.positionMm().z());
            ce.setRotXDeg(c.rotationDeg().x() != null ? c.rotationDeg().x() : BigDecimal.ZERO);
            ce.setRotYDeg(c.rotationDeg().y() != null ? c.rotationDeg().y() : BigDecimal.ZERO);
            ce.setRotZDeg(c.rotationDeg().z() != null ? c.rotationDeg().z() : BigDecimal.ZERO);
            ce.setWidthMm(c.dimensionsMm().width());
            ce.setHeightMm(c.dimensionsMm().height());
            ce.setDepthMm(c.dimensionsMm().depth());
            ce.setMaterialId(c.materialId());
            ce.setVisible(c.visible());
            ce.setLocked(c.locked());
            ce.setSchemaVersion(c.schemaVersion());
            ce.setConstraintsJson(writeJson(c.constraints()));
            ce.setQuantityMetadataJson(writeJson(c.quantityMetadata()));
            componentRepository.save(ce);
        }

        for (DesignDtos.RoomDto r : model.rooms()) {
            DesignRoomEntity re = new DesignRoomEntity();
            re.setId(UUID.randomUUID());
            re.setDesignProjectId(designId);
            re.setClientKey(r.id());
            re.setFloorClientKey(r.floorId());
            re.setName(r.name());
            re.setRoomType(r.roomType());
            re.setXMm(r.xMm());
            re.setZMm(r.zMm());
            re.setWidthMm(r.widthMm());
            re.setDepthMm(r.depthMm());
            re.setAreaSqMm((long) r.widthMm() * r.depthMm());
            re.setFloorMaterialId(r.floorMaterialId());
            re.setWallFinishMaterialId(r.wallFinishMaterialId());
            roomRepository.save(re);
        }
    }

    private void recordMaterialAndMappingChanges(
            UUID orgId,
            UUID actorUserId,
            String actorEmail,
            DesignProjectEntity design,
            List<DesignComponentEntity> existingComps,
            List<DesignDtos.ComponentDto> incomingComps,
            String ipAddress
    ) {
        Map<String, DesignComponentEntity> byKey = new java.util.HashMap<>();
        for (DesignComponentEntity c : existingComps) {
            byKey.put(c.getClientKey(), c);
        }
        List<String> materialChanged = new java.util.ArrayList<>();
        List<String> mappingChanged = new java.util.ArrayList<>();

        for (DesignDtos.ComponentDto next : incomingComps) {
            DesignComponentEntity prev = byKey.get(next.id());
            if (prev == null) continue;
            if (!java.util.Objects.equals(prev.getMaterialId(), next.materialId())) {
                materialChanged.add(next.id());
            }
            DesignDtos.QuantityMetadataDto prevMeta = readJson(prev.getQuantityMetadataJson(), DesignDtos.QuantityMetadataDto.class);
            DesignDtos.QuantityMetadataDto nextMeta = next.quantityMetadata();
            String prevProd = prevMeta != null ? prevMeta.mappedCatalogProductId() : null;
            String nextProd = nextMeta != null ? nextMeta.mappedCatalogProductId() : null;
            String prevBoq = prevMeta != null ? prevMeta.mappedBoqItemId() : null;
            String nextBoq = nextMeta != null ? nextMeta.mappedBoqItemId() : null;
            if (!java.util.Objects.equals(prevProd, nextProd) || !java.util.Objects.equals(prevBoq, nextBoq)) {
                mappingChanged.add(next.id());
            }
        }

        if (!materialChanged.isEmpty()) {
            auditService.record(
                    orgId, actorUserId, actorEmail, "DESIGN_COMPONENT_MATERIAL_CHANGED",
                    "DESIGN_PROJECT", design.getId().toString(), ipAddress,
                    Map.of("designVersionNumber", design.getCurrentVersionNumber(), "componentIds", materialChanged)
            );
        }
        if (!mappingChanged.isEmpty()) {
            auditService.record(
                    orgId, actorUserId, actorEmail, "DESIGN_COMPONENT_MAPPING_CHANGED",
                    "DESIGN_PROJECT", design.getId().toString(), ipAddress,
                    Map.of("designVersionNumber", design.getCurrentVersionNumber(), "componentIds", mappingChanged)
            );
        }
    }

    private DesignVersionEntity createVersionEntity(
            DesignProjectEntity design,
            String label,
            DesignDtos.SaveDesignPayload payload,
            UUID userId,
            int versionNum,
            OffsetDateTime now
    ) {
        DesignVersionEntity v = new DesignVersionEntity();
        v.setId(UUID.randomUUID());
        v.setDesignProjectId(design.getId());
        v.setOrganizationId(design.getOrganizationId());
        v.setVersionNumber(versionNum);
        v.setLabel(label);
        v.setSnapshotJson(writeJson(payload));
        v.setCreatedByUserId(userId);
        v.setCreatedAt(now);
        return versionRepository.save(v);
    }

    private DesignDtos.DesignDetailView loadDetail(DesignProjectEntity design) {
        List<DesignDtos.FloorDto> floors = floorRepository
                .findByDesignProjectIdOrderByLevelIndexAsc(design.getId())
                .stream()
                .map(f -> new DesignDtos.FloorDto(
                        f.getClientKey(), f.getName(), f.getLevelIndex(),
                        f.getElevationMm(), f.getFloorToFloorHeightMm(), f.getSlabThicknessMm()
                ))
                .toList();

        List<DesignDtos.LayerDto> layers = layerRepository
                .findByDesignProjectIdOrderBySortOrderAsc(design.getId())
                .stream()
                .map(l -> new DesignDtos.LayerDto(
                        "layer-" + l.getLayerKey(), l.getLayerKey(), l.getName(),
                        l.getParentLayerKey(), l.getSortOrder(), l.isVisible(), l.isLocked()
                ))
                .toList();

        List<DesignDtos.ComponentDto> components = componentRepository
                .findByDesignProjectId(design.getId())
                .stream()
                .map(c -> new DesignDtos.ComponentDto(
                        c.getClientKey(),
                        c.getName(),
                        c.getComponentType(),
                        c.getLayerKey(),
                        c.getFloorClientKey(),
                        new DesignDtos.Vec3MmDto(c.getPosXMm(), c.getPosYMm(), c.getPosZMm()),
                        new DesignDtos.Vec3DegDto(c.getRotXDeg(), c.getRotYDeg(), c.getRotZDeg()),
                        new DesignDtos.DimensionsMmDto(c.getWidthMm(), c.getHeightMm(), c.getDepthMm()),
                        c.getMaterialId(),
                        c.isVisible(),
                        c.isLocked(),
                        c.getSchemaVersion(),
                        readJson(c.getConstraintsJson(), DesignDtos.ConstraintsDto.class),
                        readJson(c.getQuantityMetadataJson(), DesignDtos.QuantityMetadataDto.class)
                ))
                .toList();

        List<DesignDtos.RoomDto> rooms = roomRepository
                .findByDesignProjectId(design.getId())
                .stream()
                .map(r -> new DesignDtos.RoomDto(
                        r.getClientKey(), r.getFloorClientKey(), r.getName(), r.getRoomType(),
                        r.getXMm(), r.getZMm(), r.getWidthMm(), r.getDepthMm(), r.getAreaSqMm(),
                        r.getFloorMaterialId(), r.getWallFinishMaterialId()
                ))
                .toList();

        List<DesignDtos.DesignVersionSummary> versions = versionRepository
                .findByDesignProjectIdOrderByVersionNumberDesc(design.getId())
                .stream()
                .map(v -> new DesignDtos.DesignVersionSummary(
                        v.getId(), v.getVersionNumber(), v.getLabel(), v.getCreatedByUserId(), v.getCreatedAt()
                ))
                .toList();

        return new DesignDtos.DesignDetailView(
                design.getId(),
                design.getOrganizationId(),
                design.getProjectId(),
                design.getTitle(),
                design.getSchemaVersion(),
                design.getPlotWidthMm(),
                design.getPlotDepthMm(),
                design.getGridSpacingMm(),
                design.isSnapEnabled(),
                design.isGridVisible(),
                design.getCurrentVersionNumber(),
                design.getVersion(),
                design.getCreatedAt(),
                design.getUpdatedAt(),
                floors,
                layers,
                components,
                rooms,
                versions
        );
    }

    private String writeJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            throw new DomainException(ErrorCode.INTERNAL_ERROR, "Failed to serialize design payload");
        }
    }

    private <T> T readJson(String raw, Class<T> type) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return objectMapper.readValue(raw, type);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }
}
