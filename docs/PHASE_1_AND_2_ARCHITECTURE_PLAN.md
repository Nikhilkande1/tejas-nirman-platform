# Tejas Nirman — Phase 1 & Phase 2 Architecture Assessment & Implementation Plan

**Branch:** `feature/complete-construction-boq-and-banking`  
**Base Commit:** `7a6c3ad` (from `stabilization/phase-1-foundation`)  
**Date:** 2026-12-05  

---

## 1. Existing Architecture Assessment

Tejas Nirman runs as a modular-monolith polyglot platform:
- **Frontend (`apps/web`, `@tejas-nirman/ui`, `@tejas-nirman/contracts`, `@tejas-nirman/design-engine`):** Next.js `15.3.3` App Router with React 19, TypeScript, Tailwind CSS, React Query, React Hook Form + Zod, Three.js (`@react-three/fiber` / `@react-three/drei`), and Lucide icons. Next.js proxies `/api/v1/*` to Spring Boot (`TN_API_INTERNAL_URL`). Recharts is not yet installed (tracked for Phase 5 cost visualization charts).
- **Backend (`apps/api`):** Java 21 LTS, Spring Boot `3.4.5`, stateless HTTP-only cookie + Bearer JWT authentication (`JwtTokenService`, `CookieJwtAuthenticationFilter`), `TenantAuthorizationService` & `PlatformAuthorizationService`, PostgreSQL 16 + Flyway (`V1`–`V13`) + Hibernate `ddl-auto: validate`, `SensitiveDataCipher` (AES-256-GCM), `AuthRateLimitFilter`, and local storage `DocumentService`.
- **Database Schema (`V1`–`V13`):** Covers users/sessions/orgs/RBAC (`V1`, `V3`, `V4`), files/audit/notifications (`V2`), suppliers/categories/UOMs/products/variants/price lists/warehouses/inventory (`V5`), projects/BOQs/RFQs/quotations/approvals/POs/deliveries/inspections/invoices (`V6`), 3D design studio & sync (`V7`, `V8`), enquiries & Hyderabad seed (`V9`), implementation tracking (`V10`), B2C marketplace/properties/business directory/consent-backed finance loans (`V11`, `V12`), and enquiry isolation + customer project linking + server payment ledger (`V13`).

## 2. Reusable Components and Services

- **Auth, Tenancy & Security:** `AuthService`, `TenantAuthorizationService`, `PlatformAuthorizationService`, `AuditService`, `DocumentService`, `SensitiveDataCipher`, `AuthRateLimitFilter`.
- **Construction & Procurement Core:** `ProjectService`, `ProcurementService`, `QuotationService`, `PurchaseOrderService`, `FulfilmentService`, `SupplierService`, `CatalogService`, `InventoryService`, `PaymentService`.
- **Design & Geometry Core:** `DesignService`, `DesignBoqSyncService`, `packages/design-engine` (`units.ts`, `geometry.ts`, `boq.ts`, `validation.ts`), plus `@tejas-nirman/ui` glassmorphic components and `@tejas-nirman/contracts`.
- **Marketplace & Finance Skeleton:** `MarketplaceService` (verified business profiles, properties, materials showcase) and `FinanceService` (consent capture, encrypted sensitive payload, partner assignments, loan status history).

## 3. Missing Database Entities (Mapped for Phased Rollout)

- **Phase 2 (`V14` — Implemented now):** `conversion_units`, `boq_formula_versions`, `material_consumption_rules`, `masonry_unit_specs`, plus missing `MM`, `CM`, `M`, `FT`, `INCH`, `CFT`, `BRICK`, `ROLL` rows in `units_of_measure`.
- **Phase 3 (Complete Project Configuration & BOQ Measurements):** `construction_project_configs` / `project_floors`, `project_rooms`, `building_openings`, `structural_bbs_elements`, `boq_measurements`, `labour_rates`, `equipment_rates`, `wastage_rules` extending `projects` and `boq_items`.
- **Phase 4 (Supplier & Manufacturer Marketplace):** `manufacturers`, `manufacturer_products`, `market_rates` (Hyderabad & India corridor tracking with verification status), `supplier_delivery_terms`, landed-cost rate breakdowns.
- **Phase 5 & 6 (Estimates & Banking Reports):** `construction_estimates`, `estimate_versions`, `estimate_line_items`, `bank_partners` / `bank_loan_products` (extending `finance_partners` / `finance_products`), `loan_documents`, `document_access_logs` (expiring signed download audit), and PDF report metadata.
- **Phase 7 (Stage-wise Execution):** `project_stage_budgets` (17 residential stages with planned vs actual cost, PO links, completion %, disbursement status) and `project_actual_costs`.

## 4. Calculation Engine Architecture

- **Authoritative Backend Engine (`com.tejasnirman.calculation`):** Pure `BigDecimal` math (never floating-point currency or quantity drift) backed by versioned DB tables (`conversion_units`, `boq_formula_versions`, `material_consumption_rules`, `masonry_unit_specs`).
- **Domain Calculators:**
  1. `UnitConversionService`: lossless conversions across `MM`, `CM`, `M`, `INCH`, `FT`, `RFT`, `SQM`, `SQFT`, `CUM`, `CFT`, `LITRE`.
  2. Earthwork Excavation & Backfill (`L × W × D × count`, net backfill minus permanent foundation displacement).
  3. Concrete Mix Ingredients (`Dry = Wet × 1.54`, ratio splits for nominal mixes `1:1.5:3` etc., bags via `1.226 CFT` & `50 kg`; explicitly flags structural RCC as requiring engineer-approved design mix).
  4. Steel Bar Bending Schedule (`D² / 162 × cutting_length_m × bar_count`, diameter subtotals 6–32 mm, binding wire allowance).
  5. Brickwork & Blockwork + Mortar (`NetWallVol / nominal_unit_vol` using manufacturer mm dimensions + joint thickness; deducts door/window openings; computes `Mortar = Masonry − Total actual brick volume` with cement/sand ratio split).
  6. Plastering, Putty, Paint (`(NetArea / coverage) × coats`) & Tile Count (`NetArea × (1 + wastage%) / tileAreaSqM`, supporting 300×300 to 1200×1200+ mm).
- **Frontend Sync:** `packages/design-engine/src/units.ts` mirrors lossless UI formatting while calling Spring Boot endpoints as the single source of truth.

## 5. Supplier & Manufacturer Marketplace Architecture

- Builds directly atop existing `supplier_profiles`, `products`, `product_variants`, `price_lists`, `price_list_items`, `inventory_balances`, and `rfqs`/`quotations` (`V5`, `V6`), plus `business_profiles` (`V11`).
- Separates **Manufacturer** (brand specs, dimensions in mm, technical datasheets, list/bulk pricing, distributor coverage) from **Supplier / Dealer** (GSTIN, delivery radius, city serviceability, stock availability, lead time, transport & unloading fee).
- Adds a Landed Cost Comparator (`productPrice + transport + loading + GST`) per BOQ specification—explicitly disallowing comparison of mismatched specs and labelling sample rates vs real supplier quotes.

## 6. Banking Integration Architecture

- Extends existing consent-backed `FinanceService` + `SensitiveDataCipher` (`V11`, `V12`) instead of replacing it.
- Introduces date-stamped `bank_loan_products` eligibility criteria, explicit `customer_consents` verification prior to sharing, server-generated **Bank-Ready Project Cost Reports** (PDF/HTML download distinguishing indicative vs supplier-quoted vs engineer-approved figures with non-certified disclaimer), time-limited signed document links with `document_access_logs`, and strict bank workflow state transitions (`DRAFT` -> `CUSTOMER_CONSENT_RECEIVED` -> `SUBMITTED_TO_BANK` -> `UNDER_BANK_REVIEW` -> partner-driven outcome; zero automatic approval).

## 7. Phased Implementation Plan

- **Phase 1 (Current):** Repository audit, branch `feature/complete-construction-boq-and-banking`, architecture & migration blueprint.
- **Phase 2 (Implemented now):** Flyway `V14`, `com.tejasnirman.calculation` unit conversion & measurement/material calculation APIs, `packages/design-engine` unit extensions, `/app/boq-calculator` live UI, and comprehensive unit + integration calculation tests (including 1,000 sqft, 1,500 sqft, 3,000 sqft G+1, and 5,000 sqft scenario coverage).
- **Phase 3:** Full Home Configuration Wizard (floors, rooms, openings, BBS upload) & complete Category A–M BOQ item ledger + persistence (`V15`).
- **Phase 4:** Manufacturer profiles, Hyderabad live/sample market rate engine, multi-supplier landed-cost comparator, and quotation revision versions (`V16`).
- **Phase 5:** 3-tier Estimation Engine (Basic / Detailed BOQ / Supplier-Quoted), estimate versioning, Recharts cost breakdown charts, and PDF export (`V17`).
- **Phase 6:** Bank Partner Portal expansion, bank-ready Construction Project Report PDF generator, time-limited signed document links & access logging (`V18`).
- **Phase 7:** 17-stage construction execution budget tracking (planned vs actual vs bank disbursement) & reconciliation links (`V19`).
- **Phase 8:** Security regression suite, Playwright full-browser E2E, CI verification & deployment guide.
