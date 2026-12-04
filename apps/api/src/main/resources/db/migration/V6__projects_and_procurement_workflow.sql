-- V6: Construction Projects, Versioned BOQ, RFQ, Quotations, Approvals, Purchase Orders, Deliveries, Inspections & Invoices

CREATE TABLE projects (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(180) NOT NULL,
    city_id UUID NOT NULL REFERENCES cities(id),
    site_address VARCHAR(250) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PLANNING',
    total_budget NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    actual_spend NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_projects_org_code UNIQUE (organization_id, code)
);
CREATE INDEX idx_projects_org ON projects(organization_id);

CREATE TABLE boqs (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    version_number INTEGER NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT',
    notes TEXT,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_boq_project_version UNIQUE (project_id, version_number)
);
CREATE INDEX idx_boqs_org_project ON boqs(organization_id, project_id);

CREATE TABLE boq_sections (
    id UUID PRIMARY KEY,
    boq_id UUID NOT NULL REFERENCES boqs(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    code VARCHAR(32) NOT NULL,
    title VARCHAR(160) NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE boq_items (
    id UUID PRIMARY KEY,
    boq_section_id UUID NOT NULL REFERENCES boq_sections(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    item_code VARCHAR(40) NOT NULL,
    description VARCHAR(300) NOT NULL,
    category_id UUID NOT NULL REFERENCES categories(id),
    uom_code VARCHAR(16) NOT NULL REFERENCES units_of_measure(code),
    estimated_qty NUMERIC(16, 4) NOT NULL,
    wastage_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    target_unit_rate NUMERIC(19, 4) NOT NULL,
    is_estimate BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE rfqs (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    boq_id UUID NOT NULL REFERENCES boqs(id),
    rfq_number VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    submission_deadline TIMESTAMPTZ NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_rfqs_org ON rfqs(organization_id);

CREATE TABLE rfq_items (
    id UUID PRIMARY KEY,
    rfq_id UUID NOT NULL REFERENCES rfqs(id) ON DELETE CASCADE,
    boq_item_id UUID REFERENCES boq_items(id),
    description VARCHAR(300) NOT NULL,
    uom_code VARCHAR(16) NOT NULL REFERENCES units_of_measure(code),
    requested_qty NUMERIC(16, 4) NOT NULL
);

CREATE TABLE rfq_invitations (
    id UUID PRIMARY KEY,
    rfq_id UUID NOT NULL REFERENCES rfqs(id) ON DELETE CASCADE,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    status VARCHAR(24) NOT NULL DEFAULT 'INVITED',
    invited_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    responded_at TIMESTAMPTZ,
    CONSTRAINT uq_rfq_supplier UNIQUE (rfq_id, supplier_profile_id)
);

CREATE TABLE quotations (
    id UUID PRIMARY KEY,
    rfq_id UUID NOT NULL REFERENCES rfqs(id) ON DELETE CASCADE,
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    quote_number VARCHAR(40) NOT NULL,
    valid_until DATE NOT NULL,
    lead_time_days INTEGER NOT NULL,
    subtotal_amount NUMERIC(19, 4) NOT NULL,
    tax_amount NUMERIC(19, 4) NOT NULL,
    shipping_amount NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    total_amount NUMERIC(19, 4) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'SUBMITTED',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_quotation_rfq_supplier UNIQUE (rfq_id, supplier_profile_id)
);
CREATE INDEX idx_quotations_rfq ON quotations(rfq_id);

CREATE TABLE quotation_items (
    id UUID PRIMARY KEY,
    quotation_id UUID NOT NULL REFERENCES quotations(id) ON DELETE CASCADE,
    rfq_item_id UUID NOT NULL REFERENCES rfq_items(id),
    product_variant_id UUID REFERENCES product_variants(id),
    unit_price NUMERIC(19, 4) NOT NULL,
    tax_rate NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    quoted_qty NUMERIC(16, 4) NOT NULL,
    line_total NUMERIC(19, 4) NOT NULL,
    remarks VARCHAR(300)
);

CREATE TABLE approval_workflows (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    min_amount NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    max_amount NUMERIC(19, 4),
    required_permission VARCHAR(80) NOT NULL DEFAULT 'po:approve',
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE approval_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    resource_type VARCHAR(40) NOT NULL,
    resource_id UUID NOT NULL,
    requested_by_user_id UUID NOT NULL REFERENCES users(id),
    amount NUMERIC(19, 4) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    decided_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_approval_requests_org ON approval_requests(organization_id, status);

CREATE TABLE approval_steps (
    id UUID PRIMARY KEY,
    approval_request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL,
    approver_user_id UUID REFERENCES users(id),
    delegated_from_user_id UUID REFERENCES users(id),
    decision VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    comments TEXT,
    decided_at TIMESTAMPTZ
);

CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects(id),
    quotation_id UUID REFERENCES quotations(id),
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id),
    po_number VARCHAR(40) NOT NULL UNIQUE,
    revision_number INTEGER NOT NULL DEFAULT 1,
    approval_request_id UUID REFERENCES approval_requests(id),
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    subtotal_amount NUMERIC(19, 4) NOT NULL,
    tax_amount NUMERIC(19, 4) NOT NULL,
    shipping_amount NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    total_amount NUMERIC(19, 4) NOT NULL,
    issued_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_po_org ON purchase_orders(organization_id);
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_profile_id);

CREATE TABLE purchase_order_items (
    id UUID PRIMARY KEY,
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    boq_item_id UUID REFERENCES boq_items(id),
    product_variant_id UUID REFERENCES product_variants(id),
    description VARCHAR(300) NOT NULL,
    uom_code VARCHAR(16) NOT NULL REFERENCES units_of_measure(code),
    ordered_qty NUMERIC(16, 4) NOT NULL,
    received_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    rejected_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    unit_price NUMERIC(19, 4) NOT NULL,
    tax_rate NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    line_total NUMERIC(19, 4) NOT NULL
);

CREATE TABLE deliveries (
    id UUID PRIMARY KEY,
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    delivery_note_number VARCHAR(64) NOT NULL,
    received_by_user_id UUID NOT NULL REFERENCES users(id),
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status VARCHAR(24) NOT NULL DEFAULT 'RECORDED'
);

CREATE TABLE delivery_items (
    id UUID PRIMARY KEY,
    delivery_id UUID NOT NULL REFERENCES deliveries(id) ON DELETE CASCADE,
    purchase_order_item_id UUID NOT NULL REFERENCES purchase_order_items(id),
    delivered_qty NUMERIC(16, 4) NOT NULL,
    accepted_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    rejected_qty NUMERIC(16, 4) NOT NULL DEFAULT 0.0000,
    rejection_reason VARCHAR(300)
);

CREATE TABLE inspections (
    id UUID PRIMARY KEY,
    delivery_id UUID NOT NULL REFERENCES deliveries(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    inspector_user_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(24) NOT NULL,
    notes TEXT,
    inspected_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE supplier_invoices (
    id UUID PRIMARY KEY,
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    supplier_profile_id UUID NOT NULL REFERENCES supplier_profiles(id),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    invoice_number VARCHAR(64) NOT NULL,
    invoice_date DATE NOT NULL,
    subtotal_amount NUMERIC(19, 4) NOT NULL,
    tax_amount NUMERIC(19, 4) NOT NULL,
    total_amount NUMERIC(19, 4) NOT NULL,
    reconciliation_status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED',
    reconciliation_notes TEXT,
    file_id UUID REFERENCES files(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_supplier_invoice_num UNIQUE (supplier_profile_id, invoice_number)
);
CREATE INDEX idx_invoices_org ON supplier_invoices(organization_id);
