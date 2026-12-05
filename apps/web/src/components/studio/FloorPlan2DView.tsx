"use client";

import React, { useMemo } from "react";
import {
  formatLength,
  resolveComponentWorldTransform,
  sqMmToSqFt,
  sqMmToSqM
} from "@tejas-nirman/design-engine";
import { useStudioStore } from "@/lib/studio-store";

export function FloorPlan2DView({ canEdit }: { canEdit: boolean }) {
  const model = useStudioStore((s) => s.history.present);
  const activeFloorId = useStudioStore((s) => s.activeFloorId);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);
  const selectedRoomId = useStudioStore((s) => s.selectedRoomId);
  const displayUnit = useStudioStore((s) => s.displayUnit);
  const measureMode = useStudioStore((s) => s.measureMode);
  const measurePointsMm = useStudioStore((s) => s.measurePointsMm);

  const selectComponent = useStudioStore((s) => s.selectComponent);
  const selectRoom = useStudioStore((s) => s.selectRoom);
  const updateComponent = useStudioStore((s) => s.updateComponent);
  const addMeasurePointMm = useStudioStore((s) => s.addMeasurePointMm);

  const activeFloor = model.floors.find((f) => f.id === activeFloorId) ?? model.floors[0];
  const layerMap = useMemo(
    () => new Map(model.layers.map((l) => [l.layerKey, l])),
    [model.layers]
  );

  const floorComponents = useMemo(
    () =>
      model.components.filter((c) => {
        if (activeFloor && c.floorId !== activeFloor.id) return false;
        if (!c.visible) return false;
        const layer = layerMap.get(c.layerKey);
        return layer ? layer.visible : true;
      }),
    [model.components, activeFloor, layerMap]
  );

  const floorRooms = useMemo(
    () => model.rooms.filter((r) => !activeFloor || r.floorId === activeFloor.id),
    [model.rooms, activeFloor]
  );

  const padMm = 2000;
  const viewMinX = -model.plotWidthMm / 2 - padMm;
  const viewMinZ = -model.plotDepthMm / 2 - padMm;
  const viewW = model.plotWidthMm + padMm * 2;
  const viewH = model.plotDepthMm + padMm * 2;

  const selectedComp = floorComponents.find((c) => c.id === selectedComponentId);

  const handleNudge = (dx: number, dz: number) => {
    if (!selectedComp || !canEdit) return;
    if (selectedComp.componentType === "DOOR" || selectedComp.componentType === "WINDOW") {
      const currOffset = selectedComp.constraints.offsetAlongWallMm ?? 0;
      updateComponent(selectedComp.id, {
        constraints: { ...selectedComp.constraints, offsetAlongWallMm: Math.max(0, currOffset + dx) }
      });
      return;
    }
    updateComponent(
      selectedComp.id,
      {
        positionMm: {
          ...selectedComp.positionMm,
          x: selectedComp.positionMm.x + dx,
          z: selectedComp.positionMm.z + dz
        }
      },
      { applySnap: true }
    );
  };

  return (
    <div className="relative flex h-full w-full flex-col bg-[#F8FAFC] p-3">
      <div className="mb-2 flex items-center justify-between text-xs text-[#475569]">
        <div>
          <strong className="text-[#172033]">2D Architectural Floor Plan</strong> —{" "}
          {activeFloor?.name ?? "All Levels"} ({formatLength(model.plotWidthMm, displayUnit)} ×{" "}
          {formatLength(model.plotDepthMm, displayUnit)})
        </div>
        {selectedComp && canEdit && (
          <div className="flex items-center gap-1 rounded-md border border-[#E2E8F0] bg-white px-2 py-1">
            <span className="mr-1 font-medium text-[#172033]">Nudge ({model.gridSpacingMm}mm):</span>
            <button
              type="button"
              onClick={() => handleNudge(-model.gridSpacingMm, 0)}
              className="rounded border px-1.5 py-0.5 hover:bg-[#EDF2FD]"
            >
              Left
            </button>
            <button
              type="button"
              onClick={() => handleNudge(model.gridSpacingMm, 0)}
              className="rounded border px-1.5 py-0.5 hover:bg-[#EDF2FD]"
            >
              Right
            </button>
            <button
              type="button"
              onClick={() => handleNudge(0, -model.gridSpacingMm)}
              className="rounded border px-1.5 py-0.5 hover:bg-[#EDF2FD]"
            >
              Up
            </button>
            <button
              type="button"
              onClick={() => handleNudge(0, model.gridSpacingMm)}
              className="rounded border px-1.5 py-0.5 hover:bg-[#EDF2FD]"
            >
              Down
            </button>
          </div>
        )}
      </div>

      <div className="flex-1 overflow-hidden rounded-xl border border-[#CBD5E1] bg-white shadow-inner">
        <svg
          role="img"
          aria-label="2D floor plan canvas"
          viewBox={`${viewMinX} ${viewMinZ} ${viewW} ${viewH}`}
          className="h-full w-full select-none"
          onClick={(e) => {
            if (!measureMode) return;
            const svg = e.currentTarget;
            const rect = svg.getBoundingClientRect();
            const normX = (e.clientX - rect.left) / rect.width;
            const normY = (e.clientY - rect.top) / rect.height;
            addMeasurePointMm({
              x: Math.round(viewMinX + normX * viewW),
              y: activeFloor?.elevationMm ?? 0,
              z: Math.round(viewMinZ + normY * viewH)
            });
          }}
        >
          <defs>
            <pattern
              id="planGrid"
              width={model.gridSpacingMm}
              height={model.gridSpacingMm}
              patternUnits="userSpaceOnUse"
            >
              <path
                d={`M ${model.gridSpacingMm} 0 L 0 0 0 ${model.gridSpacingMm}`}
                fill="none"
                stroke="#E2E8F0"
                strokeWidth={Math.max(12, viewW * 0.0012)}
              />
            </pattern>
          </defs>

          {/* Plot Boundary */}
          <rect
            x={-model.plotWidthMm / 2}
            y={-model.plotDepthMm / 2}
            width={model.plotWidthMm}
            height={model.plotDepthMm}
            fill={model.gridVisible ? "url(#planGrid)" : "#F8FAFC"}
            stroke="#6685F0"
            strokeWidth={60}
          />

          {/* Rooms */}
          {floorRooms.map((room) => {
            const isSel = selectedRoomId === room.id;
            return (
              <g
                key={room.id}
                onClick={(ev) => {
                  ev.stopPropagation();
                  selectRoom(room.id);
                }}
                style={{ cursor: "pointer" }}
              >
                <rect
                  x={room.xMm - room.widthMm / 2}
                  y={room.zMm - room.depthMm / 2}
                  width={room.widthMm}
                  height={room.depthMm}
                  fill={isSel ? "#DBEAFE" : "#EEF2FF"}
                  fillOpacity={0.65}
                  stroke={isSel ? "#4967D6" : "#94A3B8"}
                  strokeWidth={isSel ? 55 : 30}
                  strokeDasharray="140 80"
                />
                <text
                  x={room.xMm}
                  y={room.zMm - 120}
                  textAnchor="middle"
                  fontSize={290}
                  fontWeight="600"
                  fill="#1E293B"
                >
                  {room.name}
                </text>
                <text
                  x={room.xMm}
                  y={room.zMm + 230}
                  textAnchor="middle"
                  fontSize={220}
                  fill="#475569"
                >
                  {sqMmToSqM(room.areaSqMm)} m² ({sqMmToSqFt(room.areaSqMm)} ft²)
                </text>
              </g>
            );
          })}

          {/* Slabs rendered beneath walls */}
          {floorComponents
            .filter((c) => c.componentType === "SLAB")
            .map((comp) => {
              const world = resolveComponentWorldTransform(comp, model, 0);
              const isSel = selectedComponentId === comp.id;
              return (
                <rect
                  key={comp.id}
                  x={world.positionMm.x - comp.dimensionsMm.width / 2}
                  y={world.positionMm.z - comp.dimensionsMm.depth / 2}
                  width={comp.dimensionsMm.width}
                  height={comp.dimensionsMm.depth}
                  fill="#F1F5F9"
                  fillOpacity={0.55}
                  stroke={isSel ? "#6685F0" : "#94A3B8"}
                  strokeWidth={isSel ? 70 : 35}
                  onClick={(ev) => {
                    ev.stopPropagation();
                    selectComponent(comp.id);
                  }}
                />
              );
            })}

          {/* Walls, Columns, Furniture & Hosted Openings */}
          {floorComponents
            .filter((c) => c.componentType !== "SLAB")
            .map((comp) => {
              const world = resolveComponentWorldTransform(comp, model, 0);
              const isSel = selectedComponentId === comp.id;
              const isDoor = comp.componentType === "DOOR";
              const isWindow = comp.componentType === "WINDOW";

              const fill = isDoor
                ? "#9C6B43"
                : isWindow
                  ? "#38BDF8"
                  : comp.componentType === "COLUMN"
                    ? "#334155"
                    : "#475569";

              return (
                <g
                  key={comp.id}
                  transform={`translate(${world.positionMm.x}, ${world.positionMm.z}) rotate(${-world.rotationDeg.y})`}
                  onClick={(ev) => {
                    ev.stopPropagation();
                    selectComponent(comp.id);
                  }}
                  style={{ cursor: "pointer" }}
                >
                  <rect
                    x={-comp.dimensionsMm.width / 2}
                    y={-comp.dimensionsMm.depth / 2}
                    width={comp.dimensionsMm.width}
                    height={comp.dimensionsMm.depth}
                    fill={fill}
                    stroke={isSel ? "#F59E0B" : "#1E293B"}
                    strokeWidth={isSel ? 75 : 24}
                  />
                  {/* Architectural door swing arc */}
                  {isDoor && (
                    <path
                      d={`M ${-comp.dimensionsMm.width / 2} ${comp.dimensionsMm.depth / 2} A ${comp.dimensionsMm.width} ${comp.dimensionsMm.width} 0 0 1 ${comp.dimensionsMm.width / 2} ${comp.dimensionsMm.width + comp.dimensionsMm.depth / 2}`}
                      fill="none"
                      stroke="#9C6B43"
                      strokeWidth={28}
                      strokeDasharray="100 60"
                    />
                  )}
                </g>
              );
            })}

          {/* Measurement points in 2D */}
          {measurePointsMm.map((pt, i) => (
            <circle key={i} cx={pt.x} cy={pt.z} r={140} fill="#D97706" />
          ))}
        </svg>
      </div>
    </div>
  );
}
