# ADR-003: PostgreSQL 16 with Flyway Migrations (No `ddl-auto` in Production)

**Status:** Accepted  
**Date:** 2026-12-04

## Context
The legacy prototype used `spring.jpa.hibernate.ddl-auto=update` with no migration history, risking silent schema drift and data loss.

## Decision
- Use **PostgreSQL 16** as the single relational database.
- Manage every schema change through versioned **Flyway** SQL migrations (`V1__...`, `V2__...`).
- Configure Hibernate with `spring.jpa.hibernate.ddl-auto=validate`.
- Use `NUMERIC(19, 4)` for all monetary values and `NUMERIC(16, 4)` for quantities.

## Consequences
- Deterministic schema evolution across local dev, Testcontainers CI, staging, and production.
- Entities and migrations are verified on every test startup.
