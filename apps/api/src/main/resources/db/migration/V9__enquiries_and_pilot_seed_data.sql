-- V9: Customer Requirements & Enquiries Table + Hyderabad Pilot Seed Data

CREATE TABLE customer_enquiries (
    id UUID PRIMARY KEY,
    reference_code VARCHAR(32) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    company_name VARCHAR(160),
    email VARCHAR(180) NOT NULL,
    phone VARCHAR(24) NOT NULL,
    city_name VARCHAR(80) NOT NULL,
    enquiry_type VARCHAR(48) NOT NULL,
    plot_size_sqft VARCHAR(60),
    budget_range VARCHAR(80),
    requirements_text TEXT NOT NULL,
    preferred_contact_window VARCHAR(80),
    status VARCHAR(24) NOT NULL DEFAULT 'NEW',
    follow_up_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_customer_enquiries_status_created ON customer_enquiries(status, created_at DESC);

-- Password for all seeded demo accounts: TejasDemo@123! (BCrypt strength 12)
INSERT INTO users (id, email, password_hash, full_name, phone, status, email_verified_at) VALUES
('90000000-0000-4000-8000-000000000001', 'builder@deccanhomes.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Vikram Aditya Rao', '9849011223', 'ACTIVE', NOW()),
('90000000-0000-4000-8000-000000000002', 'qs@deccanhomes.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Sneha Kulkarni', '9849011224', 'ACTIVE', NOW()),
('90000000-0000-4000-8000-000000000003', 'sales@telanganacements.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Ramesh Naidu', '9849022334', 'ACTIVE', NOW()),
('90000000-0000-4000-8000-000000000004', 'sales@deccanfixtures.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Meera Deshpande', '9849033445', 'ACTIVE', NOW()),
('90000000-0000-4000-8000-000000000005', 'kyc@kaveritiles.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Prakash Reddy', '9849044556', 'ACTIVE', NOW()),
('90000000-0000-4000-8000-000000000006', 'reviewer@tejasnirman.in', '$2a$12$4PxdPkiz5UoBJc7WL/lyx.NoXdgjk9YacrrW6p1ixeJXWctfYHmVa', 'Ananya Sharma (Reviewer)', '9849055667', 'ACTIVE', NOW());

INSERT INTO user_profiles (user_id, preferred_locale, preferred_unit_system) VALUES
('90000000-0000-4000-8000-000000000001', 'en-IN', 'METRIC_MM'),
('90000000-0000-4000-8000-000000000002', 'en-IN', 'METRIC_MM'),
('90000000-0000-4000-8000-000000000003', 'en-IN', 'METRIC_MM'),
('90000000-0000-4000-8000-000000000004', 'en-IN', 'METRIC_MM'),
('90000000-0000-4000-8000-000000000005', 'en-IN', 'METRIC_MM'),
('90000000-0000-4000-8000-000000000006', 'en-IN', 'METRIC_MM');

INSERT INTO user_platform_roles (user_id, role_code) VALUES
('90000000-0000-4000-8000-000000000006', 'PLATFORM_ADMIN'),
('90000000-0000-4000-8000-000000000006', 'SUPPLIER_REVIEWER');

-- Organizations (Hyderabad Pilot)
INSERT INTO organizations (id, name, slug, org_type, gstin, pan, status, primary_city_id) VALUES
('91000000-0000-4000-8000-000000000001', 'Deccan Skyline Infra Pvt Ltd', 'deccan-skyline-infra', 'BUILDER_DEVELOPER', '36AAACD4821F1Z9', 'AAACD4821F', 'ACTIVE', '11111111-1111-4111-8111-111111111001'),
('91000000-0000-4000-8000-000000000002', 'Telangana UltraBuild Supplies Pvt Ltd', 'telangana-ultrabuild', 'SUPPLIER', '36AAACT7712H1Z3', 'AAACT7712H', 'ACTIVE', '11111111-1111-4111-8111-111111111001'),
('91000000-0000-4000-8000-000000000003', 'Deccan Architectural Fixtures LLP', 'deccan-arch-fixtures', 'SUPPLIER', '36AABFD3391K1Z8', 'AABFD3391K', 'ACTIVE', '11111111-1111-4111-8111-111111111001'),
('91000000-0000-4000-8000-000000000004', 'Kaveri Tiles & Granite Works', 'kaveri-tiles-granite', 'SUPPLIER', '36AAACK9182M1Z2', 'AAACK9182M', 'ACTIVE', '11111111-1111-4111-8111-111111111001'),
('91000000-0000-4000-8000-000000000005', 'Tejas Nirman Operations', 'tejas-nirman-ops', 'ENTERPRISE_BUYER', '36AAACT0001A1Z5', 'AAACT0001A', 'ACTIVE', '11111111-1111-4111-8111-111111111001');

INSERT INTO organization_branches (id, organization_id, name, city_id, address_line1, address_line2, pincode, is_headquarters) VALUES
('92000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'Banjara Hills HQ', '11111111-1111-4111-8111-111111111001', 'Plot 42, Road No 12, Banjara Hills', 'Near KBR Park Gate', '500034', TRUE),
('92000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', 'Kokapet Site Office', '11111111-1111-4111-8111-111111111001', 'Survey 88, Kokapet Neopolis Phase II', 'Outer Ring Road Exit 1', '500075', FALSE),
('92000000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000002', 'Patancheru Industrial HQ', '11111111-1111-4111-8111-111111111001', 'IDA Patancheru Phase II, NH-65', NULL, '502319', TRUE),
('92000000-0000-4000-8000-000000000004', '91000000-0000-4000-8000-000000000003', 'Uppal Experience Center', '11111111-1111-4111-8111-111111111001', 'Plot 14, IDA Uppal', NULL, '500039', TRUE),
('92000000-0000-4000-8000-000000000005', '91000000-0000-4000-8000-000000000004', 'Kukatpally Stone Yard', '11111111-1111-4111-8111-111111111001', 'Sanath Nagar Industrial Estate', NULL, '500018', TRUE),
('92000000-0000-4000-8000-000000000006', '91000000-0000-4000-8000-000000000005', 'Tejas Nirman HQ', '11111111-1111-4111-8111-111111111001', 'Plot 19, Road No 12, Banjara Hills', NULL, '500034', TRUE);

INSERT INTO organization_memberships (id, organization_id, user_id, role_id, status) VALUES
('93000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '90000000-0000-4000-8000-000000000001', '33333333-3333-4333-8333-333333330001', 'ACTIVE'),
('93000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', '90000000-0000-4000-8000-000000000002', '33333333-3333-4333-8333-333333330004', 'ACTIVE'),
('93000000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000002', '90000000-0000-4000-8000-000000000003', '33333333-3333-4333-8333-333333330001', 'ACTIVE'),
('93000000-0000-4000-8000-000000000004', '91000000-0000-4000-8000-000000000003', '90000000-0000-4000-8000-000000000004', '33333333-3333-4333-8333-333333330001', 'ACTIVE'),
('93000000-0000-4000-8000-000000000005', '91000000-0000-4000-8000-000000000004', '90000000-0000-4000-8000-000000000005', '33333333-3333-4333-8333-333333330001', 'ACTIVE'),
('93000000-0000-4000-8000-000000000006', '91000000-0000-4000-8000-000000000005', '90000000-0000-4000-8000-000000000006', '33333333-3333-4333-8333-333333330001', 'ACTIVE');

INSERT INTO organization_teams (id, organization_id, name, description) VALUES
('94000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'Structural & QS Team', 'Quantity takeoffs, BOQ governance, and Kokapet villa execution'),
('94000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', 'Procurement & Vendor Desk', 'RFQs, comparative quotes, and purchase order issuance');

INSERT INTO team_memberships (team_id, organization_id, user_id) VALUES
('94000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '90000000-0000-4000-8000-000000000001'),
('94000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '90000000-0000-4000-8000-000000000002');

-- Approved Suppliers (2) + Pending Manual Review Supplier (1)
INSERT INTO supplier_profiles (
    id, organization_id, legal_name, trade_name, gstin, pan, primary_city_id,
    contact_email, contact_phone, description, onboarding_status, approved_at, approved_by_user_id
) VALUES
(
    '95000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000002',
    'Telangana UltraBuild Supplies Pvt Ltd', 'Telangana UltraBuild', '36AAACT7712H1Z3', 'AAACT7712H',
    '11111111-1111-4111-8111-111111111001', 'sales@telanganacements.in', '9849022334',
    'Bulk OPC 53 cement, AAC autoclaved blocks, and Fe-550D structural steel across Hyderabad.',
    'APPROVED', NOW(), '90000000-0000-4000-8000-000000000006'
),
(
    '95000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000003',
    'Deccan Architectural Fixtures LLP', 'Deccan Fixtures', '36AABFD3391K1Z8', 'AABFD3391K',
    '11111111-1111-4111-8111-111111111001', 'sales@deccanfixtures.in', '9849033445',
    'Vitreous sanitaryware, modular electrical switchgear, and seasoned Burma teak door frames.',
    'APPROVED', NOW(), '90000000-0000-4000-8000-000000000006'
),
(
    '95000000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000004',
    'Kaveri Tiles & Granite Works', 'Kaveri Surfaces', '36AAACK9182M1Z2', 'AAACK9182M',
    '11111111-1111-4111-8111-111111111001', 'kyc@kaveritiles.in', '9849044556',
    'Double-charged vitrified flooring, Tandur stone, and Italian marble cladding supplier awaiting KYC review.',
    'SUBMITTED', NULL, NULL
);

INSERT INTO supplier_applications (id, supplier_profile_id, version_num, status, submitted_by_user_id, summary_notes) VALUES
('95100000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', 1, 'APPROVED', '90000000-0000-4000-8000-000000000003', 'Verified Hyderabad wholesale depot and GST compliance.'),
('95100000-0000-4000-8000-000000000002', '95000000-0000-4000-8000-000000000002', 1, 'APPROVED', '90000000-0000-4000-8000-000000000004', 'Verified architectural hardware & fixture distribution docs.'),
('95100000-0000-4000-8000-000000000003', '95000000-0000-4000-8000-000000000003', 1, 'SUBMITTED', '90000000-0000-4000-8000-000000000005', 'Submitted GST certificate and Kukatpally stone yard address for manual onboarding check.');

-- Published Catalog Products, Variants, Price Lists, Warehouses & Inventory
INSERT INTO products (id, supplier_profile_id, category_id, sku, name, description, uom_code, gst_rate, status) VALUES
('96000000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', '44444444-4444-4444-8444-444444440001', 'OPC53-ULTR-50KG', 'UltraBuild OPC 53 Grade Cement (50kg)', 'High-strength ordinary portland cement for slabs and RCC columns', 'BAG', 28.00, 'PUBLISHED'),
('96000000-0000-4000-8000-000000000002', '95000000-0000-4000-8000-000000000001', '44444444-4444-4444-8444-444444440004', 'AAC-HYD-200MM', 'Telangana Aerocon AAC Block (600x200x200mm)', 'Lightweight autoclaved aerated concrete masonry blocks for exterior walls', 'SQM', 18.00, 'PUBLISHED'),
('96000000-0000-4000-8000-000000000003', '95000000-0000-4000-8000-000000000001', '44444444-4444-4444-8444-444444440002', 'TMT-FE550D-12MM', 'Fe-550D Earthquake-Grade TMT Rebar (12mm)', 'Thermo-mechanically treated structural reinforcement steel bars', 'TON', 18.00, 'PUBLISHED'),
('96000000-0000-4000-8000-000000000004', '95000000-0000-4000-8000-000000000002', '44444444-4444-4444-8444-444444440006', 'SAN-WC-CONCEAL', 'Deccan Solo Concealed Cistern Sanitary Set', 'Wall-hung vitreous ceramic WC with soft-close seat and concealed tank', 'UNIT', 18.00, 'PUBLISHED'),
('96000000-0000-4000-8000-000000000005', '95000000-0000-4000-8000-000000000002', '44444444-4444-4444-8444-444444440007', 'ELEC-12WAY-DB', 'Modular 12-Way Double-Door RCCB Distribution Box', 'Pre-wired residential distribution board with surge protection', 'UNIT', 18.00, 'PUBLISHED'),
('96000000-0000-4000-8000-000000000006', '95000000-0000-4000-8000-000000000002', '44444444-4444-4444-8444-444444440009', 'DOOR-TEAK-1100', 'Seasoned Burma Teak Main Entrance Door Set', 'Kiln-seasoned solid teak door shutter with engineered frame', 'UNIT', 18.00, 'PUBLISHED');

INSERT INTO product_variants (id, product_id, variant_sku, attributes_json, unit_price, min_order_qty, lead_time_days, is_active) VALUES
('96100000-0000-4000-8000-000000000001', '96000000-0000-4000-8000-000000000001', 'OPC53-50KG-PALLET', '{"weightKg":50,"grade":"53"}', 415.00, 50.0000, 2, TRUE),
('96100000-0000-4000-8000-000000000002', '96000000-0000-4000-8000-000000000002', 'AAC-200MM-STD', '{"thicknessMm":200,"density":"600kg/m3"}', 1420.00, 10.0000, 2, TRUE),
('96100000-0000-4000-8000-000000000003', '96000000-0000-4000-8000-000000000003', 'TMT-12MM-BEND', '{"diameterMm":12,"grade":"Fe-550D"}', 58500.00, 1.0000, 3, TRUE),
('96100000-0000-4000-8000-000000000004', '96000000-0000-4000-8000-000000000004', 'SAN-WC-WHITE', '{"finish":"Glossy Ceramic White"}', 12400.00, 1.0000, 4, TRUE),
('96100000-0000-4000-8000-000000000005', '96000000-0000-4000-8000-000000000005', 'ELEC-12W-METAL', '{"ways":12,"ipRating":"IP43"}', 6100.00, 1.0000, 2, TRUE),
('96100000-0000-4000-8000-000000000006', '96000000-0000-4000-8000-000000000006', 'DOOR-TEAK-NAT', '{"widthMm":1100,"heightMm":2150}', 27800.00, 1.0000, 7, TRUE);

INSERT INTO warehouses (id, supplier_profile_id, city_id, name, address_line1, pincode) VALUES
('96200000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111001', 'Patancheru Heavy Materials Depot', 'Plot 8, IDA Patancheru, NH-65', '502319'),
('96200000-0000-4000-8000-000000000002', '95000000-0000-4000-8000-000000000002', '11111111-1111-4111-8111-111111111001', 'Uppal Architectural Fulfillment Hub', 'Plot 14, IDA Uppal', '500039');

INSERT INTO inventory_balances (id, warehouse_id, product_variant_id, available_qty, reserved_qty) VALUES
('96300000-0000-4000-8000-000000000001', '96200000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000001', 4500.0000, 200.0000),
('96300000-0000-4000-8000-000000000002', '96200000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000002', 1850.0000, 120.0000),
('96300000-0000-4000-8000-000000000003', '96200000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000003', 65.0000, 5.0000),
('96300000-0000-4000-8000-000000000004', '96200000-0000-4000-8000-000000000002', '96100000-0000-4000-8000-000000000004', 140.0000, 4.0000),
('96300000-0000-4000-8000-000000000005', '96200000-0000-4000-8000-000000000002', '96100000-0000-4000-8000-000000000005', 210.0000, 6.0000),
('96300000-0000-4000-8000-000000000006', '96200000-0000-4000-8000-000000000002', '96100000-0000-4000-8000-000000000006', 45.0000, 2.0000);

INSERT INTO price_lists (id, supplier_profile_id, city_id, name, valid_from, is_active) VALUES
('96400000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111001', 'Hyderabad Q4 Enterprise Rate Card', CURRENT_DATE, TRUE);

INSERT INTO price_list_items (id, price_list_id, product_variant_id, unit_price, bulk_threshold_qty, bulk_unit_price) VALUES
('96500000-0000-4000-8000-000000000001', '96400000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000001', 415.00, 500.0000, 398.00),
('96500000-0000-4000-8000-000000000002', '96400000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000002', 1420.00, 200.0000, 1360.00);

-- Sample Construction Projects (Deccan Skyline Infra Pvt Ltd)
INSERT INTO projects (id, organization_id, code, name, city_id, site_address, status, total_budget, actual_spend) VALUES
('97000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'HYD-JUB-101', 'Jubilee Ridge G+1 Villa', '11111111-1111-4111-8111-111111111001', 'Plot 42, Road No 12, Jubilee Hills, Hyderabad', 'ACTIVE', 24000000.0000, 1850000.0000),
('97000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', 'HYD-GCH-202', 'Gachibowli Commercial Annex', '11111111-1111-4111-8111-111111111001', 'Survey 112, Financial District, Gachibowli', 'PLANNING', 48000000.0000, 0.0000);

-- Sample Parametric 3D House Design Linked to Jubilee Ridge G+1 Villa
INSERT INTO design_projects (id, organization_id, project_id, owner_user_id, title, plot_width_mm, plot_depth_mm, grid_spacing_mm, snap_enabled, grid_visible, schema_version, current_version_number, status) VALUES
('98000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '97000000-0000-4000-8000-000000000001', '90000000-0000-4000-8000-000000000001', 'Jubilee Ridge G+1 Parametric Villa', 12000, 15000, 500, TRUE, TRUE, 1, 1, 'ACTIVE');

INSERT INTO design_floors (id, design_project_id, client_key, name, level_index, elevation_mm, floor_to_floor_height_mm, slab_thickness_mm) VALUES
('98100000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', 'floor-ground-0', 'Ground Floor', 0, 0, 3200, 150),
('98100000-0000-4000-8000-000000000002', '98000000-0000-4000-8000-000000000001', 'floor-first-1', 'First Floor', 1, 3200, 3200, 150);

INSERT INTO design_layers (id, design_project_id, layer_key, name, parent_layer_key, sort_order, is_visible, is_locked) VALUES
('98200000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', 'plot_boundary', 'Plot Boundary', NULL, 1, TRUE, FALSE),
('98200000-0000-4000-8000-000000000002', '98000000-0000-4000-8000-000000000001', 'floors', 'Floors', NULL, 2, TRUE, FALSE),
('98200000-0000-4000-8000-000000000003', '98000000-0000-4000-8000-000000000001', 'columns', 'Columns', 'floors', 3, TRUE, FALSE),
('98200000-0000-4000-8000-000000000004', '98000000-0000-4000-8000-000000000001', 'slabs', 'Slabs', 'floors', 4, TRUE, FALSE),
('98200000-0000-4000-8000-000000000005', '98000000-0000-4000-8000-000000000001', 'external_walls', 'External Walls', 'floors', 5, TRUE, FALSE),
('98200000-0000-4000-8000-000000000006', '98000000-0000-4000-8000-000000000001', 'internal_partitions', 'Internal Partitions', 'floors', 6, TRUE, FALSE),
('98200000-0000-4000-8000-000000000007', '98000000-0000-4000-8000-000000000001', 'doors', 'Doors', 'floors', 7, TRUE, FALSE),
('98200000-0000-4000-8000-000000000008', '98000000-0000-4000-8000-000000000001', 'windows', 'Windows', 'floors', 8, TRUE, FALSE),
('98200000-0000-4000-8000-000000000009', '98000000-0000-4000-8000-000000000001', 'plumbing', 'Plumbing Components', 'floors', 9, TRUE, FALSE),
('98200000-0000-4000-8000-000000000010', '98000000-0000-4000-8000-000000000001', 'electrical', 'Electrical Components', 'floors', 10, TRUE, FALSE);

INSERT INTO design_components (
    id, design_project_id, client_key, floor_client_key, layer_key, component_type, name,
    pos_x_mm, pos_y_mm, pos_z_mm, rot_x_deg, rot_y_deg, rot_z_deg, width_mm, height_mm, depth_mm,
    material_id, is_visible, is_locked, schema_version, constraints_json, quantity_metadata_json
) VALUES
('98300000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', 'slab-ground-01', 'floor-ground-0', 'slabs', 'SLAB', 'Ground Plinth Slab', 0, -150, 0, 0, 0, 0, 8000, 150, 9000, 'mat_concrete_m25', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":3,"mappedCatalogCategorySlug":"cement-concrete","mappedCatalogProductId":"96000000-0000-4000-8000-000000000001","mappedCatalogProductName":"UltraBuild OPC 53 Grade Cement (50kg)"}'),
('98300000-0000-4000-8000-000000000002', '98000000-0000-4000-8000-000000000001', 'wall-front-01', 'floor-ground-0', 'external_walls', 'WALL', 'South Front Wall', 0, 0, 4500, 0, 0, 0, 8000, 3050, 230, 'mat_aac_block', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":5,"mappedCatalogCategorySlug":"masonry-blocks","mappedCatalogProductId":"96000000-0000-4000-8000-000000000002","mappedCatalogProductName":"Telangana Aerocon AAC Block (600x200x200mm)"}'),
('98300000-0000-4000-8000-000000000003', '98000000-0000-4000-8000-000000000001', 'wall-back-01', 'floor-ground-0', 'external_walls', 'WALL', 'North Rear Wall', 0, 0, -4500, 0, 0, 0, 8000, 3050, 230, 'mat_aac_block', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":5,"mappedCatalogCategorySlug":"masonry-blocks","mappedCatalogProductId":"96000000-0000-4000-8000-000000000002","mappedCatalogProductName":"Telangana Aerocon AAC Block (600x200x200mm)"}'),
('98300000-0000-4000-8000-000000000004', '98000000-0000-4000-8000-000000000001', 'wall-left-01', 'floor-ground-0', 'external_walls', 'WALL', 'West Side Wall', -4000, 0, 0, 0, 90, 0, 9000, 3050, 230, 'mat_aac_block', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":5}'),
('98300000-0000-4000-8000-000000000005', '98000000-0000-4000-8000-000000000001', 'wall-right-01', 'floor-ground-0', 'external_walls', 'WALL', 'East Side Wall', 4000, 0, 0, 0, 90, 0, 9000, 3050, 230, 'mat_aac_block', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":5}'),
('98300000-0000-4000-8000-000000000006', '98000000-0000-4000-8000-000000000001', 'wall-part-01', 'floor-ground-0', 'internal_partitions', 'PARTITION_WALL', 'Living / Bedroom Partition', 0, 0, 0, 0, 0, 0, 7770, 3050, 115, 'mat_aac_block', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":5}'),
('98300000-0000-4000-8000-000000000007', '98000000-0000-4000-8000-000000000001', 'door-main-01', 'floor-ground-0', 'doors', 'DOOR', 'Main Teak Entrance Door', -2000, 0, 4500, 0, 0, 0, 1100, 2150, 260, 'mat_teak_wood', TRUE, FALSE, 1, '{"hostWallId":"wall-front-01","offsetAlongWallMm":1450,"sillHeightMm":0}', '{"wastagePercent":0,"mappedCatalogProductId":"96000000-0000-4000-8000-000000000006","mappedCatalogProductName":"Seasoned Burma Teak Main Entrance Door Set"}'),
('98300000-0000-4000-8000-000000000008', '98000000-0000-4000-8000-000000000001', 'win-front-01', 'floor-ground-0', 'windows', 'WINDOW', 'Living Room Bay Window', 1500, 900, 4500, 0, 0, 0, 1800, 1200, 260, 'mat_tempered_glass', TRUE, FALSE, 1, '{"hostWallId":"wall-front-01","offsetAlongWallMm":4600,"sillHeightMm":900}', '{"wastagePercent":0}'),
('98300000-0000-4000-8000-000000000009', '98000000-0000-4000-8000-000000000001', 'fix-wc-01', 'floor-ground-0', 'plumbing', 'FIXTURE', 'Plumbing & Sanitary Fixture', 2500, 0, -2500, 0, 0, 0, 650, 800, 550, 'mat_sanitary_ceramic', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":2,"mappedCatalogCategorySlug":"plumbing-sanitary","mappedCatalogProductId":"96000000-0000-4000-8000-000000000004","mappedCatalogProductName":"Deccan Solo Concealed Cistern Sanitary Set","unitOverride":"UNIT"}'),
('98300000-0000-4000-8000-000000000010', '98000000-0000-4000-8000-000000000001', 'fix-db-01', 'floor-ground-0', 'electrical', 'FIXTURE', 'Electrical DB & Switchgear Fixture', -3300, 1200, 1500, 0, 0, 0, 500, 650, 180, 'mat_electrical_kit', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":2,"mappedCatalogCategorySlug":"electrical-conduits","mappedCatalogProductId":"96000000-0000-4000-8000-000000000005","mappedCatalogProductName":"Modular 12-Way Double-Door RCCB Distribution Box","unitOverride":"UNIT"}'),
('98300000-0000-4000-8000-000000000011', '98000000-0000-4000-8000-000000000001', 'slab-first-01', 'floor-first-1', 'slabs', 'SLAB', 'First Floor Roof Slab', 0, -150, 0, 0, 0, 0, 8000, 150, 9000, 'mat_concrete_m25', TRUE, FALSE, 1, '{"attachedToFloorElevation":true}', '{"wastagePercent":3}');

INSERT INTO design_rooms (id, design_project_id, client_key, floor_client_key, name, room_type, x_mm, z_mm, width_mm, depth_mm, area_sq_mm, floor_material_id, wall_finish_material_id) VALUES
('98400000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', 'room-living', 'floor-ground-0', 'Living & Dining Hall', 'LIVING', 0, 2250, 7770, 4270, 33177900, 'mat_vitrified_tile', 'mat_exterior_stucco'),
('98400000-0000-4000-8000-000000000002', '98000000-0000-4000-8000-000000000001', 'room-master', 'floor-ground-0', 'Master Bedroom', 'BEDROOM', 0, -2250, 7770, 4270, 33177900, 'mat_vitrified_tile', 'mat_exterior_stucco');

INSERT INTO design_versions (id, design_project_id, organization_id, version_number, label, snapshot_json, created_by_user_id) VALUES
('98500000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 1, 'Jubilee Ridge G+1 Baseline', '{"title":"Jubilee Ridge G+1 Parametric Villa","schemaVersion":1,"plotWidthMm":12000,"plotDepthMm":15000,"gridSpacingMm":500,"snapEnabled":true,"gridVisible":true,"floors":[{"id":"floor-ground-0","name":"Ground Floor","levelIndex":0,"elevationMm":0,"floorToFloorHeightMm":3200,"slabThicknessMm":150},{"id":"floor-first-1","name":"First Floor","levelIndex":1,"elevationMm":3200,"floorToFloorHeightMm":3200,"slabThicknessMm":150}],"layers":[{"id":"layer-plot_boundary","layerKey":"plot_boundary","name":"Plot Boundary","parentLayerKey":null,"sortOrder":1,"visible":true,"locked":false},{"id":"layer-floors","layerKey":"floors","name":"Floors","parentLayerKey":null,"sortOrder":2,"visible":true,"locked":false},{"id":"layer-slabs","layerKey":"slabs","name":"Slabs","parentLayerKey":"floors","sortOrder":4,"visible":true,"locked":false},{"id":"layer-external_walls","layerKey":"external_walls","name":"External Walls","parentLayerKey":"floors","sortOrder":5,"visible":true,"locked":false},{"id":"layer-doors","layerKey":"doors","name":"Doors","parentLayerKey":"floors","sortOrder":7,"visible":true,"locked":false}],"components":[{"id":"slab-ground-01","name":"Ground Plinth Slab","componentType":"SLAB","layerKey":"slabs","floorId":"floor-ground-0","positionMm":{"x":0,"y":-150,"z":0},"rotationDeg":{"x":0,"y":0,"z":0},"dimensionsMm":{"width":8000,"height":150,"depth":9000},"materialId":"mat_concrete_m25","visible":true,"locked":false,"schemaVersion":1,"constraints":{"attachedToFloorElevation":true},"quantityMetadata":{"wastagePercent":3}},{"id":"wall-front-01","name":"South Front Wall","componentType":"WALL","layerKey":"external_walls","floorId":"floor-ground-0","positionMm":{"x":0,"y":0,"z":4500},"rotationDeg":{"x":0,"y":0,"z":0},"dimensionsMm":{"width":8000,"height":3050,"depth":230},"materialId":"mat_aac_block","visible":true,"locked":false,"schemaVersion":1,"constraints":{"attachedToFloorElevation":true},"quantityMetadata":{"wastagePercent":5}}],"rooms":[{"id":"room-living","floorId":"floor-ground-0","name":"Living & Dining Hall","roomType":"LIVING","xMm":0,"zMm":2250,"widthMm":7770,"depthMm":4270,"areaSqMm":33177900,"floorMaterialId":"mat_vitrified_tile","wallFinishMaterialId":"mat_exterior_stucco"}]}', '90000000-0000-4000-8000-000000000001');

-- Synced Indicative BOQ v1 + Open RFQ for Jubilee Ridge G+1 Villa
INSERT INTO boqs (id, project_id, organization_id, title, version_number, status, notes, created_by_user_id, source_design_id, source_design_version_number) VALUES
('99000000-0000-4000-8000-000000000001', '97000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'Jubilee Ridge G+1 — 3D Takeoff BOQ', 1, 'DRAFT', 'Indicative estimate only — synced from 3D Design v1 (INITIAL_TAKEOFF). Not certified architectural or structural engineering deliverables.', '90000000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001', 1);

INSERT INTO boq_sections (id, boq_id, organization_id, code, title, sort_order) VALUES
('99100000-0000-4000-8000-000000000001', '99000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'SEC-MAS', 'Masonry & Partitions', 1),
('99100000-0000-4000-8000-000000000002', '99000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'SEC-FIX', 'Configured Fixtures', 2);

INSERT INTO boq_items (id, boq_section_id, organization_id, item_code, description, category_id, uom_code, estimated_qty, wastage_percent, target_unit_rate, is_estimate, source_component_key, mapped_product_id) VALUES
('99200000-0000-4000-8000-000000000001', '99100000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'DES-001', 'Net AAC Block Masonry (Indicative Estimate — Design v1)', '44444444-4444-4444-8444-444444440004', 'SQM', 129.0100, 5.00, 1420.00, TRUE, 'masonry', '96000000-0000-4000-8000-000000000002'),
('99200000-0000-4000-8000-000000000002', '99100000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', 'DES-002', 'Sanitary & Electrical Fixtures Package (Indicative — Design v1)', '44444444-4444-4444-8444-444444440006', 'UNIT', 2.0400, 2.00, 12400.00, TRUE, 'fixture-plumbing', '96000000-0000-4000-8000-000000000004');

INSERT INTO rfqs (id, project_id, organization_id, boq_id, rfq_number, title, submission_deadline, status, created_by_user_id, source_design_id) VALUES
('99300000-0000-4000-8000-000000000001', '97000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '99000000-0000-4000-8000-000000000001', 'RFQ-HYD-1001', 'Jubilee Ridge AAC Masonry Batch 1', NOW() + INTERVAL '14 days', 'OPEN', '90000000-0000-4000-8000-000000000001', '98000000-0000-4000-8000-000000000001');

INSERT INTO rfq_items (id, rfq_id, boq_item_id, description, uom_code, requested_qty) VALUES
('99400000-0000-4000-8000-000000000001', '99300000-0000-4000-8000-000000000001', '99200000-0000-4000-8000-000000000001', 'Net AAC Block Masonry (Indicative Estimate — Design v1)', 'SQM', 129.0100);

INSERT INTO rfq_invitations (id, rfq_id, supplier_profile_id, status) VALUES
('99500000-0000-4000-8000-000000000001', '99300000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', 'INVITED');

-- Sample Customer Requirements & Enquiries (Hyderabad, Bengaluru, Pune)
INSERT INTO customer_enquiries (
    id, reference_code, full_name, company_name, email, phone, city_name,
    enquiry_type, plot_size_sqft, budget_range, requirements_text, preferred_contact_window, status, follow_up_notes
) VALUES
(
    '99600000-0000-4000-8000-000000000001', 'ENQ-HYD-1001', 'Srinivas Chaitanya', 'Chaitanya Infra Projects',
    'srinivas@chaitanyainfra.in', '9848012345', 'Hyderabad', 'B2B_PROCUREMENT',
    '4800 sq ft (60x80)', 'INR 1.8 Cr - 2.5 Cr',
    'Require monthly bulk rate contract for OPC 53 cement (3,000 bags), Fe-550D steel (42 tons), and 200mm AAC blocks delivered to Tellapur site.',
    '10:00 AM - 1:00 PM IST', 'IN_PROGRESS', 'Assigned to Hyderabad Procurement Desk; RFQ template prepared.'
),
(
    '99600000-0000-4000-8000-000000000002', 'ENQ-HYD-1002', 'Kavitha Menon', 'Menon Studio & Homes',
    'kavitha.menon@menonhomes.in', '9849054321', 'Hyderabad', 'DESIGN_3D_CONSULTATION',
    '2400 sq ft (40x60)', 'INR 95 Lakhs - 1.3 Cr',
    'Looking for parametric G+2 duplex layout in Nallagandla with rooftop solar array, east-facing entrance, and initial 3D-to-BOQ cost takeoff.',
    '4:00 PM - 6:30 PM IST', 'NEW', NULL
),
(
    '99600000-0000-4000-8000-000000000003', 'ENQ-BLR-1003', 'Arjun Gowda', 'Nandi ReadyMix & Aggregates',
    'arjun@nandireadymix.in', '9845098765', 'Bengaluru', 'SUPPLIER_PARTNERSHIP',
    'N/A (Batching Plant)', 'Enterprise Supplier',
    'Interested in onboarding as a verified Ready-Mix Concrete M25/M30 supplier covering Whitefield and Sarjapur corridors.',
    '11:00 AM - 3:00 PM IST', 'CONTACTED', 'Requested GSTIN & plant calibration certificates.'
),
(
    '99600000-0000-4000-8000-000000000004', 'ENQ-HYD-1004', 'Farhan Siddiqui', 'Deccan Heritage Renovations',
    'farhan@deccanheritage.in', '9701234567', 'Hyderabad', 'CONSTRUCTION_EXECUTION',
    '3600 sq ft (45x80)', 'INR 1.4 Cr - 1.9 Cr',
    'Multi-branch procurement governance and vendor invoice reconciliation setup for 4 villa plots in Mokila.',
    '2:00 PM - 5:00 PM IST', 'NEW', NULL
);

