INSERT INTO users (email, first_name, last_name, role, status, active, created_at)
VALUES
    ('viki@gc2borg.onmicrosoft.com', 'Viki', 'Test', 'STUDENT', 'APPROVED', true, NOW()),
    ('deren@gc2borg.onmicrosoft.com', 'Deren', 'Test', 'SUPERADMIN', 'APPROVED', true, NOW()),
    ('cherry@gc2borg.onmicrosoft.com', 'Cherry', 'Test', 'ADMIN', 'APPROVED', true, NOW())
ON CONFLICT (email) DO UPDATE
    SET role = EXCLUDED.role,
        status = EXCLUDED.status,
        active = EXCLUDED.active;