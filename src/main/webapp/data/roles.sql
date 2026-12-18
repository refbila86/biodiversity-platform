-- =====================================================
-- BIODIVERSITY PLATFORM
-- IMPORTACAO DOS PERFIS DE UTILIZADOR
-- Tabela: role
-- =====================================================

START TRANSACTION;

INSERT INTO role (
    id,
    active,
    code,
    description,
    name,
    created_at,
    updated_at
)
VALUES
(
    1,
    b'1',
    'ADMINISTRADOR',
    'Gere configuração, contas, listas e parâmetros',
    'Administrador',
    NULL,
    NULL
),
(
    2,
    b'1',
    'EDITOR_INSTITUCIONAL',
    'Regista e actualiza os dados da sua instituição',
    'Editor institucional',
    '2026-12-09 07:01:52.805504',
    '2026-12-09 07:01:52.805511'
),
(
    3,
    b'1',
    'VALIDADOR',
    'Revê e valida dados submetidos',
    'Validador',
    '2026-12-09 07:01:52.808630',
    '2026-12-09 07:01:52.808636'
),
(
    4,
    b'1',
    'VISUALIZADOR_TECNICO',
    'Consulta dados e relatórios com detalhe técnico',
    'Visualizador técnico',
    '2026-12-09 07:01:52.811380',
    '2026-12-09 07:01:52.811385'
),
(
    5,
    b'1',
    'DECISOR',
    'Consulta painéis e relatórios para decisão',
    'Decisor',
    '2026-12-09 07:01:52.814234',
    '2026-12-09 07:01:52.814240'
)
ON DUPLICATE KEY UPDATE
    id = id;

COMMIT;
