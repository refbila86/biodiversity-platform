-- ============================================================
-- INSERT MAIN_UNIT - Unidades Principais do Estado
-- sector_id = id da tabela sector onde sector.code = '10000' + prefixo + '0'
-- Ex: 58A000141 -> sector.code = '10000580'
-- ============================================================

-- use biodiversity_platform;

select * from main_unit;

DELETE FROM main_unit;

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '14A000241', 'INSPECAO DO MINISTERIO PUBLICO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000140'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '14A000241');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '15A000141', 'MINISTERIO DA DEFESA NACIONAL', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000150'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '15A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '17A000141', 'MINISTERIO DO INTERIOR', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000170'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '17A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '21A000141', 'MINISTERIO DOS NEGOCIOS ESTRANGEIROS E COOPERACAO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000210'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '21A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '23A000141', 'MINISTERIO DA JUSTICA E ASSUNTOS CONSTITUCIONAIS E RELIGIOSOS', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000230'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '23A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '25A000141', 'MINISTERIO DA ADMINISTRACAO ESTATAL E FUNCAO PUBLICA', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000250'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '25A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '25A002341', 'MINISTERIO DA ADMINISTRACAO ESTATAL E FUNCAO PUBLICA  TRANSITORIO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000250'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '25A002341');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '26A000141', 'MINISTERIO DA PLANIFICACAO E DESENVOLVIMETO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000260'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '26A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '27A000141', 'MINISTERIO DAS FINANCAS', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000270'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '27A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '27A005641', 'MINISTERIO DE ECONOMIA E FINANCAS - TRANSITORIO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000270'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '27A005641');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '31A000141', 'MINISTERIO DO TRABALHO GENERO E ACCAO SOCIAL', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000310'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '31A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '35A000141', 'MINISTERIO DA AGRICULTURA AMBIENTE E PESCAS (MAAP)', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000350'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '35A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '39A000141', 'MINISTERIO DOS RECURSOS MINERAIS E ENERGIA', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000390'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '39A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '39A002141', 'MINISTERIO DOS RECURSOS MINERAIS E ENERGIA  TRANSITORIO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000390'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '39A002141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '41A000141', 'MINISTERIO DA ECONOMIA', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000410'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '41A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '43A000141', 'MINISTERIO DA CULTURA E TURISMO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000430'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '43A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '43A001241', 'MINISTERIO DA CULTURA E TURISMO - TRANSITORIO', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000430'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '43A001241');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '45A000141', 'MINISTERIO DOS TRANSPORTES E LOGISTICA', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000450'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '45A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '47A000141', 'MINISTERIO DAS OBRAS PUBLICAS E HABITACAO E RECURSOS HIDRICOS', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000470'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '47A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '50A000141', 'MINISTERIO DA EDUCACAO E CULTURA', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000500'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '50A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '50A005041', 'MINISTERIO DA EDUCACAO - DIRECCAO DO PROJECTO HEST', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000500'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '50A005041');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '52A000141', 'MINISTERIO DAS COMUNICACOES E TRANSFORMACAO DIGITAL', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000520'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '52A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '58A000141', 'MINISTERIO DA SAUDE', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000580'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '58A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '60A000141', 'MINISTERIO  DOS COMBATENTES', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000600'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '60A000141');

INSERT INTO main_unit (code, description, sector_id, is_active, status, created_at, updated_at, version)
SELECT '62A000141', 'MINISTERIO DO GENERO, CRIANCA E ACCAO SOCIAL', s.id, 1, 'ACTIVE', NOW(6), NOW(6), 0
FROM sector s WHERE s.code = '10000620'
AND NOT EXISTS (SELECT 1 FROM main_unit m WHERE m.code = '62A000141');