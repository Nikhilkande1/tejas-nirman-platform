# ADR-002: Modular Monolith in Java 21 LTS + Spring Boot

**Status:** Accepted  
**Date:** 2026-12-04

## Context
The domain spans 20+ bounded contexts (identity, organizations, supplier onboarding, procurement, construction, parametric 3D persistence, payments, audit). Splitting into microservices early creates distributed transaction complexity and deployment overhead.

## Decision
Build `apps/api` as a **Spring Boot 3.4 modular monolith** targeting **Java 21 LTS** (`<maven.compiler.release>21</maven.compiler.release>`), organized by strict domain module packages (`com.tejasnirman.<module>`) with internal DTO boundaries and a transactional `outbox_events` table.

## Consequences
- Strong ACID transactions across BOQ, approval, PO, and audit writes.
- Clear extraction seams via module service interfaces and outbox events if scale later requires splitting a module.
- Because `mvn` is not pre-installed globally on the host and JDK 23 is installed locally, `apps/api` ships Maven Wrapper and sets compiler release `21`, while Docker/CI pin Eclipse Temurin 21 LTS.
