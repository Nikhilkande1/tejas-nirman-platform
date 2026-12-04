-- V5: Manual Supplier Onboarding, Categories, UOMs, Catalog, Price Lists & Inventory

CREATE TABLE supplier_profiles (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL UNIQUE REFERENCES organizations(id) ON DELETE CASCADE,
    legal_name VARCHAR(180) NOT NULL,
    trade_name VARCHAR(180),
    gstin VARCHAR(20),
    pan VARCHAR(16),
    primary_city_id UUID NOT NULL REFERENCES cities(id),
    contact_email VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(24),
    description TEXT,
    onboarding_status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    approved_at TIMESTAMPTZ,
    approved_by_user_id UUID REFERENCES users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_supplier_profiles_status ON supplier_profiles(onboarding_status);

CREATE TABLE supplier_applications (
    id UUID PRIMARY KEY,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    version_num INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    submitted_by_user_id UUID NOT NULL REFERENCES users(id),
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    summary_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_supplier_app_version UNIQUE (supplier_profile_id, version_num)
);

CREATE TABLE supplier_documents (
    id UUID PRIMARY KEY,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    supplier_application_id UUID REFERENCES supplier_applications(id) ON DELETE SET NULL,
    document_type VARCHAR(48) NOT NULL,
    file_id UUID NOT NULL REFERENCES files(id) ON DELETE CASCADE,
    verification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    reviewer_note TEXT,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_supplier_docs_profile ON supplier_documents(supplier_profile_id);

CREATE TABLE supplier_reviews (
    id UUID PRIMARY KEY,
    supplier_application_id UUID NOT NULL REFERENCES supplier_applications(id) ON DELETE CASCADE,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    reviewer_user_id UUID NOT NULL REFERENCES users(id),
    decision VARCHAR(32) NOT NULL,
    checklist_json JSONB NOT NULL,
    comments TEXT,
    decided_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_supplier_reviews_profile ON supplier_reviews(supplier_profile_id, decided_at DESC);

CREATE TABLE categories (
    id UUID PRIMARY KEY,
    slug VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    default_hsn_code VARCHAR(16),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE units_of_measure (
    code VARCHAR(16) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    dimension_type VARCHAR(32) NOT NULL
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    category_id UUID NOT NULL REFERENCES categories(id),
    sku VARCHAR(64) NOT NULL,
    name VARCHAR(180) NOT NULL,
    description TEXT,
    uom_code VARCHAR(16) NOT NULL REFERENCES units_of_measure(code),
    gst_rate NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_products_supplier_sku UNIQUE (supplier_profile_id, sku)
);
CREATE INDEX idx_products_supplier_status ON products(supplier_profile_id, status);

CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_sku VARCHAR(80) NOT NULL,
    attributes_json JSONB,
    unit_price NUMERIC(19, 4) NOT NULL,
    min_order_qty NUMERIC(16, 4) NOT NULL DEFAULT 1.0000,
    lead_time_days INTEGER NOT NULL DEFAULT 3,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_variants_product ON product_variants(product_id);

CREATE TABLE price_lists (
    id UUID PRIMARY KEY,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    city_id UUID REFERENCES cities(id),
    name VARCHAR(140) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE price_list_items (
    id UUID PRIMARY KEY,
    price_list_id UUID NOT NULL REFERENCES price_lists(id) ON DELETE CASCADE,
    product_variant_id UUID NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    unit_price NUMERIC(19, 4) NOT NULL,
    bulk_threshold_qty NUMERIC(16, 4),
    bulk_unit_price NUMERIC(19, 4)
);

CREATE TABLE warehouses (
    id UUID PRIMARY KEY,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    city_id UUID NOT NULL REFERENCES cities(id),
    name VARCHAR(140) NOT NULL,
    address_line1 VARCHAR(200) NOT NULL,
    pincode VARCHAR(12) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE inventory_balances (
    id UUID PRIMARY KEY,
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    product_variant_id UUID NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    available_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    reserved_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_inventory_wh_variant UNIQUE (warehouse_id, product_variant_id)
);

INSERT INTO units_of_measure (code, name, dimension_type) VALUES
('BAG', 'Bag (50 kg)', 'COUNT'),
('TON', 'Metric Ton', 'WEIGHT'),
('KG', 'Kilogram', 'WEIGHT'),
('SQFT', 'Square Foot', 'AREA'),
('SQM', 'Square Metre', 'AREA'),
('CUM', 'Cubic Metre', 'VOLUME'),
('UNIT', 'Unit / Piece', 'COUNT'),
('SHEET', 'Sheet / Panel', 'COUNT'),
('LITRE', 'Litre', 'VOLUME'),
('RFT', 'Running Foot', 'LENGTH'),
('BOX', 'Box / Carton', 'COUNT');

INSERT INTO categories (id, slug, name, default_hsn_code, is_active) VALUES
('44444444-4444-4444-8444-444444440001', 'cement-concrete', 'Cement & Ready-Mix Concrete', '2523', TRUE),
('44444444-4444-4444-8444-444444440002', 'tmt-steel', 'TMT Steel & Structural Rebars', '7214', TRUE),
('44444444-4444-4444-8444-444444440003', 'aggregates-sand', 'Aggregates, M-Sand & Crushed Stone', '2517', TRUE),
('44444444-4444-4444-8444-444444440004', 'masonry-blocks', 'AAC Blocks & Clay Bricks', '6810', TRUE),
('44444444-4444-4444-8444-444444440005', 'tiles-flooring', 'Vitrified Tiles, Marble & Flooring', '6907', TRUE),
('44444444-4444-4444-8444-444444440006', 'plumbing-sanitary', 'Plumbing Pipes, Valves & Sanitaryware', '3917', TRUE),
('44444444-4444-4444-8444-444444440007', 'electrical-conduits', 'Electrical Cables, Switchgear & Conduits', '8544', TRUE),
('44444444-4444-4444-8444-444444440008', 'paints-finishes', 'Paints, Primers & Waterproofing', '3209', TRUE),
('44444444-4444-4444-8444-444444440009', 'timber-doors', 'Doors, Frames & Architectural Hardware', '4418', TRUE);
