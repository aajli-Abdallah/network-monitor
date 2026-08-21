-- V2: Seed data for demonstration purposes
-- Inserts a completed scan session and sample devices

-- Completed scan session (yesterday)
INSERT INTO scan_sessions (id, started_at, completed_at, subnet, devices_found, devices_online, ports_scanned, status)
VALUES (
    gen_random_uuid(),
    NOW() - INTERVAL '1 hour',
    NOW() - INTERVAL '59 minutes',
    '192.168.1.0/24',
    5, 3, 8,
    'COMPLETED'
);

-- Sample devices
INSERT INTO devices (ip_address, mac_address, hostname, vendor, alias, status, response_time_ms, first_seen, last_seen)
VALUES
    ('192.168.1.1',  'c8:3a:35:00:11:22', 'router.local',       'Tenda',          'Home Router',       'ONLINE',  2,   NOW() - INTERVAL '7 days', NOW()),
    ('192.168.1.10', 'b8:27:eb:ab:cd:ef', 'raspberrypi.local',  'Raspberry Pi',   'Pi-hole Server',    'ONLINE',  5,   NOW() - INTERVAL '5 days', NOW()),
    ('192.168.1.20', '3c:22:fb:11:22:33', 'macbook.local',      'Apple',          'My MacBook',        'ONLINE',  1,   NOW() - INTERVAL '3 days', NOW()),
    ('192.168.1.30', 'ac:63:be:aa:bb:cc', 'samsung-tv.local',   'Samsung',        'Living Room TV',    'OFFLINE', NULL, NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 hour'),
    ('192.168.1.40', '00:0c:29:dd:ee:ff', 'dev-vm.local',       'VMware',         'Dev VM',            'OFFLINE', NULL, NOW() - INTERVAL '1 day',  NOW() - INTERVAL '2 hours');

-- Open ports for the router
INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 80,  'TCP', 'HTTP',  d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.1'
LIMIT 1;

INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 443, 'TCP', 'HTTPS', d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.1'
LIMIT 1;

-- Open ports for Raspberry Pi
INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 22,  'TCP', 'SSH',   d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.10'
LIMIT 1;

INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 53,  'TCP', 'DNS',   d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.10'
LIMIT 1;

INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 80,  'TCP', 'HTTP',  d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.10'
LIMIT 1;

-- Open port for MacBook
INSERT INTO open_ports (port_number, protocol, service_name, device_id, scan_session_id)
SELECT 22,  'TCP', 'SSH',   d.id, s.id
FROM devices d, scan_sessions s
WHERE d.ip_address = '192.168.1.20'
LIMIT 1;
