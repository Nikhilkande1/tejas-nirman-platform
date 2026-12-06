# 03. Database Blueprint — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0`  
**Engine:** PostgreSQL `14+` | **Migrations:** Flyway (`V1`–`V15`) | **JPA Validation:** `spring.jpa.hibernate.ddl-auto=validate` (`105` tables / `101` `@Entity` classes)

---

## 1. Schema Conventions (Enforced Across All Migrations)
- **Primary Keys:** `UUID` everywhere.
- **Monetary Values:** `NUMERIC(19,4)`, `NUMERIC(16,2)`, or `NUMERIC(14,2)` mapped strictly to Java `BigDecimal`. Never use floating-point columns (`REAL`/`DOUBLE`) for pricing, budgets, taxes, invoices, rent, or EMIs.
- **Measurements & Geometry:** Explicit `uom_code` FK to `units_of_measure(code)`; 3D parametric models use integer millimetre columns (`*_mm`, `area_sq_mm BIGINT`).
- **Timestamps:** `TIMESTAMPTZ` normalized to UTC (`hibernate.jdbc.time_zone: UTC`); calendar dates use `DATE`.
- **Optimistic Concurrency & Audit:** `version BIGINT` on mutable roots; state mutations emit rows into `audit_events`.

---

## 2. Verified Live Schema Inventory (`V1`–`V15` = 105 Tables)

| Domain | Migration(s) | Existing Persisted Tables | Ownership / Isolation Strategy |
|---|---|---|---|
| **Identity & Tenancy** | `V1`, `V4` | `cities`, `users`, `user_profiles`, `user_sessions`, `password_reset_tokens`, `user_platform_roles`, `organizations`, `organization_branches`, `roles`, `permissions`, `role_permissions`, `organization_memberships`, `organization_teams`, `team_memberships`, `organization_invitations` | User-scoped sessions/profile; `organization_id` tenant root + RBAC `role_permissions`. |
| **Platform Infra** | `V2`, `V4` | `audit_events`, `outbox_events` *(unused)*, `idempotency_keys` *(unused)*, `notifications`, `files` | Immutable `audit_events`; `files` gated by `owner_user_id` / `organization_id` / onboarding reviewer role. |
| **Supplier & Catalog** | `V5`, `V11` | `supplier_profiles`, `supplier_applications`, `supplier_documents`, `supplier_reviews`, `categories`, `units_of_measure`, `products`, `product_variants`, `price_lists`, `price_list_items`, `warehouses`, `inventory_balances` | `supplier_profile_id` linked 1:1 to `organizations`; catalog edits gated by `onboarding_status='APPROVED'`. |
| **Projects, BOQ & Procurement** | `V6`, `V9`, `V13`, `V14` | `projects`, `boqs`, `boq_sections`, `boq_items`, `rfqs`, `rfq_items`, `rfq_invitations`, `quotations`, `quotation_items`, `approval_workflows` *(unused)*, `approval_requests`, `approval_steps`, `purchase_orders`, `purchase_order_items`, `deliveries`, `delivery_items`, `inspections`, `supplier_invoices`, `customer_enquiries`, `conversion_units`, `boq_formula_versions`, `material_consumption_rules`, `masonry_unit_specs` | `organization_id` on every buyer root + optional `customer_user_id` on `projects`/`customer_enquiries`. |
| **3D Studio & Takeoff Sync** | `V7`, `V8` | `design_projects`, `design_floors`, `design_layers`, `design_components`, `design_rooms`, `design_versions`, `design_boq_sync_logs` | `organization_id` scoped; editable geometry kept strictly separate from `design_versions.snapshot_json`. |
| **Payments** | `V13` | `payment_orders`, `payment_transactions` | `organization_id` + `project_id` + `invoice_id` + unique `idempotency_key` & `provider_event_id`. |
| **Marketplace, Services & Finance** | `V11`, `V12`, `V15` | `home_design_styles`, `home_designs`, `properties`, `property_enquiries`, `business_categories`, `business_profiles`, `business_verification_documents`, `construction_service_offerings`, `finance_partners`, `finance_products`, `customer_consents`, `loan_enquiries`, `loan_enquiry_status_history`, `finance_partner_assignments`, `loan_calculator_scenarios`, `service_categories`, `service_subcategories`, `services`, `service_variants`, `service_bom_templates`, `service_suppliers`, `service_enquiries`, `project_service_selections`, `service_reviews` | Public catalog read (`is_demo`/`is_sample_data` flagged); `project_service_selections` owned by `organization_id` + `customer_user_id`; `loan_enquiries` gated by `consent_id` + `requester_user_id` / partner org. |
| **Founder Project Control** | `V10` | `implementation_*` (`17` tables: `projects`, `phases`, `modules`, `tasks`, `task_dependencies`, `task_assignees`, `task_comments`, `task_attachments`, `task_checklists`, `milestones`, `blockers`, `risks`, `activity_events`, `sprints`, `sprint_tasks`, `test_results`, `release_gates`) | `organization_id` + `project_control:read|manage` / `PLATFORM_ADMIN`. |

---

## 3. Target Blueprint Extensions (`V16+`)
1. **Tenancy & Pricing Upgrades:** `organization_departments`, `project_members`, `organizations.cin`, `price_lists.state_code/locality_name`, `product_variants.brand/grade`, `inventory_balances.reorder_threshold`, `boq_quantity_ledger` (`7` states).
2. **Engineering & Execution:** `project_sites`, `soil_and_survey_records`, `engineering_drawings`, `engineering_drawing_revisions`, `municipal_permits`, `jurisdiction_rule_sets`, `project_wbs_tasks`, `daily_site_logs`, `daily_site_photos`, `material_consumption_logs`, `project_change_requests`, `measurement_books`, `ra_bills`, `project_handover_records`.
3. **Logistics, Workforce, Quality, Contracts & Accounting:** `supplier_contracts`, `shipments`, `shipment_events`, `return_requests`, `credit_notes`, `delivery_disputes`, `workforce_workers`, `labour_attendance`, `site_equipment`, `safety_checklists`, `safety_incidents`, `quality_checklists`, `snag_defects`, `warranty_certificates`, `amc_contracts`, `contracts`, `contract_versions`, `signature_requests`, `accounts_chart`, `accounting_ledger_entries`.
4. **Property Leasing, Finance, CRM, SaaS & Community:** `tenancy_leases`, `rent_schedules`, `rent_payments`, `move_inspections`, `insurance_referrals`, `loan_disbursement_tranches`, `crm_threads`, `crm_messages`, `support_tickets`, `consultation_appointments`, `dispute_cases`, `refund_requests`, `saas_plans`, `tenant_subscriptions`, `usage_records`, and feature-flagged `community_*` tables.
