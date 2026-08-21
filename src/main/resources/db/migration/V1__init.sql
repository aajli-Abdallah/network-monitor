-- V1: Initial schema for Network Monitor
-- Creates all tables with proper constraints and indexes

CREATE TABLE IF NOT EXISTS scan_sessions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    started_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at    TIMESTAMP,
    subnet          VARCHAR(50),
    devices_found   INTEGER NOT NULL DEFAULT 0,
    devices_online  INTEGER NOT NULL DEFAULT 0,
    ports_scanned   INTEGER NOT NULL DEFAULT 0,
    status          VARCHAR(20) NOT NULL DEFAULT 'RUNNING'
                        CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED')),
    error_message   TEXT
);

CREATE TABLE IF NOT EXISTS devices (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ip_address      VARCHAR(45) NOT NULL UNIQUE,
    mac_address     VARCHAR(17),
    hostname        VARCHAR(255),
    vendor          VARCHAR(255),
    alias           VARCHAR(255),
    notes           TEXT,
    status          VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN'
                        CHECK (status IN ('ONLINE', 'OFFLINE', 'UNKNOWN')),
    response_time_ms BIGINT,
    first_seen      TIMESTAMP NOT NULL DEFAULT NOW(),
    last_seen       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS open_ports (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    port_number     INTEGER NOT NULL,
    protocol        VARCHAR(10) NOT NULL DEFAULT 'TCP'
                        CHECK (protocol IN ('TCP', 'UDP')),
    service_name    VARCHAR(100),
    device_id       UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    scan_session_id UUID REFERENCES scan_sessions(id) ON DELETE SET NULL
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_device_ip      ON devices(ip_address);
CREATE INDEX IF NOT EXISTS idx_device_mac     ON devices(mac_address);
CREATE INDEX IF NOT EXISTS idx_device_status  ON devices(status);
CREATE INDEX IF NOT EXISTS idx_scan_started   ON scan_sessions(started_at DESC);
CREATE INDEX IF NOT EXISTS idx_open_port_dev  ON open_ports(device_id);
CREATE INDEX IF NOT EXISTS idx_open_port_sess ON open_ports(scan_session_id);
