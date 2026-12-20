-- Password semua akun dev: Password123!
INSERT INTO users (username, employee_number, full_name, email, phone, password_hash, is_active)
VALUES
    ('admin',      'EMP-0001', 'System Administrator', 'admin@kodadesk.local',      '0811000001', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('sup.it',     'EMP-0002', 'Rina Supervisor IT',   'rina.sup@kodadesk.local',   '0811000002', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('sup.net',    'EMP-0003', 'Bima Supervisor Net',  'bima.sup@kodadesk.local',   '0811000003', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('agent.andi', 'EMP-0004', 'Andi Teknisi IT',      'andi.agent@kodadesk.local', '0811000004', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('agent.sari', 'EMP-0005', 'Sari Teknisi Net',     'sari.agent@kodadesk.local', '0811000005', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('req.budi',   'EMP-0006', 'Budi Karyawan',        'budi.req@kodadesk.local',   '0811000006', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE),
    ('req.dewi',   'EMP-0007', 'Dewi Karyawan',        'dewi.req@kodadesk.local',   '0811000007', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6V5rP5Z4zZ9F6vH8G2K1L3M4u', TRUE)
ON CONFLICT (username) DO NOTHING;

-- Mapping User Roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON
    (u.username = 'admin'      AND r.code = 'ADMIN') OR
    (u.username = 'sup.it'     AND r.code = 'SUPERVISOR') OR
    (u.username = 'sup.net'    AND r.code = 'SUPERVISOR') OR
    (u.username = 'agent.andi' AND r.code = 'AGENT') OR
    (u.username = 'agent.sari' AND r.code = 'AGENT') OR
    (u.username = 'req.budi'   AND r.code = 'REQUESTER') OR
    (u.username = 'req.dewi'   AND r.code = 'REQUESTER')
ON CONFLICT DO NOTHING;

-- Support Teams
INSERT INTO support_teams (code, name, description, is_active)
VALUES
    ('IT_SUPPORT',  'IT Support',            'Handles hardware, laptop, peripherals, and desktop software issues', TRUE),
    ('NET_INFRA',   'Network & Infra',       'Handles VPN, Wi-Fi, LAN, and server connectivity', TRUE),
    ('APP_SUPPORT', 'Enterprise App Support', 'Handles ERP, HRIS, and internal business applications', TRUE)
ON CONFLICT (code) DO NOTHING;

-- Support Team Memberships
INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'SUPERVISOR', TRUE
FROM support_teams st JOIN users u ON (st.code = 'IT_SUPPORT' AND u.username = 'sup.it')
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'SUPERVISOR', TRUE
FROM support_teams st JOIN users u ON (st.code = 'NET_INFRA' AND u.username = 'sup.net')
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'AGENT', TRUE
FROM support_teams st JOIN users u ON (st.code = 'IT_SUPPORT' AND u.username = 'agent.andi')
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'AGENT', TRUE
FROM support_teams st JOIN users u ON (st.code = 'NET_INFRA' AND u.username = 'agent.sari')
ON CONFLICT (support_team_id, user_id) DO NOTHING;

-- Categories (Terhubung ke Support Team untuk Automatic Ticket Routing)
INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'HARDWARE', 'Hardware', 'Laptop, monitor, keyboard, printer, and workstation devices', TRUE
FROM support_teams st WHERE st.code = 'IT_SUPPORT'
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'SOFTWARE', 'Software & OS', 'OS installation, office suite, and desktop software access', TRUE
FROM support_teams st WHERE st.code = 'IT_SUPPORT'
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'NETWORK', 'Network & VPN', 'Corporate Wi-Fi, LAN port, and remote VPN connection', TRUE
FROM support_teams st WHERE st.code = 'NET_INFRA'
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'ERP_APP', 'Internal Application', 'ERP, finance, and HRIS system access or bug reports', TRUE
FROM support_teams st WHERE st.code = 'APP_SUPPORT'
ON CONFLICT (code) DO NOTHING;