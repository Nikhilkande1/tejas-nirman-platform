"use client";

import React, { useState } from "react";
import {
  ChevronDown,
  ChevronRight,
  Copy,
  Eye,
  EyeOff,
  Lock,
  Pencil,
  Unlock
} from "lucide-react";
import type { DesignLayer, LayerKey } from "@tejas-nirman/design-engine";
import { useStudioStore } from "@/lib/studio-store";

export function LayerTreePanel() {
  const layers = useStudioStore((s) => s.history.present.layers);
  const components = useStudioStore((s) => s.history.present.components);
  const selectedLayerKey = useStudioStore((s) => s.selectedLayerKey);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);

  const selectLayer = useStudioStore((s) => s.selectLayer);
  const selectComponent = useStudioStore((s) => s.selectComponent);
  const toggleLayerVisibility = useStudioStore((s) => s.toggleLayerVisibility);
  const toggleLayerLock = useStudioStore((s) => s.toggleLayerLock);
  const renameLayer = useStudioStore((s) => s.renameLayer);
  const toggleComponentVisibility = useStudioStore((s) => s.toggleComponentVisibility);
  const toggleComponentLock = useStudioStore((s) => s.toggleComponentLock);
  const duplicateComponent = useStudioStore((s) => s.duplicateComponent);

  const [expandedLayers, setExpandedLayers] = useState<Record<string, boolean>>({
    floors: true,
    slabs: true,
    external_walls: true,
    internal_partitions: true,
    doors: true,
    windows: true
  });
  const [editingLayerKey, setEditingLayerKey] = useState<LayerKey | null>(null);
  const [draftName, setDraftName] = useState("");
  const [filterText, setFilterText] = useState("");

  const toggleExpand = (key: string) => {
    setExpandedLayers((prev) => ({ ...prev, [key]: !prev[key] }));
  };

  const sortedLayers = [...layers].sort((a, b) => a.sortOrder - b.sortOrder);
  const rootLayers = sortedLayers.filter((l) => !l.parentLayerKey);
  const childLayersByParent = new Map<LayerKey, DesignLayer[]>();
  for (const l of sortedLayers) {
    if (l.parentLayerKey) {
      const list = childLayersByParent.get(l.parentLayerKey) ?? [];
      list.push(l);
      childLayersByParent.set(l.parentLayerKey, list);
    }
  }

  const normalizedFilter = filterText.trim().toLowerCase();

  const renderLayerNode = (layer: DesignLayer, depth = 0) => {
    const childLayers = childLayersByParent.get(layer.layerKey) ?? [];
    const layerComponents = components.filter((c) => c.layerKey === layer.layerKey);
    const hasChildren = childLayers.length > 0 || layerComponents.length > 0;
    const isExpanded = Boolean(expandedLayers[layer.layerKey]) || Boolean(normalizedFilter);
    const isSelected = selectedLayerKey === layer.layerKey;

    if (normalizedFilter) {
      const layerMatches = layer.name.toLowerCase().includes(normalizedFilter);
      const anyCompMatches = layerComponents.some((c) =>
        c.name.toLowerCase().includes(normalizedFilter)
      );
      const anyChildMatches = childLayers.some((cl) =>
        cl.name.toLowerCase().includes(normalizedFilter) ||
        components.some(
          (c) => c.layerKey === cl.layerKey && c.name.toLowerCase().includes(normalizedFilter)
        )
      );
      if (!layerMatches && !anyCompMatches && !anyChildMatches) return null;
    }

    return (
      <div key={layer.id}>
        <div
          style={{ paddingLeft: `${depth * 14 + 6}px` }}
          className={`group flex items-center justify-between rounded-md py-1 pr-1.5 text-xs transition ${
            isSelected ? "bg-[#EFF4FF] text-[#172033]" : "text-[#334155] hover:bg-[#F8FAFC]"
          }`}
        >
          <div className="flex min-w-0 flex-1 items-center gap-1">
            {hasChildren ? (
              <button
                type="button"
                aria-label={`Toggle ${layer.name}`}
                onClick={() => toggleExpand(layer.layerKey)}
                className="rounded p-0.5 text-[#64748B] hover:bg-white"
              >
                {isExpanded ? <ChevronDown className="h-3 w-3" /> : <ChevronRight className="h-3 w-3" />}
              </button>
            ) : (
              <span className="inline-block w-4" />
            )}

            {editingLayerKey === layer.layerKey ? (
              <input
                type="text"
                autoFocus
                value={draftName}
                onChange={(e) => setDraftName(e.target.value)}
                onBlur={() => {
                  renameLayer(layer.layerKey, draftName);
                  setEditingLayerKey(null);
                }}
                onKeyDown={(e) => {
                  if (e.key === "Enter") {
                    renameLayer(layer.layerKey, draftName);
                    setEditingLayerKey(null);
                  } else if (e.key === "Escape") {
                    setEditingLayerKey(null);
                  }
                }}
                className="w-full rounded border border-[#5278D8] bg-white px-1 py-0.5 text-xs outline-none"
              />
            ) : (
              <button
                type="button"
                onClick={() => selectLayer(layer.layerKey)}
                className="flex min-w-0 flex-1 items-center gap-1.5 truncate text-left font-medium"
              >
                <span className="truncate">{layer.name}</span>
                {layerComponents.length > 0 && (
                  <span className="rounded bg-[#E2E8F0]/70 px-1 text-[10px] text-[#475569]">
                    {layerComponents.length}
                  </span>
                )}
              </button>
            )}
          </div>

          <div className="flex items-center gap-0.5">
            <button
              type="button"
              aria-label={`Rename ${layer.name}`}
              title="Rename layer"
              onClick={() => {
                setEditingLayerKey(layer.layerKey);
                setDraftName(layer.name);
              }}
              className="rounded p-0.5 text-[#94A3B8] opacity-0 group-hover:opacity-100 hover:text-[#172033]"
            >
              <Pencil className="h-3 w-3" />
            </button>
            <button
              type="button"
              aria-label={`${layer.visible ? "Hide" : "Show"} ${layer.name}`}
              title={layer.visible ? "Hide layer" : "Show layer"}
              onClick={() => toggleLayerVisibility(layer.layerKey)}
              className={`rounded p-0.5 ${layer.visible ? "text-[#475569]" : "text-[#CBD5E1]"} hover:bg-white`}
            >
              {layer.visible ? <Eye className="h-3 w-3" /> : <EyeOff className="h-3 w-3" />}
            </button>
            <button
              type="button"
              aria-label={`${layer.locked ? "Unlock" : "Lock"} ${layer.name}`}
              title={layer.locked ? "Unlock layer" : "Lock layer"}
              onClick={() => toggleLayerLock(layer.layerKey)}
              className={`rounded p-0.5 ${
                layer.locked ? "text-[#D97706]" : "text-[#94A3B8]"
              } hover:bg-white`}
            >
              {layer.locked ? <Lock className="h-3 w-3" /> : <Unlock className="h-3 w-3" />}
            </button>
          </div>
        </div>

        {isExpanded && (
          <div>
            {childLayers.map((child) => renderLayerNode(child, depth + 1))}
            {layerComponents.map((comp) => {
              const isCompSelected = selectedComponentId === comp.id;
              return (
                <div
                  key={comp.id}
                  style={{ paddingLeft: `${(depth + 1) * 14 + 14}px` }}
                  className={`group flex items-center justify-between rounded-md py-1 pr-1.5 text-[11px] ${
                    isCompSelected
                      ? "bg-[#5278D8]/12 font-medium text-[#1E3A8A]"
                      : "text-[#475569] hover:bg-[#F8FAFC]"
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => selectComponent(comp.id)}
                    className="min-w-0 flex-1 truncate text-left"
                  >
                    {comp.name}
                  </button>
                  <div className="flex items-center gap-0.5">
                    <button
                      type="button"
                      aria-label={`Duplicate ${comp.name}`}
                      title="Duplicate"
                      onClick={() => duplicateComponent(comp.id)}
                      className="rounded p-0.5 text-[#94A3B8] opacity-0 group-hover:opacity-100 hover:text-[#172033]"
                    >
                      <Copy className="h-3 w-3" />
                    </button>
                    <button
                      type="button"
                      aria-label={`${comp.visible ? "Hide" : "Show"} ${comp.name}`}
                      onClick={() => toggleComponentVisibility(comp.id)}
                      className={`rounded p-0.5 ${comp.visible ? "text-[#64748B]" : "text-[#CBD5E1]"}`}
                    >
                      {comp.visible ? <Eye className="h-3 w-3" /> : <EyeOff className="h-3 w-3" />}
                    </button>
                    <button
                      type="button"
                      aria-label={`${comp.locked ? "Unlock" : "Lock"} ${comp.name}`}
                      onClick={() => toggleComponentLock(comp.id)}
                      className={`rounded p-0.5 ${comp.locked ? "text-[#D97706]" : "text-[#94A3B8]"}`}
                    >
                      {comp.locked ? <Lock className="h-3 w-3" /> : <Unlock className="h-3 w-3" />}
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    );
  };

  return (
    <aside className="flex h-full w-64 shrink-0 flex-col border-r border-[#E2E8F0] bg-white">
      <div className="border-b border-[#E2E8F0] px-3 py-2.5">
        <div className="flex items-center justify-between">
          <h2 className="text-xs font-semibold uppercase tracking-wide text-[#475569]">
            Layers & Objects ({layers.length})
          </h2>
          <span className="text-[11px] text-[#64748B]">{components.length} items</span>
        </div>
        <input
          type="search"
          value={filterText}
          onChange={(e) => setFilterText(e.target.value)}
          placeholder="Filter layers or items..."
          className="mt-2 h-7 w-full rounded-md border border-[#E2E8F0] bg-[#F8FAFC] px-2 text-xs text-[#172033] focus:border-[#5278D8] focus:bg-white focus:outline-none"
        />
      </div>
      <div className="flex-1 overflow-y-auto p-2">{rootLayers.map((l) => renderLayerNode(l))}</div>
    </aside>
  );
}
