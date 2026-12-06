# Tejas Nirman — Database & Schema Gap Analysis (`PostgreSQL 14+` & `Flyway`)

**Baseline Audited:** `V1` through `V15` (`105` SQL tables validated against `101` JPA `@Entity` classes with `spring.jpa.hibernate.ddl-auto: validate`).
**Standards Verified Across Existing Schema:**
- `UUID` primary keys on core tables.
- Monetary & financial values strictly modeled as PostgreSQL `NUMERIC(19,4)` / `NUMERIC(16,2)` / `NUMERIC(14,2)` and Java `BigDecimal`.
- All timestamps strictly `TIMESTAMPTZ` (UTC via Hibernate `jdbc.time_zone: UTC`) and dates `DATE`.
- Explicit UOM foreign keys (`units_of_measure.code`) and integer millimetre coordinates (`*_mm`) for 3D geometry.
- Optimistic locking (`version` columns) on mutable transactional roots (`users`, `organizations`, `projects`, `boqs`, `rfqs`, `quotations`, `purchase_orders`, `supplier_invoices`, `design_projects`, `inventory_balances`, `payment_orders`, `implementation_projects`, `implementation_tasks`).

---

## 1. Existing Schema Coverage (`V1`–`V15` = 105 Tables)

| Migration | Tables Created | Domain Ownership | Notes |
|---|---|---|---|
| `V1` | 14 tables (`cities`, `users`, `user_profiles`, `user_sessions`, `password_reset_tokens`, `organizations`, `organization_branches`, `roles`, `permissions`, `role_permissions`, `organization_memberships`, `organization_teams`, `team_memberships`, `organization_invitations`) | Identity, Tenancy & RBAC | Complete; `role_permissions` mapped via `@JoinTable`. |
| `V2` | 4 tables (`audit_events`, `outbox_events`, `idempotency_keys`, `notifications`) | Infrastructure | `outbox_events` & `idempotency_keys` have **no JPA entities/usage** (payment idempotency currently lives on `payment_orders.idempotency_key`). |
| `V3`–`V4` | 2 new tables (`user_platform_roles`, `files`) + seeded cities/permissions/roles | Platform Roles & Binary Files | `files` acts as polymorphic store cleanly across modules. |
| `V5` | 12 tables (`supplier_profiles`, `supplier_applications`, `supplier_documents`, `supplier_reviews`, `categories`, `units_of_measure`, `products`, `product_variants`, `price_lists`, `price_list_items`, `warehouses`, `inventory_balances`) | Supplier Onboarding, Catalog & Warehouses | Solid base; `price_lists` lacks `state_code` / `locality` / `brand` / `grade` granularity; `inventory_balances` lacks `reorder_threshold`. |
| `V6` | 18 tables (`projects`, `boqs`, `boq_sections`, `boq_items`, `rfqs`, `rfq_items`, `rfq_invitations`, `quotations`, `quotation_items`, `approval_workflows`, `approval_requests`, `approval_steps`, `purchase_orders`, `purchase_order_items`, `deliveries`, `delivery_items`, `inspections`, `supplier_invoices`) | Projects & End-to-End Procurement | `approval_workflows` is **unused** by Java services; `deliveries` lacks outbound shipment/logistics & return/credit-note models. |
| `V7`–`V8` | 7 tables (`design_projects`, `design_floors`, `design_layers`, `design_components`, `design_rooms`, `design_versions`, `design_boq_sync_logs`) | Parametric 3D Studio & Takeoff Sync | Clean separation between editable parameters and render geometry (`snapshot_json`, `constraints_json`, `quantity_metadata_json`). |
| `V9` | 1 table (`customer_enquiries`) + pilot seed data | Enquiries & Pilot Dataset | Extended in `V13` (`requester_user_id`, `assigned_organization_id`, `linked_project_id`). |
| `V10` | 17 tables (`implementation_*`) | Internal Project Control Center | Tracks software development roadmap; does not overlap with client `projects`. |
| `V11`–`V12` | 15 tables (`home_design_styles`, `home_designs`, `properties`, `property_enquiries`, `business_categories`, `business_profiles`, `business_verification_documents`, `construction_service_offerings`, `finance_partners`, `finance_products`, `customer_consents`, `loan_enquiries`, `loan_enquiry_status_history`, `finance_partner_assignments`, `loan_calculator_scenarios`) | B2C Marketplace, Properties, Business Network & Finance | `loan_enquiries` stores `encrypted_sensitive_payload` (`V12`) *alongside* plaintext sensitive columns; `loan_enquiries` lacks nullable FK to `project_id`/`property_id`. |
| `V13` | 2 tables (`payment_orders`, `payment_transactions`) | Idempotent Payment Ledger | Clean immutable transaction log + unique `idempotency_key` + `provider_event_id`. |
| `V14` | 4 tables (`conversion_units`, `boq_formula_versions`, `material_consumption_rules`, `masonry_unit_specs`) | BOQ Calculation Rules | Needs rules for labour rates, equipment rental, waterproofing, MEP, contingency & contractor fee percentages. |
| `V15` | 9 tables (`service_categories`, `service_subcategories`, `services`, `service_variants`, `service_bom_templates`, `service_suppliers`, `service_enquiries`, `project_service_selections`, `service_reviews`) | 24-Category Home Construction & Vastu Services | Complete; needs `design_component_type` hint column if tighter 3D studio mapping is required. |

---

## 2. Schema & Integrity Deficiencies in Existing Tables

1. **Unused Tables (`3` standalone tables):** `outbox_events` (`V2`), `idempotency_keys` (`V2`), and `approval_workflows` (`V6`). Wire `outbox_events` and `approval_workflows` in Phase A instead of creating new notification-queue or threshold tables.
2. **Duplicate Sensitive PII Storage (`loan_enquiries`, `V11`/`V12`):** `applicant_phone`, `monthly_income_range`, `existing_emi_range`, and `credit_score_range` remain readable plaintext columns even though `encrypted_sensitive_payload` was added in `V12`. Need decrypt helper in `SensitiveDataCipher`, masked DTOs where appropriate, and migration cleanup once finance partner UI moves to decrypted authorized views.
3. **Regional Pricing & Stock Gaps (`V5`):** `price_lists` supports only `city_id`; add `state_code`, `locality_zone`, `brand_name`, `material_grade`, and transport-zone surcharge rules; add `reorder_threshold NUMERIC(16,4)` on `inventory_balances`.
4. **Estimate vs. Quoted vs. Approved Cost Lineage (`boqs` / `projects`):** Add explicit `estimate_stage` / cost comparison snapshot support or `project_budget_snapshots` so baseline BOQ estimate vs supplier-quoted vs approved PO vs actual invoiced spend variance is queryable cleanly without recomputing ad hoc.
5. **Missing Cross-Domain Links:** `loan_enquiries` should optionally reference `project_id` and `property_id` (`UUID` nullable FKs); `properties` should support owner `owner_user_id` & `organization_id` consistently beyond `listed_by_org_id`.

---

## 3. Planned Incremental Flyway Schema Extensions (`V16+`)

| Target Phase | Migration Group | Proposed New Tables & Alterations (Do Not Duplicate Existing Tables) |
|---|---|---|
| **Phase A** | Procurement, Regional Pricing & Hardening | **Alter:** `price_lists` (`state_code`, `locality_name`), `product_variants` (`brand`, `grade`), `inventory_balances` (`reorder_threshold`), `loan_enquiries` (`project_id`, `property_id`), `customer_enquiries` (enforce org visibility index). **New:** `transport_rate_cards`, `supplier_sla_metrics`, `project_cost_snapshots`. |
| **Phase B** | Engineering, Approvals & Construction Execution | `project_sites` (1:1 `projects`), `soil_and_survey_records`, `engineering_drawings`, `engineering_drawing_revisions` (state machine `DRAFT->ARCHIVED`), `municipal_permits`, `project_wbs_tasks` (self-FK parent/dependency, dates, progress %, assignee), `daily_site_logs`, `daily_site_photos` (FK `files`), `material_consumption_logs`, `project_change_requests`, `project_handover_records`. |
| **Phase B/E** | Legal, Contracts & Quality/Warranty | `contracts`, `contract_versions`, `contract_parties`, `contract_checklists`, `quality_checklists`, `quality_inspection_items`, `snag_defects`, `warranty_certificates`, `amc_contracts`, `service_appointments`. |
| **Phase D** | Property Rental & Finance Disbursements | `tenancy_leases`, `rent_schedules`, `rent_payments`, `move_inspections`, `insurance_referrals`, `loan_disbursement_tranches`, `loan_document_requests`. |
| **Phase E** | Logistics, Workforce/Safety, CRM & Governance | `shipments`, `shipment_events` (`Pending->Accepted`), `return_requests`, `credit_notes`, `delivery_disputes`, `workforce_workers`, `labour_attendance`, `site_equipment`, `safety_incidents`, `safety_checklists`, `crm_threads`, `crm_messages`, `support_tickets`, `consultation_appointments`, `dispute_cases`, `refund_requests`, `fraud_reports`. |
| **Phase E/F** | Future Gated Community (Feature-Flagged) | `communities`, `community_units`, `community_residents`, `community_announcements`, `amenity_bookings`, `visitor_passes`. |


---

## 4. Day-One Schema Extensions Identified (V16+ Additions)
- **Project & Role Tenancy:** `organization_departments`, `project_members` (per-project consultant/architect/engineer RBAC separate from org membership), `organizations.cin`.
- **BOQ Ledger & Accounting:** `boq_quantity_ledger` (tracking all 7 states: `estimated`, `approved`, `ordered`, `delivered`, `consumed`, `wasted`, `remaining`), `measurement_books`, `ra_bills`, `accounts_chart`, `accounting_ledger_entries`, `supplier_contracts`.
- **Jurisdiction, Auth & SaaS:** `jurisdiction_rule_sets` (BIS NBC / GHMC / HMDA configurable rules), `saas_plans`, `tenant_subscriptions`, `usage_records`; activate dormant `users.mfa_enabled` & `user_profiles.preferred_locale` (`en-IN`, `te-IN`, `hi-IN`).
