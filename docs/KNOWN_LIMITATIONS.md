# Known Limitations — Tejas Nirman

**Last Updated:** 2026-12-04 (Design Studio MVP & Parametric Geometry Core)

1. **Docker Daemon Not Running Locally:** Backend integration tests ran against real PostgreSQL `14.15` via EmbeddedPostgres because Docker Desktop Linux Engine is not running locally; Testcontainers `postgres:16-alpine` activates automatically in CI and whenever Docker Desktop is running.
2. **Document Storage Backend:** Phase 2 uses local filesystem storage (`tn.storage.local-dir`) behind authenticated `DocumentController` download checks; an S3/MinIO adapter can be plugged into `DocumentService` for multi-instance production deployments.
3. **Platform Admin Role Bootstrapping:** `user_platform_roles` stores platform reviewer/super-admin assignments in PostgreSQL; production deployments should seed the initial platform admin via a secure migration/CLI rather than self-registration.
4. **3D Studio WebGL Viewport Verification Scope:** Automated Vitest unit and UI tests (`studio.test.tsx` and `design-engine.test.ts`) verify parametric geometry math, unit conversions, locks, snapping, undo/redo, toolbar/inspector/BOQ/version controls, and the 2D SVG floor plan; interactive WebGL `<Canvas>` pointer raycasting (TransformControls mouse drag in Chromium) and live Playwright E2E sweeps against running servers remain to be executed in headless/headed browser CI.
5. **Indicative Planning Scope Only:** 3D model geometry and derived BOQ outputs are indicative planning estimates and must not be represented as certified structural or architectural engineering deliverables.
6. **Playwright E2E & Next.js CVE Patch:** Upgrading `next@15.3.3` (CVE-2025-66478) and completing Construction Execution, 3D-to-procurement BOQ push, and B2C property/leasing/payment workflows remain pending.
