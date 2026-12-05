"use client";

import React from "react";
import { AlertTriangle, Lock, Trash2, Unlock } from "lucide-react";
import type { BoqItemView, ProductView } from "@tejas-nirman/contracts";
import {
  DEFAULT_MATERIALS,
  convertFromMm,
  convertToMm,
  sqMmToSqFt,
  sqMmToSqM,
  type LayerKey
} from "@tejas-nirman/design-engine";
import { useStudioStore } from "@/lib/studio-store";

interface InspectorPanelProps {
  canEdit: boolean;
  catalogProducts?: ProductView[];
  projectBoqItems?: BoqItemView[];
}

export function InspectorPanel({
  canEdit,
  catalogProducts = [],
  projectBoqItems = []
}: InspectorPanelProps) {
  const model = useStudioStore((s) => s.history.present);
  const displayUnit = useStudioStore((s) => s.displayUnit);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);
  const selectedRoomId = useStudioStore((s) => s.selectedRoomId);
  const validationIssues = useStudioStore((s) => s.validationIssues);
  const lastNotice = useStudioStore((s) => s.lastNotice);

  const updateComponent = useStudioStore((s) => s.updateComponent);
  const toggleComponentLock = useStudioStore((s) => s.toggleComponentLock);
  const updateRoom = useStudioStore((s) => s.updateRoom);
  const deleteRoom = useStudioStore((s) => s.deleteRoom);
  const updatePlotDimensions = useStudioStore((s) => s.updatePlotDimensions);
  const setLastNotice = useStudioStore((s) => s.setLastNotice);

  const selectedComp = model.components.find((c) => c.id === selectedComponentId);
  const selectedRoom = model.rooms.find((r) => r.id === selectedRoomId);

  const targetIssues = selectedComp
    ? validationIssues.filter((v) => v.targetId === selectedComp.id)
    : selectedRoom
      ? validationIssues.filter((v) => v.targetId === selectedRoom.id)
      : validationIssues;

  return (
    <aside className="flex h-full w-80 shrink-0 flex-col border-l border-white/75 tn-glass">
      <div className="border-b border-white/70 px-3 py-2.5">
        <div className="flex items-center justify-between">
          <h2 className="text-xs font-semibold uppercase tracking-wide text-[#3F5928]">
            {selectedComp ? "Component Inspector" : selectedRoom ? "Room Inspector" : "Plot & Model Settings"}
          </h2>
          <span className="rounded-full tn-glass-gold px-2 py-0.5 text-[10px] font-semibold text-[#253719]">
            {displayUnit}
          </span>
        </div>
      </div>

      <div className="flex-1 space-y-4 overflow-y-auto p-3 text-xs">
        {lastNotice && (
          <div className="flex items-start justify-between gap-2 rounded-lg border border-amber-200 bg-amber-50 p-2 text-[11px] text-amber-900">
            <span>{lastNotice}</span>
            <button type="button" onClick={() => setLastNotice(null)} className="underline">
              Dismiss
            </button>
          </div>
        )}

        {targetIssues.length > 0 && (
          <div className="space-y-1 rounded-lg border border-red-200 bg-red-50 p-2 text-[11px] text-red-800">
            <div className="flex items-center gap-1 font-semibold">
              <AlertTriangle className="h-3.5 w-3.5" />
              Geometry Validation ({targetIssues.length})
            </div>
            {targetIssues.slice(0, 4).map((issue, idx) => (
              <p key={idx}>{issue.message}</p>
            ))}
          </div>
        )}

        {selectedComp ? (
          <>
            {/* Identity & Lock */}
            <div className="space-y-2">
              <div className="flex items-center justify-between gap-2">
                <span className="rounded bg-[#F1F5F9] px-2 py-0.5 text-[10px] font-semibold text-[#334155]">
                  {selectedComp.componentType}
                </span>
                <button
                  type="button"
                  disabled={!canEdit}
                  onClick={() => toggleComponentLock(selectedComp.id)}
                  className={`inline-flex items-center gap-1 rounded border px-2 py-0.5 text-[11px] ${
                    selectedComp.locked
                      ? "border-amber-300 bg-amber-50 text-amber-800"
                      : "border-[#E2E8F0] text-[#475569]"
                  }`}
                >
                  {selectedComp.locked ? <Lock className="h-3 w-3" /> : <Unlock className="h-3 w-3" />}
                  {selectedComp.locked ? "Locked" : "Unlocked"}
                </button>
              </div>
              <label className="block">
                <span className="mb-1 block font-medium text-[#475569]">Name</span>
                <input
                  type="text"
                  disabled={!canEdit}
                  value={selectedComp.name}
                  onChange={(e) => updateComponent(selectedComp.id, { name: e.target.value })}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 text-xs text-[#172033]"
                />
              </label>
            </div>

            {/* Parametric Dimensions */}
            <div className="space-y-1.5 border-t border-[#F1F5F9] pt-3">
              <div className="font-semibold text-[#172033]">Dimensions ({displayUnit})</div>
              <div className="grid grid-cols-3 gap-2">
                {(["width", "height", "depth"] as const).map((axis) => (
                  <label key={axis} className="block">
                    <span className="mb-1 block capitalize text-[11px] text-[#64748B]">{axis}</span>
                    <input
                      type="number"
                      step={displayUnit === "mm" ? 50 : 0.1}
                      aria-label={`Dimension ${axis}`}
                      disabled={!canEdit}
                      value={convertFromMm(selectedComp.dimensionsMm[axis], displayUnit)}
                      onChange={(e) => {
                        const raw = Number(e.target.value);
                        if (!Number.isFinite(raw)) return;
                        const nextMm = convertToMm(raw, displayUnit);
                        updateComponent(selectedComp.id, {
                          dimensionsMm: {
                            ...selectedComp.dimensionsMm,
                            [axis]: nextMm
                          }
                        });
                      }}
                      className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs text-[#172033]"
                    />
                  </label>
                ))}
              </div>
            </div>

            {/* Position / Opening Host Wall Constraints */}
            {selectedComp.componentType === "DOOR" || selectedComp.componentType === "WINDOW" ? (
              <div className="space-y-2 border-t border-[#F1F5F9] pt-3">
                <div className="font-semibold text-[#172033]">Host Wall Constraints</div>
                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Host Wall</span>
                  <select
                    disabled={!canEdit}
                    value={selectedComp.constraints.hostWallId ?? ""}
                    onChange={(e) =>
                      updateComponent(selectedComp.id, {
                        constraints: { ...selectedComp.constraints, hostWallId: e.target.value }
                      })
                    }
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    <option value="">-- Select Wall --</option>
                    {model.components
                      .filter(
                        (c) =>
                          c.floorId === selectedComp.floorId &&
                          (c.componentType === "WALL" || c.componentType === "PARTITION_WALL")
                      )
                      .map((w) => (
                        <option key={w.id} value={w.id}>
                          {w.name} ({w.dimensionsMm.width}mm)
                        </option>
                      ))}
                  </select>
                </label>
                <div className="grid grid-cols-2 gap-2">
                  <label className="block">
                    <span className="mb-1 block text-[11px] text-[#64748B]">
                      Wall Offset ({displayUnit})
                    </span>
                    <input
                      type="number"
                      step={displayUnit === "mm" ? 50 : 0.1}
                      disabled={!canEdit}
                      value={convertFromMm(selectedComp.constraints.offsetAlongWallMm ?? 0, displayUnit)}
                      onChange={(e) => {
                        const raw = Number(e.target.value);
                        if (!Number.isFinite(raw)) return;
                        updateComponent(selectedComp.id, {
                          constraints: {
                            ...selectedComp.constraints,
                            offsetAlongWallMm: convertToMm(raw, displayUnit)
                          }
                        });
                      }}
                      className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                    />
                  </label>
                  <label className="block">
                    <span className="mb-1 block text-[11px] text-[#64748B]">
                      Sill Height ({displayUnit})
                    </span>
                    <input
                      type="number"
                      step={displayUnit === "mm" ? 50 : 0.1}
                      disabled={!canEdit}
                      value={convertFromMm(selectedComp.constraints.sillHeightMm ?? 0, displayUnit)}
                      onChange={(e) => {
                        const raw = Number(e.target.value);
                        if (!Number.isFinite(raw)) return;
                        updateComponent(selectedComp.id, {
                          constraints: {
                            ...selectedComp.constraints,
                            sillHeightMm: convertToMm(raw, displayUnit)
                          }
                        });
                      }}
                      className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                    />
                  </label>
                </div>
              </div>
            ) : (
              <div className="space-y-2 border-t border-[#F1F5F9] pt-3">
                <div className="font-semibold text-[#172033]">Position ({displayUnit}) & Rotation</div>
                <div className="grid grid-cols-3 gap-2">
                  {(["x", "y", "z"] as const).map((axis) => (
                    <label key={axis} className="block">
                      <span className="mb-1 block uppercase text-[11px] text-[#64748B]">{axis}</span>
                      <input
                        type="number"
                        step={displayUnit === "mm" ? 50 : 0.1}
                        disabled={!canEdit}
                        value={convertFromMm(selectedComp.positionMm[axis], displayUnit)}
                        onChange={(e) => {
                          const raw = Number(e.target.value);
                          if (!Number.isFinite(raw)) return;
                          updateComponent(selectedComp.id, {
                            positionMm: {
                              ...selectedComp.positionMm,
                              [axis]: convertToMm(raw, displayUnit)
                            }
                          });
                        }}
                        className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                      />
                    </label>
                  ))}
                </div>
                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Rotation Yaw (deg)</span>
                  <input
                    type="number"
                    step={15}
                    disabled={!canEdit}
                    value={selectedComp.rotationDeg.y}
                    onChange={(e) => {
                      const deg = Number(e.target.value);
                      if (!Number.isFinite(deg)) return;
                      updateComponent(selectedComp.id, {
                        rotationDeg: { ...selectedComp.rotationDeg, y: deg }
                      });
                    }}
                    className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                  />
                </label>
              </div>
            )}

            {/* Assignment & Material */}
            <div className="space-y-2 border-t border-[#F1F5F9] pt-3">
              <div className="font-semibold text-[#172033]">Material & Assignment</div>
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Material</span>
                <select
                  disabled={!canEdit}
                  value={selectedComp.materialId}
                  onChange={(e) => updateComponent(selectedComp.id, { materialId: e.target.value })}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                >
                  {DEFAULT_MATERIALS.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name} (₹{m.unitRateEstimateInr}/{m.unitLabel})
                    </option>
                  ))}
                </select>
              </label>

              <div className="grid grid-cols-2 gap-2">
                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Floor</span>
                  <select
                    disabled={!canEdit}
                    value={selectedComp.floorId}
                    onChange={(e) => updateComponent(selectedComp.id, { floorId: e.target.value })}
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    {model.floors.map((f) => (
                      <option key={f.id} value={f.id}>
                        {f.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Layer</span>
                  <select
                    disabled={!canEdit}
                    value={selectedComp.layerKey}
                    onChange={(e) =>
                      updateComponent(selectedComp.id, { layerKey: e.target.value as LayerKey })
                    }
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    {model.layers.map((l) => (
                      <option key={l.id} value={l.layerKey}>
                        {l.name}
                      </option>
                    ))}
                  </select>
                </label>
              </div>

              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Wastage Allowance (%)</span>
                <input
                  type="number"
                  min={0}
                  max={50}
                  step={0.5}
                  disabled={!canEdit}
                  value={selectedComp.quantityMetadata.wastagePercent}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    if (!Number.isFinite(val)) return;
                    updateComponent(selectedComp.id, {
                      quantityMetadata: { ...selectedComp.quantityMetadata, wastagePercent: val }
                    });
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>

              <div className="space-y-2 border-t border-[#F1F5F9] pt-2">
                <div className="font-semibold text-[#172033]">Catalog & BOQ Mapping</div>
                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Output Unit Override</span>
                  <select
                    aria-label="Output Unit Override"
                    disabled={!canEdit}
                    value={selectedComp.quantityMetadata.unitOverride ?? ""}
                    onChange={(e) =>
                      updateComponent(selectedComp.id, {
                        quantityMetadata: {
                          ...selectedComp.quantityMetadata,
                          unitOverride: e.target.value || null
                        }
                      })
                    }
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    <option value="">Default Category UOM</option>
                    <option value="UNIT">UNIT</option>
                    <option value="SQM">SQM</option>
                    <option value="SQFT">SQFT</option>
                    <option value="CUM">CUM</option>
                    <option value="RFT">RFT</option>
                  </select>
                </label>

                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Mapped Catalog Product</span>
                  <select
                    aria-label="Mapped Catalog Product"
                    disabled={!canEdit}
                    value={selectedComp.quantityMetadata.mappedCatalogProductId ?? ""}
                    onChange={(e) => {
                      const prod = catalogProducts.find((p) => p.id === e.target.value);
                      updateComponent(selectedComp.id, {
                        quantityMetadata: {
                          ...selectedComp.quantityMetadata,
                          mappedCatalogProductId: prod ? prod.id : null,
                          mappedCatalogProductName: prod ? prod.name : null
                        }
                      });
                    }}
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    <option value="">-- None mapped --</option>
                    {catalogProducts.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name} ({p.uomCode})
                      </option>
                    ))}
                  </select>
                </label>

                <label className="block">
                  <span className="mb-1 block text-[11px] text-[#64748B]">Mapped BOQ Line Item</span>
                  <select
                    aria-label="Mapped BOQ Line Item"
                    disabled={!canEdit}
                    value={selectedComp.quantityMetadata.mappedBoqItemId ?? ""}
                    onChange={(e) => {
                      const item = projectBoqItems.find((b) => b.id === e.target.value);
                      updateComponent(selectedComp.id, {
                        quantityMetadata: {
                          ...selectedComp.quantityMetadata,
                          mappedBoqItemId: item ? item.id : null,
                          mappedBoqItemCode: item ? item.itemCode : null
                        }
                      });
                    }}
                    className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
                  >
                    <option value="">-- Unlinked (Auto Takeoff) --</option>
                    {projectBoqItems.map((b) => (
                      <option key={b.id} value={b.id}>
                        {b.itemCode} — {b.description.slice(0, 32)}
                      </option>
                    ))}
                  </select>
                </label>
              </div>
            </div>
          </>
        ) : selectedRoom ? (
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <span className="rounded bg-[#EEF2FF] px-2 py-0.5 text-[11px] font-semibold text-[#3B5BDB]">
                {sqMmToSqM(selectedRoom.areaSqMm)} m² ({sqMmToSqFt(selectedRoom.areaSqMm)} ft²)
              </span>
              {canEdit && (
                <button
                  type="button"
                  onClick={() => deleteRoom(selectedRoom.id)}
                  className="inline-flex items-center gap-1 rounded border border-red-200 px-2 py-0.5 text-[11px] text-red-700 hover:bg-red-50"
                >
                  <Trash2 className="h-3 w-3" />
                  Delete
                </button>
              )}
            </div>

            <label className="block">
              <span className="mb-1 block font-medium text-[#475569]">Room Name</span>
              <input
                type="text"
                disabled={!canEdit}
                value={selectedRoom.name}
                onChange={(e) => updateRoom(selectedRoom.id, { name: e.target.value })}
                className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 text-xs"
              />
            </label>

            <label className="block">
              <span className="mb-1 block font-medium text-[#475569]">Room Type</span>
              <select
                disabled={!canEdit}
                value={selectedRoom.roomType}
                onChange={(e) => updateRoom(selectedRoom.id, { roomType: e.target.value })}
                className="h-8 w-full rounded-md border border-[#E2E8F0] bg-white px-2 text-xs"
              >
                <option value="LIVING">Living Room</option>
                <option value="BEDROOM">Bedroom</option>
                <option value="KITCHEN">Kitchen</option>
                <option value="DINING">Dining</option>
                <option value="BATHROOM">Bathroom</option>
                <option value="STUDY">Home Office / Study</option>
                <option value="BALCONY">Balcony / Sit-out</option>
              </select>
            </label>

            <div className="grid grid-cols-2 gap-2">
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Width ({displayUnit})</span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(selectedRoom.widthMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updateRoom(selectedRoom.id, { widthMm: convertToMm(v, displayUnit) });
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Depth ({displayUnit})</span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(selectedRoom.depthMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updateRoom(selectedRoom.id, { depthMm: convertToMm(v, displayUnit) });
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Center X ({displayUnit})</span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(selectedRoom.xMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updateRoom(selectedRoom.id, { xMm: convertToMm(v, displayUnit) });
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">Center Z ({displayUnit})</span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(selectedRoom.zMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updateRoom(selectedRoom.id, { zMm: convertToMm(v, displayUnit) });
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
            </div>
          </div>
        ) : (
          <div className="space-y-3">
            <p className="text-[11px] text-[#64748B]">
              Select any component or room to inspect parametric properties, or edit plot parameters below.
            </p>
            <div className="grid grid-cols-2 gap-2">
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">
                  Plot Width ({displayUnit})
                </span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(model.plotWidthMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updatePlotDimensions(convertToMm(v, displayUnit), model.plotDepthMm);
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
              <label className="block">
                <span className="mb-1 block text-[11px] text-[#64748B]">
                  Plot Depth ({displayUnit})
                </span>
                <input
                  type="number"
                  disabled={!canEdit}
                  value={convertFromMm(model.plotDepthMm, displayUnit)}
                  onChange={(e) => {
                    const v = Number(e.target.value);
                    if (Number.isFinite(v)) {
                      updatePlotDimensions(model.plotWidthMm, convertToMm(v, displayUnit));
                    }
                  }}
                  className="h-8 w-full rounded-md border border-[#E2E8F0] px-2 font-mono text-xs"
                />
              </label>
            </div>
          </div>
        )}
      </div>
    </aside>
  );
}
