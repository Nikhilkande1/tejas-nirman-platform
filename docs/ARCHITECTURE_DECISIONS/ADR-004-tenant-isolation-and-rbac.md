# ADR-004: Server-Side Sessions, Tenant Isolation & RBAC

**Status:** Accepted  
**Date:** 2026-12-04

## Context
The legacy frontend fell back to mock logins in `localStorage` and backend controllers lacked tenant/resource ownership checks.

## Decision
- Authenticate via server-issued `HttpOnly; SameSite=Lax` cookies backed by rotating hashed refresh sessions in `user_sessions`.
- Enforce organization and project permissions server-side on every endpoint and query using a `TenantContext` + permission evaluator.
- Write immutable `audit_events` for all sensitive state transitions.

## Consequences
- Eliminates fake client logins and cross-tenant IDOR vulnerabilities.
- Explicit tenant-isolation integration tests verify Org A cannot read/update/delete Org B data.
