# Known Limitations — Tejas Nirman

**Last Updated:** 2026-12-04 (Phases 2 & 3)

1. **Docker Daemon Not Running Locally:** Backend integration tests ran against real PostgreSQL `14.15` via EmbeddedPostgres because Docker Desktop Linux Engine is not running locally; Testcontainers `postgres:16-alpine` activates automatically in CI and whenever Docker Desktop is running.
2. **Document Storage Backend:** Phase 2 uses local filesystem storage (`tn.storage.local-dir`) behind authenticated `DocumentController` download checks; an S3/MinIO adapter can be plugged into `DocumentService` for multi-instance production deployments.
3. **Platform Admin Role Bootstrapping:** `user_platform_roles` stores platform reviewer/super-admin assignments in PostgreSQL; production deployments should seed the initial platform admin via a secure migration/CLI rather than self-registration.
4. **Playwright E2E & Next.js CVE Patch:** Playwright browser tests against live servers and upgrading `next@15.3.3` (CVE-2025-66478) remain open prior to staging release.
5. **Upcoming Phases:** Full Construction Execution (phases, milestones, tasks, daily site logs), Parametric 3D Studio, 3D-to-BOQ integration, and B2C property/leasing/payment workflows remain pending.
