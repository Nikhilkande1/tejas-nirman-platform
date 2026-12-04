# Known Limitations — Tejas Nirman

**Last Updated:** 2026-12-04 (Phase 0)

1. **Local Host Tooling Constraints (Discovered in Phase 0):**
   - `mvn` and `gradle` are not pre-installed globally on the Windows workstation; `apps/api` will embed a Maven Wrapper (`mvnw` / `mvnw.cmd`) in Phase 1.
   - Local JDK is `23.0.1`; `apps/api` targets Java 21 LTS (`<maven.compiler.release>21</maven.compiler.release>`), while CI and Docker containers pin Eclipse Temurin 21 LTS.
   - `pnpm` is not pre-installed globally; root monorepo uses native **npm workspaces** (`npm 11.11.0`, `Node v24.14.1`).
   - Docker Desktop Linux Engine (`dockerDesktopLinuxEngine`) was not running during Phase 0 discovery; Testcontainers PostgreSQL tests require Docker Desktop to be started when running locally.
2. **Legacy Code Retirement:**
   - Legacy `frontend/` and `backend/api/` from `main` (`ca44b31`) are preserved in Git (`main` branch and `legacy/v0-baseline` tag) and are not part of the new buildable application.
3. **Domain Features Not Yet Built:**
   - All runtime modules (Phases 1–9) are pending implementation following Phase 0 verification.
