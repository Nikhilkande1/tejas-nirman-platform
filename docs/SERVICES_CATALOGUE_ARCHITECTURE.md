# Tejas Nirman — Complete 24-Category Home Construction & Vastu Luxury Services Architecture

**Branch:** `feature/complete-construction-boq-and-banking`  
**Date:** 2026-12-05  

---

## 1. Repository Audit Summary

- **Navigation Inspection (`apps/web/src/components/public/MarketplaceChrome.tsx`, `apps/web/src/components/AppShell.tsx`):** `MarketplaceHeader` currently exposes 8 top-level links (`/`, `/explore-homes`, `/build-your-home`, `/properties`, `/construction-services`, `/materials`, `/home-loans`, `/business-network`). We will retain this clean single-line header aesthetics while upgrading it into a structured 16-destination navigation system (clean top links + responsive "Services & Luxury Features" mega-menu + full mobile drawer + footer matrix) covering every requested section: Home, Build Your Home, Home Design, 3D Home Customiser, Construction Services, Luxury Home Features, Interiors & Furniture, Smart Home, Swimming Pools & Outdoor, Solar & Energy, Home Improvement, Home Maintenance, Materials Marketplace, Suppliers & Manufacturers, Cost Estimator / BOQ, and Banking & Home Loans.
- **Image Rendering Fix (`apps/web/src/components/ui/SmartImage.tsx`):** Audited and fixed a hydration race where cached images (`img.complete === true`) missed React's `onLoad` callback and stayed at `opacity-0`. `SmartImage` now checks `imgRef.current?.complete` on mount and source changes.
- **Existing Services & Marketplace (`V11`, `MarketplaceController`, `MarketplaceService`):** Existing `construction_service_offerings` holds only 8 basic rows without subcategories, detailed specs, BOM templates, supplier offers, customer enquiries, or Vastu/Vedic archeology context. Existing `business_profiles` & `supplier_profiles` provide verified supplier/manufacturer onboarding (`APPROVED` gating).
- **Existing BOQ Engine (`V14`, `com.tejasnirman.calculation`):** Phase 2 `ConstructionCalculationEngine` and `UnitConversionService` already provide versioned BigDecimal calculations (`MASONRY_BRICK_MORTAR`, `CONCRETE_NOMINAL_MIX`, `STEEL_BBS_WEIGHT`, `EXCAVATION_VOL`, `PLASTER_AREA`, `PAINT_COVERAGE`, `TILE_COUNT`) and `boqs` / `boq_sections` / `boq_items` persistence.

## 2. Reusable Components & Services

- **UI & Design:** `SmartImage`, `PageHeroBanner`, `MarketplaceHeader`, `MarketplaceFooter`, `@tejas-nirman/ui` (`Card`, `Badge`, `Button`, `Alert`, `Input`, `Select`, `Label`, `Skeleton`, `EmptyState`), `EnquiryAndContactSection`, `EnterpriseShell`.
- **Backend Core:** `AuthService`, `TenantAuthorizationService`, `PlatformAuthorizationService`, `AuditService`, `SupplierService`, `MarketplaceService`, `ProcurementService`, `ConstructionCalculationEngine`, `FinanceService`, `PaymentService`.

## 3. Database Architecture (`V15__complete_24_category_services_vastu_catalogue.sql`)

PostgreSQL relational schema using `NUMERIC(19, 4)` decimal pricing (no floats), foreign keys, tenant/ownership fields, and explicit `is_sample_data` labelling:
- `service_categories`: 24 core categories, Vastu zone alignment (`Ishanya NE`, `Agneya SE`, `Nairrutya SW`, `Vayavya NW`, `Brahmasthan Center`, `Uttara N`, `Purva E`), Vedic/archeological design notes, cost classification bucket (`CORE_CONSTRUCTION`, `ESSENTIAL_SERVICES`, `OPTIONAL_UPGRADES`, `LUXURY_FEATURES`, `INTERIOR_FURNISHING`, `EXTERNAL_DEVELOPMENT`, `EQUIPMENT_INSTALLATION`, `MAINTENANCE_CONTRACTS`), image URL, sort order.
- `service_subcategories`: Grouped facets within each category.
- `services`: All 24 categories' services (400+ catalogued offerings) with tier (`STANDARD`, `PREMIUM`, `LUXURY`), Vastu guidance, Vedic archeology principle, duration, warranty, maintenance notes, indicative min/max INR rates, `price_visible`, and `image_url`.
- `service_variants`: Size/capacity/finish configurations per service.
- `service_bom_templates`: Configurable Bill of Materials templates tying Swimming Pools, Elevators, Home Theatres, Solar, Modular Kitchens, HVAC, etc. into `units_of_measure` & `ConstructionCalculationEngine`.
- `service_suppliers`: Links services to approved suppliers/manufacturers (`supplier_profiles`, `business_profiles`) with itemized product price, installation charge, delivery charge, GST rate, warranty, lead time, and `is_verified` / `is_sample_data` indicators.
- `service_enquiries`: Customer quote/site-visit/consultation requests supporting the full 10-state lifecycle (`NEW` through `COMPLETED` / `CANCELLED`), never treating an unaccepted enquiry as a confirmed booking.
- `project_service_selections`: Customer project customisation ledger connecting chosen services, custom dimensions/quantities, and cost buckets to `projects` + dynamic BOQ generation + bank report cost separation.
- `service_reviews`: Moderated reviews (`PENDING` / `APPROVED` / `REJECTED`) restricted to admin approval.

## 4. Service-to-BOQ & Vastu Integration Architecture

- Selecting a service (e.g., Swimming Pool, Home Elevator, Dolby Home Theatre, Rooftop Solar) evaluates its `service_bom_templates` and dimensional parameters (`length x width x depth`, floors served, room area, kW capacity) using `BigDecimal` math to generate itemized BOQ material, labour, and installation lines categorized cleanly into Core vs Luxury/Optional buckets.
- Vastu Shastra & Ancient Indian Archeological Integration (`vastu_guidance`, `vedic_archeology_factor`): Every category highlights traditional *Vastu Vidya* spatial zoning (NE *Ishanya* water bodies/pools/prayer rooms, SE *Agneya* kitchens & solar/power, SW *Nairrutya* heavy master suites & elevators/wardrobes, open sunlit *Brahmasthan* Manduva courtyards, passive thermal stone/lime-plaster breathability) without falsely claiming automated structural certification.

## 5. Banking & Estimate Integration

- Separates project totals into **Core Construction**, **Essential Services**, **Optional Upgrades**, **Luxury Features**, **Interior Furnishing**, **External Development**, **Equipment & Installation**, and **Maintenance Contracts**.
- Reuses `FinanceService` explicit `customer_consents` workflow and encrypted payload handling (`SensitiveDataCipher`), explicitly stating banks independently assess eligibility (particularly for luxury vs core construction items).

## 6. Phased Implementation Plan

- **Phases 1–2 (This Delivery — Foundation, Full 24-Category Database Catalogue, Detail Pages, Search & Filters, Fixed Visual Gallery, Supplier & BOM Links, Navigation Upgrade):**
  - Flyway `V15` creating & seeding all 24 categories, subcategories, services, variants, BOM templates, supplier offers, reviews, enquiries, and project selections.
  - Full Spring Boot `com.tejasnirman.services` module (`Catalog`, `Search & Filters`, `Service Detail`, `BOM Preview`, `Enquiries`, `Project Customisation`, `Admin Catalogue Management`).
  - Upgraded 16-link Mega-Navigation + Dedicated `/services` Landing Page + `/services/category/[slug]` Category Pages + `/services/[slug]` Detail Pages + `/customise-home` Home Customiser & Vastu Configurator + `/admin/services` Admin Console.
- **Follow-on Integration & Testing Verification:** Automated JUnit + MockMvc integration tests (search filters, category counts, service-to-BOQ calculations, enquiry workflow, admin permissions) and Vitest UI suites + full production build verification.
