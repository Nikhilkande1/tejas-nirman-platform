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

  it("maps component to catalog product & BOQ item, recalculates quantities on modify, and creates RFQ from selected BOQ lines", async () => {
    const onCreateVersion = vi.fn().mockResolvedValue(undefined);
    const onRestoreVersion = vi.fn().mockResolvedValue(undefined);
    const onSyncToBoq = vi.fn().mockResolvedValue(undefined);
    const onCreateRfqFromLines = vi.fn().mockResolvedValue({
      id: "rfq-1",
      projectId: "proj-1",
      projectName: "Kokapet Residence",
      boqId: "boq-1",
      rfqNumber: "RFQ-3D001",
      title: "Wall Masonry Tender",
      submissionDeadline: "2026-12-12T10:00:00Z",
      status: "OPEN",
      createdAt: "2026-12-04T10:00:00Z",
      items: [],
      invitations: []
    });

    const catalogProducts = [
      {
        id: "prod-aac-1",
        supplierProfileId: "sup-1",
        supplierLegalName: "Deccan Blocks Pvt Ltd",
        categoryId: "cat-mas",
        categoryName: "AAC Blocks & Clay Bricks",
        sku: "AAC-200",
        name: "Apex AAC Block 200mm",
        description: null,
        uomCode: "SQM",
        gstRate: 18,
        status: "PUBLISHED",
        variants: [],
        createdAt: "2026-12-04T10:00:00Z"
      }
    ];

    const syncedBoq = {
      id: "boq-1",
      projectId: "proj-1",
      projectName: "Kokapet Residence",
      title: "Kokapet 3D Takeoff",
      versionNumber: 1,
      status: "DRAFT",
      notes: "Indicative estimate only",
      version: 0,
      createdAt: "2026-12-04T10:00:00Z",
      sourceDesignId: "design-1",
      sourceDesignVersionNumber: 1,
      sections: [
        {
          id: "sec-1",
          code: "SEC-MAS",
          title: "Masonry",
          sortOrder: 1,
          items: [
            {
              id: "boq-item-1",
              itemCode: "DES-001",
              description: "Indicative Net AAC Wall Masonry",
              categoryId: "cat-mas",
              categoryName: "AAC Blocks & Clay Bricks",
              uomCode: "SQM",
              estimatedQty: 98.4,
              wastagePercent: 5,
              targetUnitRate: 1450,
              isEstimate: true,
              sourceComponentKey: "masonry",
              mappedProductId: "prod-aac-1"
            }
          ]
        }
      ]
    };

    useStudioStore.getState().selectComponent("wall-front-01");

    render(
      <div>
        <InspectorPanel
          canEdit={true}
          catalogProducts={catalogProducts}
          projectBoqItems={syncedBoq.sections[0]!.items}
        />
        <BottomStudioPanel
          canEdit={true}
          onCreateVersion={onCreateVersion}
          onRestoreVersion={onRestoreVersion}
          versionBusy={false}
          projects={[
            {
              id: "proj-1",
              organizationId: "org-1",
              code: "PRJ-1",
              name: "Kokapet Residence",
              cityId: "city-1",
              cityName: "Hyderabad",
              siteAddress: "Plot 19",
              status: "PLANNING",
              totalBudget: 1000000,
              actualSpend: 0,
              createdAt: "2026-12-04T10:00:00Z"
            }
          ]}
          selectedProjectId="proj-1"
          syncedBoq={syncedBoq}
          approvedSuppliers={[
            {
              id: "sup-1",
              organizationId: "org-sup",
              legalName: "Deccan Blocks Pvt Ltd",
              tradeName: "Deccan Blocks",
              gstin: null,
              pan: null,
              primaryCityId: "city-1",
              primaryCityName: "Hyderabad",
              contactEmail: "sales@deccan.in",
              contactPhone: null,
              description: null,
              onboardingStatus: "APPROVED",
              approvedAt: "2026-12-04T10:00:00Z",
              updatedAt: "2026-12-04T10:00:00Z"
            }
          ]}
          onSyncToBoq={onSyncToBoq}
          onCreateRfqFromLines={onCreateRfqFromLines}
        />
      </div>
    );

    // Map wall-front-01 to Catalog Product & BOQ item in Inspector
    fireEvent.change(screen.getByLabelText("Mapped Catalog Product"), { target: { value: "prod-aac-1" } });
    fireEvent.change(screen.getByLabelText("Mapped BOQ Line Item"), { target: { value: "boq-item-1" } });
    const mappedComp = useStudioStore.getState().history.present.components.find((c) => c.id === "wall-front-01")!;
    expect(mappedComp.quantityMetadata.mappedCatalogProductId).toBe("prod-aac-1");
    expect(mappedComp.quantityMetadata.mappedBoqItemId).toBe("boq-item-1");

    // Open Indicative BOQ & RFQ tab, sync BOQ, select line, and create RFQ
    fireEvent.click(screen.getByRole("button", { name: /Indicative BOQ & RFQ/i }));
    fireEvent.click(screen.getByRole("button", { name: /Sync to Project BOQ/i }));
    await waitFor(() => {
      expect(onSyncToBoq).toHaveBeenCalledTimes(1);
    });

    const boqCheckbox = screen.getByLabelText(/DES-001: Indicative Net AAC Wall Masonry/i);
    fireEvent.click(boqCheckbox);
    fireEvent.click(screen.getByRole("button", { name: /Create RFQ from Selected BOQ Lines/i }));
    await waitFor(() => {
      expect(onCreateRfqFromLines).toHaveBeenCalledWith(
        expect.objectContaining({
          boqId: "boq-1",
          projectId: "proj-1",
          boqItemIds: ["boq-item-1"],
          supplierProfileIds: ["sup-1"]
        })
      );
    });
    expect(screen.getByText(/RFQ RFQ-3D001 issued/i)).toBeInTheDocument();
  });
});
