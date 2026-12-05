"use client";

import React from "react";
import Link from "next/link";
import {
  ArrowLeft,
  Box,
  Camera,
  Copy,
  Download,
  FileSpreadsheet,
  Grid,
  Layers,
  Magnet,
  Maximize2,
  Move,
  Redo2,
  RotateCw,
  Ruler,
  Save,
  Scissors,
  Square,
  Trash2,
  Undo2,
  Zap
} from "lucide-react";
import {
  computeIndicativeBoq,
  formatLength,
  measureDistanceMm,
  type DisplayUnit
} from "@tejas-nirman/design-engine";
import {
  useStudioStore,
  type StudioCameraPreset,
  type StudioTransformMode
} from "@/lib/studio-store";

interface StudioToolbarProps {
  onSaveNow: () => void;
  canEdit: boolean;
}

const UNITS: DisplayUnit[] = ["mm", "cm", "m", "ft"];
const PRESETS: Array<{ key: StudioCameraPreset; label: string }> = [
  { key: "iso", label: "Iso" },
  { key: "top", label: "Top" },
  { key: "front", label: "Front" },
  { key: "left", label: "Side" }
];

export function StudioToolbar({ onSaveNow, canEdit }: StudioToolbarProps) {
  const history = useStudioStore((s) => s.history);
  const dirty = useStudioStore((s) => s.dirty);
  const isSaving = useStudioStore((s) => s.isSaving);
  const lastSavedAt = useStudioStore((s) => s.lastSavedAt);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);
  const displayUnit = useStudioStore((s) => s.displayUnit);
  const viewMode = useStudioStore((s) => s.viewMode);
  const transformMode = useStudioStore((s) => s.transformMode);
  const cameraProjection = useStudioStore((s) => s.cameraProjection);
  const sectionEnabled = useStudioStore((s) => s.sectionEnabled);
  const sectionHeightMm = useStudioStore((s) => s.sectionHeightMm);
  const explodedEnabled = useStudioStore((s) => s.explodedEnabled);
  const explodedOffsetMm = useStudioStore((s) => s.explodedOffsetMm);
  const measureMode = useStudioStore((s) => s.measureMode);
  const measurePointsMm = useStudioStore((s) => s.measurePointsMm);
  const lowPerfMode = useStudioStore((s) => s.lowPerfMode);

  const undo = useStudioStore((s) => s.undo);
  const redo = useStudioStore((s) => s.redo);
  const duplicateComponent = useStudioStore((s) => s.duplicateComponent);
  const deleteComponent = useStudioStore((s) => s.deleteComponent);
  const setDisplayUnit = useStudioStore((s) => s.setDisplayUnit);
  const setViewMode = useStudioStore((s) => s.setViewMode);
  const setTransformMode = useStudioStore((s) => s.setTransformMode);
  const setCameraProjection = useStudioStore((s) => s.setCameraProjection);
  const triggerCameraPreset = useStudioStore((s) => s.triggerCameraPreset);
  const toggleGridVisible = useStudioStore((s) => s.toggleGridVisible);
  const toggleSnapEnabled = useStudioStore((s) => s.toggleSnapEnabled);
  const setGridSpacingMm = useStudioStore((s) => s.setGridSpacingMm);
  const updateTitle = useStudioStore((s) => s.updateTitle);
  const setSectionEnabled = useStudioStore((s) => s.setSectionEnabled);
  const setSectionHeightMm = useStudioStore((s) => s.setSectionHeightMm);
  const setExplodedEnabled = useStudioStore((s) => s.setExplodedEnabled);
  const setExplodedOffsetMm = useStudioStore((s) => s.setExplodedOffsetMm);
  const toggleMeasureMode = useStudioStore((s) => s.toggleMeasureMode);
  const clearMeasurePoints = useStudioStore((s) => s.clearMeasurePoints);
  const toggleLowPerfMode = useStudioStore((s) => s.toggleLowPerfMode);

  const model = history.present;
  const canUndo = history.past.length > 0;
  const canRedo = history.future.length > 0;

  const measuredMm =
    measurePointsMm.length === 2
      ? measureDistanceMm(measurePointsMm[0]!, measurePointsMm[1]!)
      : null;

  const handleExportJson = () => {
    const blob = new Blob([JSON.stringify(model, null, 2)], { type: "application/json" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${model.title.toLowerCase().replace(/[^a-z0-9]+/g, "-") || "design"}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleExportBoqCsv = () => {
    const boq = computeIndicativeBoq(model);
    const header = "Key,Category,Description,UOM,Net Qty,Wastage %,Gross Qty,Est Unit Rate INR,Est Cost INR\n";
    const rows = boq.lines
      .map(
        (l) =>
          `"${l.key}","${l.category}","${l.description}","${l.uom}",${l.netQuantity},${l.wastagePercent},${l.grossQuantity},${l.estimatedUnitRateInr},${l.estimatedCostInr}`
      )
      .join("\n");
    const disclaimerRow = `\n"DISCLAIMER","","","","","","","${boq.disclaimer}",${boq.totalEstimatedCostInr}`;
    const blob = new Blob([header + rows + disclaimerRow], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${model.title.toLowerCase().replace(/[^a-z0-9]+/g, "-") || "design"}-indicative-boq.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <header className="border-b border-white/75 tn-glass px-3 py-2">
      <div className="flex flex-wrap items-center justify-between gap-2">
        {/* Left: Navigation, Title & Save Status */}
        <div className="flex items-center gap-2">
          <Link
            href="/studio"
            className="inline-flex h-8 items-center gap-1.5 rounded-xl border border-white/80 bg-white/65 px-2.5 text-xs font-medium text-[#3F5928] hover:bg-white/95"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Designs
          </Link>
          <input
            type="text"
            aria-label="Design Title"
            value={model.title}
            disabled={!canEdit}
            onChange={(e) => updateTitle(e.target.value)}
            className="h-8 w-52 rounded-xl border border-white/80 bg-white/65 px-2.5 text-xs font-semibold text-[#21281D] focus:border-[#3F5928] focus:bg-white focus:outline-none disabled:opacity-60"
          />
          <button
            type="button"
            onClick={onSaveNow}
            disabled={!canEdit || isSaving}
            className="inline-flex h-8 items-center gap-1.5 rounded-xl bg-gradient-to-r from-[#3F5928] to-[#2B401B] px-3 text-xs font-medium text-white shadow-sm hover:from-[#334A20] hover:to-[#223414] disabled:opacity-50"
          >
            <Save className="h-3.5 w-3.5 text-[#F2E5AC]" />
            {isSaving ? "Saving..." : dirty ? "Save *" : "Saved"}
          </button>
          <span className="hidden text-[11px] text-[#5C6556] xl:inline">
            {dirty
              ? "Unsaved changes (autosaves in 3s)"
              : lastSavedAt
                ? `Synced ${new Date(lastSavedAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}`
                : "Synced"}
          </span>
        </div>

        {/* Center: Primary Editing & View Controls */}
        <div className="flex flex-wrap items-center gap-1.5">
          {/* 2D / 3D Mode */}
          <div className="inline-flex rounded-xl border border-white/80 bg-white/60 p-0.5 backdrop-blur-md">
            <button
              type="button"
              onClick={() => setViewMode("3D")}
              className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 text-xs font-medium transition ${
                viewMode === "3D" ? "bg-[#3F5928] text-white shadow-xs" : "text-[#5C6556] hover:text-[#21281D]"
              }`}
            >
              <Box className="h-3.5 w-3.5" />
              3D
            </button>
            <button
              type="button"
              onClick={() => setViewMode("2D")}
              className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 text-xs font-medium transition ${
                viewMode === "2D" ? "bg-[#3F5928] text-white shadow-xs" : "text-[#5C6556] hover:text-[#21281D]"
              }`}
            >
              <Square className="h-3.5 w-3.5" />
              2D Plan
            </button>
          </div>

          {/* Transform Modes */}
          {viewMode === "3D" && (
            <div className="inline-flex rounded-xl border border-white/80 bg-white/60 p-0.5 backdrop-blur-md">
              {(
                [
                  { mode: "translate", icon: Move, label: "Move" },
                  { mode: "rotate", icon: RotateCw, label: "Rotate" },
                  { mode: "scale", icon: Maximize2, label: "Resize" }
                ] as Array<{ mode: StudioTransformMode; icon: typeof Move; label: string }>
              ).map(({ mode, icon: Icon, label }) => (
                <button
                  key={mode}
                  type="button"
                  title={label}
                  onClick={() => setTransformMode(mode)}
                  className={`inline-flex items-center gap-1 rounded-lg px-2 py-1 text-xs font-medium ${
                    transformMode === mode
                      ? "bg-[#E8F0E3] text-[#3F5928] shadow-xs"
                      : "text-[#5C6556] hover:text-[#21281D]"
                  }`}
                >
                  <Icon className="h-3.5 w-3.5" />
                  <span className="hidden md:inline">{label}</span>
                </button>
              ))}
            </div>
          )}

          {/* History + Selection Actions */}
          <div className="inline-flex items-center gap-1 rounded-xl border border-white/80 bg-white/60 px-1 py-0.5 backdrop-blur-md">
            <button
              type="button"
              aria-label="Undo"
              title="Undo"
              disabled={!canUndo || !canEdit}
              onClick={undo}
              className="rounded-lg p-1 text-[#3F5928] hover:bg-white disabled:opacity-40"
            >
              <Undo2 className="h-3.5 w-3.5" />
            </button>
            <button
              type="button"
              aria-label="Redo"
              title="Redo"
              disabled={!canRedo || !canEdit}
              onClick={redo}
              className="rounded-lg p-1 text-[#3F5928] hover:bg-white disabled:opacity-40"
            >
              <Redo2 className="h-3.5 w-3.5" />
            </button>
            <span className="mx-0.5 h-4 w-px bg-[#D4A13E]/30" />
            <button
              type="button"
              aria-label="Duplicate selected"
              title="Duplicate selected component"
              disabled={!selectedComponentId || !canEdit}
              onClick={() => selectedComponentId && duplicateComponent(selectedComponentId)}
              className="rounded-lg p-1 text-[#3F5928] hover:bg-white disabled:opacity-40"
            >
              <Copy className="h-3.5 w-3.5" />
            </button>
            <button
              type="button"
              aria-label="Delete selected"
              title="Delete selected component"
              disabled={!selectedComponentId || !canEdit}
              onClick={() => selectedComponentId && deleteComponent(selectedComponentId)}
              className="rounded-lg p-1 text-[#B8542D] hover:bg-[#FAE9DF] disabled:opacity-40"
            >
              <Trash2 className="h-3.5 w-3.5" />
            </button>
          </div>

          {/* Grid, Snap, Measure */}
          <div className="inline-flex items-center gap-1 rounded-xl border border-white/80 bg-white/60 px-1.5 py-0.5 backdrop-blur-md">
            <button
              type="button"
              aria-pressed={model.gridVisible}
              onClick={toggleGridVisible}
              title="Toggle grid"
              className={`inline-flex items-center gap-1 rounded-lg px-1.5 py-1 text-xs ${
                model.gridVisible ? "bg-white text-[#3F5928] shadow-xs font-medium" : "text-[#5C6556]"
              }`}
            >
              <Grid className="h-3.5 w-3.5" />
              Grid
            </button>
            <button
              type="button"
              aria-pressed={model.snapEnabled}
              onClick={toggleSnapEnabled}
              title="Toggle snap to grid"
              className={`inline-flex items-center gap-1 rounded-lg px-1.5 py-1 text-xs ${
                model.snapEnabled ? "bg-white text-[#3F5928] shadow-xs font-medium" : "text-[#5C6556]"
              }`}
            >
              <Magnet className="h-3.5 w-3.5" />
              Snap
            </button>
            <select
              aria-label="Grid spacing"
              value={model.gridSpacingMm}
              onChange={(e) => setGridSpacingMm(Number(e.target.value))}
              className="h-6 rounded-lg border border-white/80 bg-white/80 px-1 text-[11px] text-[#21281D]"
            >
              <option value={100}>100 mm</option>
              <option value={250}>250 mm</option>
              <option value={500}>500 mm</option>
              <option value={1000}>1000 mm</option>
            </select>
            <button
              type="button"
              aria-pressed={measureMode}
              onClick={toggleMeasureMode}
              title="Click 2 points in viewport to measure"
              className={`inline-flex items-center gap-1 rounded-lg px-1.5 py-1 text-xs ${
                measureMode ? "bg-[#F2E5AC] text-[#253719] font-medium" : "text-[#5C6556] hover:text-[#21281D]"
              }`}
            >
              <Ruler className="h-3.5 w-3.5" />
              Measure
            </button>
          </div>
        </div>

        {/* Right: Units, Camera, Section/Exploded, Exports */}
        <div className="flex flex-wrap items-center gap-1.5">
          {viewMode === "3D" && (
            <>
              <button
                type="button"
                aria-pressed={sectionEnabled}
                onClick={() => setSectionEnabled(!sectionEnabled)}
                title="Horizontal section cut"
                className={`inline-flex h-8 items-center gap-1 rounded-xl border px-2 text-xs font-medium ${
                  sectionEnabled
                    ? "border-[#B8542D]/50 bg-[#FAE9DF] text-[#9C331A]"
                    : "border-white/80 bg-white/65 text-[#5C6556]"
                }`}
              >
                <Scissors className="h-3.5 w-3.5" />
                Section
              </button>
              <button
                type="button"
                aria-pressed={explodedEnabled}
                onClick={() => setExplodedEnabled(!explodedEnabled)}
                title="Explode floor levels vertically"
                className={`inline-flex h-8 items-center gap-1 rounded-xl border px-2 text-xs font-medium ${
                  explodedEnabled
                    ? "border-[#3F5928]/45 bg-[#E8F0E3] text-[#3F5928]"
                    : "border-white/80 bg-white/65 text-[#5C6556]"
                }`}
              >
                <Layers className="h-3.5 w-3.5" />
                Explode
              </button>
              <button
                type="button"
                onClick={() =>
                  setCameraProjection(cameraProjection === "perspective" ? "orthographic" : "perspective")
                }
                title="Toggle Perspective / Orthographic camera"
                className="inline-flex h-8 items-center gap-1 rounded-xl border border-white/80 bg-white/65 px-2 text-xs text-[#5C6556] hover:bg-white"
              >
                <Camera className="h-3.5 w-3.5" />
                {cameraProjection === "perspective" ? "Persp" : "Ortho"}
              </button>
              <div className="hidden items-center gap-0.5 rounded-xl border border-white/80 bg-white/60 p-0.5 lg:inline-flex">
                {PRESETS.map((p) => (
                  <button
                    key={p.key}
                    type="button"
                    onClick={() => triggerCameraPreset(p.key)}
                    className="rounded-lg px-1.5 py-1 text-[11px] font-medium text-[#5C6556] hover:bg-white hover:text-[#253719]"
                  >
                    {p.label}
                  </button>
                ))}
              </div>
            </>
          )}

          {/* Unit Switcher */}
          <select
            aria-label="Display unit"
            value={displayUnit}
            onChange={(e) => setDisplayUnit(e.target.value as DisplayUnit)}
            className="h-8 rounded-xl border border-white/80 bg-white/65 px-2 text-xs font-medium text-[#21281D]"
          >
            {UNITS.map((u) => (
              <option key={u} value={u}>
                Unit: {u}
              </option>
            ))}
          </select>

          <button
            type="button"
            aria-pressed={lowPerfMode}
            onClick={toggleLowPerfMode}
            title="Toggle simplified shadows & geometry for slower GPUs"
            className={`inline-flex h-8 items-center gap-1 rounded-xl border px-2 text-xs ${
              lowPerfMode
                ? "border-[#D4A13E]/60 bg-[#F2E5AC]/65 text-[#253719]"
                : "border-white/80 bg-white/65 text-[#5C6556]"
            }`}
          >
            <Zap className="h-3.5 w-3.5" />
            Eco
          </button>

          <button
            type="button"
            onClick={handleExportJson}
            title="Download parametric model JSON"
            className="inline-flex h-8 items-center gap-1 rounded-xl border border-white/80 bg-white/65 px-2 text-xs text-[#3F5928] hover:bg-white"
          >
            <Download className="h-3.5 w-3.5" />
            JSON
          </button>
          <button
            type="button"
            onClick={handleExportBoqCsv}
            title="Export indicative BOQ CSV"
            className="inline-flex h-8 items-center gap-1 rounded-xl border border-white/80 bg-white/65 px-2 text-xs text-[#B8542D] hover:bg-white"
          >
            <FileSpreadsheet className="h-3.5 w-3.5" />
            BOQ CSV
          </button>
        </div>
      </div>

      {/* Contextual Secondary Strip for Section Height, Explode Offset, or Measurement Readout */}
      {(sectionEnabled || explodedEnabled || measureMode) && (
        <div className="mt-2 flex flex-wrap items-center gap-4 border-t border-[#F1F5F9] pt-2 text-xs text-[#475569]">
          {sectionEnabled && (
            <label className="flex items-center gap-2">
              <span className="font-medium text-[#6D28D9]">Section Cut Height:</span>
              <input
                type="range"
                min={300}
                max={9000}
                step={100}
                value={sectionHeightMm}
                onChange={(e) => setSectionHeightMm(Number(e.target.value))}
                className="w-32 accent-[#8668D5]"
              />
              <span className="font-mono">{formatLength(sectionHeightMm, displayUnit)}</span>
            </label>
          )}
          {explodedEnabled && (
            <label className="flex items-center gap-2">
              <span className="font-medium text-[#3B5BDB]">Exploded Floor Lift:</span>
              <input
                type="range"
                min={500}
                max={5000}
                step={250}
                value={explodedOffsetMm}
                onChange={(e) => setExplodedOffsetMm(Number(e.target.value))}
                className="w-32 accent-[#5278D8]"
              />
              <span className="font-mono">{formatLength(explodedOffsetMm, displayUnit)}</span>
            </label>
          )}
          {measureMode && (
            <div className="flex items-center gap-2 rounded-md bg-amber-50 px-2.5 py-1 text-amber-900">
              <Ruler className="h-3.5 w-3.5" />
              {measuredMm !== null ? (
                <span>
                  Measured distance: <strong>{formatLength(measuredMm, displayUnit)}</strong> ({measuredMm} mm)
                </span>
              ) : (
                <span>
                  {measurePointsMm.length === 0
                    ? "Click first point in the viewport"
                    : "Click second point to compute distance"}
                </span>
              )}
              {measurePointsMm.length > 0 && (
                <button
                  type="button"
                  onClick={clearMeasurePoints}
                  className="ml-2 underline hover:text-amber-700"
                >
                  Clear
                </button>
              )}
            </div>
          )}
        </div>
      )}
    </header>
  );
}
