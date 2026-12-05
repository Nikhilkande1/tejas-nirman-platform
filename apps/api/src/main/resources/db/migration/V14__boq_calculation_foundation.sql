-- V14: Phase 2 Construction Calculation Foundation (Units, Versioned Formulas, Consumption Rules & Masonry Specs)

INSERT INTO units_of_measure (code, name, dimension_type) VALUES
('MM', 'Millimetre', 'LENGTH'),
('CM', 'Centimetre', 'LENGTH'),
('M', 'Metre', 'LENGTH'),
('FT', 'Foot', 'LENGTH'),
('INCH', 'Inch', 'LENGTH'),
('CFT', 'Cubic Foot', 'VOLUME'),
('BRICK', 'Brick / Block Unit', 'COUNT'),
('ROLL', 'Roll / Coil', 'COUNT')
ON CONFLICT (code) DO NOTHING;

CREATE TABLE conversion_units (
    id UUID PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    category VARCHAR(32) NOT NULL,
    from_unit VARCHAR(24) NOT NULL,
    to_unit VARCHAR(24) NOT NULL,
    factor NUMERIC(19, 8) NOT NULL,
    formula_version INTEGER NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(300),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO conversion_units (id, code, category, from_unit, to_unit, factor, formula_version, is_active, notes) VALUES
('a1000000-0000-4000-8000-000000000001', 'CUM_TO_CFT', 'VOLUME', 'CUM', 'CFT', 35.31470000, 1, TRUE, 'Standard conversion: 1 cubic metre = 35.3147 cubic feet'),
('a1000000-0000-4000-8000-000000000002', 'CFT_TO_CUM', 'VOLUME', 'CFT', 'CUM', 0.02831680, 1, TRUE, 'Standard conversion: 1 cubic foot = 0.0283168 cubic metres'),
('a1000000-0000-4000-8000-000000000003', 'SQM_TO_SQFT', 'AREA', 'SQM', 'SQFT', 10.76391040, 1, TRUE, '1 square metre = 10.7639104 square feet'),
('a1000000-0000-4000-8000-000000000004', 'FT_TO_MM', 'LENGTH', 'FT', 'MM', 304.80000000, 1, TRUE, '1 foot = 304.8 millimetres'),
('a1000000-0000-4000-8000-000000000005', 'INCH_TO_MM', 'LENGTH', 'INCH', 'MM', 25.40000000, 1, TRUE, '1 inch = 25.4 millimetres'),
('a1000000-0000-4000-8000-000000000006', 'CEMENT_BAG_KG', 'MASS', 'BAG', 'KG', 50.00000000, 1, TRUE, 'Standard Indian cement bag weight = 50 kg'),
('a1000000-0000-4000-8000-000000000007', 'CEMENT_BAG_CFT', 'VOLUME', 'BAG', 'CFT', 1.22600000, 1, TRUE, 'Approximate cement bag volume = 1.226 CFT (1440 kg/m3 bulk density)'),
('a1000000-0000-4000-8000-000000000008', 'DRY_CONCRETE_BULKING', 'FACTOR', 'WET_CUM', 'DRY_CUM', 1.54000000, 1, TRUE, 'Preliminary dry concrete bulking factor = 1.54'),
('a1000000-0000-4000-8000-000000000009', 'DRY_MORTAR_BULKING', 'FACTOR', 'WET_CUM', 'DRY_CUM', 1.33000000, 1, TRUE, 'Configurable dry mortar volume factor = 1.33'),
('a1000000-0000-4000-8000-000000000010', 'STEEL_D2_DIVISOR', 'WEIGHT', 'D2_M', 'KG', 162.00000000, 1, TRUE, 'IS steel unit weight formula denominator: D^2 / 162 kg per metre');

CREATE TABLE boq_formula_versions (
    id UUID PRIMARY KEY,
    formula_code VARCHAR(64) NOT NULL,
    version_number INTEGER NOT NULL,
    work_category VARCHAR(64) NOT NULL,
    display_name VARCHAR(160) NOT NULL,
    expression_spec TEXT NOT NULL,
    parameters_json JSONB NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_boq_formula_version UNIQUE (formula_code, version_number)
);
CREATE INDEX idx_boq_formula_category_active ON boq_formula_versions(work_category, is_active);

INSERT INTO boq_formula_versions (id, formula_code, version_number, work_category, display_name, expression_spec, parameters_json, is_active, notes) VALUES
('a2000000-0000-4000-8000-000000000001', 'EXCAVATION_VOL', 1, 'EARTHWORK', 'Earthwork Excavation & Backfill', 'Excavation = L * W * D * Count; Backfill = Excavation - OccupiedFoundationVolume', '{"defaultBulkingPercent": 20.0}', TRUE, 'Site clearing, trenches, column pits, and net backfill deduction'),
('a2000000-0000-4000-8000-000000000002', 'CONCRETE_NOMINAL_MIX', 1, 'CONCRETE', 'Nominal Concrete Mix Ingredients', 'DryVolume = WetVolume * 1.54; CementBags = (DryVolume_CFT * C / SumRatio) / 1.226', '{"bulkingFactor": 1.54, "cementBagCft": 1.226, "cementBagKg": 50}', TRUE, 'Indicative nominal mix calculation only; structural RCC requires engineer-approved design mix'),
('a2000000-0000-4000-8000-000000000003', 'STEEL_BBS_WEIGHT', 1, 'RCC_STEEL', 'Bar Bending Schedule Steel Weight', 'WeightKg = (DiameterMm^2 / 162) * CuttingLengthM * BarCount', '{"divisor": 162.0, "bindingWireKgPerTon": 10.0}', TRUE, 'Supports IS bar diameters 6, 8, 10, 12, 16, 20, 25, 32 mm from approved BBS'),
('a2000000-0000-4000-8000-000000000004', 'MASONRY_BRICK_MORTAR', 1, 'MASONRY', 'Masonry Brick/Block & Mortar Calculation', 'Bricks = NetWallVol / ((L+J)*(W+J)*(H+J)); Mortar = NetWallVol - (Bricks * ActualBrickVol)', '{"defaultJointMm": 10.0, "dryMortarFactor": 1.33, "defaultWastagePercent": 5.0}', TRUE, 'Manufacturer dimensions in mm with opening deductions and mortar split'),
('a2000000-0000-4000-8000-000000000005', 'PLASTER_AREA', 1, 'PLASTERING', 'Internal, External & Ceiling Plaster', 'NetArea = GrossArea - OpeningDeductions; WetMortar = NetArea * ThicknessM', '{"defaultWastagePercent": 5.0, "defaultDryFactor": 1.33}', TRUE, 'Supports 12mm internal, 15mm/20mm external, and 6mm ceiling plaster'),
('a2000000-0000-4000-8000-000000000006', 'PAINT_COVERAGE', 1, 'PAINTING', 'Paint & Primer Coverage by Coats', 'PaintLitres = (NetPaintedArea / CoveragePerLitre) * Coats * (1 + Wastage%)', '{"defaultCoats": 2, "defaultWastagePercent": 5.0}', TRUE, 'Uses manufacturer coverage per litre and coat count'),
('a2000000-0000-4000-8000-000000000007', 'TILE_COUNT', 1, 'FLOORING', 'Floor & Wall Tile Area and Piece Count', 'PurchaseArea = NetArea * (1 + Wastage%); Tiles = Ceil(PurchaseArea / TileAreaSqM)', '{"defaultWastagePercent": 7.0}', TRUE, 'Supports 300x300, 600x600, 600x1200, 800x800, 1200x1200 and custom mm sizes');

CREATE TABLE material_consumption_rules (
    id UUID PRIMARY KEY,
    rule_code VARCHAR(64) NOT NULL UNIQUE,
    work_category VARCHAR(64) NOT NULL,
    material_name VARCHAR(160) NOT NULL,
    specification VARCHAR(240) NOT NULL,
    unit_code VARCHAR(16) NOT NULL REFERENCES units_of_measure(code),
    consumption_factor NUMERIC(19, 6) NOT NULL,
    wastage_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    formula_version_id UUID REFERENCES boq_formula_versions(id) ON DELETE SET NULL,
    is_indicative BOOLEAN NOT NULL DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(300)
);

INSERT INTO material_consumption_rules (id, rule_code, work_category, material_name, specification, unit_code, consumption_factor, wastage_percent, formula_version_id, is_indicative, is_active, notes) VALUES
('a3000000-0000-4000-8000-000000000001', 'M20_NOMINAL_CEMENT_BAGS', 'CONCRETE', 'OPC/PPC Cement (50 kg bag)', 'Indicative 1:1.5:3 nominal M20 concrete per m3 wet concrete', 'BAG', 8.076000, 2.00, 'a2000000-0000-4000-8000-000000000002', TRUE, TRUE, 'Derived from 1.54 dry bulking factor and 1.226 CFT/bag'),
('a3000000-0000-4000-8000-000000000002', 'MODULAR_BRICK_500_PER_CUM', 'MASONRY', 'Modular Clay Brick (190x90x90mm)', 'Nominal 200x100x100mm with 10mm mortar joint per m3 masonry', 'BRICK', 500.000000, 5.00, 'a2000000-0000-4000-8000-000000000004', TRUE, TRUE, 'Standard IS modular brick masonry count'),
('a3000000-0000-4000-8000-000000000003', 'AAC_BLOCK_600_200_200', 'MASONRY', 'AAC Block (600x200x200mm)', 'Autoclaved Aerated Concrete block 200mm thick wall per m3 masonry', 'UNIT', 39.200000, 3.00, 'a2000000-0000-4000-8000-000000000004', TRUE, TRUE, 'With 3-5mm polymer adhesive joint allowance'),
('a3000000-0000-4000-8000-000000000004', 'WALL_PUTTY_2_COATS', 'PLASTERING', 'White Cement Wall Putty', 'Double-coat smooth interior skim per sq ft', 'KG', 0.085000, 5.00, 'a2000000-0000-4000-8000-000000000005', TRUE, TRUE, 'Indicative 12 sq ft per kg per 2-coat finish'),
('a3000000-0000-4000-8000-000000000005', 'INTERIOR_EMULSION_PAINT', 'PAINTING', 'Interior Acrylic Emulsion', 'Coverage per coat per litre (~120 sq ft / ~11.15 sqm)', 'LITRE', 0.089700, 5.00, 'a2000000-0000-4000-8000-000000000006', TRUE, TRUE, 'Use manufacturer technical datasheet coverage when selected');

CREATE TABLE masonry_unit_specs (
    id UUID PRIMARY KEY,
    spec_code VARCHAR(64) NOT NULL UNIQUE,
    material_type VARCHAR(48) NOT NULL,
    manufacturer_name VARCHAR(160) NOT NULL,
    display_name VARCHAR(180) NOT NULL,
    length_mm NUMERIC(10, 2) NOT NULL,
    width_mm NUMERIC(10, 2) NOT NULL,
    height_mm NUMERIC(10, 2) NOT NULL,
    default_joint_mm NUMERIC(6, 2) NOT NULL,
    default_mortar_ratio VARCHAR(24) NOT NULL,
    default_wastage_percent NUMERIC(5, 2) NOT NULL DEFAULT 5.00,
    is_sample_data BOOLEAN NOT NULL DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO masonry_unit_specs (id, spec_code, material_type, manufacturer_name, display_name, length_mm, width_mm, height_mm, default_joint_mm, default_mortar_ratio, default_wastage_percent, is_sample_data, is_active) VALUES
('a4000000-0000-4000-8000-000000000001', 'MODULAR_CLAY_190', 'MODULAR_RED_BRICK', 'Standard IS 1077 Sample', 'Modular Clay Brick (190 x 90 x 90 mm)', 190.00, 90.00, 90.00, 10.00, '1:6', 5.00, TRUE, TRUE),
('a4000000-0000-4000-8000-000000000002', 'TRADITIONAL_CLAY_230', 'TRADITIONAL_RED_BRICK', 'Telangana Kiln Sample', 'Traditional Red Clay Brick (230 x 110 x 75 mm)', 230.00, 110.00, 75.00, 12.00, '1:6', 5.00, TRUE, TRUE),
('a4000000-0000-4000-8000-000000000003', 'AAC_600_200_200', 'AAC_BLOCK', 'UltraTech / Birla Aerocon Sample', 'AAC Block 200mm External (600 x 200 x 200 mm)', 600.00, 200.00, 200.00, 4.00, '1:4', 3.00, TRUE, TRUE),
('a4000000-0000-4000-8000-000000000004', 'AAC_600_200_100', 'AAC_BLOCK', 'UltraTech / Birla Aerocon Sample', 'AAC Block 100mm Partition (600 x 200 x 100 mm)', 600.00, 100.00, 200.00, 4.00, '1:4', 3.00, TRUE, TRUE),
('a4000000-0000-4000-8000-000000000005', 'FLY_ASH_230_110_75', 'FLY_ASH_BRICK', 'Deccan Fly Ash Sample', 'Fly Ash Brick (230 x 110 x 75 mm)', 230.00, 110.00, 75.00, 10.00, '1:6', 4.00, TRUE, TRUE),
('a4000000-0000-4000-8000-000000000006', 'CONCRETE_SOLID_400', 'CONCRETE_BLOCK', 'APCO Hollow/Solid Sample', 'Concrete Block (400 x 200 x 200 mm)', 400.00, 200.00, 200.00, 10.00, '1:6', 4.00, TRUE, TRUE);
