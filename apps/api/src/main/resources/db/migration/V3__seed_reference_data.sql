-- V3: Reference Cities (Hyderabad Pilot + India Cities) and Core System RBAC Roles & Permissions

INSERT INTO cities (id, name, state_code, country_code, is_pilot, is_active) VALUES
('11111111-1111-4111-8111-111111111001', 'Hyderabad', 'TG', 'IN', TRUE, TRUE),
('11111111-1111-4111-8111-111111111002', 'Bengaluru', 'KA', 'IN', FALSE, TRUE),
('11111111-1111-4111-8111-111111111003', 'Mumbai', 'MH', 'IN', FALSE, TRUE),
('11111111-1111-4111-8111-111111111004', 'Pune', 'MH', 'IN', FALSE, TRUE),
('11111111-1111-4111-8111-111111111005', 'Chennai', 'TN', 'IN', FALSE, TRUE),
('11111111-1111-4111-8111-111111111006', 'Visakhapatnam', 'AP', 'IN', FALSE, TRUE);

INSERT INTO permissions (id, code, module, description) VALUES
('22222222-2222-4222-8222-222222220001', 'org:read', 'organization', 'View organization profile, branches, and dashboard'),
('22222222-2222-4222-8222-222222220002', 'org:update', 'organization', 'Update organization details and settings'),
('22222222-2222-4222-8222-222222220003', 'org:branches:manage', 'organization', 'Create and manage organization branches'),
('22222222-2222-4222-8222-222222220004', 'team:read', 'organization', 'View teams and team assignments'),
('22222222-2222-4222-8222-222222220005', 'team:manage', 'organization', 'Create teams and manage team members'),
('22222222-2222-4222-8222-222222220006', 'member:read', 'organization', 'View organization members and invitations'),
('22222222-2222-4222-8222-222222220007', 'member:invite', 'organization', 'Invite new members or revoke pending invitations'),
('22222222-2222-4222-8222-222222220008', 'member:manage', 'organization', 'Change member roles and remove members'),
('22222222-2222-4222-8222-222222220009', 'role:read', 'authorization', 'View roles and permission matrices'),
('22222222-2222-4222-8222-222222220010', 'role:manage', 'authorization', 'Create custom organization roles and update permissions'),
('22222222-2222-4222-8222-222222220011', 'audit:read', 'audit', 'View organization audit events'),
('22222222-2222-4222-8222-222222220012', 'project:read', 'construction', 'View construction projects and site logs'),
('22222222-2222-4222-8222-222222220013', 'project:manage', 'construction', 'Create and manage construction projects'),
('22222222-2222-4222-8222-222222220014', 'procurement:read', 'procurement', 'View BOQs, RFQs, quotations, and purchase orders'),
('22222222-2222-4222-8222-222222220015', 'procurement:manage', 'procurement', 'Manage BOQs, RFQs, and purchase orders'),
('22222222-2222-4222-8222-222222220016', 'po:approve', 'procurement', 'Approve purchase orders within configured thresholds');

INSERT INTO roles (id, organization_id, scope, code, name, description, is_system) VALUES
('33333333-3333-4333-8333-333333330001', NULL, 'ORGANIZATION', 'ORG_OWNER', 'Organization Owner', 'Full administrative, financial, and governance authority across the organization', TRUE),
('33333333-3333-4333-8333-333333330002', NULL, 'ORGANIZATION', 'ORG_ADMIN', 'Organization Admin', 'Manages members, teams, branches, roles, and operational configuration', TRUE),
('33333333-3333-4333-8333-333333330003', NULL, 'ORGANIZATION', 'PROCUREMENT_MANAGER', 'Procurement Manager', 'Manages BOQs, RFQs, supplier quotations, and PO drafts', TRUE),
('33333333-3333-4333-8333-333333330004', NULL, 'ORGANIZATION', 'QUANTITY_SURVEYOR', 'Quantity Surveyor', 'Manages BOQ takeoffs, cost estimates, and site measurements', TRUE),
('33333333-3333-4333-8333-333333330005', NULL, 'ORGANIZATION', 'FINANCE_APPROVER', 'Finance Approver', 'Approves purchase orders and reviews audit/expenditure records', TRUE),
('33333333-3333-4333-8333-333333330006', NULL, 'ORGANIZATION', 'PROJECT_DIRECTOR', 'Project Director', 'Oversees projects, teams, and procurement execution', TRUE),
('33333333-3333-4333-8333-333333330007', NULL, 'ORGANIZATION', 'VIEWER', 'Workspace Viewer', 'Read-only visibility across organization projects and teams', TRUE);

-- ORG_OWNER gets all organization permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330001', id FROM permissions;

-- ORG_ADMIN gets all except po:approve by default (governance separation)
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330002', id FROM permissions WHERE code <> 'po:approve';

-- PROCUREMENT_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330003', id FROM permissions
WHERE code IN ('org:read', 'team:read', 'member:read', 'role:read', 'project:read', 'procurement:read', 'procurement:manage');

-- QUANTITY_SURVEYOR
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330004', id FROM permissions
WHERE code IN ('org:read', 'team:read', 'project:read', 'procurement:read', 'procurement:manage');

-- FINANCE_APPROVER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330005', id FROM permissions
WHERE code IN ('org:read', 'member:read', 'role:read', 'audit:read', 'project:read', 'procurement:read', 'po:approve');

-- PROJECT_DIRECTOR
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330006', id FROM permissions
WHERE code IN ('org:read', 'team:read', 'team:manage', 'member:read', 'role:read', 'audit:read', 'project:read', 'project:manage', 'procurement:read', 'po:approve');

-- VIEWER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '33333333-3333-4333-8333-333333330007', id FROM permissions
WHERE code IN ('org:read', 'team:read', 'member:read', 'role:read', 'project:read', 'procurement:read');
