
-- =====================================================
-- BIODIVERSITY PLATFORM
-- CRIACAO DO UTILIZADOR ADMINISTRADOR
-- Tabela: user_account
-- =====================================================

START TRANSACTION;

INSERT INTO user_account (
    created_at,
    email,
    institution_id,
    last_login_at,
    name,
    password_hash,
    role_id,
    status,
    updated_at,
    username,
    nuit
)
SELECT
    CURRENT_TIMESTAMP(6),
    'admin@wes.co.mz',
    i.id,
    NULL,
    'Administrador da Plataforma',
    '$2a$10$73VhxS/DKrq1jD9.jM.UIOkfeBDqQEB3McC/7.29Z9a0tCca.cvFm',
    r.id,
    'ACTIVE',
    CURRENT_TIMESTAMP(6),
    'admin',
    '100000000'
FROM institution i
INNER JOIN role r
    ON r.id = 1
   AND r.code = 'ADMINISTRADOR'
LEFT JOIN user_account existing
    ON existing.username = 'admin'
    OR existing.email = 'admin@wes.co.mz'
WHERE i.id = 1714
  AND existing.id IS NULL;

SET @users_inserted = ROW_COUNT();

COMMIT;
