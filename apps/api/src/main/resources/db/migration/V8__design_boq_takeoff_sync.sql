-- V8: 3D-to-BOQ Takeoff Mapping, Provenance & Sync History

ALTER TABLE boqs
    ADD COLUMN source_design_id UUID REFERENCES design_projects(id) ON DELETE SET NULL,
    ADD COLUMN source_design_version_number INTEGER;

ALTER TABLE boq_items
    ADD COLUMN source_component_key VARCHAR(120),
    ADD COLUMN mapped_product_id UUID REFERENCES products(id) ON DELETE SET NULL,
    ADD COLUMN mapped_component_ids_json JSONB;

ALTER TABLE rfqs
    ADD COLUMN source_design_id UUID REFERENCES design_projects(id) ON DELETE SET NULL;

CREATE TABLE design_boq_sync_logs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    design_version_number INTEGER NOT NULL,
    boq_id UUID NOT NULL REFERENCES boqs(id) ON DELETE CASCADE,
    boq_version_number INTEGER NOT NULL,
    trigger_reason VARCHAR(40) NOT NULL,
    is_estimate BOOLEAN NOT NULL DEFAULT TRUE,
    lines_summary_json JSONB NOT NULL,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_design_boq_sync_design ON design_boq_sync_logs(design_project_id, created_at DESC);
