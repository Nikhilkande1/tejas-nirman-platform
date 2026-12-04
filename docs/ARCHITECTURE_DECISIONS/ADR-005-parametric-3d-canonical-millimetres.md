# ADR-005: Canonical Millimetres & Decoupled Parametric 3D Engine

**Status:** Accepted  
**Date:** 2026-12-04

## Context
3D geometry in browsers often mixes floating-point metres with display feet/inches, causing rounding drift and fragile BOQ calculations.

## Decision
- Store all parametric component dimensions, positions, elevations, and room boundaries in **canonical millimetres (`mm`)** inside `packages/design-engine` and PostgreSQL (`design_components`, `design_floors`).
- Keep `packages/design-engine` pure TypeScript so constraints, snapping, undo/redo, and BOQ takeoff math execute identically in unit tests and R3F rendering.
- Convert to display units (`mm`, `cm`, `m`, `ft-in`) only in UI presentation/input adapters.

## Consequences
- Exact integer/millimetre precision for wall-opening bounds and slab elevations.
- Straightforward testing of geometry constraints and BOQ quantity calculations without WebGL overhead.
