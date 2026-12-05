-- V13: Stabilization — Enquiry tenant isolation, customer-to-builder project linking, and server-verified payment ledger

ALTER TABLE customer_enquiries
    ADD COLUMN IF NOT EXISTS requester_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS assigned_organization_id UUID REFERENCES organizations(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS linked_project_id UUID REFERENCES projects(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_customer_enquiries_assigned_org ON customer_enquiries(assigned_organization_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_customer_enquiries_requester_user ON customer_enquiries(requester_user_id, created_at DESC);

-- Bind seeded Hyderabad active enquiry exclusively to seeded Hyderabad builder org
UPDATE customer_enquiries
SET assigned_organization_id = '91000000-0000-4000-8000-000000000001'
WHERE reference_code = 'ENQ-HYD-1001'
  AND assigned_organization_id IS NULL;

-- Link residential construction projects to homeowner customers and accepted customer requirements
ALTER TABLE projects
    ADD COLUMN IF NOT EXISTS customer_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS source_enquiry_id UUID REFERENCES customer_enquiries(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_projects_customer_user ON projects(customer_user_id, created_at DESC);

-- Payment orders & idempotent webhook transaction log (Stage E)
CREATE TABLE IF NOT EXISTS payment_orders (
    id UUID PRIMARY KEY,
    order_reference VARCHAR(40) NOT NULL UNIQUE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    invoice_id UUID REFERENCES supplier_invoices(id) ON DELETE SET NULL,
    customer_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    gateway_mode VARCHAR(32) NOT NULL,
    gateway_order_id VARCHAR(120),
    currency VARCHAR(8) NOT NULL DEFAULT 'INR',
    amount_inr NUMERIC(19, 4) NOT NULL,
    status VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    purpose VARCHAR(200) NOT NULL,
    failure_reason VARCHAR(500),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_payment_orders_org_created ON payment_orders(organization_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_payment_orders_customer_created ON payment_orders(customer_user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS payment_transactions (
    id UUID PRIMARY KEY,
    payment_order_id UUID NOT NULL REFERENCES payment_orders(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    event_type VARCHAR(48) NOT NULL,
    provider_event_id VARCHAR(120) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL,
    amount_inr NUMERIC(19, 4) NOT NULL,
    signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
    payload_summary TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_payment_tx_order_created ON payment_transactions(payment_order_id, created_at DESC);
