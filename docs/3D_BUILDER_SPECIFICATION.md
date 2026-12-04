# Parametric 3D House Builder Specification — Tejas Nirman Studio

## 1. Core Architectural Separation

- **Parametric Data Model (`packages/design-engine`):** Pure TypeScript, framework-agnostic state tree, validation rules, constraint solver, command history (Undo/Redo), and BOQ quantity engine.
- **Render Layer (`apps/web/components/studio/`):** React Three Fiber + Three.js + Drei viewports (3D perspective/orthographic + synchronized 2D floor plan) subscribing to Zustand state derived from `packages/design-engine`.
- **Persistence Layer (`apps/api` `design` module):** Stores structured floors, layers, components, rooms, openings, and immutable version snapshots in PostgreSQL (`V7__parametric_3d_designs.sql`).

**Canonical Unit:** All internal dimensions, coordinates, elevations, and thicknesses are stored as **millimetres (`mm`)**. Display converters (`mm`, `cm`, `m`, `ft-in`) execute strictly at UI boundaries.

---

## 2. Layered Scene Architecture (32 Supported Layers)

1. `plot_boundary` — Plot Boundary
2. `terrain` — Terrain / Site Contour
3. `foundation` — Foundation & Footings
4. `plinth` — Plinth Beam & Fill
5. `columns` — Structural Columns
6. `beams` — Structural Beams
7. `slabs` — Floor & Roof Slabs
8. `floors` — Floor Levels Container
9. `external_walls` — External Walls
10. `internal_partitions` — Internal Partition Walls
11. `rooms` — Room Polygons & Zones
12. `doors` — Doors (wall-hosted openings)
13. `windows` — Windows (wall-hosted openings)
14. `stairs` — Staircases
15. `elevator_shaft` — Elevator / Lift Shaft
16. `roof` — Roof Structure & Parapet
17. `terrace` — Terrace & Waterproofing
18. `electrical` — Electrical Points, DB & Conduits
19. `plumbing` — Plumbing Fixtures, Stacks & Lines
20. `interior_elements` — Built-ins, Ceilings, Wardrobes
21. `furniture` — Furniture Placement
22. `facade` — Facade Cladding & Glazing
23. `compound_wall` — Compound / Boundary Wall
24. `gate` — Entry Gate
25. `garden` — Garden & Softscape
26. `swimming_pool` — Swimming Pool
27. `parking` — Covered / Open Parking
28. `driveway` — Driveway & Paving
29. `solar` — Rooftop Solar Array
30. `landscaping` — Trees, Planters & Pathways
31. `lighting` — Architectural & Exterior Lighting

---

## 3. Component Contract

Every parametric component contains:
- `id`: UUID v4
- `componentType`: strongly-typed union (`WALL`, `SLAB`, `COLUMN`, `BEAM`, `DOOR`, `WINDOW`, `STAIR`, `ROOF`, `POOL`, `SOLAR_PANEL`, etc.)
- `layerKey`: valid layer from the 32-layer hierarchy
- `floorId`: valid floor UUID (or `site` root for site/landscape components)
- `transform`: `{ positionMm: { x, y, z }, rotationDeg: { x, y, z } }`
- `dimensionsMm`: `{ width, height, depth }` (all strictly positive within type bounds)
- `materialId`: reference to `design_materials`
- `visible`: boolean
- `locked`: boolean
- `constraints`: `{ hostWallId?, offsetAlongWallMm?, sillHeightMm?, snapToGridMm?, attachedToFloorElevation? }`
- `schemaVersion`: integer (`1`)
- `quantityMetadata`: `{ wastagePercentOverride?, mappedCatalogCategoryId?, mappedProductVariantId?, unitOverride? }`

---

## 4. Workspace Layout (5-Zone Studio)

- **A. Top Toolbar:** Save, Undo, Redo, Duplicate, Delete, Measure tool, Grid toggle, Snap toggle, Section View cut-plane slider, Exploded View factor slider, Camera Presets (Isometric, Front, Top, Walkthrough), Export (glTF / JSON / BOQ CSV).
- **B. Left Panel (Layer & Hierarchy Tree):** Expand/collapse floors & layers, visibility eye toggle, lock/unlock toggle, select, rename, duplicate, group.
- **C. Center Viewport:** Interactive R3F 3D Canvas (Orbit, Pan, Zoom, TransformControls Move/Rotate/Resize with grid/wall snapping, Dimension measurement overlay, Perspective / Orthographic toggle) + synchronized **2D Floor Plan Mode**.
- **D. Right Inspector:** Dimensions (with unit display switcher), Position (mm), Rotation (deg), Material & Surface Finish picker, Floor assignment, Layer assignment, Constraint settings, Cost & BOQ metadata.
- **E. Bottom Panel:** Floor selector tabs, Searchable Component Library drawer, Room list with calculated areas, live Indicative BOQ Summary drawer, Version History & Restore drawer.

---

## 5. Validation & Integrity Rules (Enforced Before Save)

1. Zero or negative dimensions (`widthMm <= 0`, `heightMm <= 0`, `depthMm <= 0`) are rejected both in `design-engine` and backend DTO validation.
2. Openings (`DOOR`, `WINDOW`) must reference an existing `hostWallId` and satisfy `offsetAlongWallMm + widthMm <= hostWall.widthMm` and `sillHeightMm + heightMm <= hostWall.heightMm`.
3. Floor elevations must remain strictly non-overlapping (`nextFloor.elevationMm >= prevFloor.elevationMm + prevFloor.floorToFloorHeightMm`).
4. Components referencing deleted floors or layers cannot be persisted.
5. Locked components reject interactive transform/resize/delete commands until unlocked.

---

## 6. 3D-to-BOQ Indicative Takeoff

Calculated deterministically by `packages/design-engine`:
- **Walls:** Net area = `(wall.width * wall.height) - sum(hostedOpenings.area)`; volume = `netArea * wall.depth`.
- **Slabs / Floors:** Area & concrete volume (`width * depth * thickness`), plus tile/flooring counts with configurable wastage %.
- **Paint Surface Area:** Interior/exterior wall surfaces + ceiling areas minus openings.
- **Openings & Fixtures:** Exact counts grouped by dimensions & type (doors, windows, electrical/plumbing/solar fixtures).
- **Incremental Recalculation:** Dirty-component / dirty-floor hash recalculates only affected BOQ lines when editing a subset of the model.
- **Mandatory Labeling:** Every BOQ generated from 3D carries `is_estimate = true` and a prominent UI/export banner stating outputs are indicative estimates only, not certified architectural or structural engineering deliverables.
