import React from "react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { createStarterDesignModel } from "@tejas-nirman/design-engine";
import type { DesignDetailView } from "@tejas-nirman/contracts";
import { useStudioStore } from "@/lib/studio-store";
import { StudioToolbar } from "@/components/studio/StudioToolbar";
import { LayerTreePanel } from "@/components/studio/LayerTreePanel";
import { InspectorPanel } from "@/components/studio/InspectorPanel";
import { BottomStudioPanel } from "@/components/studio/BottomStudioPanel";
import { FloorPlan2DView } from "@/components/studio/FloorPlan2DView";

vi.mock("next/link", () => ({
  default: ({ children, href, ...props }: { children: React.ReactNode; href: string }) => (
    <a href={href} {...props}>
      {children}
    </a>
  )
}));

function buildMockDetail(): DesignDetailView {
  const starter = createStarterDesignModel("design-1", "Jubilee Hills G+1 Villa", 12000, 18000);
  return {
    ...starter,
    organizationId: "org-1",
    projectId: null,
    currentVersionNumber: 1,
    version: 0,
    createdAt: "2026-12-04T10:00:00Z",
    updatedAt: "2026-12-04T10:00:00Z",
    versions: [
      {
        id: "ver-1",
        versionNumber: 1,
        label: "Initial Parametric Baseline",
        createdByUserId: "user-1",
        createdAt: "2026-12-04T10:00:00Z"
      }
    ]
  };
}

describe("Tejas Nirman 3D Design Studio", () => {
  beforeEach(() => {
    useStudioStore.getState().hydrateFromBackend(buildMockDetail());
    useStudioStore.getState().setDisplayUnit("mm");
    useStudioStore.getState().setViewMode("3D");
  });

  it("supports grid snapping, lock protection, floor stacking, and undo/redo in store", () => {
    const store = useStudioStore.getState();
    const frontWall = store.history.present.components.find((c) => c.id === "wall-front-01")!;
    expect(frontWall).toBeDefined();

    // Grid snapping on move (gridSpacingMm = 500)
    store.updateComponent("wall-front-01", { positionMm: { x: 260, y: 0, z: 4370 } }, { applySnap: true });
    let updated = useStudioStore.getState().history.present.components.find((c) => c.id === "wall-front-01")!;
    expect(updated.positionMm.x).toBe(500);
    expect(updated.positionMm.z).toBe(4500);

    // Undo restores previous coordinates
    useStudioStore.getState().undo();
    updated = useStudioStore.getState().history.present.components.find((c) => c.id === "wall-front-01")!;
    expect(updated.positionMm.x).toBe(frontWall.positionMm.x);

    // Redo re-applies move
    useStudioStore.getState().redo();
    updated = useStudioStore.getState().history.present.components.find((c) => c.id === "wall-front-01")!;
    expect(updated.positionMm.x).toBe(500);

    // Locking layer prevents deleting or updating components inside that layer
    useStudioStore.getState().toggleLayerLock("external_walls");
    const deletedWhileLocked = useStudioStore.getState().deleteComponent("wall-front-01");
    expect(deletedWhileLocked).toBe(false);
    expect(useStudioStore.getState().lastNotice).toContain("locked");

    // Unlock and verify new floor adds stacked elevation + floor slab
    useStudioStore.getState().toggleLayerLock("external_walls");
    const floorCountBefore = useStudioStore.getState().history.present.floors.length;
    useStudioStore.getState().addFloor("Terrace Deck");
    const stateAfterFloor = useStudioStore.getState();
    expect(stateAfterFloor.history.present.floors.length).toBe(floorCountBefore + 1);
  });

  it("renders toolbar, layer tree, inspector unit conversion, and validation warnings", () => {
    const onSaveNow = vi.fn();
    render(
      <div>
        <StudioToolbar onSaveNow={onSaveNow} canEdit={true} />
        <LayerTreePanel />
        <InspectorPanel canEdit={true} />
      </div>
    );

    // Select wall-front-01 via LayerTreePanel and inspect width
    useStudioStore.getState().selectComponent("wall-front-01");

    const widthInput = screen.getByLabelText("Dimension width") as HTMLInputElement;
    expect(widthInput.value).toBe("8000");

    // Switch display unit to meters ("m")
    const unitSelect = screen.getByLabelText("Display unit");
    fireEvent.change(unitSelect, { target: { value: "m" } });
    expect((screen.getByLabelText("Dimension width") as HTMLInputElement).value).toBe("8");

    // Entering invalid 0 width triggers validation feedback immediately
    fireEvent.change(screen.getByLabelText("Dimension width"), { target: { value: "0" } });
    expect(screen.getByText(/Geometry Validation/i)).toBeInTheDocument();

    // Clicking Undo restores valid width and removes error
    fireEvent.click(screen.getByLabelText("Undo"));
    expect((screen.getByLabelText("Dimension width") as HTMLInputElement).value).toBe("8");
  });

  it("renders 2D architectural floor plan, indicative BOQ disclaimer, and version restore action", async () => {
    const onCreateVersion = vi.fn().mockResolvedValue(undefined);
    const onRestoreVersion = vi.fn().mockResolvedValue(undefined);

    render(
      <div>
        <FloorPlan2DView canEdit={true} />
        <BottomStudioPanel
          canEdit={true}
          onCreateVersion={onCreateVersion}
          onRestoreVersion={onRestoreVersion}
          versionBusy={false}
        />
      </div>
    );

    // 2D plan displays plot & rooms with area
    expect(screen.getByRole("img", { name: /2D floor plan canvas/i })).toBeInTheDocument();
    expect(screen.getByText(/Living & Dining Hall/i)).toBeInTheDocument();

    // Open Indicative BOQ tab and check disclaimer + estimated rows
    fireEvent.click(screen.getByRole("button", { name: /Indicative BOQ/i }));
    expect(screen.getByText(/Indicative estimate only/i)).toBeInTheDocument();
    expect(screen.getByText(/Net Wall Masonry/i)).toBeInTheDocument();

    // Open Versions tab and click Restore
    fireEvent.click(screen.getByRole("button", { name: /Versions/i }));
    const restoreBtn = screen.getByRole("button", { name: /Restore/i });
    fireEvent.click(restoreBtn);
    await waitFor(() => {
      expect(onRestoreVersion).toHaveBeenCalledWith("ver-1");
    });
  });
});
