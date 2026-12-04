# Known Limitations — Tejas Nirman

**Last Updated:** 2026-12-04 (Phase 1)

1. **Docker Daemon Not Running Locally:** Docker Desktop Linux Engine was stopped on the host during Phase 1 verification, so `PostgresTestBase` executed backend integration tests against real PostgreSQL `14.15` via EmbeddedPostgres rather than Docker Testcontainers `postgres:16-alpine` (which activates automatically in CI or when Docker Desktop is running).
2. **Playwright E2E Browser Tests:** Not yet executed against live running Next.js + Spring Boot servers; scheduled alongside E2E suite setup.
3. **Security Advisory Notice on Next.js `15.3.3`:** `npm install` flagged `next@15.3.3` (CVE-2025-66478); upgrading to the latest patched Next.js 15.x release is recommended before staging deployment.
4. **Password Reset & Invitation Delivery:** In `dev`/`test` (`tn.security.expose-dev-tokens=true`), reset and invitation tokens are logged and returned as dev preview fields for verification; production SMTP/SMS dispatch adapters are pending notification worker wiring (`tn.security.expose-dev-tokens=false` by default in `application.yml`).
5. **Remaining Business Modules:** Supplier onboarding, catalog/procurement, construction management, parametric 3D studio, and B2C modules are not yet implemented.
