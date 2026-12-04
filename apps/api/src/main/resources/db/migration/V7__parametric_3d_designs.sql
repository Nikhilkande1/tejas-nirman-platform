-- V7: Parametric 3D Design Studio Tables + Design Permissions

CREATE TABLE design_projects (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    owner_user_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(180) NOT NULL,
    plot_width_mm INTEGER NOT NULL,
    plot_depth_mm INTEGER NOT NULL,
    grid_spacing_mm INTEGER NOT NULL DEFAULT 500,
    snap_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    grid_visible BOOLEAN NOT NULL DEFAULT TRUE,
    schema_version INTEGER NOT NULL DEFAULT 1,
    current_version_number INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_design_projects_org ON design_projects(organization_id, updated_at DESC);

CREATE TABLE design_floors (
    id UUID PRIMARY KEY,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    client_key VARCHAR(80) NOT NULL,
    name VARCHAR(120) NOT NULL,
    level_index INTEGER NOT NULL,
    elevation_mm INTEGER NOT NULL,
    floor_to_floor_height_mm INTEGER NOT NULL,
    slab_thickness_mm INTEGER NOT NULL,
    CONSTRAINT uq_design_floor_key UNIQUE (design_project_id, client_key)
);

CREATE TABLE design_layers (
    id UUID PRIMARY KEY,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    layer_key VARCHAR(48) NOT NULL,
    name VARCHAR(120) NOT NULL,
    parent_layer_key VARCHAR(48),
    sort_order INTEGER NOT NULL,
    is_visible BOOLEAN NOT NULL DEFAULT TRUE,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_design_layer_key UNIQUE (design_project_id, layer_key)
);

CREATE TABLE design_components (
    id UUID PRIMARY KEY,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    client_key VARCHAR(80) NOT NULL,
    floor_client_key VARCHAR(80) NOT NULL,
    layer_key VARCHAR(48) NOT NULL,
    component_type VARCHAR(40) NOT NULL,
    name VARCHAR(160) NOT NULL,
    pos_x_mm INTEGER NOT NULL,
    pos_y_mm INTEGER NOT NULL,
    pos_z_mm INTEGER NOT NULL,
    rot_x_deg NUMERIC(8, 2) NOT NULL DEFAULT 0.00,
    rot_y_deg NUMERIC(8, 2) NOT NULL DEFAULT 0.00,
    rot_z_deg NUMERIC(8, 2) NOT NULL DEFAULT 0.00,
    width_mm INTEGER NOT NULL,
    height_mm INTEGER NOT NULL,
    depth_mm INTEGER NOT NULL,
    material_id VARCHAR(64) NOT NULL,
    is_visible BOOLEAN NOT NULL DEFAULT TRUE,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    schema_version INTEGER NOT NULL DEFAULT 1,
    constraints_json JSONB,
    quantity_metadata_json JSONB,
    CONSTRAINT uq_design_comp_key UNIQUE (design_project_id, client_key)
);
CREATE INDEX idx_design_components_project ON design_components(design_project_id);

CREATE TABLE design_rooms (
    id UUID PRIMARY KEY,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    client_key VARCHAR(80) NOT NULL,
    floor_client_key VARCHAR(80) NOT NULL,
    name VARCHAR(120) NOT NULL,
    room_type VARCHAR(40) NOT NULL,
    x_mm INTEGER NOT NULL,
    z_mm INTEGER NOT NULL,
    width_mm INTEGER NOT NULL,
    depth_mm INTEGER NOT NULL,
    area_sq_mm BIGINT NOT NULL,
    floor_material_id VARCHAR(64) NOT NULL,
    wall_finish_material_id VARCHAR(64) NOT NULL,
    CONSTRAINT uq_design_room_key UNIQUE (design_project_id, client_key)
);

CREATE TABLE design_versions (
    id UUID PRIMARY KEY,
    design_project_id UUID NOT NULL REFERENCES design_projects(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    label VARCHAR(160) NOT NULL,
    snapshot_json JSONB NOT NULL,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_design_version_num UNIQUE (design_project_id, version_number)
);
CREATE INDEX idx_design_versions_project ON design_versions(design_project_id, version_number DESC);

INSERT INTO permissions (id, code, module, description) VALUES
('22222222-2222-4222-8222-222222220017', 'design:read', 'design', 'View and open parametric 3D house designs'),
('22222222-2222-4222-8222-222222220018', 'design:manage', 'design', 'Create, edit, save, snapshot, and restore parametric 3D designs');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.organization_id IS NULL
  AND r.code IN ('ORG_OWNER', 'ORG_ADMIN', 'PROJECT_DIRECTOR', 'QUANTITY_SURVEYOR', 'PROCUREMENT_MANAGER')
  AND p.code IN ('design:read', 'design:manage');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.organization_id IS NULL
  AND r.code IN ('VIEWER', 'FINANCE_APPROVER')
  AND p.code = 'design:read';
