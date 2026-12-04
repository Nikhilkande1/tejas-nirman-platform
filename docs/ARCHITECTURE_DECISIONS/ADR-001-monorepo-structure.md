# ADR-001: Monorepo Structure with `apps/` and `packages/`

**Status:** Accepted  
**Date:** 2026-12-04

## Context
Tejas Nirman shares domain enums, validation schemas, API contracts, UI tokens, and parametric 3D geometry math between the Next.js frontend and tests.

## Decision
Adopt an npm-workspaces monorepo with:
- `apps/web` (Next.js App Router)
- `apps/api` (Spring Boot Maven Wrapper project)
- `packages/contracts` (shared TypeScript types, Zod schemas, error codes)
- `packages/design-engine` (pure TypeScript parametric 3D & BOQ takeoff math)
- `packages/ui` (shared pastel-light accessible UI primitives)
- `infra/docker` & `infra/deployment`

## Note on Package Manager
The host environment ships Node.js `v24.14.1` and `npm 11.11.0` without `pnpm` globally installed. Using native **npm workspaces** guarantees zero extra global bootstrap friction while remaining 100% compatible with workspace package resolution.

## Consequences
- `packages/design-engine` and `packages/contracts` build/test independently via Vitest.
- `apps/api` stays self-contained under Maven Wrapper (`mvnw` / `mvnw.cmd`).
