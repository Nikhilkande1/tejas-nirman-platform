# Database Design & Flyway Migration Plan — Tejas Nirman

**Engine:** PostgreSQL 16  
**Migration Tool:** Flyway (`apps/api/src/main/resources/db/migration`)  
**Hibernate Mode:** `spring.jpa.hibernate.ddl-auto=validate` (zero automatic schema generation)

---

## 1. Core Modeling Principles

1. **UUID Primary Keys (`UUID` / `gen_random_uuid()`):** Prevents sequential ID enumeration across tenants.
2. **Explicit Multi-Tenant Scoping:** Every organization-owned table includes `organization_id UUID NOT NULL REFERENCES organizations(id)` with composite indexes `(organization_id, id)` and `(organization_id, created_at DESC)`.
3. **Monetary & Quantity Precision:**
   - Money: `NUMERIC(19, 4)` + explicit `currency CHAR(3) DEFAULT 'INR'`.
   - Parametric 3D dimensions: `INTEGER` or `NUMERIC(14, 2)` in **canonical millimetres (mm)**.
   - BOQ / takeoff quantities: `NUMERIC(16, 4)` + `uom_code VARCHAR(16)`.
4. **Optimistic Locking & Audit Metadata:** Mutable domain tables include `version BIGINT NOT NULL DEFAULT 0`, `created_at TIMESTAMPTZ NOT NULL`, `updated_at TIMESTAMPTZ NOT NULL`, `created_by UUID`, `updated_by UUID`.
5. **Selective JSONB:** Used only for genuinely variable versioned parametric component attributes (`design_components.properties_json`, `audit_events.metadata_json`, `webhook_events.payload_json`)—never as a substitute for relational tables.

---

## 2. Domain Schema Overview

### Group A: Identity, Tenancy & Authorization (`V1__identity_tenancy_rbac.sql`)
- `cities` (id, name, state_code, country_code, is_pilot, is_active) — Hyderabad, Telangana seeded in pilot seed migration.
- `users` (id, email UNIQUE, password_hash, full_name, phone, status, mfa_enabled, mfa_secret_encrypted, email_verified_at, last_login_at)
- `user_profiles` (user_id PK/FK, avatar_file_id, preferred_locale, preferred_unit_system)
- `user_sessions` (id, user_id FK, refresh_token_hash UNIQUE, ip_address, user_agent, expires_at, revoked_at)
- `password_reset_tokens` (id, user_id FK, token_hash UNIQUE, expires_at, used_at)
- `organizations` (id, name, slug UNIQUE, org_type, gstin, pan, status, primary_city_id FK)
- `organization_branches` (id, organization_id FK, name, city_id FK, address_line1, address_line2, pincode, is_headquarters)
- `addresses` (id, organization_id FK nullable, city_id FK, line1, line2, landmark, pincode, latitude, longitude)
- `roles` (id, scope ['PLATFORM' | 'ORGANIZATION' | 'PROJECT'], code UNIQUE, name, description, is_system)
- `permissions` (id, code UNIQUE, module, description)
- `role_permissions` (role_id FK, permission_id FK, PRIMARY KEY (role_id, permission_id))
- `organization_memberships` (id, organization_id FK, user_id FK, role_id FK, status, joined_at, UNIQUE (organization_id, user_id))
- `organization_invitations` (id, organization_id FK, email, role_id FK, token_hash UNIQUE, invited_by FK, status, expires_at)

### Group B: Documents, Audit, Outbox, Idempotency & Notifications (`V2__platform_infrastructure.sql`)
- `files` (id, organization_id FK nullable, owner_user_id FK, storage_key UNIQUE, original_filename, content_type, byte_size, sha256_checksum, visibility ['PRIVATE'|'ORG'|'PLATFORM_ADMIN'|'PUBLIC'], scan_status)
- `audit_events` (id, organization_id nullable, actor_user_id nullable, action, resource_type, resource_id, before_state_json, after_state_json, ip_address, trace_id, created_at)
- `outbox_events` (id, aggregate_type, aggregate_id, event_type, payload_json, status, retry_count, next_attempt_at, created_at, processed_at)
- `idempotency_keys` (id, actor_user_id, organization_id nullable, idempotency_key, request_hash, response_status, response_body_json, expires_at, UNIQUE (actor_user_id, idempotency_key))
- `notifications` (id, user_id FK, organization_id FK nullable, channel, title, body, link_url, read_at, created_at)

### Group C: Manual Supplier Onboarding (`V3__supplier_onboarding.sql`)
- `supplier_profiles` (id, organization_id UNIQUE FK, legal_name, trade_name, gstin, pan, primary_city_id FK, onboarding_status ['DRAFT'|'SUBMITTED'|'UNDER_REVIEW'|'CORRECTIONS_REQUIRED'|'APPROVED'|'REJECTED'|'SUSPENDED'], approved_at, approved_by FK)
- `supplier_applications` (id, supplier_profile_id FK, version_num, status, submitted_by FK, submitted_at, current_reviewer_id FK, summary_notes)
- `supplier_documents` (id, supplier_application_id FK, document_type, file_id FK, verification_status, reviewer_note)
- `supplier_reviews` (id, supplier_application_id FK, reviewer_user_id FK, decision ['REQUEST_CORRECTIONS'|'APPROVE'|'REJECT'], checklist_json, comments, decided_at)

### Group D: Catalog & Inventory (`V4__catalog_inventory.sql`)
- `categories` (id, parent_id FK nullable, slug UNIQUE, name, default_hsn_code, is_active)
- `units_of_measure` (code PK, name, dimension_type)
- `products` (id, supplier_profile_id FK, category_id FK, sku, name, description, uom_code FK, gst_rate, status ['DRAFT'|'PUBLISHED'|'ARCHIVED'], version)
- `product_variants` (id, product_id FK, variant_sku, attributes_json, unit_price, min_order_qty, lead_time_days, is_active)
- `price_lists` (id, supplier_profile_id FK, city_id FK nullable, name, valid_from, valid_to, is_active)
- `price_list_items` (id, price_list_id FK, product_variant_id FK, unit_price, bulk_threshold_qty, bulk_unit_price)
- `warehouses` (id, supplier_profile_id FK, city_id FK, name, address_id FK)
- `inventory_balances` (id, warehouse_id FK, product_variant_id FK, available_qty, reserved_qty, updated_at, UNIQUE (warehouse_id, product_variant_id))

### Group E: Construction Management (`V5__construction_projects.sql`)
- `projects` (id, organization_id FK, code, name, city_id FK, status, start_date, target_end_date, total_budget, actual_spend, version)
- `project_sites` (id, project_id FK, organization_id FK, name, address_id FK, plot_area_sq_m, geo_boundary_json)
- `project_memberships` (id, project_id FK, organization_id FK, user_id FK, project_role_id FK, UNIQUE (project_id, user_id))
- `project_phases` (id, project_id FK, organization_id FK, name, sequence_order, start_date, end_date, status, budget_allocated)
- `project_milestones` (id, project_phase_id FK, organization_id FK, title, due_date, completed_at, status)
- `project_tasks` (id, project_id FK, project_phase_id FK, organization_id FK, title, description, assignee_user_id FK, priority, status, due_date, version)
- `site_daily_logs` (id, project_id FK, organization_id FK, log_date, author_user_id FK, weather, labor_count, summary, issues_noted)
- `site_log_attachments` (id, site_daily_log_id FK, file_id FK)
- `project_budgets` (id, project_id FK, organization_id FK, cost_code, title, budgeted_amount, committed_amount, actual_amount, version)

### Group F: End-to-End Procurement (`V6__procurement_boq_rfq_po_fulfilment.sql`)
- `boqs` (id, project_id FK, organization_id FK, title, version_number, status ['DRAFT'|'LOCKED'|'SUPERSEDED'], source_design_version_id nullable, version)
- `boq_sections` (id, boq_id FK, organization_id FK, code, title, sort_order)
- `boq_items` (id, boq_section_id FK, organization_id FK, item_code, description, category_id FK, uom_code FK, estimated_qty, wastage_percent, target_unit_rate, source_component_refs_json, is_estimate)
- `rfqs` (id, project_id FK, organization_id FK, boq_id FK, rfq_number UNIQUE, title, submission_deadline, status, created_by FK, version)
- `rfq_items` (id, rfq_id FK, boq_item_id FK, description, uom_code FK, requested_qty)
- `rfq_invitations` (id, rfq_id FK, supplier_profile_id FK, status, invited_at, responded_at, UNIQUE (rfq_id, supplier_profile_id))
- `quotations` (id, rfq_id FK, supplier_profile_id FK, organization_id FK, quote_number, valid_until, lead_time_days, subtotal_amount, tax_amount, shipping_amount, total_amount, status, submitted_at, version)
- `quotation_items` (id, quotation_id FK, rfq_item_id FK, product_variant_id FK nullable, unit_price, tax_rate, quoted_qty, line_total, remarks)
- `approval_workflows` (id, organization_id FK, name, min_amount, max_amount, required_approver_role_id FK, is_active)
- `approval_requests` (id, organization_id FK, resource_type, resource_id, requested_by FK, amount, status, current_step, version)
- `approval_steps` (id, approval_request_id FK, step_order, approver_user_id FK, delegated_from_user_id FK nullable, decision, comments, decided_at)
- `purchase_orders` (id, organization_id FK, project_id FK, quotation_id FK nullable, supplier_profile_id FK, po_number UNIQUE, revision_number, approval_request_id FK, status ['DRAFT'|'PENDING_APPROVAL'|'APPROVED'|'ISSUED'|'PARTIALLY_DELIVERED'|'COMPLETED'|'CANCELLED'], subtotal, tax_amount, shipping_amount, total_amount, issued_at, version)
- `purchase_order_items` (id, purchase_order_id FK, boq_item_id FK nullable, product_variant_id FK nullable, description, uom_code FK, ordered_qty, received_qty, rejected_qty, unit_price, tax_rate, line_total)
- `deliveries` (id, purchase_order_id FK, organization_id FK, delivery_note_number, received_by FK, received_at, status)
- `delivery_items` (id, delivery_id FK, purchase_order_item_id FK, delivered_qty, accepted_qty, rejected_qty, rejection_reason)
- `inspections` (id, delivery_id FK, organization_id FK, inspector_user_id FK, status ['PASSED'|'PARTIAL'|'FAILED'], notes, inspected_at)
- `supplier_invoices` (id, purchase_order_id FK, supplier_profile_id FK, organization_id FK, invoice_number, invoice_date, subtotal, tax_amount, total_amount, reconciliation_status ['SUBMITTED'|'MATCHED'|'DISCREPANCY'|'APPROVED_FOR_PAYMENT'|'PAID'], file_id FK nullable, version)

### Group G: Parametric 3D Design Engine (`V7__parametric_3d_designs.sql`)
- `design_projects` (id, organization_id FK, project_id FK nullable, owner_user_id FK, title, plot_width_mm, plot_depth_mm, schema_version, current_version_id nullable, status, version)
- `design_floors` (id, design_project_id FK, organization_id FK, name, level_index, elevation_mm, floor_to_floor_height_mm, slab_thickness_mm)
- `design_layers` (id, design_project_id FK, organization_id FK, layer_key, name, parent_layer_id FK nullable, sort_order, is_visible, is_locked)
- `design_materials` (id, code UNIQUE, name, category, surface_finish, color_hex, roughness, metalness, mapped_catalog_category_id FK nullable)
- `design_components` (id, design_project_id FK, organization_id FK, floor_id FK, layer_id FK, component_type, schema_version, pos_x_mm, pos_y_mm, pos_z_mm, rot_x_deg, rot_y_deg, rot_z_deg, width_mm, height_mm, depth_mm, material_id FK nullable, is_visible, is_locked, constraints_json, quantity_metadata_json, properties_json)
- `design_rooms` (id, design_project_id FK, floor_id FK, name, room_type, boundary_polygon_mm_json, area_sq_mm, floor_material_id FK nullable, wall_finish_material_id FK nullable)
- `design_openings` (id, design_project_id FK, host_wall_component_id FK, opening_type ['DOOR'|'WINDOW'|'VENT'], offset_along_wall_mm, sill_height_mm, width_mm, height_mm)
- `design_versions` (id, design_project_id FK, organization_id FK, version_number, label, snapshot_json, created_by FK, created_at)
- `design_exports` (id, design_project_id FK, design_version_id FK, export_format ['GLTF'|'JSON'|'BOQ_CSV'|'PDF_SPEC'], file_id FK, created_by FK, created_at)

### Group H: B2C Expansion, Payments & Webhooks (`V8__b2c_properties_leasing_finance_payments.sql`)
- `properties` (id, organization_id FK nullable, owner_user_id FK, city_id FK, title, property_type, identity_verified_at, document_reviewed_at, legal_due_diligence_status ['NOT_STARTED'|'IN_PROGRESS'|'INDEPENDENTLY_VERIFIED'], listing_status, asking_price)
- `leases` (id, property_id FK, landlord_user_id FK, lease_type, monthly_rent, security_deposit, occupancy_status, is_active)
- `finance_partners` (id, name, partner_type ['BANK'|'NBFC'], regulatory_registration_no, min_indicative_rate, max_indicative_rate, disclaimer_text, is_active)
- `finance_referrals` (id, user_id FK, finance_partner_id FK, property_id FK nullable, requested_amount, consent_recorded_at, status ['REFERRED'|'CONTACTED'|'CLOSED'])
- `payments` (id, organization_id FK nullable, payer_user_id FK, provider, provider_order_id UNIQUE, amount, currency, status ['CREATED'|'PENDING'|'CAPTURED'|'FAILED'|'REFUNDED'], reference_type, reference_id, version)
- `webhook_events` (id, provider, event_id, event_type, signature_verified, payload_json, processing_status, processed_at, UNIQUE (provider, event_id))
