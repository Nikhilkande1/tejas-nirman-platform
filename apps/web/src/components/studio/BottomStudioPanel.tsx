"use client";

import React, { useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  Boxes,
  Calculator,
  Download,
  History,
  Home,
  Layers,
  Plus,
  RefreshCw,
  RotateCcw,
  Send
} from "lucide-react";
import type {
  BoqView,
  DesignBoqSyncLogView,
  DesignBoqTakeoffLineRequest,
  ProjectView,
  RfqView,
  SupplierSummary
} from "@tejas-nirman/contracts";
import {
  COMPONENT_LIBRARY,
  computeIndicativeBoq,
  formatLength,
  sqMmToSqFt,
  sqMmToSqM,
  type BoqCalculationOptions
} from "@tejas-nirman/design-engine";
import { useStudioStore } from "@/lib/studio-store";

type BottomTab = "library" | "floors" | "rooms" | "boq" | "versions";

interface BottomStudioPanelProps {
  canEdit: boolean;
  onCreateVersion: (label: string) => Promise<void>;
  onRestoreVersion: (versionId: string) => Promise<void>;
  versionBusy: boolean;
  projects?: ProjectView[];
  selectedProjectId?: string;
  onSelectProjectId?: (projectId: string) => void;
  syncedBoq?: BoqView | null;
  syncHistory?: DesignBoqSyncLogView[];
  approvedSuppliers?: SupplierSummary[];
  onSyncToBoq?: (params: {
    projectId: string;
    triggerReason: "INITIAL_TAKEOFF" | "RECALCULATION" | "MATERIAL_CHANGE" | "MAPPING_CHANGE";
    createNewBoqVersion: boolean;
    lines: DesignBoqTakeoffLineRequest[];
  }) => Promise<void>;
  onCreateRfqFromLines?: (params: {
    boqId: string;
    projectId: string;
    title: string;
    boqItemIds: string[];
    supplierProfileIds: string[];
  }) => Promise<RfqView | void>;
  syncBusy?: boolean;
}

export function BottomStudioPanel({
  canEdit,
  onCreateVersion,
  onRestoreVersion,
  versionBusy,
  projects = [],
  selectedProjectId = "",
  onSelectProjectId,
  syncedBoq = null,
  syncHistory = [],
  approvedSuppliers = [],
  onSyncToBoq,
  onCreateRfqFromLines,
  syncBusy = false
}: BottomStudioPanelProps) {
  const [tab, setTab] = useState<BottomTab>("library");
  const [snapshotLabel, setSnapshotLabel] = useState("");
  const [areaUnit, setAreaUnit] = useState<"SQM" | "SQFT">("SQM");
  const [masonryWastage, setMasonryWastage] = useState(5);
  const [concreteWastage, setConcreteWastage] = useState(3);
  const [flooringWastage, setFlooringWastage] = useState(7);
  const [paintingWastage, setPaintingWastage] = useState(5);
  const [createNewBoqVer, setCreateNewBoqVer] = useState(false);

  const [selectedBoqItemIds, setSelectedBoqItemIds] = useState<string[]>([]);
  const [rfqTitle, setRfqTitle] = useState("");
  const [rfqSupplierId, setRfqSupplierId] = useState("");
  const [rfqFeedback, setRfqFeedback] = useState<string | null>(null);

  const model = useStudioStore((s) => s.history.present);
  const meta = useStudioStore((s) => s.meta);
  const activeFloorId = useStudioStore((s) => s.activeFloorId);
  const selectedRoomId = useStudioStore((s) => s.selectedRoomId);
  const displayUnit = useStudioStore((s) => s.displayUnit);

  const setActiveFloorId = useStudioStore((s) => s.setActiveFloorId);
  const addComponentFromTemplate = useStudioStore((s) => s.addComponentFromTemplate);
  const addFloor = useStudioStore((s) => s.addFloor);
  const updateFloor = useStudioStore((s) => s.updateFloor);
  const addRoom = useStudioStore((s) => s.addRoom);
  const selectRoom = useStudioStore((s) => s.selectRoom);

  const boqOptions: BoqCalculationOptions = useMemo(
    () => ({
      areaUnit,
      paintingUnit: areaUnit,
      wastageOverrides: {
        masonry: masonryWastage,
        concrete: concreteWastage,
        flooring: flooringWastage,
        painting: paintingWastage
      }
    }),
    [areaUnit, masonryWastage, concreteWastage, flooringWastage, paintingWastage]
  );

  const boq = useMemo(() => computeIndicativeBoq(model, boqOptions), [model, boqOptions]);

  useEffect(() => {
    if (approvedSuppliers[0] && !rfqSupplierId) {
      setRfqSupplierId(approvedSuppliers[0].id);
    }
  }, [approvedSuppliers, rfqSupplierId]);

  const syncedBoqFlatItems = useMemo(
    () => syncedBoq?.sections.flatMap((s) => s.items) ?? [],
    [syncedBoq]
  );

  const handleSnapshotSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const label = snapshotLabel.trim();
    if (label.length < 2) return;
    await onCreateVersion(label);
    setSnapshotLabel("");
  };

  const handleTriggerSync = async () => {
    if (!onSyncToBoq || !selectedProjectId) return;
    const mappedLines: DesignBoqTakeoffLineRequest[] = boq.lines.map((line, idx) => ({
      sourceKey: line.key,
      sectionCode: `SEC-${line.category.slice(0, 3).toUpperCase()}`,
      sectionTitle: line.category,
      itemCode: `DES-${String(idx + 1).padStart(3, "0")}`,
      description: `${line.description} (Indicative Estimate — Design v${meta?.currentVersionNumber ?? 1})`,
      categorySlug: line.categorySlug || "masonry-blocks",
      uomCode: line.uom,
      estimatedQty: line.grossQuantity,
      wastagePercent: line.wastagePercent,
      targetUnitRate: Math.max(0.01, line.estimatedUnitRateInr),
      mappedProductId: line.mappedCatalogProductId ?? null,
      sourceComponentIds: line.sourceComponentIds ?? []
    }));

    await onSyncToBoq({
      projectId: selectedProjectId,
      triggerReason: syncHistory.length === 0 ? "INITIAL_TAKEOFF" : "RECALCULATION",
      createNewBoqVersion: createNewBoqVer,
      lines: mappedLines
    });
  };

  const handleExportBoqCsv = () => {
    const header =
      "Key,Category,Description,UOM,Net Qty,Wastage %,Gross Qty,Est Unit Rate INR,Est Cost INR,Mapped Product\n";
    const rows = boq.lines
      .map(
        (l) =>
          `"${l.key}","${l.category}","${l.description}","${l.uom}",${l.netQuantity},${l.wastagePercent},${l.grossQuantity},${l.estimatedUnitRateInr},${l.estimatedCostInr},"${l.mappedCatalogProductName ?? ""}"`
      )
      .join("\n");
    const disclaimerRow = `\n"DISCLAIMER","","","","","","","${boq.disclaimer}",${boq.totalEstimatedCostInr},""`;
    const blob = new Blob([header + rows + disclaimerRow], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${model.title.toLowerCase().replace(/[^a-z0-9]+/g, "-") || "design"}-indicative-boq.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleToggleBoqItem = (itemId: string) => {
    setSelectedBoqItemIds((prev) =>
      prev.includes(itemId) ? prev.filter((id) => id !== itemId) : [...prev, itemId]
    );
  };

  const handleCreateRfq = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!onCreateRfqFromLines || !syncedBoq || selectedBoqItemIds.length === 0 || !rfqSupplierId) return;
    setRfqFeedback(null);
    const created = await onCreateRfqFromLines({
      boqId: syncedBoq.id,
      projectId: syncedBoq.projectId,
      title: rfqTitle.trim() || `${model.title} — Material RFQ`,
      boqItemIds: selectedBoqItemIds,
      supplierProfileIds: [rfqSupplierId]
    });
    if (created) {
      setRfqFeedback(`RFQ ${created.rfqNumber} issued for ${selectedBoqItemIds.length} selected line(s).`);
      setSelectedBoqItemIds([]);
      setRfqTitle("");
    }
  };

  return (
    <section className="flex h-64 shrink-0 flex-col border-t border-white/75 tn-glass">
      {/* Tab Header */}
      <div className="flex items-center justify-between border-b border-white/70 bg-white/45 px-3 backdrop-blur-md">
        <div className="flex items-center gap-1">
          {(
            [
              { key: "library", label: "Component Library", icon: Boxes },
              { key: "floors", label: `Floors (${model.floors.length})`, icon: Layers },
              { key: "rooms", label: `Rooms (${model.rooms.length})`, icon: Home },
              { key: "boq", label: "Indicative BOQ & RFQ", icon: Calculator },
              { key: "versions", label: `Versions (${meta?.versions.length ?? 0})`, icon: History }
            ] as Array<{ key: BottomTab; label: string; icon: typeof Boxes }>
          ).map(({ key, label, icon: Icon }) => (
            <button
              key={key}
              type="button"
              onClick={() => setTab(key)}
              className={`inline-flex items-center gap-1.5 border-b-2 px-3 py-2 text-xs font-medium transition ${
                tab === key
                  ? "border-[#B8542D] bg-white/80 text-[#3F5928] font-semibold"
                  : "border-transparent text-[#5C6556] hover:text-[#21281D]"
              }`}
            >
              <Icon className="h-3.5 w-3.5" />
              {label}
            </button>
          ))}
        </div>

        <div className="hidden items-center gap-3 text-[11px] text-[#5C6556] md:flex">
          <span>
            Active Floor:{" "}
            <strong className="text-[#253719]">
              {model.floors.find((f) => f.id === activeFloorId)?.name ?? "—"}
            </strong>
          </span>
          <span>
            Indicative Est:{" "}
            <strong className="font-mono text-[#B8542D]">
              ₹{boq.totalEstimatedCostInr.toLocaleString("en-IN")}
            </strong>
          </span>
        </div>
      </div>

      {/* Tab Body */}
      <div className="flex-1 overflow-y-auto p-3">
        {tab === "library" && (
          <div className="grid grid-cols-2 gap-2 sm:grid-cols-3 md:grid-cols-5">
            {COMPONENT_LIBRARY.map((tpl) => (
              <button
                key={`${tpl.type}-${tpl.label}`}
                type="button"
                disabled={!canEdit}
                onClick={() => addComponentFromTemplate(tpl)}
                className="flex flex-col items-start justify-between rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] p-2.5 text-left transition hover:border-[#5278D8] hover:bg-[#EFF4FF] disabled:opacity-50"
              >
                <div className="flex w-full items-center justify-between gap-1">
                  <span className="text-xs font-semibold text-[#172033]">{tpl.label}</span>
                  <Plus className="h-3.5 w-3.5 shrink-0 text-[#5278D8]" />
                </div>
                <span className="mt-1 font-mono text-[10px] text-[#64748B]">
                  {formatLength(tpl.dimensionsMm.width, displayUnit)} ×{" "}
                  {formatLength(tpl.dimensionsMm.height, displayUnit)} ×{" "}
                  {formatLength(tpl.dimensionsMm.depth, displayUnit)}
                </span>
              </button>
            ))}
          </div>
        )}

        {tab === "floors" && (
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <p className="text-xs text-[#64748B]">
                Select active level or stack a new floor with automatically synchronized slab elevation.
              </p>
              {canEdit && (
                <button
                  type="button"
                  onClick={() => addFloor()}
                  className="inline-flex items-center gap-1 rounded-lg bg-[#5278D8] px-2.5 py-1 text-xs font-medium text-white hover:bg-[#4165C2]"
                >
                  <Plus className="h-3.5 w-3.5" />
                  Add Floor
                </button>
              )}
            </div>
            <div className="grid gap-2 md:grid-cols-3">
              {[...model.floors]
                .sort((a, b) => a.levelIndex - b.levelIndex)
                .map((floor) => {
                  const isActive = floor.id === activeFloorId;
                  return (
                    <div
                      key={floor.id}
                      onClick={() => setActiveFloorId(floor.id)}
                      className={`cursor-pointer rounded-lg border p-2.5 text-xs transition ${
                        isActive
                          ? "border-[#5278D8] bg-[#EFF4FF]"
                          : "border-[#E2E8F0] bg-[#F8FAFC] hover:bg-white"
                      }`}
                    >
                      <div className="flex items-center justify-between font-semibold text-[#172033]">
                        <span>{floor.name}</span>
                        <span className="font-mono text-[11px] text-[#64748B]">
                          Elev: {formatLength(floor.elevationMm, displayUnit)}
                        </span>
                      </div>
                      <div className="mt-2 grid grid-cols-2 gap-2 text-[11px]">
                        <label onClick={(e) => e.stopPropagation()}>
                          <span className="text-[#64748B]">Floor Height (mm)</span>
                          <input
                            type="number"
                            disabled={!canEdit}
                            value={floor.floorToFloorHeightMm}
                            onChange={(e) => {
                              const val = Number(e.target.value);
                              if (Number.isFinite(val)) {
                                updateFloor(floor.id, { floorToFloorHeightMm: val });
                              }
                            }}
                            className="mt-0.5 h-6 w-full rounded border border-[#CBD5E1] bg-white px-1.5 font-mono"
                          />
                        </label>
                        <label onClick={(e) => e.stopPropagation()}>
                          <span className="text-[#64748B]">Slab (mm)</span>
                          <input
                            type="number"
                            disabled={!canEdit}
                            value={floor.slabThicknessMm}
                            onChange={(e) => {
                              const val = Number(e.target.value);
                              if (Number.isFinite(val)) {
                                updateFloor(floor.id, { slabThicknessMm: val });
                              }
                            }}
                            className="mt-0.5 h-6 w-full rounded border border-[#CBD5E1] bg-white px-1.5 font-mono"
                          />
                        </label>
                      </div>
                    </div>
                  );
                })}
            </div>
          </div>
        )}

        {tab === "rooms" && (
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <p className="text-xs text-[#64748B]">
                Named spaces drive floor finish and paint BOQ calculations and display area in 2D floor plans.
              </p>
              {canEdit && (
                <button
                  type="button"
                  onClick={() => addRoom()}
                  className="inline-flex items-center gap-1 rounded-lg bg-[#5278D8] px-2.5 py-1 text-xs font-medium text-white hover:bg-[#4165C2]"
                >
                  <Plus className="h-3.5 w-3.5" />
                  Add Room
                </button>
              )}
            </div>
            <div className="grid gap-2 sm:grid-cols-2 md:grid-cols-4">
              {model.rooms.map((room) => (
                <button
                  key={room.id}
                  type="button"
                  onClick={() => selectRoom(room.id)}
                  className={`rounded-lg border p-2.5 text-left text-xs ${
                    selectedRoomId === room.id
                      ? "border-[#5278D8] bg-[#EFF4FF]"
                      : "border-[#E2E8F0] bg-[#F8FAFC] hover:bg-white"
                  }`}
                >
                  <div className="font-semibold text-[#172033]">{room.name}</div>
                  <div className="text-[11px] text-[#64748B]">{room.roomType}</div>
                  <div className="mt-1 font-mono text-[11px] text-[#3B5BDB]">
                    {sqMmToSqM(room.areaSqMm)} m² ({sqMmToSqFt(room.areaSqMm)} ft²)
                  </div>
                </button>
              ))}
            </div>
          </div>
        )}

        {tab === "boq" && (
          <div className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-amber-200 bg-amber-50 px-3 py-1.5 text-[11px] text-amber-900">
              <div className="flex items-center gap-2">
                <AlertCircle className="h-4 w-4 shrink-0" />
                <span>{boq.disclaimer}</span>
              </div>
              <button
                type="button"
                onClick={handleExportBoqCsv}
                className="inline-flex items-center gap-1 rounded border border-amber-300 bg-white px-2 py-0.5 font-medium text-amber-900 hover:bg-amber-100"
              >
                <Download className="h-3 w-3" />
                Export BOQ CSV
              </button>
            </div>

            {/* Unit & Wastage Controls + Sync to Project BOQ */}
            <div className="flex flex-wrap items-end gap-3 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] p-2.5 text-[11px]">
              <label className="flex flex-col gap-0.5">
                <span className="font-medium text-[#475569]">Area / Paint Unit</span>
                <select
                  aria-label="BOQ Area Unit"
                  value={areaUnit}
                  onChange={(e) => setAreaUnit(e.target.value as "SQM" | "SQFT")}
                  className="h-7 rounded border border-[#CBD5E1] bg-white px-2 text-xs"
                >
                  <option value="SQM">SQM (m²)</option>
                  <option value="SQFT">SQFT (ft²)</option>
                </select>
              </label>

              <label className="flex w-24 flex-col gap-0.5">
                <span className="font-medium text-[#475569]">Wall Wastage %</span>
                <input
                  type="number"
                  min={0}
                  max={50}
                  value={masonryWastage}
                  onChange={(e) => setMasonryWastage(Math.max(0, Number(e.target.value) || 0))}
                  className="h-7 rounded border border-[#CBD5E1] bg-white px-2 font-mono text-xs"
                />
              </label>
              <label className="flex w-24 flex-col gap-0.5">
                <span className="font-medium text-[#475569]">RCC Wastage %</span>
                <input
                  type="number"
                  min={0}
                  max={50}
                  value={concreteWastage}
                  onChange={(e) => setConcreteWastage(Math.max(0, Number(e.target.value) || 0))}
                  className="h-7 rounded border border-[#CBD5E1] bg-white px-2 font-mono text-xs"
                />
              </label>
              <label className="flex w-24 flex-col gap-0.5">
                <span className="font-medium text-[#475569]">Tile Wastage %</span>
                <input
                  type="number"
                  min={0}
                  max={50}
                  value={flooringWastage}
                  onChange={(e) => setFlooringWastage(Math.max(0, Number(e.target.value) || 0))}
                  className="h-7 rounded border border-[#CBD5E1] bg-white px-2 font-mono text-xs"
                />
              </label>
              <label className="flex w-24 flex-col gap-0.5">
                <span className="font-medium text-[#475569]">Paint Wastage %</span>
                <input
                  type="number"
                  min={0}
                  max={50}
                  value={paintingWastage}
                  onChange={(e) => setPaintingWastage(Math.max(0, Number(e.target.value) || 0))}
                  className="h-7 rounded border border-[#CBD5E1] bg-white px-2 font-mono text-xs"
                />
              </label>

              {onSyncToBoq && (
                <div className="ml-auto flex flex-wrap items-end gap-2">
                  <label className="flex flex-col gap-0.5">
                    <span className="font-medium text-[#475569]">Target Project</span>
                    <select
                      aria-label="Sync Target Project"
                      value={selectedProjectId}
                      onChange={(e) => onSelectProjectId?.(e.target.value)}
                      className="h-7 w-44 rounded border border-[#CBD5E1] bg-white px-2 text-xs"
                    >
                      <option value="">-- Select Project --</option>
                      {projects.map((p) => (
                        <option key={p.id} value={p.id}>
                          {p.code} — {p.name}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label className="inline-flex h-7 items-center gap-1 text-[11px] text-[#334155]">
                    <input
                      type="checkbox"
                      checked={createNewBoqVer}
                      onChange={(e) => setCreateNewBoqVer(e.target.checked)}
                    />
                    Force new BOQ version
                  </label>
                  <button
                    type="button"
                    disabled={!canEdit || !selectedProjectId || syncBusy || boq.lines.length === 0}
                    onClick={() => void handleTriggerSync()}
                    className="inline-flex h-7 items-center gap-1 rounded-md bg-[#5278D8] px-2.5 text-xs font-medium text-white hover:bg-[#4165C2] disabled:opacity-50"
                  >
                    <RefreshCw className="h-3 w-3" />
                    {syncBusy ? "Syncing..." : "Sync to Project BOQ"}
                  </button>
                </div>
              )}
            </div>

            {/* Live Indicative BOQ Preview Table */}
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left text-xs">
                <thead>
                  <tr className="border-b border-[#E2E8F0] text-[11px] text-[#64748B]">
                    <th className="py-1 pr-3 font-medium">Category</th>
                    <th className="py-1 pr-3 font-medium">Indicative Takeoff Item</th>
                    <th className="py-1 pr-3 font-medium">Mapped Product / BOQ</th>
                    <th className="py-1 pr-3 font-medium">UOM</th>
                    <th className="py-1 pr-3 text-right font-medium">Net Qty</th>
                    <th className="py-1 pr-3 text-right font-medium">Wastage</th>
                    <th className="py-1 pr-3 text-right font-medium">Gross Qty</th>
                    <th className="py-1 text-right font-medium">Indicative Cost</th>
                  </tr>
                </thead>
                <tbody>
                  {boq.lines.map((line) => (
                    <tr key={line.key} className="border-b border-[#F1F5F9]">
                      <td className="py-1.5 pr-3 font-medium text-[#475569]">{line.category}</td>
                      <td className="py-1.5 pr-3 text-[#172033]">
                        <span>{line.description}</span>
                        <span className="ml-1.5 rounded bg-amber-100 px-1 py-0.5 text-[9px] font-semibold text-amber-800">
                          ESTIMATE
                        </span>
                      </td>
                      <td className="py-1.5 pr-3 text-[11px] text-[#475569]">
                        {line.mappedCatalogProductName || line.mappedBoqItemCode || "—"}
                      </td>
                      <td className="py-1.5 pr-3 font-mono">{line.uom}</td>
                      <td className="py-1.5 pr-3 text-right font-mono">{line.netQuantity}</td>
                      <td className="py-1.5 pr-3 text-right font-mono">{line.wastagePercent}%</td>
                      <td className="py-1.5 pr-3 text-right font-mono">{line.grossQuantity}</td>
                      <td className="py-1.5 text-right font-mono font-semibold text-[#172033]">
                        ₹{line.estimatedCostInr.toLocaleString("en-IN")}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Synced BOQ Line Selection & Create RFQ Workflow */}
            {syncedBoq && (
              <div className="space-y-2 rounded-lg border border-[#CBD5E1] bg-[#F8FAFC] p-3">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <div>
                    <strong className="text-[#172033]">
                      Synced BOQ v{syncedBoq.versionNumber} ({syncedBoq.status})
                    </strong>{" "}
                    <span className="text-[#64748B]">
                      — Locked/approved BOQ versions are preserved automatically on future 3D recalculations.
                    </span>
                  </div>
                  <span className="rounded bg-[#EFF4FF] px-2 py-0.5 text-[11px] font-medium text-[#3B5BDB]">
                    {selectedBoqItemIds.length} line(s) selected for RFQ
                  </span>
                </div>

                {rfqFeedback && (
                  <div className="rounded bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-800">
                    {rfqFeedback}
                  </div>
                )}

                <div className="grid gap-1.5 sm:grid-cols-2">
                  {syncedBoqFlatItems.map((item) => {
                    const checked = selectedBoqItemIds.includes(item.id);
                    return (
                      <label
                        key={item.id}
                        className={`flex cursor-pointer items-center justify-between rounded border px-2.5 py-1.5 text-xs ${
                          checked ? "border-[#5278D8] bg-[#EFF4FF]" : "border-[#E2E8F0] bg-white"
                        }`}
                      >
                        <div className="flex items-center gap-2">
                          <input
                            type="checkbox"
                            checked={checked}
                            onChange={() => handleToggleBoqItem(item.id)}
                          />
                          <div>
                            <div className="font-medium text-[#172033]">
                              {item.itemCode}: {item.description}
                            </div>
                            <div className="text-[10px] text-[#64748B]">
                              {item.estimatedQty} {item.uomCode} (Est)
                            </div>
                          </div>
                        </div>
                      </label>
                    );
                  })}
                </div>

                {onCreateRfqFromLines && (
                  <form onSubmit={handleCreateRfq} className="flex flex-wrap items-center gap-2 pt-1">
                    <input
                      type="text"
                      value={rfqTitle}
                      onChange={(e) => setRfqTitle(e.target.value)}
                      placeholder="RFQ Title (e.g. Phase 1 Masonry & Fixtures)"
                      className="h-8 w-64 rounded border border-[#CBD5E1] bg-white px-2 text-xs"
                    />
                    <select
                      aria-label="RFQ Approved Supplier"
                      value={rfqSupplierId}
                      onChange={(e) => setRfqSupplierId(e.target.value)}
                      className="h-8 rounded border border-[#CBD5E1] bg-white px-2 text-xs"
                    >
                      <option value="">-- Select Approved Supplier --</option>
                      {approvedSuppliers.map((sup) => (
                        <option key={sup.id} value={sup.id}>
                          {sup.legalName} ({sup.primaryCityName})
                        </option>
                      ))}
                    </select>
                    <button
                      type="submit"
                      disabled={selectedBoqItemIds.length === 0 || !rfqSupplierId || !canEdit}
                      className="inline-flex h-8 items-center gap-1.5 rounded bg-[#1E3A8A] px-3 text-xs font-medium text-white hover:bg-[#172554] disabled:opacity-50"
                    >
                      <Send className="h-3.5 w-3.5" />
                      Create RFQ from Selected BOQ Lines
                    </button>
                  </form>
                )}
              </div>
            )}

            {/* Sync / Recalculation History */}
            {syncHistory.length > 0 && (
              <div className="rounded-lg border border-[#E2E8F0] bg-white p-2.5 text-[11px]">
                <div className="mb-1.5 font-semibold text-[#172033]">
                  3D-to-BOQ Recalculation & Mapping Sync History ({syncHistory.length})
                </div>
                <div className="space-y-1">
                  {syncHistory.slice(0, 5).map((entry) => (
                    <div key={entry.id} className="flex items-center justify-between text-[#475569]">
                      <span>
                        Design <strong>v{entry.designVersionNumber}</strong> → BOQ{" "}
                        <strong>v{entry.boqVersionNumber}</strong> ({entry.triggerReason})
                      </span>
                      <span>{new Date(entry.createdAt).toLocaleString()}</span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}

        {tab === "versions" && (
          <div className="space-y-3">
            {canEdit && (
              <form onSubmit={handleSnapshotSubmit} className="flex flex-wrap items-center gap-2">
                <input
                  type="text"
                  value={snapshotLabel}
                  onChange={(e) => setSnapshotLabel(e.target.value)}
                  placeholder="Milestone label (e.g. G+1 Permit Baseline)"
                  className="h-8 w-72 rounded-lg border border-[#E2E8F0] px-2.5 text-xs text-[#172033]"
                />
                <button
                  type="submit"
                  disabled={versionBusy || snapshotLabel.trim().length < 2}
                  className="inline-flex h-8 items-center gap-1 rounded-lg bg-[#5278D8] px-3 text-xs font-medium text-white hover:bg-[#4165C2] disabled:opacity-50"
                >
                  Save Snapshot
                </button>
              </form>
            )}
            <div className="grid gap-2 md:grid-cols-3">
              {(meta?.versions ?? []).map((v) => (
                <div
                  key={v.id}
                  className="flex items-center justify-between rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] p-2.5 text-xs"
                >
                  <div>
                    <div className="font-semibold text-[#172033]">
                      v{v.versionNumber} — {v.label}
                    </div>
                    <div className="text-[11px] text-[#64748B]">
                      {new Date(v.createdAt).toLocaleString()}
                    </div>
                  </div>
                  {canEdit && (
                    <button
                      type="button"
                      disabled={versionBusy}
                      onClick={() => onRestoreVersion(v.id)}
                      className="inline-flex items-center gap-1 rounded-md border border-[#CBD5E1] bg-white px-2 py-1 text-[11px] font-medium text-[#172033] hover:bg-[#EFF4FF]"
                    >
                      <RotateCcw className="h-3 w-3" />
                      Restore
                    </button>
                  )}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </section>
  );
}
