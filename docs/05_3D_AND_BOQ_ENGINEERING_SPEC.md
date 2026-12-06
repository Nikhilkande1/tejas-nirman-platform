# 05. 3D Builder & BOQ Engineering Specification — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0`  
**Core Packages:** `packages/design-engine`, `apps/web/src/components/studio/`, `apps/api/com/tejasnirman/{design,calculation,procurement,services}`

---

## 1. Canonical Parametric 3D Architecture
- **Clean Engine Separation:** Editable parametric state (`floors`, `layers`, `components`, `rooms`, `plotWidthMm`, `plotDepthMm`) lives in framework-agnostic TypeScript (`packages/design-engine`) and normalized PostgreSQL rows (`V7`: `design_*`), completely separate from viewport Three.js meshes (`StudioViewport3D.tsx`) and immutable snapshot JSON (`design_versions`).
- **Internal Precision Unit:** Strictly **integer millimetres (`mm`)** (`area_sq_mm BIGINT` for polygons). Display formatting converts cleanly across `mm`, `cm`, `m`, and `ft-in` (`units.ts`).
- **Hierarchy & Layer System:** `31` `LAYER_KEYS` spanning site (`plot_boundary`, `terrain`, `compound_wall`, `garden`, `swimming_pool`, `driveway`, `parking`), structure (`foundation`, `plinth`, `columns`, `beams`, `slabs`, `roof`, `stairs`, `elevator_shaft`), enclosure (`external_walls`, `internal_partitions`, `doors`, `windows`, `facade`), MEP/finishes (`electrical`, `plumbing`, `interior_elements`, `furniture`, `solar`, `lighting`), and zones (`rooms`).
- **Engine Validation (`validation.ts` & `DesignGeometryValidator.java`):** Enforces positive plot & component dimensions, non-overlapping floor elevations (`>= 2000mm` clearance), valid layer/floor FKs, and host-wall boundary containment for `DOOR` and `WINDOW` openings.

---

## 2. Deterministic Engineering Formulas (`V14` — `ConstructionCalculationEngine`)
All quantity calculations execute deterministically on the Java backend using `BigDecimal` (`MathContext(16, RoundingMode.HALF_UP)`) backed by PostgreSQL rule tables (`V14`):

1. **Unit Conversions (`conversion_units`):** Exact conversion factors for `MM`, `CM`, `M`, `FT`, `INCH`, `SQM`, `SQFT`, `CUM`, `CFT` (`/api/v1/calculations/convert-units`).
2. **Excavation & Earthwork (`/api/v1/calculations/excavation`):** Pit/trench excavation volume, occupied concrete footing/plinth volume deduction, backfill requirement, and configurable soil bulking/swell disposal factor (`%`).
3. **Concrete Mix (`/api/v1/calculations/concrete-mix`):** `M15`, `M20`, `M25`, `M30` nominal/design ratio multipliers (`material_consumption_rules`), converting wet concrete volume into dry volume (`x 1.54`) -> **Cement (50 kg bags)**, **Sand (m3 / CFT)**, **Aggregate (m3 / CFT)**, and **Water (litres)** with wastage %.
4. **Masonry (`/api/v1/calculations/masonry`):** Gross wall area minus door/window opening deductions across modular bricks and AAC/solid/fly-ash blocks (`masonry_unit_specs`), calculating net masonry count (with mortar joint allowance + breakage wastage) and mortar cement/sand volumes.
5. **Steel Reinforcement Bar Bending Schedule (`/api/v1/calculations/steel-bbs`):** Cutting length `L` minus bend deductions + lap allowance, computing weight via canonical formula \(W = \frac{D^2}{162} \times L\) (`kg` and `MT` tonnes) per bar diameter with rolling wastage %.
6. **Finishing (`/api/v1/calculations/finishing`):** Internal/external plastering, putty/primer/paint coverage (coat-multiplied), tile box count & skirting, adhesive/cement slurry consumables, and net surface wastage.

---

## 3. Synchronization Flows & Target Upgrades
- **Studio -> Project BOQ (`DesignBoqSyncService`, `V8`):** Pushes parametric wall/slab/flooring/paint/opening/fixture quantities into `boqs`/`boq_items` while tracing `source_component_key` + `mapped_product_id` + `design_boq_sync_logs`. **Hard Rule:** Locked BOQs (`LOCKED`) and issued POs are never overwritten by re-syncs; changes create new BOQ lines/versions.
- **24-Category Services BOM -> Project BOQ (`ServiceCatalogService`, `V15`):** `project_service_selections` separates `CORE_CONSTRUCTION`/`ESSENTIAL_SERVICES` from `LUXURY`/`INTERIOR`/`OUTDOOR`/`MAINTENANCE` for truthful banking cost reports (`Core + Luxury` transparency) and expands `service_bom_templates` lines into draft BOQs.
- **Frozen Engineering Gaps to Close Next:**
  1. Complete `COMPONENT_LIBRARY` presets (`BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE`) and boolean wall openings / extruded room meshes in `StudioViewport3D`.
  2. Wire `/build-your-home` wizard selections (`TN-P6-39`) and `/customise-home` selections (`TN-P7-20`) directly into starter/active `DesignModel` components.
  3. Extend `V14` to full `37`-stage BOQ rules (`TN-P3-34`), 7-state BOQ quantity ledger (`TN-P3-43`), regional price binding (`TN-P3-35`), and 2-version 3D quantity/cost diff comparison (`TN-P6-41`).

---

## 4. Mandatory Engineering & Estimate Disclaimer
> All 3D model outputs, parametric takeoffs, `V14` material calculators, and `V15` sample supplier prices are **indicative construction planning estimates only**. They do **not** constitute licensed architectural plans, stamped structural engineering calculations, statutory municipal approvals, or binding fixed-price quotes until reviewed and approved by qualified professionals and verified supplier quotations.
