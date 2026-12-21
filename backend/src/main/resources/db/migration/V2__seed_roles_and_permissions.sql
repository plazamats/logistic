-- =============================================================================
-- LOGISTIQ — V2 Reference Roles & Permissions
-- Realistic South African sample data is loaded in dev profile by DevDataSeeder
-- so BCrypt password hashes are always generated dynamically (no static secrets).
-- =============================================================================

INSERT INTO roles (id, name, description) VALUES
    ('11111111-1111-1111-1111-111111111101', 'SUPER_ADMIN', 'Full system access across all organisations'),
    ('11111111-1111-1111-1111-111111111102', 'ADMIN', 'Company operations, employees and settings'),
    ('11111111-1111-1111-1111-111111111103', 'FLEET_MANAGER', 'Manage vehicles, drivers and maintenance'),
    ('11111111-1111-1111-1111-111111111104', 'DISPATCHER', 'Create shipments and manage dispatch operations'),
    ('11111111-1111-1111-1111-111111111105', 'DRIVER', 'View assigned deliveries and submit delivery proof')
ON CONFLICT (name) DO NOTHING;

INSERT INTO permissions (code, description) VALUES
    ('ORGANISATION_MANAGE', 'Manage organisations and settings'),
    ('USER_MANAGE', 'Manage users and role assignments'),
    ('FLEET_READ', 'View fleet vehicles'),
    ('FLEET_WRITE', 'Create, update, archive vehicles'),
    ('DRIVER_READ', 'View drivers'),
    ('DRIVER_WRITE', 'Create and update drivers'),
    ('SHIPMENT_READ', 'View shipments'),
    ('SHIPMENT_WRITE', 'Create and update shipments'),
    ('DISPATCH_MANAGE', 'Assign vehicles and drivers to shipments'),
    ('MAINTENANCE_MANAGE', 'Manage vehicle maintenance records'),
    ('EXPENSE_READ', 'View expenses and fuel records'),
    ('EXPENSE_WRITE', 'Create and approve expenses'),
    ('ANALYTICS_READ', 'View analytics and export reports'),
    ('DELIVERY_UPDATE', 'Update assigned delivery status and proof')
ON CONFLICT (code) DO NOTHING;

-- SUPER_ADMIN gets all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '11111111-1111-1111-1111-111111111101', id FROM permissions
ON CONFLICT DO NOTHING;

-- ADMIN gets all company permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '11111111-1111-1111-1111-111111111102', id FROM permissions
ON CONFLICT DO NOTHING;

-- FLEET_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '11111111-1111-1111-1111-111111111103', id FROM permissions
WHERE code IN ('FLEET_READ','FLEET_WRITE','DRIVER_READ','DRIVER_WRITE','MAINTENANCE_MANAGE','EXPENSE_READ','EXPENSE_WRITE','ANALYTICS_READ','SHIPMENT_READ')
ON CONFLICT DO NOTHING;

-- DISPATCHER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '11111111-1111-1111-1111-111111111104', id FROM permissions
WHERE code IN ('FLEET_READ','DRIVER_READ','SHIPMENT_READ','SHIPMENT_WRITE','DISPATCH_MANAGE','ANALYTICS_READ')
ON CONFLICT DO NOTHING;

-- DRIVER
INSERT INTO role_permissions (role_id, permission_id)
SELECT '11111111-1111-1111-1111-111111111105', id FROM permissions
WHERE code IN ('SHIPMENT_READ','DELIVERY_UPDATE')
ON CONFLICT DO NOTHING;
