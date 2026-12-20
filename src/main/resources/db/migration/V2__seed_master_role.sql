INSERT INTO roles (code, name, description)
VALUES
    ('REQUESTER',  'Requester',  'Internal employee who submits and tracks own support tickets'),
    ('AGENT',      'Agent',      'Support technician who handles assigned tickets'),
    ('SUPERVISOR', 'Supervisor', 'Support team lead who assigns and oversees team tickets'),
    ('ADMIN',      'Admin',      'System administrator managing users, roles, teams, and categories')
ON CONFLICT (code) DO NOTHING;