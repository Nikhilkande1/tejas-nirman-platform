-- V17: Phase 4 Core Construction Execution — Land & Feasibility, Engineering Drawings, Construction WBS,
-- Daily Site Consumption Logs, Contractor MB & RA Billing, Workforce & Site Safety, Quality Snags & Legal Contracts

-- 1. Land, Plot Due Diligence, Soil, Vastu & Statutory Feasibility
CREATE TABLE project_land_records (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    survey_number VARCHAR(120) NOT NULL,
    plot_area_sq_yards NUMERIC(12, 2) NOT NULL,
    facing VARCHAR(32) NOT NULL,
    zoning_type VARCHAR(64) NOT NULL,
    fsi_allowed NUMERIC(6, 2) NOT NULL DEFAULT 2.00,
    setback_front_m NUMERIC(6, 2) NOT NULL DEFAULT 3.00,
    setback_sides_m NUMERIC(6, 2) NOT NULL DEFAULT 1.50,
    road_width_ft NUMERIC(6, 2) NOT NULL DEFAULT 40.00,
    borewell_depth_ft INTEGER,
    water_source_status VARCHAR(80) NOT NULL,
    power_connection_status VARCHAR(80) NOT NULL,
    drainage_status VARCHAR(80) NOT NULL,
    flood_zone_status VARCHAR(64) NOT NULL DEFAULT 'LOW_RISK',
    soil_type VARCHAR(120) NOT NULL,
    bearing_capacity_kpa NUMERIC(10, 2) NOT NULL,
    vastu_compliance_notes TEXT,
    legal_title_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    permit_authority VARCHAR(80) NOT NULL DEFAULT 'HMDA / GHMC',
    permit_number VARCHAR(120),
    permit_status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_land_legal_status CHECK (legal_title_status IN ('PENDING', 'VERIFIED', 'FLAGGED')),
    CONSTRAINT chk_land_permit_status CHECK (permit_status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'EXPIRED'))
);
CREATE INDEX idx_land_records_org_proj ON project_land_records(organization_id, project_id);

-- 2. Engineering Drawing Register & Revision Approval Workflow
CREATE TABLE engineering_drawings (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    drawing_number VARCHAR(80) NOT NULL,
    discipline VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    revision_code VARCHAR(16) NOT NULL DEFAULT 'R0',
    status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    scale_spec VARCHAR(32) NOT NULL DEFAULT '1:100',
    engineer_name VARCHAR(160) NOT NULL,
    engineer_license_no VARCHAR(80),
    file_reference VARCHAR(500),
    review_notes TEXT,
    approved_by_user_id UUID REFERENCES users(id),
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_drawing_discipline CHECK (discipline IN (
        'ARCHITECTURAL', 'STRUCTURAL', 'MEP', 'HVAC', 'FIRE_SAFETY', 'PLUMBING', 'LANDSCAPE'
    )),
    CONSTRAINT chk_drawing_status CHECK (status IN (
        'DRAFT', 'ISSUED_FOR_REVIEW', 'APPROVED_FOR_CONSTRUCTION', 'SUPERSEDED'
    ))
);
CREATE INDEX idx_drawings_org_proj ON engineering_drawings(organization_id, project_id);

-- 3. Construction WBS Schedule & Stage Progress
CREATE TABLE construction_wbs_tasks (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    wbs_code VARCHAR(40) NOT NULL,
    stage_name VARCHAR(80) NOT NULL,
    title VARCHAR(200) NOT NULL,
    discipline VARCHAR(64) NOT NULL DEFAULT 'CIVIL',
    status VARCHAR(32) NOT NULL DEFAULT 'NOT_STARTED',
    planned_start_date DATE NOT NULL,
    planned_end_date DATE NOT NULL,
    actual_start_date DATE,
    actual_end_date DATE,
    progress_percent INTEGER NOT NULL DEFAULT 0,
    assigned_contractor_name VARCHAR(160),
    delay_reason TEXT,
    sort_order INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_wbs_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'DELAYED', 'COMPLETED', 'ON_HOLD')),
    CONSTRAINT chk_wbs_progress CHECK (progress_percent BETWEEN 0 AND 100)
);
CREATE INDEX idx_wbs_tasks_org_proj ON construction_wbs_tasks(organization_id, project_id, sort_order);

-- 4. Daily Site Progress, Material Consumption & Delay Logs
CREATE TABLE site_daily_logs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    wbs_task_id UUID REFERENCES construction_wbs_tasks(id) ON DELETE SET NULL,
    log_date DATE NOT NULL,
    weather_condition VARCHAR(64) NOT NULL DEFAULT 'CLEAR',
    material_name VARCHAR(160),
    consumed_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    uom VARCHAR(32),
    work_done_summary TEXT NOT NULL,
    delay_hours NUMERIC(6, 2) NOT NULL DEFAULT 0.00,
    delay_cause TEXT,
    logged_by_user_id UUID REFERENCES users(id),
    logged_by_name VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_site_daily_logs_org_proj ON site_daily_logs(organization_id, project_id, log_date DESC);

-- 5. Contractor Measurement Book (MB) & Running Account (RA) Billing
CREATE TABLE contractor_ra_bills (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    bill_number VARCHAR(64) NOT NULL,
    mb_book_ref VARCHAR(64) NOT NULL,
    contractor_name VARCHAR(180) NOT NULL,
    work_package VARCHAR(180) NOT NULL,
    period_from DATE NOT NULL,
    period_to DATE NOT NULL,
    measured_qty NUMERIC(16, 4) NOT NULL,
    uom VARCHAR(32) NOT NULL,
    unit_rate NUMERIC(19, 4) NOT NULL,
    gross_amount NUMERIC(19, 4) NOT NULL,
    retention_pct NUMERIC(6, 2) NOT NULL DEFAULT 5.00,
    retention_amount NUMERIC(19, 4) NOT NULL,
    tds_pct NUMERIC(6, 2) NOT NULL DEFAULT 2.00,
    tds_amount NUMERIC(19, 4) NOT NULL,
    net_payable_amount NUMERIC(19, 4) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    certified_by_name VARCHAR(160),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_ra_bill_number UNIQUE (organization_id, bill_number),
    CONSTRAINT chk_ra_bill_status CHECK (status IN (
        'DRAFT', 'CERTIFIED_BY_QS', 'APPROVED_FOR_PAYMENT', 'PAID', 'REJECTED'
    ))
);
CREATE INDEX idx_ra_bills_org_proj ON contractor_ra_bills(organization_id, project_id, created_at DESC);

-- 6. Workforce Attendance & Wage Cards
CREATE TABLE workforce_logs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    log_date DATE NOT NULL,
    trade_role VARCHAR(40) NOT NULL,
    worker_count INTEGER NOT NULL,
    shift_hours NUMERIC(5, 2) NOT NULL DEFAULT 8.00,
    daily_wage_rate NUMERIC(12, 2) NOT NULL,
    total_wage_cost NUMERIC(16, 2) NOT NULL,
    contractor_name VARCHAR(160) NOT NULL,
    ppe_compliance_ok BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_workforce_trade CHECK (trade_role IN (
        'MASON', 'BAR_BENDER', 'CARPENTER', 'ELECTRICIAN', 'PLUMBER', 'PAINTER', 'HELPER', 'SUPERVISOR'
    ))
);
CREATE INDEX idx_workforce_logs_org_proj ON workforce_logs(organization_id, project_id, log_date DESC);

-- 7. Site Safety Checklists, Equipment Readiness & Incidents
CREATE TABLE site_safety_records (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    record_type VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    severity VARCHAR(24) NOT NULL DEFAULT 'LOW',
    status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
    checklist_score INTEGER NOT NULL DEFAULT 100,
    emergency_contact VARCHAR(160),
    reported_by_name VARCHAR(160) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_safety_type CHECK (record_type IN (
        'TOOLBOX_TALK', 'PPE_AUDIT', 'EQUIPMENT_INSPECTION', 'INCIDENT_REPORT'
    )),
    CONSTRAINT chk_safety_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_safety_status CHECK (status IN ('OPEN', 'MITIGATED', 'CLOSED'))
);
CREATE INDEX idx_safety_records_org_proj ON site_safety_records(organization_id, project_id, recorded_at DESC);

-- 8. Site Quality Checklists, Snag Lists & Handover Certificates
CREATE TABLE quality_inspections (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    inspection_type VARCHAR(40) NOT NULL,
    location_zone VARCHAR(120) NOT NULL,
    title VARCHAR(200) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    defect_severity VARCHAR(24) NOT NULL DEFAULT 'MINOR',
    inspector_name VARCHAR(160) NOT NULL,
    notes TEXT,
    rectified_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_quality_type CHECK (inspection_type IN (
        'SLAB_CHECK', 'CUBE_TEST', 'PLUMBING_PRESSURE', 'ELECTRICAL_MEGGER', 'SNAG_LIST', 'FINAL_HANDOVER'
    )),
    CONSTRAINT chk_quality_status CHECK (status IN ('OPEN', 'IN_RECTIFICATION', 'PASSED', 'FAILED')),
    CONSTRAINT chk_quality_severity CHECK (defect_severity IN ('MINOR', 'MAJOR', 'CRITICAL'))
);
CREATE INDEX idx_quality_inspections_org_proj ON quality_inspections(organization_id, project_id, created_at DESC);

-- 9. Legal & Rate Contracts Vault
CREATE TABLE project_contracts (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    contract_number VARCHAR(64) NOT NULL,
    contract_type VARCHAR(40) NOT NULL,
    counterparty_name VARCHAR(180) NOT NULL,
    contract_value NUMERIC(19, 4) NOT NULL,
    credit_days INTEGER NOT NULL DEFAULT 30,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    esign_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    document_summary TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_project_contract_no UNIQUE (organization_id, contract_number),
    CONSTRAINT chk_contract_type CHECK (contract_type IN (
        'BUILDER_AGREEMENT', 'CONTRACTOR_WORK_ORDER', 'SUPPLIER_RATE_CONTRACT', 'ARCHITECT_ENGAGEMENT', 'LAND_OWNERSHIP_DEED'
    )),
    CONSTRAINT chk_contract_esign CHECK (esign_status IN ('PENDING', 'SENT_FOR_SIGN', 'SIGNED')),
    CONSTRAINT chk_contract_status CHECK (status IN ('ACTIVE', 'EXPIRING_SOON', 'EXPIRED', 'TERMINATED'))
);
CREATE INDEX idx_contracts_org_proj ON project_contracts(organization_id, project_id, created_at DESC);

-- Seed Hyderabad Pilot Phase 4 Execution Records (Idempotent for Jubilee Ridge G+1 Villa HYD-JUB-101)
INSERT INTO project_land_records (
    id, organization_id, project_id, survey_number, plot_area_sq_yards, facing, zoning_type,
    fsi_allowed, setback_front_m, setback_sides_m, road_width_ft, borewell_depth_ft,
    water_source_status, power_connection_status, drainage_status, flood_zone_status,
    soil_type, bearing_capacity_kpa, vastu_compliance_notes, legal_title_status,
    permit_authority, permit_number, permit_status
)
SELECT 'e1000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'Sy. No. 403/P, Jubilee Hills', 480.00, 'EAST', 'R1 Residential',
       2.25, 3.50, 2.00, 40.00, 420,
       'HMWS&SB Line + Borewell Active', 'TSSPDCL 3-Phase 15kW Temporary Meter', 'GHMC Storm + Underground Sewer Connected', 'LOW_RISK',
       'Granitic Murrum & Weathered Rock (SPT N>30 at 2.1m)', 265.00,
       'North-East Borewell & Pooja; South-West Master Suite; Agni Kitchen Zone verified.',
       'VERIFIED', 'GHMC / HMDA', 'GHMC-BP-HYD-2026-0842', 'APPROVED'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO engineering_drawings (
    id, organization_id, project_id, drawing_number, discipline, title, revision_code, status,
    scale_spec, engineer_name, engineer_license_no, file_reference, review_notes
)
SELECT 'e2000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'DWG-STR-FND-01', 'STRUCTURAL',
       'G+1 Isolated Footing & Plinth Beam Reinforcement Schedule', 'R2', 'APPROVED_FOR_CONSTRUCTION',
       '1:50', 'Er. Karthikeya Reddy (M.Tech Structural)', 'GHMC-STR-4419', '/docs/drawings/DWG-STR-FND-01-R2.pdf',
       'Verified against 265 kPa SBC soil report and Fe-550D seismic detailing (IS 13920).'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO engineering_drawings (
    id, organization_id, project_id, drawing_number, discipline, title, revision_code, status,
    scale_spec, engineer_name, engineer_license_no, file_reference, review_notes
)
SELECT 'e2000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'DWG-MEP-GF-02', 'MEP',
       'Ground Floor Electrical Conduit, DB & Rainwater Plumbing Layout', 'R1', 'ISSUED_FOR_REVIEW',
       '1:75', 'Studio Nava MEP Associates', 'COA-TS-11820', '/docs/drawings/DWG-MEP-GF-02-R1.pdf',
       'Pending EV charger 7.4kW bay routing sign-off.'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO construction_wbs_tasks (
    id, organization_id, project_id, wbs_code, stage_name, title, discipline, status,
    planned_start_date, planned_end_date, actual_start_date, actual_end_date,
    progress_percent, assigned_contractor_name, delay_reason, sort_order
)
SELECT 'e3000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'WBS-01', 'Substructure & Excavation',
       'Footing Excavation, PCC 1:4:8 & Isolated Pad Concreting', 'CIVIL', 'COMPLETED',
       CURRENT_DATE - 35, CURRENT_DATE - 15, CURRENT_DATE - 34, CURRENT_DATE - 14,
       100, 'Sri Sai Civil Earthworks & RCC Contractors', NULL, 1
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO construction_wbs_tasks (
    id, organization_id, project_id, wbs_code, stage_name, title, discipline, status,
    planned_start_date, planned_end_date, actual_start_date, actual_end_date,
    progress_percent, assigned_contractor_name, delay_reason, sort_order
)
SELECT 'e3000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'WBS-02', 'Plinth & Ground Columns',
       'Plinth Beam Shuttering, Anti-Termite & Ground Column Lift-1', 'RCC', 'IN_PROGRESS',
       CURRENT_DATE - 14, CURRENT_DATE + 10, CURRENT_DATE - 12, NULL,
       65, 'Deccan Skyline Direct RCC Crew', NULL, 2
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO site_daily_logs (
    id, organization_id, project_id, wbs_task_id, log_date, weather_condition,
    material_name, consumed_qty, uom, work_done_summary, delay_hours, delay_cause, logged_by_name
)
SELECT 'e4000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'e3000000-0000-4000-8000-000000000002',
       CURRENT_DATE - 1, 'CLEAR', 'OPC 53 Cement', 48.0000, 'BAG',
       'Poured 8 ground-floor exterior columns up to lintel soffit with needle vibrator compaction.',
       0.00, NULL, 'Ramesh Nair (Site Engineer)'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO contractor_ra_bills (
    id, organization_id, project_id, bill_number, mb_book_ref, contractor_name, work_package,
    period_from, period_to, measured_qty, uom, unit_rate, gross_amount,
    retention_pct, retention_amount, tds_pct, tds_amount, net_payable_amount,
    status, certified_by_name, remarks
)
SELECT 'e5000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'RA-HYD101-01', 'MB-01/P1-14',
       'Sri Sai Civil Earthworks & RCC Contractors', 'Footing Excavation, PCC & Substructure Concreting',
       CURRENT_DATE - 35, CURRENT_DATE - 14, 1850.0000, 'SQFT', 295.0000, 545750.0000,
       5.00, 27287.5000, 2.00, 10915.0000, 507547.5000,
       'CERTIFIED_BY_QS', 'S. Venkatesh (Senior QS)', 'Measurements verified against Pour Card PC-01 to PC-04.'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO workforce_logs (
    id, organization_id, project_id, log_date, trade_role, worker_count, shift_hours,
    daily_wage_rate, total_wage_cost, contractor_name, ppe_compliance_ok
)
SELECT 'e6000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', CURRENT_DATE, 'BAR_BENDER', 8, 8.00,
       950.00, 7600.00, 'Deccan Skyline Direct RCC Crew', TRUE
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO site_safety_records (
    id, organization_id, project_id, record_type, title, severity, status,
    checklist_score, emergency_contact, reported_by_name
)
SELECT 'e7000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'PPE_AUDIT',
       'Weekly Helmet, Reflective Jacket & Scaffolding Harness Audit', 'LOW', 'CLOSED',
       96, 'Apollo Jubilee Hills Trauma ER +91-40-23607777', 'Ramesh Nair (Site Engineer)'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO quality_inspections (
    id, organization_id, project_id, inspection_type, location_zone, title, status,
    defect_severity, inspector_name, notes
)
SELECT 'e8000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'CUBE_TEST', 'Plinth Beam Grid A1-C4',
       'M25 Concrete 7-Day Compressive Strength Cube Test (Avg 21.4 MPa)', 'PASSED',
       'MINOR', 'NABL Concrete Lab Hyderabad', 'Exceeds IS 456 7-day 65% strength threshold.'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;

INSERT INTO project_contracts (
    id, organization_id, project_id, contract_number, contract_type, counterparty_name,
    contract_value, credit_days, start_date, end_date, esign_status, status, document_summary
)
SELECT 'e9000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001',
       '97000000-0000-4000-8000-000000000001', 'CNT-JUB101-RCC', 'CONTRACTOR_WORK_ORDER',
       'Sri Sai Civil Earthworks & RCC Contractors', 4850000.0000, 15,
       CURRENT_DATE - 40, CURRENT_DATE + 210, 'SIGNED', 'ACTIVE',
       'Labour + Shuttering Item-Rate Work Order with 5% retention for 12 months DLP.'
WHERE EXISTS (SELECT 1 FROM projects WHERE id = '97000000-0000-4000-8000-000000000001')
ON CONFLICT DO NOTHING;
