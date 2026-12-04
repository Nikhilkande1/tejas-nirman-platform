# Deployment & Local Operations Runbook — Tejas Nirman

**Last Updated:** 2026-12-04 (Phase 0)

## 1. Prerequisites
- **Node.js:** 22+ LTS or 24.x (`npm 11+`)
- **Java:** 21 LTS (Eclipse Temurin 21 recommended; `<maven.compiler.release>21</maven.compiler.release>`)
- **Docker:** Docker Desktop / Engine (for PostgreSQL 16, Redis 7, MinIO, and Testcontainers)

## 2. Recovery of Legacy v0 Application
The original prototype remains untouched on branch `main` and tag `legacy/v0-baseline`:
```bash
git checkout main
# or inspect any legacy file without switching branches:
git show legacy/v0-baseline:backend/api/pom.xml
```

## 3. Environment Variables (Required Before Runtime — Never Committed)
- `TN_DB_URL` — PostgreSQL JDBC URL (e.g. `jdbc:postgresql://localhost:5432/tejas_nirman`)
- `TN_DB_USERNAME` / `TN_DB_PASSWORD` — PostgreSQL credentials
- `TN_JWT_SECRET` — >= 256-bit secret for signing short-lived access tokens
- `TN_REDIS_HOST` / `TN_REDIS_PORT` — Redis instance for rate limiting & session/cache support
- `TN_STORAGE_ENDPOINT` / `TN_STORAGE_BUCKET` / `TN_STORAGE_ACCESS_KEY` / `TN_STORAGE_SECRET_KEY` — S3-compatible document storage
- `NEXT_PUBLIC_API_URL` / `TN_API_INTERNAL_URL` — Frontend-to-API endpoints

*(Full `infra/docker/docker-compose.yml` and `.env.example` templates are delivered in Phase 1.)*
