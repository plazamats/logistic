-- =============================================================================
-- LOGISTIQ — V1 Initial Normalized PostgreSQL Schema
-- All primary keys use UUID. Monetary values use NUMERIC(14,2) (ZAR default).
-- Strict organisation-level tenant isolation via organisation_id foreign keys.
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Organisations
CREATE TABLE organisations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(150) NOT NULL,
    registration_no VARCHAR(60) UNIQUE,
    tax_number      VARCHAR(60),
    email           VARCHAR(150) NOT NULL,
    phone           VARCHAR(40),
    address         TEXT,
    city            VARCHAR(80),
    province        VARCHAR(80),
    country         VARCHAR(80) NOT NULL DEFAULT 'South Africa',
    currency        VARCHAR(10) NOT NULL DEFAULT 'ZAR',
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Roles
CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 3. Permissions
CREATE TABLE permissions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Role-Permission join table
CREATE TABLE role_permissions (
    role_id       UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- 4. Users
CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    role_id         UUID NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
    first_name      VARCHAR(80) NOT NULL,
    last_name       VARCHAR(80) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    phone           VARCHAR(40),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at   TIMESTAMPTZ,
    reset_token     VARCHAR(120),
    reset_token_exp TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_org ON users(organisation_id);
CREATE INDEX idx_users_email ON users(email);

-- 5. Refresh Tokens (rotation supported)
CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(255) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN NOT NULL DEFAULT FALSE,
    replaced_by VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);

-- 6. Vehicles
CREATE TABLE vehicles (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    registration_number VARCHAR(40) NOT NULL,
    make                VARCHAR(60) NOT NULL,
    model               VARCHAR(60) NOT NULL,
    year                INT NOT NULL,
    vehicle_type        VARCHAR(40) NOT NULL,
    vin                 VARCHAR(40) NOT NULL,
    capacity_kg         NUMERIC(10,2) NOT NULL,
    fuel_type           VARCHAR(30) NOT NULL,
    current_mileage_km  NUMERIC(12,2) NOT NULL DEFAULT 0,
    insurance_expiry    DATE,
    licence_expiry      DATE,
    status              VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    archived            BOOLEAN NOT NULL DEFAULT FALSE,
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_vehicle_org_reg UNIQUE (organisation_id, registration_number),
    CONSTRAINT uq_vehicle_vin UNIQUE (vin)
);

CREATE INDEX idx_vehicles_org_status ON vehicles(organisation_id, status);

-- 7. Drivers
CREATE TABLE drivers (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id      UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    user_id              UUID REFERENCES users(id) ON DELETE SET NULL,
    full_name            VARCHAR(150) NOT NULL,
    email                VARCHAR(150) NOT NULL,
    phone                VARCHAR(40) NOT NULL,
    licence_number       VARCHAR(60) NOT NULL,
    licence_category     VARCHAR(20) NOT NULL,
    licence_expiry_date  DATE NOT NULL,
    employment_status    VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    availability_status  VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    emergency_contact    VARCHAR(150),
    assigned_vehicle_id  UUID REFERENCES vehicles(id) ON DELETE SET NULL,
    rating               NUMERIC(3,2) DEFAULT 5.00,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_driver_org_licence UNIQUE (organisation_id, licence_number)
);

CREATE INDEX idx_drivers_org_status ON drivers(organisation_id, employment_status, availability_status);

-- 8. Routes
CREATE TABLE routes (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id       UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    name                  VARCHAR(150) NOT NULL,
    origin_address        TEXT NOT NULL,
    origin_lat            DOUBLE PRECISION NOT NULL,
    origin_lng            DOUBLE PRECISION NOT NULL,
    destination_address   TEXT NOT NULL,
    destination_lat       DOUBLE PRECISION NOT NULL,
    destination_lng       DOUBLE PRECISION NOT NULL,
    distance_km           NUMERIC(10,2) NOT NULL DEFAULT 0,
    estimated_duration_min INT NOT NULL DEFAULT 0,
    provider              VARCHAR(40) NOT NULL DEFAULT 'OSRM',
    polyline_json         TEXT,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_routes_org ON routes(organisation_id);

-- 9. Route Stops
CREATE TABLE route_stops (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id        UUID NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    stop_order      INT NOT NULL,
    label           VARCHAR(150) NOT NULL,
    address         TEXT NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    eta_offset_min  INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_route_stops_route ON route_stops(route_id, stop_order);

-- 10. Shipments
CREATE TABLE shipments (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    tracking_number     VARCHAR(40) NOT NULL UNIQUE,
    sender_name         VARCHAR(150) NOT NULL,
    sender_phone        VARCHAR(40),
    sender_email        VARCHAR(150),
    recipient_name      VARCHAR(150) NOT NULL,
    recipient_phone     VARCHAR(40),
    recipient_email     VARCHAR(150),
    pickup_address      TEXT NOT NULL,
    pickup_lat          DOUBLE PRECISION,
    pickup_lng          DOUBLE PRECISION,
    delivery_address    TEXT NOT NULL,
    delivery_lat        DOUBLE PRECISION,
    delivery_lng        DOUBLE PRECISION,
    description         TEXT,
    weight_kg           NUMERIC(10,2) NOT NULL DEFAULT 0,
    dimensions_cm       VARCHAR(60),
    priority            VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    status              VARCHAR(30) NOT NULL DEFAULT 'CREATED',
    expected_pickup_at  TIMESTAMPTZ,
    expected_delivery_at TIMESTAMPTZ,
    actual_pickup_at    TIMESTAMPTZ,
    actual_delivery_at  TIMESTAMPTZ,
    quoted_revenue      NUMERIC(14,2) DEFAULT 0.00,
    assigned_driver_id  UUID REFERENCES drivers(id) ON DELETE SET NULL,
    assigned_vehicle_id UUID REFERENCES vehicles(id) ON DELETE SET NULL,
    route_id            UUID REFERENCES routes(id) ON DELETE SET NULL,
    created_by          UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_shipments_org_status ON shipments(organisation_id, status);
CREATE INDEX idx_shipments_tracking ON shipments(tracking_number);
CREATE INDEX idx_shipments_dates ON shipments(expected_pickup_at, expected_delivery_at);

-- 11. Shipment Status History
CREATE TABLE shipment_status_history (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shipment_id UUID NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
    status      VARCHAR(30) NOT NULL,
    note        TEXT,
    changed_by  UUID REFERENCES users(id) ON DELETE SET NULL,
    changed_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_shipment_history_shipment ON shipment_status_history(shipment_id, changed_at DESC);

-- 12. Dispatch Assignments
CREATE TABLE dispatch_assignments (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id  UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    shipment_id      UUID NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
    driver_id        UUID NOT NULL REFERENCES drivers(id) ON DELETE RESTRICT,
    vehicle_id       UUID NOT NULL REFERENCES vehicles(id) ON DELETE RESTRICT,
    dispatched_by    UUID REFERENCES users(id) ON DELETE SET NULL,
    scheduled_start  TIMESTAMPTZ NOT NULL,
    scheduled_end    TIMESTAMPTZ NOT NULL,
    status           VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    notes            TEXT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_dispatch_driver_window ON dispatch_assignments(driver_id, scheduled_start, scheduled_end);
CREATE INDEX idx_dispatch_vehicle_window ON dispatch_assignments(vehicle_id, scheduled_start, scheduled_end);
CREATE INDEX idx_dispatch_org_status ON dispatch_assignments(organisation_id, status);

-- 13. Vehicle Locations (real-time + simulation flag)
CREATE TABLE vehicle_locations (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vehicle_id  UUID NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    driver_id   UUID REFERENCES drivers(id) ON DELETE SET NULL,
    shipment_id UUID REFERENCES shipments(id) ON DELETE SET NULL,
    latitude    DOUBLE PRECISION NOT NULL,
    longitude   DOUBLE PRECISION NOT NULL,
    speed_kmh   NUMERIC(6,2) DEFAULT 0,
    heading_deg NUMERIC(5,2) DEFAULT 0,
    simulated   BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_vehicle_locations_vehicle_time ON vehicle_locations(vehicle_id, recorded_at DESC);

-- 14. Maintenance Records
CREATE TABLE maintenance_records (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id   UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    vehicle_id        UUID NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    maintenance_type  VARCHAR(40) NOT NULL,
    description       TEXT NOT NULL,
    service_provider  VARCHAR(150),
    service_date      DATE NOT NULL,
    next_service_date DATE,
    mileage_at_service NUMERIC(12,2),
    cost              NUMERIC(14,2) NOT NULL DEFAULT 0.00,
    status            VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    document_path     VARCHAR(255),
    notes             TEXT,
    created_by        UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_maintenance_org_vehicle ON maintenance_records(organisation_id, vehicle_id);
CREATE INDEX idx_maintenance_next_date ON maintenance_records(next_service_date);

-- 15. Fuel Records
CREATE TABLE fuel_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    vehicle_id      UUID NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    driver_id       UUID REFERENCES drivers(id) ON DELETE SET NULL,
    fill_date       DATE NOT NULL,
    litres          NUMERIC(10,2) NOT NULL,
    price_per_litre NUMERIC(10,2) NOT NULL,
    total_cost      NUMERIC(14,2) NOT NULL,
    odometer_km     NUMERIC(12,2),
    station_name    VARCHAR(150),
    receipt_path    VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_fuel_org_vehicle ON fuel_records(organisation_id, vehicle_id, fill_date DESC);

-- 16. Expenses
CREATE TABLE expenses (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    vehicle_id      UUID REFERENCES vehicles(id) ON DELETE SET NULL,
    driver_id       UUID REFERENCES drivers(id) ON DELETE SET NULL,
    category        VARCHAR(40) NOT NULL,
    description     TEXT NOT NULL,
    amount          NUMERIC(14,2) NOT NULL,
    currency        VARCHAR(10) NOT NULL DEFAULT 'ZAR',
    expense_date    DATE NOT NULL,
    receipt_path    VARCHAR(255),
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    approved_by     UUID REFERENCES users(id) ON DELETE SET NULL,
    approved_at     TIMESTAMPTZ,
    created_by      UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_expenses_org_date ON expenses(organisation_id, expense_date DESC);

-- 17. Incidents
CREATE TABLE incidents (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    driver_id       UUID REFERENCES drivers(id) ON DELETE SET NULL,
    vehicle_id      UUID REFERENCES vehicles(id) ON DELETE SET NULL,
    shipment_id     UUID REFERENCES shipments(id) ON DELETE SET NULL,
    severity        VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    title           VARCHAR(150) NOT NULL,
    description     TEXT NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    reported_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_incidents_org ON incidents(organisation_id, status);

-- 18. Notifications
CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    user_id         UUID REFERENCES users(id) ON DELETE CASCADE,
    type            VARCHAR(40) NOT NULL,
    severity        VARCHAR(20) NOT NULL DEFAULT 'INFO',
    title           VARCHAR(150) NOT NULL,
    message         TEXT NOT NULL,
    read_flag       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user_read ON notifications(user_id, read_flag, created_at DESC);

-- 19. Delivery Proofs
CREATE TABLE delivery_proofs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shipment_id     UUID NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
    recipient_name  VARCHAR(150) NOT NULL,
    signature_data  TEXT,
    photo_path      VARCHAR(255),
    notes           TEXT,
    submitted_by    UUID REFERENCES users(id) ON DELETE SET NULL,
    submitted_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_delivery_proofs_shipment ON delivery_proofs(shipment_id);

-- 20. Audit Logs
CREATE TABLE audit_logs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID REFERENCES organisations(id) ON DELETE SET NULL,
    user_id         UUID REFERENCES users(id) ON DELETE SET NULL,
    action          VARCHAR(80) NOT NULL,
    entity_type     VARCHAR(60) NOT NULL,
    entity_id       VARCHAR(80),
    details         TEXT,
    ip_address      VARCHAR(60),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_org_time ON audit_logs(organisation_id, created_at DESC);
