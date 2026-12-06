-- V16: Phase 1/3 Enhancements — Project Members RBAC, CIN, Regional Pricing, Product Specs, Reorder Thresholds & Full 26 Material Categories

ALTER TABLE organizations ADD COLUMN IF NOT EXISTS cin VARCHAR(30);

CREATE TABLE project_members (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    project_role VARCHAR(40) NOT NULL,
    assigned_by_user_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_project_member UNIQUE (project_id, user_id),
    CONSTRAINT chk_project_member_role CHECK (project_role IN (
        'PROJECT_DIRECTOR', 'ARCHITECT', 'STRUCTURAL_ENGINEER',
        'QUANTITY_SURVEYOR', 'CONTRACTOR', 'SITE_ENGINEER', 'VIEWER'
    )),
    CONSTRAINT chk_project_member_status CHECK (status IN ('ACTIVE', 'REVOKED'))
);
CREATE INDEX idx_project_members_org_proj ON project_members(organization_id, project_id);

ALTER TABLE products ADD COLUMN IF NOT EXISTS brand_name VARCHAR(120);
ALTER TABLE products ADD COLUMN IF NOT EXISTS manufacturer_name VARCHAR(160);
ALTER TABLE products ADD COLUMN IF NOT EXISTS datasheet_url VARCHAR(500);

ALTER TABLE product_variants ADD COLUMN IF NOT EXISTS grade_spec VARCHAR(80);
ALTER TABLE product_variants ADD COLUMN IF NOT EXISTS size_spec VARCHAR(80);
ALTER TABLE product_variants ADD COLUMN IF NOT EXISTS warranty_months INTEGER;

ALTER TABLE price_lists ADD COLUMN IF NOT EXISTS state_code VARCHAR(16) NOT NULL DEFAULT 'TG';
ALTER TABLE price_lists ADD COLUMN IF NOT EXISTS locality_name VARCHAR(120);
ALTER TABLE price_lists ADD COLUMN IF NOT EXISTS transport_charge_per_unit NUMERIC(19, 4) NOT NULL DEFAULT 0.0000;
ALTER TABLE price_lists ADD COLUMN IF NOT EXISTS delivery_eta_days INTEGER NOT NULL DEFAULT 3;

ALTER TABLE inventory_balances ADD COLUMN IF NOT EXISTS reorder_threshold NUMERIC(16, 4) NOT NULL DEFAULT 10.0000;

-- Expand material categories to full 26+ Amazon-style construction & hardware marketplace taxonomy (incl. Fasteners, Hinges, Tools, Safety, MEP)
INSERT INTO categories (id, slug, name, default_hsn_code, is_active) VALUES
('44444444-4444-4444-8444-444444440013', 'timber-plywood', 'Timber, BWR Plywood & Veneers', '4412', TRUE),
('44444444-4444-4444-8444-444444440014', 'paints-coatings', 'Paints, Primers & Wall Putty', '3209', TRUE),
('44444444-4444-4444-8444-444444440015', 'glass-aluminium', 'Architectural Glass & Aluminium Profiles', '7005', TRUE),
('44444444-4444-4444-8444-444444440016', 'doors-windows', 'Engineered Doors, Frames & UPVC Windows', '4418', TRUE),
('44444444-4444-4444-8444-444444440017', 'cables-switches-lighting', 'Cables, Modular Switches, Conduits & Lighting', '8544', TRUE),
('44444444-4444-4444-8444-444444440018', 'pumps-water-tanks', 'Water Pumps, Tanks & Pressure Systems', '8413', TRUE),
('44444444-4444-4444-8444-444444440019', 'waterproofing-chemicals', 'Waterproofing Compounds & Admixtures', '3824', TRUE),
('44444444-4444-4444-8444-444444440020', 'kitchen-interior-hardware', 'Modular Kitchen & Interior Hardware', '8302', TRUE),
('44444444-4444-4444-8444-444444440021', 'furniture-fixtures', 'Bespoke Furniture & Architectural Fixtures', '9403', TRUE),
('44444444-4444-4444-8444-444444440022', 'fasteners-hardware', 'Fasteners: Nuts, Bolts, Screws, Anchors, Washers & Clamps', '7318', TRUE),
('44444444-4444-4444-8444-444444440023', 'hinges-handles-channels', 'Hinges, Door Handles, Brackets & Drawer Channels', '8302', TRUE),
('44444444-4444-4444-8444-444444440024', 'adhesives-sealants', 'Tile Adhesives, Epoxy Grouts & Sealants', '3506', TRUE),
('44444444-4444-4444-8444-444444440025', 'tools-machinery', 'Power Tools, Mixers, Vibrators & Site Machinery', '8205', TRUE),
('44444444-4444-4444-8444-444444440026', 'safety-equipment', 'Site Safety Gear, Helmets, Harnesses & PPE', '6506', TRUE),
('44444444-4444-4444-8444-444444440027', 'solar-energy-equipment', 'Solar Panels, Inverters & Energy Storage', '8541', TRUE),
('44444444-4444-4444-8444-444444440028', 'elevators-vertical-mobility', 'Residential Elevators & Passenger Lifts', '8428', TRUE),
('44444444-4444-4444-8444-444444440029', 'hvac-ventilation', 'HVAC, VRF Systems & Ducted Ventilation', '8415', TRUE)
ON CONFLICT DO NOTHING;

-- Backfill Hyderabad locality on existing pilot price lists
UPDATE price_lists
SET state_code = 'TG', locality_name = COALESCE(locality_name, 'Jubilee Hills / Hyderabad')
WHERE locality_name IS NULL;

-- Seed default PO approval workflow thresholds for seeded buyer org
INSERT INTO approval_workflows (id, organization_id, name, min_amount, max_amount, required_permission, is_active)
SELECT 'a1111111-1111-4111-8111-111111110001', '91000000-0000-4000-8000-000000000001',
       'Standard Procurement Approval (< INR 2.5L)', 0.0000, 249999.9999, 'po:approve', TRUE
WHERE EXISTS (SELECT 1 FROM organizations WHERE id = '91000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO approval_workflows (id, organization_id, name, min_amount, max_amount, required_permission, is_active)
SELECT 'a1111111-1111-4111-8111-111111110002', '91000000-0000-4000-8000-000000000001',
       'Executive Finance & Director Sign-Off (>= INR 2.5L)', 250000.0000, NULL, 'po:approve', TRUE
WHERE EXISTS (SELECT 1 FROM organizations WHERE id = '91000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;
