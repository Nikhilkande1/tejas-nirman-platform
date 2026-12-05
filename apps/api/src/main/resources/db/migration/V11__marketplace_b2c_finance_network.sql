-- Phase 2-7 Marketplace, Home Designs, Properties, Business Network & Home Finance Module

ALTER TABLE products ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);
ALTER TABLE products ADD COLUMN IF NOT EXISTS is_demo BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO permissions (id, code, module, description) VALUES
    ('22222222-2222-4222-8222-222222220031', 'finance:read', 'finance', 'View assigned finance partner profile and loan enquiries'),
    ('22222222-2222-4222-8222-222222220032', 'finance:manage', 'finance', 'Assign, update, and add follow-up workflow notes on consented loan enquiries'),
    ('22222222-2222-4222-8222-222222220033', 'business:review', 'marketplace', 'Manually review, approve, reject, or suspend registered businesses')
ON CONFLICT (id) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id) VALUES
    ('33333333-3333-4333-8333-333333330001', '22222222-2222-4222-8222-222222220031'),
    ('33333333-3333-4333-8333-333333330001', '22222222-2222-4222-8222-222222220032'),
    ('33333333-3333-4333-8333-333333330002', '22222222-2222-4222-8222-222222220031')
ON CONFLICT DO NOTHING;

-- Home Styles (20 architectural styles)
CREATE TABLE home_design_styles (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    characteristics_json TEXT NOT NULL DEFAULT '[]',
    typical_plot_dimensions VARCHAR(100) NOT NULL,
    typical_builtup_area_sqft INT NOT NULL,
    indicative_cost_min_inr NUMERIC(16, 2) NOT NULL,
    indicative_cost_max_inr NUMERIC(16, 2) NOT NULL,
    hero_image_url VARCHAR(500) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_demo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Curated Home Designs
CREATE TABLE home_designs (
    id UUID PRIMARY KEY,
    style_id UUID NOT NULL REFERENCES home_design_styles(id) ON DELETE CASCADE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    summary TEXT NOT NULL,
    architectural_style VARCHAR(160) NOT NULL,
    floors INT NOT NULL,
    bedrooms INT NOT NULL,
    bathrooms INT NOT NULL,
    built_up_area_sqft INT NOT NULL,
    plot_dimensions VARCHAR(100) NOT NULL,
    plot_area_sq_yds INT NOT NULL,
    parking_info VARCHAR(160) NOT NULL,
    garden_balcony_details VARCHAR(240) NOT NULL,
    estimated_cost_min_inr NUMERIC(16, 2) NOT NULL,
    estimated_cost_max_inr NUMERIC(16, 2) NOT NULL,
    materials_overview TEXT NOT NULL,
    customization_options_json TEXT NOT NULL DEFAULT '[]',
    exterior_image_url VARCHAR(500) NOT NULL,
    interior_images_json TEXT NOT NULL DEFAULT '[]',
    city_id UUID REFERENCES cities(id),
    has_parametric_3d_template BOOLEAN NOT NULL DEFAULT FALSE,
    parametric_template_code VARCHAR(64),
    is_demo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_home_designs_style ON home_designs(style_id);
CREATE INDEX idx_home_designs_city ON home_designs(city_id);

-- Properties Marketplace (Buy / Rent / Plots / Villas / Apartments / Commercial)
CREATE TABLE properties (
    id UUID PRIMARY KEY,
    slug VARCHAR(120) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    listing_mode VARCHAR(16) NOT NULL CHECK (listing_mode IN ('BUY', 'RENT')),
    property_type VARCHAR(32) NOT NULL CHECK (property_type IN ('VILLA', 'APARTMENT', 'PLOT', 'INDEPENDENT_HOUSE', 'COMMERCIAL')),
    city_id UUID NOT NULL REFERENCES cities(id),
    locality VARCHAR(140) NOT NULL,
    address_summary VARCHAR(260) NOT NULL,
    price_inr NUMERIC(16, 2) NOT NULL,
    monthly_rent_inr NUMERIC(14, 2),
    area_sqft INT NOT NULL,
    plot_area_sq_yds INT,
    bedrooms INT NOT NULL DEFAULT 0,
    bathrooms INT NOT NULL DEFAULT 0,
    facing VARCHAR(32),
    verification_status VARCHAR(32) NOT NULL DEFAULT 'DEMO' CHECK (verification_status IN ('DEMO', 'PENDING_VERIFICATION', 'VERIFIED')),
    primary_image_url VARCHAR(500) NOT NULL,
    gallery_images_json TEXT NOT NULL DEFAULT '[]',
    highlights TEXT NOT NULL,
    listed_by_org_id UUID REFERENCES organizations(id),
    is_demo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_properties_city ON properties(city_id);
CREATE INDEX idx_properties_mode_type ON properties(listing_mode, property_type);

CREATE TABLE property_enquiries (
    id UUID PRIMARY KEY,
    property_id UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    requester_user_id UUID REFERENCES users(id),
    full_name VARCHAR(160) NOT NULL,
    email VARCHAR(180) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    preferred_visit_date DATE,
    message TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_property_enquiries_prop ON property_enquiries(property_id);

-- Business Network Categories & Unified Profiles
CREATE TABLE business_categories (
    code VARCHAR(48) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(300) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

INSERT INTO business_categories (code, name, description, sort_order) VALUES
    ('BUILDER', 'Builders & Developers', 'Turnkey residential construction firms and township builders', 1),
    ('CONTRACTOR', 'General Contractors', 'Civil, RCC, structural execution and finishing contractors', 2),
    ('ARCHITECT', 'Architects', 'Registered architectural studios for planning and 3D residences', 3),
    ('STRUCTURAL_ENGINEER', 'Structural Engineers', 'IS-code structural design, soil testing & rebar engineering', 4),
    ('INTERIOR_DESIGNER', 'Interior Designers', 'Modular kitchens, lighting, wardrobes & residential interiors', 5),
    ('MANUFACTURER', 'Manufacturers', 'Cement, TMT steel, AAC block & building material manufacturers', 6),
    ('MATERIAL_DEALER', 'Material Dealers', 'Authorized city dealers and hardware depots', 7),
    ('DISTRIBUTOR', 'Distributors', 'Regional wholesale distribution partners for construction supplies', 8),
    ('CONSTRUCTION_SERVICE', 'Construction Services', 'Waterproofing, solar, painting, electrical, plumbing & landscaping', 9),
    ('FINANCE_PARTNER', 'Finance Partners', 'Banks, HFCs & regulated NBFC housing finance desks', 10),
    ('PROPERTY_DEVELOPER', 'Property Developers', 'RERA-registered villa communities, apartments and residential plots', 11)
ON CONFLICT (code) DO NOTHING;

CREATE TABLE business_profiles (
    id UUID PRIMARY KEY,
    organization_id UUID REFERENCES organizations(id) ON DELETE SET NULL,
    owner_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    business_name VARCHAR(180) NOT NULL,
    slug VARCHAR(160) NOT NULL UNIQUE,
    business_category VARCHAR(48) NOT NULL REFERENCES business_categories(code),
    registration_number VARCHAR(80),
    city_id UUID NOT NULL REFERENCES cities(id),
    service_areas_text VARCHAR(400) NOT NULL,
    address_line1 VARCHAR(240) NOT NULL,
    pincode VARCHAR(12) NOT NULL,
    contact_name VARCHAR(160) NOT NULL,
    contact_email VARCHAR(180) NOT NULL,
    contact_phone VARCHAR(30) NOT NULL,
    specialties TEXT NOT NULL,
    portfolio_summary TEXT,
    image_url VARCHAR(500) NOT NULL,
    verification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING' CHECK (verification_status IN ('PENDING', 'UNDER_REVIEW', 'CORRECTION_REQUIRED', 'APPROVED', 'REJECTED', 'SUSPENDED')),
    reviewer_notes TEXT,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_business_profiles_cat_status ON business_profiles(business_category, verification_status);
CREATE INDEX idx_business_profiles_city ON business_profiles(city_id);

CREATE TABLE business_verification_documents (
    id UUID PRIMARY KEY,
    business_profile_id UUID NOT NULL REFERENCES business_profiles(id) ON DELETE CASCADE,
    file_id UUID NOT NULL REFERENCES files(id) ON DELETE CASCADE,
    doc_type VARCHAR(64) NOT NULL,
    uploaded_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_business_docs_profile ON business_verification_documents(business_profile_id);

-- Construction Services Reference Offerings
CREATE TABLE construction_service_offerings (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    category_code VARCHAR(48) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    indicative_rate_label VARCHAR(120) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_demo BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO construction_service_offerings (id, slug, category_code, title, description, indicative_rate_label, image_url, sort_order, is_demo) VALUES
    ('97000000-0000-4000-8000-000000000001', 'complete-home-construction', 'TURNKEY', 'Complete Home Construction', 'End-to-end excavation to handover villa and duplex turnkey build management.', '₹1,950 – ₹3,250 / sq ft (Indicative Demo)', '/images/construction/rcc-steel-site.jpg', 1, TRUE),
    ('97000000-0000-4000-8000-000000000002', 'architecture-and-planning', 'ARCHITECTURE', 'Architecture & Planning', 'Vastu-aware floor plans, municipal setback drawings, and 3D spatial modeling.', '₹45 – ₹95 / sq ft (Indicative Demo)', '/images/homes/south-indian-contemporary-villa.jpg', 2, TRUE),
    ('97000000-0000-4000-8000-000000000003', 'structural-design', 'STRUCTURAL', 'Structural Design & Analysis', 'IS-code RCC footing, column, beam and slab engineering drawings.', '₹22 – ₹45 / sq ft (Indicative Demo)', '/images/construction/rcc-steel-site.jpg', 3, TRUE),
    ('97000000-0000-4000-8000-000000000004', 'interior-design', 'INTERIORS', 'Interior Design & Modular Kitchens', 'Custom wardrobes, teak paneling, lighting automation, and turnkey kitchen execution.', '₹1,100 – ₹2,400 / sq ft (Indicative Demo)', '/images/interiors/luxury-living-kitchen.jpg', 4, TRUE),
    ('97000000-0000-4000-8000-000000000005', 'renovation', 'RENOVATION', 'Home Renovation & Remodeling', 'Structural extensions, kitchen modernization, and heritage villa upgrades.', 'Custom BOQ Estimate (Demo)', '/images/homes/traditional-indian-courtyard.jpg', 5, TRUE),
    ('97000000-0000-4000-8000-000000000006', 'painting', 'PAINTING', 'Interior & Exterior Painting', 'Low-VOC primers, elastomeric weatherproof coats, and textured wall finishes.', '₹24 – ₹48 / sq ft (Indicative Demo)', '/images/materials/materials-depot-showcase.jpg', 6, TRUE),
    ('97000000-0000-4000-8000-000000000007', 'electrical-work', 'ELECTRICAL', 'Electrical & Smart Home Wiring', 'FRLS concealed conduits, distribution boards, EV charging bays & automation.', '₹190 – ₹340 / sq ft (Indicative Demo)', '/images/construction/rcc-steel-site.jpg', 7, TRUE),
    ('97000000-0000-4000-8000-000000000008', 'plumbing', 'PLUMBING', 'Plumbing & Sanitary Engineering', 'CPVC/UPVC pressurized risers, rainwater harvesting pits & greywater loops.', '₹165 – ₹285 / sq ft (Indicative Demo)', '/images/materials/materials-depot-showcase.jpg', 8, TRUE),
    ('97000000-0000-4000-8000-000000000009', 'landscaping', 'LANDSCAPING', 'Landscaping & Courtyard Gardens', 'Native plantation, stone pergolas, drip irrigation, and courtyard water features.', '₹180 – ₹450 / sq ft (Indicative Demo)', '/images/landscaping/courtyard-pool-solar.jpg', 9, TRUE),
    ('97000000-0000-4000-8000-000000000010', 'waterproofing', 'WATERPROOFING', 'Waterproofing & Heat Insulation', 'Terrace crystalline membranes, sunken slab treatment, and PU grouting.', '₹65 – ₹135 / sq ft (Indicative Demo)', '/images/homes/eco-tropical-bungalow.jpg', 10, TRUE),
    ('97000000-0000-4000-8000-000000000011', 'solar-installations', 'SOLAR', 'Rooftop Solar Installations', 'Grid-tied bifacial solar arrays and net-metering residential pergolas.', '₹52,000 – ₹62,000 / kW (Indicative Demo)', '/images/landscaping/courtyard-pool-solar.jpg', 11, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Home Loans & Finance Partner Governance
CREATE TABLE finance_partners (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    business_profile_id UUID REFERENCES business_profiles(id) ON DELETE SET NULL,
    partner_name VARCHAR(180) NOT NULL,
    institution_category VARCHAR(64) NOT NULL,
    serviceable_cities TEXT NOT NULL,
    regulatory_registration_ref VARCHAR(120),
    verification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING' CHECK (verification_status IN ('DEMO', 'PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED')),
    support_email VARCHAR(180) NOT NULL,
    support_phone VARCHAR(30) NOT NULL,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_finance_partner_org UNIQUE (organization_id)
);

CREATE TABLE finance_products (
    id UUID PRIMARY KEY,
    finance_partner_id UUID NOT NULL REFERENCES finance_partners(id) ON DELETE CASCADE,
    loan_category VARCHAR(48) NOT NULL CHECK (loan_category IN (
        'HOME_PURCHASE', 'HOME_CONSTRUCTION', 'PLOT_PURCHASE', 'PLOT_PLUS_CONSTRUCTION',
        'HOME_RENOVATION', 'HOME_EXTENSION', 'HOME_IMPROVEMENT', 'BALANCE_TRANSFER', 'LOAN_TOP_UP'
    )),
    product_title VARCHAR(180) NOT NULL,
    indicative_rate_min NUMERIC(5, 2) NOT NULL,
    indicative_rate_max NUMERIC(5, 2) NOT NULL,
    max_tenure_years INT NOT NULL,
    max_ltv_percent INT NOT NULL,
    eligibility_summary TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_finance_products_partner ON finance_products(finance_partner_id);

CREATE TABLE customer_consents (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    subject_email VARCHAR(180) NOT NULL,
    consent_purpose VARCHAR(120) NOT NULL,
    consent_version VARCHAR(32) NOT NULL DEFAULT 'v1.0',
    consent_granted BOOLEAN NOT NULL DEFAULT TRUE,
    consent_text TEXT NOT NULL,
    source_ip VARCHAR(64),
    granted_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE loan_enquiries (
    id UUID PRIMARY KEY,
    reference_code VARCHAR(32) NOT NULL UNIQUE,
    requester_user_id UUID REFERENCES users(id),
    consent_id UUID NOT NULL REFERENCES customer_consents(id),
    finance_category VARCHAR(48) NOT NULL CHECK (finance_category IN (
        'HOME_PURCHASE', 'HOME_CONSTRUCTION', 'PLOT_PURCHASE', 'PLOT_PLUS_CONSTRUCTION',
        'HOME_RENOVATION', 'HOME_EXTENSION', 'HOME_IMPROVEMENT', 'BALANCE_TRANSFER', 'LOAN_TOP_UP'
    )),
    city_id UUID REFERENCES cities(id),
    property_location VARCHAR(220) NOT NULL,
    estimated_property_value_inr NUMERIC(16, 2) NOT NULL,
    construction_budget_inr NUMERIC(16, 2) NOT NULL DEFAULT 0,
    requested_loan_amount_inr NUMERIC(16, 2) NOT NULL,
    employment_type VARCHAR(48) NOT NULL CHECK (employment_type IN ('SALARIED', 'SELF_EMPLOYED_PROFESSIONAL', 'BUSINESS_OWNER', 'NRI')),
    monthly_income_range VARCHAR(64) NOT NULL,
    existing_emi_range VARCHAR(64) NOT NULL,
    credit_score_range VARCHAR(64),
    indicative_eligible_min_inr NUMERIC(16, 2) NOT NULL,
    indicative_eligible_max_inr NUMERIC(16, 2) NOT NULL,
    indicative_monthly_emi_inr NUMERIC(14, 2) NOT NULL,
    applicant_name VARCHAR(160) NOT NULL,
    applicant_email VARCHAR(180) NOT NULL,
    applicant_phone VARCHAR(30) NOT NULL,
    assigned_finance_partner_id UUID REFERENCES finance_partners(id),
    assigned_product_id UUID REFERENCES finance_products(id),
    status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED' CHECK (status IN (
        'SUBMITTED', 'UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'REFERRED_TO_PARTNER',
        'PARTNER_CONTACTED', 'APPLICATION_IN_PROGRESS', 'CLOSED'
    )),
    requested_documents_note TEXT,
    partner_follow_up_notes TEXT,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_loan_enquiries_partner ON loan_enquiries(assigned_finance_partner_id, status);
CREATE INDEX idx_loan_enquiries_email ON loan_enquiries(applicant_email);

CREATE TABLE loan_enquiry_status_history (
    id UUID PRIMARY KEY,
    loan_enquiry_id UUID NOT NULL REFERENCES loan_enquiries(id) ON DELETE CASCADE,
    from_status VARCHAR(32),
    to_status VARCHAR(32) NOT NULL,
    actor_user_id UUID REFERENCES users(id),
    actor_email VARCHAR(180),
    note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_loan_history_enquiry ON loan_enquiry_status_history(loan_enquiry_id);

CREATE TABLE finance_partner_assignments (
    id UUID PRIMARY KEY,
    loan_enquiry_id UUID NOT NULL REFERENCES loan_enquiries(id) ON DELETE CASCADE,
    finance_partner_id UUID NOT NULL REFERENCES finance_partners(id) ON DELETE CASCADE,
    assigned_to_user_id UUID REFERENCES users(id),
    assigned_by_user_id UUID REFERENCES users(id),
    notes TEXT,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE loan_calculator_scenarios (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    principal_inr NUMERIC(16, 2) NOT NULL,
    annual_interest_rate NUMERIC(5, 2) NOT NULL,
    tenure_years INT NOT NULL,
    monthly_emi_inr NUMERIC(14, 2) NOT NULL,
    total_interest_inr NUMERIC(16, 2) NOT NULL,
    total_repayment_inr NUMERIC(16, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO categories (id, slug, name, default_hsn_code, is_active) VALUES
    ('44444444-4444-4444-8444-444444440010', 'roofing-sheets', 'Roofing Tiles, Louvers & Pergola Sheets', '6905', TRUE),
    ('44444444-4444-4444-8444-444444440011', 'flooring-wood', 'Engineered Wood, Laminate & Stone Flooring', '4411', TRUE),
    ('44444444-4444-4444-8444-444444440012', 'kitchen-bathroom', 'Modular Kitchens & Bath Vanities', '9403', TRUE)
ON CONFLICT (id) DO NOTHING;
