-- V10: Tejas Nirman Implementation Checklist & Project Control Center (17 Normalized Tables + Permissions + Seed Tasks)

INSERT INTO permissions (id, code, module, description) VALUES
('22222222-2222-4222-8222-222222220019', 'project_control:read', 'project_control', 'View Project Control Center dashboard, checklist, sprints, milestones, blockers, and QA gates'),
('22222222-2222-4222-8222-222222220020', 'project_control:manage', 'project_control', 'Create/edit checklist tasks, assign owners, update statuses, override gates, and configure settings');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.organization_id IS NULL
  AND r.code IN ('ORG_OWNER', 'PROJECT_DIRECTOR')
  AND p.code IN ('project_control:read', 'project_control:manage');

CREATE TABLE implementation_projects (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    code VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    target_release_date DATE,
    owner_user_id UUID NOT NULL REFERENCES users(id),
    created_by UUID NOT NULL REFERENCES users(id),
    updated_by UUID NOT NULL REFERENCES users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_proj_org_code UNIQUE (organization_id, code),
    CONSTRAINT chk_impl_proj_status CHECK (status IN ('PLANNING', 'ACTIVE', 'ON_HOLD', 'COMPLETED'))
);
CREATE INDEX idx_impl_projects_org ON implementation_projects(organization_id);

CREATE TABLE implementation_phases (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    phase_number INTEGER NOT NULL,
    code VARCHAR(32) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    owner_user_id UUID REFERENCES users(id),
    target_date DATE,
    sort_order INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_phase_num UNIQUE (implementation_project_id, phase_number)
);
CREATE INDEX idx_impl_phases_project ON implementation_phases(implementation_project_id, sort_order);

CREATE TABLE implementation_modules (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    code VARCHAR(48) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(300),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_mod_code UNIQUE (implementation_project_id, code)
);

CREATE TABLE implementation_tasks (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    phase_id UUID NOT NULL REFERENCES implementation_phases(id) ON DELETE CASCADE,
    module_id UUID NOT NULL REFERENCES implementation_modules(id) ON DELETE RESTRICT,
    task_code VARCHAR(32) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(24) NOT NULL DEFAULT 'NOT_STARTED',
    start_date DATE,
    due_date DATE,
    estimated_hours NUMERIC(8, 2) NOT NULL DEFAULT 4.00,
    actual_hours NUMERIC(8, 2) NOT NULL DEFAULT 0.00,
    evidence_required BOOLEAN NOT NULL DEFAULT FALSE,
    completion_notes TEXT,
    override_reason TEXT,
    completed_at TIMESTAMPTZ,
    completed_by UUID REFERENCES users(id),
    created_by UUID NOT NULL REFERENCES users(id),
    updated_by UUID NOT NULL REFERENCES users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_task_code UNIQUE (implementation_project_id, task_code),
    CONSTRAINT chk_impl_task_priority CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_impl_task_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'BLOCKED', 'IN_REVIEW', 'COMPLETED'))
);
CREATE INDEX idx_impl_tasks_org_status ON implementation_tasks(organization_id, status);
CREATE INDEX idx_impl_tasks_phase ON implementation_tasks(phase_id, status);
CREATE INDEX idx_impl_tasks_due ON implementation_tasks(due_date);

CREATE TABLE implementation_task_dependencies (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    depends_on_task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_task_dep UNIQUE (task_id, depends_on_task_id),
    CONSTRAINT chk_impl_task_dep_self CHECK (task_id <> depends_on_task_id)
);
CREATE INDEX idx_impl_deps_task ON implementation_task_dependencies(task_id);

CREATE TABLE implementation_task_assignees (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    is_primary BOOLEAN NOT NULL DEFAULT TRUE,
    assigned_by UUID NOT NULL REFERENCES users(id),
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_task_assignee UNIQUE (task_id, user_id)
);
CREATE INDEX idx_impl_assignees_user ON implementation_task_assignees(user_id);

CREATE TABLE implementation_task_comments (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    author_user_id UUID NOT NULL REFERENCES users(id),
    body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_impl_comments_task ON implementation_task_comments(task_id, created_at DESC);

CREATE TABLE implementation_task_attachments (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    file_id UUID NOT NULL REFERENCES files(id) ON DELETE CASCADE,
    uploaded_by UUID NOT NULL REFERENCES users(id),
    caption VARCHAR(240),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_impl_attachments_task ON implementation_task_attachments(task_id);

CREATE TABLE implementation_task_checklists (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    label VARCHAR(300) NOT NULL,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_by UUID REFERENCES users(id),
    completed_at TIMESTAMPTZ,
    sort_order INTEGER NOT NULL DEFAULT 1
);
CREATE INDEX idx_impl_checklists_task ON implementation_task_checklists(task_id, sort_order);

CREATE TABLE implementation_milestones (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    phase_id UUID NOT NULL REFERENCES implementation_phases(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PLANNED',
    owner_user_id UUID REFERENCES users(id),
    achieved_at TIMESTAMPTZ,
    created_by UUID NOT NULL REFERENCES users(id),
    updated_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_impl_milestone_status CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'AT_RISK', 'READY', 'ACHIEVED'))
);

CREATE TABLE implementation_blockers (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    task_id UUID REFERENCES implementation_tasks(id) ON DELETE SET NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    severity VARCHAR(16) NOT NULL DEFAULT 'HIGH',
    status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
    owner_user_id UUID REFERENCES users(id),
    reported_by UUID NOT NULL REFERENCES users(id),
    resolved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_impl_blocker_sev CHECK (severity IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_impl_blocker_status CHECK (status IN ('OPEN', 'MITIGATED', 'RESOLVED'))
);

CREATE TABLE implementation_risks (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    phase_id UUID REFERENCES implementation_phases(id) ON DELETE SET NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    likelihood VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    impact VARCHAR(16) NOT NULL DEFAULT 'HIGH',
    mitigation_plan TEXT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'IDENTIFIED',
    owner_user_id UUID REFERENCES users(id),
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_impl_risk_likelihood CHECK (likelihood IN ('HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_impl_risk_impact CHECK (impact IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_impl_risk_status CHECK (status IN ('IDENTIFIED', 'MITIGATING', 'MITIGATED', 'CLOSED'))
);

CREATE TABLE implementation_activity_events (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    task_id UUID REFERENCES implementation_tasks(id) ON DELETE SET NULL,
    actor_user_id UUID NOT NULL REFERENCES users(id),
    actor_email VARCHAR(255) NOT NULL,
    action VARCHAR(64) NOT NULL,
    summary VARCHAR(320) NOT NULL,
    details_json JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_impl_activity_project ON implementation_activity_events(implementation_project_id, created_at DESC);

CREATE TABLE implementation_sprints (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    goal VARCHAR(300),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PLANNED',
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_impl_sprint_status CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED'))
);

CREATE TABLE implementation_sprint_tasks (
    sprint_id UUID NOT NULL REFERENCES implementation_sprints(id) ON DELETE CASCADE,
    task_id UUID NOT NULL REFERENCES implementation_tasks(id) ON DELETE CASCADE,
    PRIMARY KEY (sprint_id, task_id)
);

CREATE TABLE implementation_test_results (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    phase_id UUID REFERENCES implementation_phases(id) ON DELETE SET NULL,
    suite_name VARCHAR(160) NOT NULL,
    test_category VARCHAR(32) NOT NULL,
    total_cases INTEGER NOT NULL,
    passed_cases INTEGER NOT NULL,
    failed_cases INTEGER NOT NULL,
    pending_cases INTEGER NOT NULL,
    coverage_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(24) NOT NULL,
    executed_by UUID REFERENCES users(id),
    executed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    notes TEXT,
    CONSTRAINT chk_impl_test_cat CHECK (test_category IN ('UNIT', 'INTEGRATION', 'SECURITY', 'UI', 'E2E', 'PERFORMANCE')),
    CONSTRAINT chk_impl_test_status CHECK (status IN ('PASSED', 'FAILED', 'PENDING'))
);

CREATE TABLE implementation_release_gates (
    id UUID PRIMARY KEY,
    implementation_project_id UUID NOT NULL REFERENCES implementation_projects(id) ON DELETE CASCADE,
    gate_code VARCHAR(48) NOT NULL,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(32) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    approved_by UUID REFERENCES users(id),
    approved_at TIMESTAMPTZ,
    notes TEXT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_impl_gate_code UNIQUE (implementation_project_id, gate_code),
    CONSTRAINT chk_impl_gate_cat CHECK (category IN ('SECURITY', 'QA', 'INFRASTRUCTURE', 'PILOT', 'APPROVAL')),
    CONSTRAINT chk_impl_gate_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);
