# ADR-006: Premium Pastel-Light Design System & Purposeful Motion

**Status:** Accepted  
**Date:** 2026-12-04

## Context
Enterprise procurement, BOQ tables, and 3D CAD editing require high readability, low eye fatigue, and WCAG AA contrast—unlike the legacy black-and-gold prototype.

## Decision
Adopt the **Pastel-Light Design System**:
- Canvas `#F8FAFC`, Surface `#FFFFFF`, Sky Mist `#F0F5FF`, Lavender `#F2EDFF`, Sage Mint `#EAF6EE`, Peach Cream `#FFF2E6`, Rose Cloud `#FCEEF2`, Warm Ivory `#F5F2E9`
- Primary Accent `#5278D8`, Secondary Accent `#8668D5`, Main Text `#172033`, Secondary Text `#64748B`
- Typography: `Manrope` (headings) + `Inter` (body)
- Motion via `motion` (Framer Motion) + `gsap` strictly scoped to hero/marketing reveals and micro-feedback, honoring `prefers-reduced-motion` and never blocking data-entry workflows.

## Consequences
- Consistent, calm, high-contrast enterprise UX across dashboards, tables, and the 3D Studio.
