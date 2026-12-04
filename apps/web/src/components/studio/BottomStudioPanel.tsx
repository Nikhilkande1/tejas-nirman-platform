"use client";

import React, { useMemo, useState } from "react";
import {
  AlertCircle,
  Boxes,
  Calculator,
  History,
  Home,
  Layers,
  Plus,
  RotateCcw
} from "lucide-react";
import {
  COMPONENT_LIBRARY,
  computeIndicativeBoq,
  formatLength,
  sqMmToSqFt,
  sqMmToSqM
} from "@tejas-nirman/design-engine";
import { useStudioStore } from "@/lib/studio-store";

type BottomTab = "library" | "floors" | "rooms" | "boq" | "versions";

interface BottomStudioPanelProps {
  canEdit: boolean;
  onCreateVersion: (label: string) => Promise<void>;
  onRestoreVersion: (versionId: string) => Promise<void>;
  versionBusy: boolean;
}

export function BottomStudioPanel({
  canEdit,
  onCreateVersion,
  onRestoreVersion,
  versionBusy
}: BottomStudioPanelProps) {
  const [tab, setTab] = useState<BottomTab>("library");
  const [snapshotLabel, setSnapshotLabel] = useState("");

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

  const boq = useMemo(() => computeIndicativeBoq(model), [model]);

  const handleSnapshotSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const label = snapshotLabel.trim();
    if (label.length < 2) return;
    await onCreateVersion(label);
    setSnapshotLabel("");
  };

  return (
    <section className="flex h-52 shrink-0 flex-col border-t border-[#E2E8F0] bg-white">
      {/* Tab Header */}
      <div className="flex items-center justify-between border-b border-[#E2E8F0] bg-[#F8FAFC] px-3">
        <div className="flex items-center gap-1">
          {(
            [
              { key: "library", label: "Component Library", icon: Boxes },
              { key: "floors", label: `Floors (${model.floors.length})`, icon: Layers },
              { key: "rooms", label: `Rooms (${model.rooms.length})`, icon: Home },
              { key: "boq", label: "Indicative BOQ", icon: Calculator },
              { key: "versions", label: `Versions (${meta?.versions.length ?? 0})`, icon: History }
            ] as Array<{ key: BottomTab; label: string; icon: typeof Boxes }>
          ).map(({ key, label, icon: Icon }) => (
            <button
              key={key}
              type="button"
              onClick={() => setTab(key)}
              className={`inline-flex items-center gap-1.5 border-b-2 px-3 py-2 text-xs font-medium transition ${
                tab === key
                  ? "border-[#5278D8] bg-white text-[#1E3A8A]"
                  : "border-transparent text-[#64748B] hover:text-[#172033]"
              }`}
            >
              <Icon className="h-3.5 w-3.5" />
              {label}
            </button>
          ))}
        </div>

        <div className="hidden items-center gap-3 text-[11px] text-[#475569] md:flex">
          <span>
            Active Floor:{" "}
            <strong className="text-[#172033]">
              {model.floors.find((f) => f.id === activeFloorId)?.name ?? "—"}
            </strong>
          </span>
          <span>
            Indicative Est:{" "}
            <strong className="font-mono text-[#172033]">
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
          <div className="space-y-2">
            <div className="flex items-center gap-2 rounded-lg border border-amber-200 bg-amber-50 px-3 py-1.5 text-[11px] text-amber-900">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{boq.disclaimer}</span>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left text-xs">
                <thead>
                  <tr className="border-b border-[#E2E8F0] text-[11px] text-[#64748B]">
                    <th className="py-1 pr-3 font-medium">Category</th>
                    <th className="py-1 pr-3 font-medium">Item</th>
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
                      <td className="py-1.5 pr-3 text-[#172033]">{line.description}</td>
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
