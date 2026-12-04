"use client";

import { create } from "zustand";
import type {
  DesignDetailView,
  DesignVersionSummary,
  SaveDesignPayload
} from "@tejas-nirman/contracts";
import {
  COMPONENT_LIBRARY,
  calculateRoomAreaSqMm,
  createHistory,
  createStarterDesignModel,
  pushHistoryState,
  redoHistory,
  snapToGrid,
  undoHistory,
  validateDesignModel,
  type ComponentTemplate,
  type DesignComponent,
  type DesignFloor,
  type DesignModel,
  type DesignRoom,
  type DisplayUnit,
  type HistoryStack,
  type LayerKey,
  type ValidationIssue,
  type Vec3Mm
} from "@tejas-nirman/design-engine";

export type StudioViewMode = "3D" | "2D";
export type StudioTransformMode = "translate" | "rotate" | "scale";
export type StudioCameraProjection = "perspective" | "orthographic";
export type StudioCameraPreset = "iso" | "front" | "back" | "left" | "right" | "top";

export interface StudioDesignMeta {
  id: string;
  organizationId: string;
  projectId: string | null;
  currentVersionNumber: number;
  version: number;
  updatedAt: string;
  versions: DesignVersionSummary[];
}

interface StudioState {
  meta: StudioDesignMeta | null;
  history: HistoryStack<DesignModel>;
  validationIssues: ValidationIssue[];
  dirty: boolean;
  isSaving: boolean;
  lastSavedAt: string | null;
  lastError: string | null;
  lastNotice: string | null;

  activeFloorId: string;
  selectedComponentId: string | null;
  selectedLayerKey: LayerKey | null;
  selectedRoomId: string | null;

  displayUnit: DisplayUnit;
  viewMode: StudioViewMode;
  transformMode: StudioTransformMode;
  cameraProjection: StudioCameraProjection;
  cameraPreset: StudioCameraPreset;
  cameraPresetNonce: number;

  sectionEnabled: boolean;
  sectionHeightMm: number;
  explodedEnabled: boolean;
  explodedOffsetMm: number;
  measureMode: boolean;
  measurePointsMm: Vec3Mm[];
  lowPerfMode: boolean;

  hydrateFromBackend: (detail: DesignDetailView) => void;
  markSaving: (saving: boolean) => void;
  markSavedFromBackend: (detail: DesignDetailView) => void;
  setLastError: (error: string | null) => void;
  setLastNotice: (notice: string | null) => void;
  setDisplayUnit: (unit: DisplayUnit) => void;
  setViewMode: (mode: StudioViewMode) => void;
  setTransformMode: (mode: StudioTransformMode) => void;
  setCameraProjection: (proj: StudioCameraProjection) => void;
  triggerCameraPreset: (preset: StudioCameraPreset) => void;

  setActiveFloorId: (floorId: string) => void;
  selectComponent: (id: string | null) => void;
  selectLayer: (key: LayerKey | null) => void;
  selectRoom: (id: string | null) => void;

  toggleGridVisible: () => void;
  toggleSnapEnabled: () => void;
  setGridSpacingMm: (spacingMm: number) => void;
  updateTitle: (title: string) => void;
  updatePlotDimensions: (plotWidthMm: number, plotDepthMm: number) => void;

  setSectionEnabled: (enabled: boolean) => void;
  setSectionHeightMm: (heightMm: number) => void;
  setExplodedEnabled: (enabled: boolean) => void;
  setExplodedOffsetMm: (offsetMm: number) => void;
  toggleMeasureMode: () => void;
  addMeasurePointMm: (pt: Vec3Mm) => void;
  clearMeasurePoints: () => void;
  toggleLowPerfMode: () => void;

  toggleLayerVisibility: (layerKey: LayerKey) => void;
  toggleLayerLock: (layerKey: LayerKey) => void;
  renameLayer: (layerKey: LayerKey, name: string) => void;

  toggleComponentVisibility: (componentId: string) => void;
  toggleComponentLock: (componentId: string) => void;
  updateComponent: (
    componentId: string,
    patch: Partial<DesignComponent>,
    options?: { applySnap?: boolean }
  ) => boolean;
  duplicateComponent: (componentId: string) => string | null;
  deleteComponent: (componentId: string) => boolean;
  addComponentFromTemplate: (template: ComponentTemplate) => string | null;

  addFloor: (name?: string) => string;
  updateFloor: (floorId: string, patch: Partial<DesignFloor>) => void;

  addRoom: (roomInput?: Partial<DesignRoom>) => string;
  updateRoom: (roomId: string, patch: Partial<DesignRoom>) => void;
  deleteRoom: (roomId: string) => void;

  undo: () => void;
  redo: () => void;

  toSavePayload: () => SaveDesignPayload;
}

function toDesignModel(detail: DesignDetailView): DesignModel {
  return {
    id: detail.id,
    title: detail.title,
    schemaVersion: detail.schemaVersion,
    plotWidthMm: detail.plotWidthMm,
    plotDepthMm: detail.plotDepthMm,
    gridSpacingMm: detail.gridSpacingMm,
    snapEnabled: detail.snapEnabled,
    gridVisible: detail.gridVisible,
    floors: detail.floors.map((f) => ({ ...f })),
    layers: detail.layers.map((l) => ({
      ...l,
      layerKey: l.layerKey as LayerKey,
      parentLayerKey: (l.parentLayerKey as LayerKey | null) ?? null
    })),
    components: detail.components.map((c) => ({
      ...c,
      componentType: c.componentType as DesignComponent["componentType"],
      layerKey: c.layerKey as LayerKey,
      positionMm: { ...c.positionMm },
      rotationDeg: { ...c.rotationDeg },
      dimensionsMm: { ...c.dimensionsMm },
      constraints: {
        hostWallId: c.constraints?.hostWallId ?? undefined,
        offsetAlongWallMm: c.constraints?.offsetAlongWallMm ?? undefined,
        sillHeightMm: c.constraints?.sillHeightMm ?? undefined,
        snapToGridMm: c.constraints?.snapToGridMm ?? undefined,
        attachedToFloorElevation: c.constraints?.attachedToFloorElevation ?? undefined
      },
      quantityMetadata: {
        wastagePercent: c.quantityMetadata?.wastagePercent ?? 5,
        mappedCatalogCategorySlug: c.quantityMetadata?.mappedCatalogCategorySlug ?? null,
        mappedCatalogProductId: c.quantityMetadata?.mappedCatalogProductId ?? null,
        mappedCatalogProductName: c.quantityMetadata?.mappedCatalogProductName ?? null,
        mappedBoqItemId: c.quantityMetadata?.mappedBoqItemId ?? null,
        mappedBoqItemCode: c.quantityMetadata?.mappedBoqItemCode ?? null,
        unitOverride: c.quantityMetadata?.unitOverride ?? null
      }
    })),
    rooms: detail.rooms.map((r) => ({ ...r }))
  };
}

function isTargetLocked(model: DesignModel, component: DesignComponent): boolean {
  if (component.locked) return true;
  const layer = model.layers.find((l) => l.layerKey === component.layerKey);
  return Boolean(layer?.locked);
}

const initialModel = createStarterDesignModel("draft-local", "Untitled Residence", 12000, 18000);

export const useStudioStore = create<StudioState>((set, get) => {
  const commitModel = (nextModel: DesignModel, extra?: Partial<StudioState>) => {
    set((state) => ({
      ...extra,
      history: pushHistoryState(state.history, nextModel),
      validationIssues: validateDesignModel(nextModel),
      dirty: true,
      lastError: null
    }));
  };

  return {
    meta: null,
    history: createHistory(initialModel),
    validationIssues: validateDesignModel(initialModel),
    dirty: false,
    isSaving: false,
    lastSavedAt: null,
    lastError: null,
    lastNotice: null,

    activeFloorId: initialModel.floors[0]?.id ?? "floor-ground",
    selectedComponentId: initialModel.components[0]?.id ?? null,
    selectedLayerKey: null,
    selectedRoomId: null,

    displayUnit: "mm",
    viewMode: "3D",
    transformMode: "translate",
    cameraProjection: "perspective",
    cameraPreset: "iso",
    cameraPresetNonce: 0,

    sectionEnabled: false,
    sectionHeightMm: 2600,
    explodedEnabled: false,
    explodedOffsetMm: 1800,
    measureMode: false,
    measurePointsMm: [],
    lowPerfMode: false,

    hydrateFromBackend: (detail) => {
      const model = toDesignModel(detail);
      set({
        meta: {
          id: detail.id,
          organizationId: detail.organizationId,
          projectId: detail.projectId,
          currentVersionNumber: detail.currentVersionNumber,
          version: detail.version,
          updatedAt: detail.updatedAt,
          versions: detail.versions ?? []
        },
        history: createHistory(model),
        validationIssues: validateDesignModel(model),
        dirty: false,
        isSaving: false,
        lastSavedAt: detail.updatedAt,
        lastError: null,
        lastNotice: null,
        activeFloorId: model.floors[0]?.id ?? "",
        selectedComponentId: model.components[0]?.id ?? null,
        selectedLayerKey: null,
        selectedRoomId: null
      });
    },

    markSaving: (saving) => set({ isSaving: saving }),

    markSavedFromBackend: (detail) => {
      set((state) => ({
        meta: state.meta
          ? {
              ...state.meta,
              currentVersionNumber: detail.currentVersionNumber,
              version: detail.version,
              updatedAt: detail.updatedAt,
              versions: detail.versions ?? state.meta.versions
            }
          : {
              id: detail.id,
              organizationId: detail.organizationId,
              projectId: detail.projectId,
              currentVersionNumber: detail.currentVersionNumber,
              version: detail.version,
              updatedAt: detail.updatedAt,
              versions: detail.versions ?? []
            },
        dirty: false,
        isSaving: false,
        lastSavedAt: detail.updatedAt,
        lastError: null
      }));
    },

    setLastError: (error) => set({ lastError: error, isSaving: false }),
    setLastNotice: (notice) => set({ lastNotice: notice }),
    setDisplayUnit: (displayUnit) => set({ displayUnit }),
    setViewMode: (viewMode) => set({ viewMode }),
    setTransformMode: (transformMode) => set({ transformMode }),
    setCameraProjection: (cameraProjection) => set({ cameraProjection }),
    triggerCameraPreset: (cameraPreset) =>
      set((state) => ({ cameraPreset, cameraPresetNonce: state.cameraPresetNonce + 1 })),

    setActiveFloorId: (activeFloorId) => set({ activeFloorId }),
    selectComponent: (selectedComponentId) =>
      set({ selectedComponentId, selectedRoomId: selectedComponentId ? null : get().selectedRoomId }),
    selectLayer: (selectedLayerKey) => set({ selectedLayerKey }),
    selectRoom: (selectedRoomId) =>
      set({ selectedRoomId, selectedComponentId: selectedRoomId ? null : get().selectedComponentId }),

    toggleGridVisible: () => {
      const m = get().history.present;
      commitModel({ ...m, gridVisible: !m.gridVisible });
    },

    toggleSnapEnabled: () => {
      const m = get().history.present;
      commitModel({ ...m, snapEnabled: !m.snapEnabled });
    },

    setGridSpacingMm: (spacingMm) => {
      const m = get().history.present;
      const clamped = Math.max(50, Math.min(5000, Math.round(spacingMm)));
      commitModel({ ...m, gridSpacingMm: clamped });
    },

    updateTitle: (title) => {
      const m = get().history.present;
      commitModel({ ...m, title });
    },

    updatePlotDimensions: (plotWidthMm, plotDepthMm) => {
      const m = get().history.present;
      commitModel({ ...m, plotWidthMm: Math.round(plotWidthMm), plotDepthMm: Math.round(plotDepthMm) });
    },

    setSectionEnabled: (sectionEnabled) => set({ sectionEnabled }),
    setSectionHeightMm: (sectionHeightMm) => set({ sectionHeightMm }),
    setExplodedEnabled: (explodedEnabled) => set({ explodedEnabled }),
    setExplodedOffsetMm: (explodedOffsetMm) => set({ explodedOffsetMm }),

    toggleMeasureMode: () =>
      set((state) => ({
        measureMode: !state.measureMode,
        measurePointsMm: []
      })),

    addMeasurePointMm: (pt) =>
      set((state) => {
        if (!state.measureMode) return state;
        const next = state.measurePointsMm.length >= 2 ? [pt] : [...state.measurePointsMm, pt];
        return { measurePointsMm: next };
      }),

    clearMeasurePoints: () => set({ measurePointsMm: [] }),
    toggleLowPerfMode: () => set((state) => ({ lowPerfMode: !state.lowPerfMode })),

    toggleLayerVisibility: (layerKey) => {
      const m = get().history.present;
      commitModel({
        ...m,
        layers: m.layers.map((l) => (l.layerKey === layerKey ? { ...l, visible: !l.visible } : l))
      });
    },

    toggleLayerLock: (layerKey) => {
      const m = get().history.present;
      commitModel({
        ...m,
        layers: m.layers.map((l) => (l.layerKey === layerKey ? { ...l, locked: !l.locked } : l))
      });
    },

    renameLayer: (layerKey, name) => {
      const trimmed = name.trim();
      if (!trimmed) return;
      const m = get().history.present;
      commitModel({
        ...m,
        layers: m.layers.map((l) => (l.layerKey === layerKey ? { ...l, name: trimmed } : l))
      });
    },

    toggleComponentVisibility: (componentId) => {
      const m = get().history.present;
      commitModel({
        ...m,
        components: m.components.map((c) => (c.id === componentId ? { ...c, visible: !c.visible } : c))
      });
    },

    toggleComponentLock: (componentId) => {
      const m = get().history.present;
      commitModel({
        ...m,
        components: m.components.map((c) => (c.id === componentId ? { ...c, locked: !c.locked } : c))
      });
    },

    updateComponent: (componentId, patch, options) => {
      const m = get().history.present;
      const existing = m.components.find((c) => c.id === componentId);
      if (!existing) return false;

      if (isTargetLocked(m, existing)) {
        set({ lastNotice: `"${existing.name}" or its layer is locked. Unlock it before editing.` });
        return false;
      }

      const applySnap = options?.applySnap ?? false;
      const nextPosition = patch.positionMm
        ? {
            x: applySnap ? snapToGrid(patch.positionMm.x, m.gridSpacingMm, m.snapEnabled) : Math.round(patch.positionMm.x),
            y: Math.round(patch.positionMm.y),
            z: applySnap ? snapToGrid(patch.positionMm.z, m.gridSpacingMm, m.snapEnabled) : Math.round(patch.positionMm.z)
          }
        : existing.positionMm;

      const updated: DesignComponent = {
        ...existing,
        ...patch,
        positionMm: nextPosition,
        rotationDeg: patch.rotationDeg ? { ...patch.rotationDeg } : existing.rotationDeg,
        dimensionsMm: patch.dimensionsMm ? { ...patch.dimensionsMm } : existing.dimensionsMm,
        constraints: patch.constraints ? { ...existing.constraints, ...patch.constraints } : existing.constraints,
        quantityMetadata: patch.quantityMetadata
          ? { ...existing.quantityMetadata, ...patch.quantityMetadata }
          : existing.quantityMetadata
      };

      commitModel(
        {
          ...m,
          components: m.components.map((c) => (c.id === componentId ? updated : c))
        },
        { lastNotice: null }
      );
      return true;
    },

    duplicateComponent: (componentId) => {
      const m = get().history.present;
      const source = m.components.find((c) => c.id === componentId);
      if (!source) return null;

      const newId = `comp-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 6)}`;
      const offsetStep = Math.max(m.gridSpacingMm, 500);
      const clone: DesignComponent = {
        ...source,
        id: newId,
        name: `${source.name} (Copy)`,
        locked: false,
        positionMm: {
          x: snapToGrid(source.positionMm.x + offsetStep, m.gridSpacingMm, m.snapEnabled),
          y: source.positionMm.y,
          z: snapToGrid(source.positionMm.z + offsetStep, m.gridSpacingMm, m.snapEnabled)
        },
        rotationDeg: { ...source.rotationDeg },
        dimensionsMm: { ...source.dimensionsMm },
        constraints:
          source.componentType === "DOOR" || source.componentType === "WINDOW"
            ? {
                ...source.constraints,
                offsetAlongWallMm: (source.constraints.offsetAlongWallMm ?? 0) + 1400
              }
            : { ...source.constraints },
        quantityMetadata: { ...source.quantityMetadata }
      };

      commitModel(
        {
          ...m,
          components: [...m.components, clone]
        },
        { selectedComponentId: newId, lastNotice: null }
      );
      return newId;
    },

    deleteComponent: (componentId) => {
      const m = get().history.present;
      const target = m.components.find((c) => c.id === componentId);
      if (!target) return false;
      if (isTargetLocked(m, target)) {
        set({ lastNotice: `"${target.name}" or its layer is locked. Unlock it before deleting.` });
        return false;
      }

      // Remove hosted doors/windows if a host wall is deleted to keep the model consistent
      const remaining = m.components.filter(
        (c) => c.id !== componentId && c.constraints.hostWallId !== componentId
      );
      commitModel(
        {
          ...m,
          components: remaining
        },
        {
          selectedComponentId: remaining[0]?.id ?? null,
          lastNotice:
            remaining.length < m.components.length - 1
              ? "Deleted wall along with its hosted doors/windows."
              : null
        }
      );
      return true;
    },

    addComponentFromTemplate: (template) => {
      const m = get().history.present;
      const floorId = get().activeFloorId || m.floors[0]?.id;
      if (!floorId) return null;

      const targetLayer = m.layers.find((l) => l.layerKey === template.layerKey);
      if (targetLayer?.locked) {
        set({ lastNotice: `Layer "${targetLayer.name}" is locked. Unlock it to add components.` });
        return null;
      }

      const id = `comp-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 6)}`;
      let constraints: DesignComponent["constraints"] = { attachedToFloorElevation: true };
      let positionMm: Vec3Mm = {
        x: 0,
        y: template.type === "SLAB" ? 0 : 200,
        z: 0
      };

      if (template.type === "DOOR" || template.type === "WINDOW") {
        const selectedComp = m.components.find((c) => c.id === get().selectedComponentId);
        const preferredWall =
          selectedComp &&
          (selectedComp.componentType === "WALL" || selectedComp.componentType === "PARTITION_WALL") &&
          selectedComp.floorId === floorId
            ? selectedComp
            : m.components.find(
                (c) =>
                  c.floorId === floorId &&
                  (c.componentType === "WALL" || c.componentType === "PARTITION_WALL") &&
                  c.dimensionsMm.width >= template.dimensionsMm.width
              );

        if (!preferredWall) {
          set({ lastNotice: "Place a wall on the active floor first before adding a door or window." });
          return null;
        }
        const existingOpeningsOnWall = m.components.filter(
          (c) => c.constraints.hostWallId === preferredWall.id
        );
        const suggestedOffset = Math.min(
          Math.max(0, preferredWall.dimensionsMm.width - template.dimensionsMm.width),
          400 + existingOpeningsOnWall.length * 1600
        );
        constraints = {
          hostWallId: preferredWall.id,
          offsetAlongWallMm: suggestedOffset,
          sillHeightMm: template.type === "WINDOW" ? 900 : 0
        };
        positionMm = { ...preferredWall.positionMm };
      } else {
        const countOnFloor = m.components.filter((c) => c.floorId === floorId).length;
        const offset = snapToGrid((countOnFloor % 4) * 500, m.gridSpacingMm, m.snapEnabled);
        positionMm = {
          x: template.type === "SLAB" ? 0 : offset,
          y: template.type === "SLAB" ? 0 : 150,
          z: template.type === "SLAB" ? 0 : offset
        };
      }

      const nextComponent: DesignComponent = {
        id,
        name: template.label,
        componentType: template.type,
        layerKey: template.layerKey,
        floorId,
        positionMm,
        rotationDeg: { x: 0, y: 0, z: 0 },
        dimensionsMm: { ...template.dimensionsMm },
        materialId: template.materialId,
        visible: true,
        locked: false,
        schemaVersion: 1,
        constraints,
        quantityMetadata: { wastagePercent: template.wastagePercent }
      };

      commitModel(
        {
          ...m,
          components: [...m.components, nextComponent]
        },
        { selectedComponentId: id, lastNotice: null }
      );
      return id;
    },

    addFloor: (name) => {
      const m = get().history.present;
      const sorted = [...m.floors].sort((a, b) => a.levelIndex - b.levelIndex);
      const topFloor = sorted[sorted.length - 1];
      const nextIndex = topFloor ? topFloor.levelIndex + 1 : 0;
      const nextElev = topFloor ? topFloor.elevationMm + topFloor.floorToFloorHeightMm : 0;
      const floorId = `floor-${nextIndex}-${Date.now().toString(36)}`;
      const floorName = name?.trim() || (nextIndex === 0 ? "Ground Floor" : `Level ${nextIndex}`);
      const nextFloor: DesignFloor = {
        id: floorId,
        name: floorName,
        levelIndex: nextIndex,
        elevationMm: nextElev,
        floorToFloorHeightMm: 3200,
        slabThicknessMm: 150
      };

      // Also add an indicative floor slab for the newly stacked floor so it appears immediately in 3D/2D
      const slabTemplate = COMPONENT_LIBRARY.find((t) => t.type === "SLAB");
      const baseSlab = m.components.find((c) => c.componentType === "SLAB");
      const nextSlab: DesignComponent = {
        id: `slab-${floorId}`,
        name: `${floorName} Slab`,
        componentType: "SLAB",
        layerKey: "slabs",
        floorId,
        positionMm: { x: 0, y: 0, z: 0 },
        rotationDeg: { x: 0, y: 0, z: 0 },
        dimensionsMm: baseSlab
          ? { ...baseSlab.dimensionsMm, height: nextFloor.slabThicknessMm }
          : { ...(slabTemplate?.dimensionsMm ?? { width: 8000, height: 150, depth: 10000 }) },
        materialId: "mat_concrete_m25",
        visible: true,
        locked: false,
        schemaVersion: 1,
        constraints: { attachedToFloorElevation: true },
        quantityMetadata: { wastagePercent: 3 }
      };

      commitModel(
        {
          ...m,
          floors: [...m.floors, nextFloor],
          components: [...m.components, nextSlab]
        },
        { activeFloorId: floorId, selectedComponentId: nextSlab.id, lastNotice: null }
      );
      return floorId;
    },

    updateFloor: (floorId, patch) => {
      const m = get().history.present;
      commitModel({
        ...m,
        floors: m.floors.map((f) => (f.id === floorId ? { ...f, ...patch } : f))
      });
    },

    addRoom: (roomInput) => {
      const m = get().history.present;
      const floorId = roomInput?.floorId || get().activeFloorId || m.floors[0]?.id || "floor-ground";
      const id = `room-${Date.now().toString(36)}`;
      const widthMm = Math.round(roomInput?.widthMm ?? 3600);
      const depthMm = Math.round(roomInput?.depthMm ?? 4000);
      const nextRoom: DesignRoom = {
        id,
        floorId,
        name: roomInput?.name?.trim() || `Room ${m.rooms.length + 1}`,
        roomType: roomInput?.roomType || "BEDROOM",
        xMm: Math.round(roomInput?.xMm ?? 0),
        zMm: Math.round(roomInput?.zMm ?? 0),
        widthMm,
        depthMm,
        areaSqMm: calculateRoomAreaSqMm(widthMm, depthMm),
        floorMaterialId: roomInput?.floorMaterialId || "mat_vitrified_tile",
        wallFinishMaterialId: roomInput?.wallFinishMaterialId || "mat_exterior_stucco"
      };
      commitModel(
        {
          ...m,
          rooms: [...m.rooms, nextRoom]
        },
        { selectedRoomId: id, selectedComponentId: null }
      );
      return id;
    },

    updateRoom: (roomId, patch) => {
      const m = get().history.present;
      commitModel({
        ...m,
        rooms: m.rooms.map((r) => {
          if (r.id !== roomId) return r;
          const widthMm = patch.widthMm !== undefined ? Math.round(patch.widthMm) : r.widthMm;
          const depthMm = patch.depthMm !== undefined ? Math.round(patch.depthMm) : r.depthMm;
          return {
            ...r,
            ...patch,
            widthMm,
            depthMm,
            areaSqMm: calculateRoomAreaSqMm(widthMm, depthMm)
          };
        })
      });
    },

    deleteRoom: (roomId) => {
      const m = get().history.present;
      commitModel(
        {
          ...m,
          rooms: m.rooms.filter((r) => r.id !== roomId)
        },
        { selectedRoomId: null }
      );
    },

    undo: () => {
      set((state) => {
        const nextHistory = undoHistory(state.history);
        if (nextHistory === state.history) return state;
        return {
          history: nextHistory,
          validationIssues: validateDesignModel(nextHistory.present),
          dirty: true,
          lastNotice: null
        };
      });
    },

    redo: () => {
      set((state) => {
        const nextHistory = redoHistory(state.history);
        if (nextHistory === state.history) return state;
        return {
          history: nextHistory,
          validationIssues: validateDesignModel(nextHistory.present),
          dirty: true,
          lastNotice: null
        };
      });
    },

    toSavePayload: () => {
      const m = get().history.present;
      const meta = get().meta;
      return {
        title: m.title,
        schemaVersion: m.schemaVersion,
        plotWidthMm: m.plotWidthMm,
        plotDepthMm: m.plotDepthMm,
        gridSpacingMm: m.gridSpacingMm,
        snapEnabled: m.snapEnabled,
        gridVisible: m.gridVisible,
        floors: m.floors,
        layers: m.layers,
        components: m.components,
        rooms: m.rooms,
        version: meta?.version ?? null
      };
    }
  };
});
