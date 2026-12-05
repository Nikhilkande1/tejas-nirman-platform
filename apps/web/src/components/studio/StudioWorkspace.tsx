"use client";

import React, { useCallback, useEffect, useMemo, useState } from "react";
import dynamic from "next/dynamic";
import type {
  BoqView,
  DesignBoqSyncLogView,
  DesignBoqTakeoffLineRequest,
  DesignDetailView,
  ProductView,
  ProjectView,
  RfqView,
  SupplierSummary
} from "@tejas-nirman/contracts";
import { apiRequest, ApiClientError } from "@/lib/api-client";
import { useStudioStore } from "@/lib/studio-store";
import { StudioToolbar } from "./StudioToolbar";
import { LayerTreePanel } from "./LayerTreePanel";
import { FloorPlan2DView } from "./FloorPlan2DView";
import { InspectorPanel } from "./InspectorPanel";
import { BottomStudioPanel } from "./BottomStudioPanel";

const StudioViewport3D = dynamic(
  () => import("./StudioViewport3D").then((m) => m.StudioViewport3D),
  {
    ssr: false,
    loading: () => (
      <div className="flex h-full w-full items-center justify-center bg-[#F3F7FD] text-xs text-[#64748B]">
        Initializing parametric 3D viewport...
      </div>
    )
  }
);

interface StudioWorkspaceProps {
  orgId: string;
  designId: string;
  canEdit: boolean;
}

export function StudioWorkspace({ orgId, designId, canEdit }: StudioWorkspaceProps) {
  const viewMode = useStudioStore((s) => s.viewMode);
  const dirty = useStudioStore((s) => s.dirty);
  const isSaving = useStudioStore((s) => s.isSaving);
  const lastError = useStudioStore((s) => s.lastError);
  const validationIssues = useStudioStore((s) => s.validationIssues);
  const meta = useStudioStore((s) => s.meta);
  const history = useStudioStore((s) => s.history);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);

  const hydrateFromBackend = useStudioStore((s) => s.hydrateFromBackend);
  const markSaving = useStudioStore((s) => s.markSaving);
  const markSavedFromBackend = useStudioStore((s) => s.markSavedFromBackend);
  const setLastError = useStudioStore((s) => s.setLastError);
  const toSavePayload = useStudioStore((s) => s.toSavePayload);
  const undo = useStudioStore((s) => s.undo);
  const redo = useStudioStore((s) => s.redo);
  const deleteComponent = useStudioStore((s) => s.deleteComponent);

  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [versionBusy, setVersionBusy] = useState(false);

  const [projects, setProjects] = useState<ProjectView[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState("");
  const [catalogProducts, setCatalogProducts] = useState<ProductView[]>([]);
  const [approvedSuppliers, setApprovedSuppliers] = useState<SupplierSummary[]>([]);
  const [projectBoqs, setProjectBoqs] = useState<BoqView[]>([]);
  const [syncHistory, setSyncHistory] = useState<DesignBoqSyncLogView[]>([]);
  const [syncBusy, setSyncBusy] = useState(false);

  const loadProcurementContext = useCallback(
    async (linkedProjectId?: string | null) => {
      try {
        const [projRes, prodRes, supRes, histRes] = await Promise.all([
          apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`),
          apiRequest<ProductView[]>("/catalog/products"),
          apiRequest<SupplierSummary[]>("/suppliers/approved"),
          apiRequest<DesignBoqSyncLogView[]>(`/orgs/${orgId}/designs/${designId}/boq-sync-history`)
        ]);
        setProjects(projRes.data);
        setCatalogProducts(prodRes.data);
        setApprovedSuppliers(supRes.data);
        setSyncHistory(histRes.data);

        const activeProjId = linkedProjectId || projRes.data[0]?.id || "";
        setSelectedProjectId((prev) => prev || activeProjId);
        if (activeProjId) {
          const boqRes = await apiRequest<BoqView[]>(`/orgs/${orgId}/boqs?projectId=${activeProjId}`);
          setProjectBoqs(boqRes.data);
        }
      } catch {
        // Supplementary procurement metadata failures shouldn't block 3D geometry editing
      }
    },
    [orgId, designId]
  );

  const loadDesign = useCallback(async () => {
    setLoading(true);
    setLoadError(null);
    try {
      const res = await apiRequest<DesignDetailView>(`/orgs/${orgId}/designs/${designId}`);
      hydrateFromBackend(res.data);
      await loadProcurementContext(res.data.projectId);
    } catch (err) {
      setLoadError(err instanceof ApiClientError ? err.message : "Failed to load design studio model.");
    } finally {
      setLoading(false);
    }
  }, [orgId, designId, hydrateFromBackend, loadProcurementContext]);

  useEffect(() => {
    void loadDesign();
  }, [loadDesign]);

  useEffect(() => {
    if (!selectedProjectId) return;
    void apiRequest<BoqView[]>(`/orgs/${orgId}/boqs?projectId=${selectedProjectId}`)
      .then((res) => setProjectBoqs(res.data))
      .catch(() => setProjectBoqs([]));
  }, [orgId, selectedProjectId]);

  const handleSaveNow = useCallback(async () => {
    if (!canEdit || isSaving) return;
    if (validationIssues.length > 0) {
      setLastError(`Fix ${validationIssues.length} geometry validation issue(s) before saving.`);
      return;
    }
    markSaving(true);
    try {
      const payload = toSavePayload();
      const res = await apiRequest<DesignDetailView>(`/orgs/${orgId}/designs/${designId}`, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      markSavedFromBackend(res.data);
    } catch (err) {
      setLastError(err instanceof ApiClientError ? err.message : "Failed to save design.");
    }
  }, [canEdit, isSaving, validationIssues.length, setLastError, markSaving, toSavePayload, orgId, designId, markSavedFromBackend]);

  // Debounced autosave (3 seconds after edits stop)
  useEffect(() => {
    if (!dirty || !canEdit || isSaving || validationIssues.length > 0 || !meta) return;
    const timer = setTimeout(() => {
      void handleSaveNow();
    }, 3000);
    return () => clearTimeout(timer);
  }, [dirty, canEdit, isSaving, validationIssues.length, meta, history.present, handleSaveNow]);

  // Keyboard shortcuts for Undo / Redo / Save / Delete
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT") return;

      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") {
        e.preventDefault();
        if (e.shiftKey) redo();
        else undo();
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "y") {
        e.preventDefault();
        redo();
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "s") {
        e.preventDefault();
        void handleSaveNow();
      } else if (e.key === "Delete" && selectedComponentId && canEdit) {
        deleteComponent(selectedComponentId);
      }
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [undo, redo, handleSaveNow, selectedComponentId, canEdit, deleteComponent]);

  const handleCreateVersion = async (label: string) => {
    if (!canEdit) return;
    setVersionBusy(true);
    setLastError(null);
    try {
      if (dirty) {
        await handleSaveNow();
      }
      await apiRequest(`/orgs/${orgId}/designs/${designId}/versions`, {
        method: "POST",
        body: JSON.stringify({ label })
      });
      const updated = await apiRequest<DesignDetailView>(`/orgs/${orgId}/designs/${designId}`);
      hydrateFromBackend(updated.data);
    } catch (err) {
      setLastError(err instanceof ApiClientError ? err.message : "Failed to save version snapshot.");
    } finally {
      setVersionBusy(false);
    }
  };

  const handleRestoreVersion = async (versionId: string) => {
    if (!canEdit) return;
    setVersionBusy(true);
    setLastError(null);
    try {
      const res = await apiRequest<DesignDetailView>(
        `/orgs/${orgId}/designs/${designId}/versions/${versionId}/restore`,
        { method: "POST" }
      );
      hydrateFromBackend(res.data);
    } catch (err) {
      setLastError(err instanceof ApiClientError ? err.message : "Failed to restore snapshot.");
    } finally {
      setVersionBusy(false);
    }
  };

  const handleSyncToBoq = async (params: {
    projectId: string;
    triggerReason: "INITIAL_TAKEOFF" | "RECALCULATION" | "MATERIAL_CHANGE" | "MAPPING_CHANGE";
    createNewBoqVersion: boolean;
    lines: DesignBoqTakeoffLineRequest[];
  }) => {
    if (!canEdit) return;
    setSyncBusy(true);
    setLastError(null);
    try {
      if (dirty) {
        await handleSaveNow();
      }
      await apiRequest<BoqView>(`/orgs/${orgId}/designs/${designId}/boq-sync`, {
        method: "POST",
        body: JSON.stringify(params)
      });
      const [boqRes, histRes] = await Promise.all([
        apiRequest<BoqView[]>(`/orgs/${orgId}/boqs?projectId=${params.projectId}`),
        apiRequest<DesignBoqSyncLogView[]>(`/orgs/${orgId}/designs/${designId}/boq-sync-history`)
      ]);
      setProjectBoqs(boqRes.data);
      setSyncHistory(histRes.data);
    } catch (err) {
      setLastError(err instanceof ApiClientError ? err.message : "Failed to sync 3D takeoff to BOQ.");
    } finally {
      setSyncBusy(false);
    }
  };

  const handleCreateRfqFromLines = async (params: {
    boqId: string;
    projectId: string;
    title: string;
    boqItemIds: string[];
    supplierProfileIds: string[];
  }) => {
    setLastError(null);
    try {
      const deadline = new Date(Date.now() + 7 * 86400_000).toISOString();
      const res = await apiRequest<RfqView>(`/orgs/${orgId}/rfqs`, {
        method: "POST",
        body: JSON.stringify({
          projectId: params.projectId,
          boqId: params.boqId,
          title: params.title,
          submissionDeadline: deadline,
          boqItemIds: params.boqItemIds,
          supplierProfileIds: params.supplierProfileIds
        })
      });
      return res.data;
    } catch (err) {
      setLastError(err instanceof ApiClientError ? err.message : "Failed to create RFQ from selected BOQ lines.");
      return undefined;
    }
  };

  const latestSyncedBoq = useMemo(() => {
    return projectBoqs.find((b) => b.sourceDesignId === designId) ?? projectBoqs[0] ?? null;
  }, [projectBoqs, designId]);

  const projectBoqItems = useMemo(
    () => latestSyncedBoq?.sections.flatMap((s) => s.items) ?? [],
    [latestSyncedBoq]
  );

  if (loading) {
    return (
      <div className="flex h-screen flex-col items-center justify-center bg-[#EEF2FA] p-6">
        <div className="rounded-2xl tn-glass px-6 py-4 text-sm font-medium text-[#5D7CE6]">
          Loading Tejas Nirman Parametric Design Studio...
        </div>
      </div>
    );
  }

  if (loadError) {
    return (
      <div className="flex h-screen flex-col items-center justify-center bg-[#EEF2FA] p-6">
        <div className="max-w-md space-y-3 rounded-2xl tn-glass border-red-200 p-5 text-center">
          <p className="text-sm font-semibold text-red-700">{loadError}</p>
          <button
            type="button"
            onClick={() => void loadDesign()}
            className="rounded-xl bg-[#5D7CE6] px-4 py-2 text-xs font-medium text-white"
          >
            Retry
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="flex h-screen flex-col overflow-hidden bg-gradient-to-br from-[#F4F7FE] via-[#EDF2E7] to-[#EEF2FA] text-[#1E2433]">
      <StudioToolbar onSaveNow={() => void handleSaveNow()} canEdit={canEdit} />

      {lastError && (
        <div
          role="alert"
          className="flex items-center justify-between border-b border-red-200 bg-red-50 px-4 py-1.5 text-xs text-red-800"
        >
          <span>{lastError}</span>
          <button type="button" onClick={() => setLastError(null)} className="underline">
            Dismiss
          </button>
        </div>
      )}

      {/* Main 3-Column Studio Area */}
      <div className="flex min-h-0 flex-1 overflow-hidden">
        <LayerTreePanel />
        <main className="relative min-w-0 flex-1 overflow-hidden">
          {viewMode === "3D" ? (
            <StudioViewport3D canEdit={canEdit} />
          ) : (
            <FloorPlan2DView canEdit={canEdit} />
          )}
        </main>
        <InspectorPanel
          canEdit={canEdit}
          catalogProducts={catalogProducts}
          projectBoqItems={projectBoqItems}
        />
      </div>

      <BottomStudioPanel
        canEdit={canEdit}
        onCreateVersion={handleCreateVersion}
        onRestoreVersion={handleRestoreVersion}
        versionBusy={versionBusy}
        projects={projects}
        selectedProjectId={selectedProjectId}
        onSelectProjectId={setSelectedProjectId}
        syncedBoq={latestSyncedBoq}
        syncHistory={syncHistory}
        approvedSuppliers={approvedSuppliers}
        onSyncToBoq={handleSyncToBoq}
        onCreateRfqFromLines={handleCreateRfqFromLines}
        syncBusy={syncBusy}
      />
    </div>
  );
}
