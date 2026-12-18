-- Importacao de 29 unidades principais para main_unit.
-- sector_code e o codigo informado na lista; main_unit.sector_id recebe sector.id.
-- Codigos de main_unit ja existentes serao ignorados.

CREATE TEMPORARY TABLE tmp_main_unit_import (
    code VARCHAR(20) NOT NULL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    sector_code VARCHAR(20) NOT NULL
);

INSERT INTO tmp_main_unit_import (code, description, sector_code) VALUES
('01A000121', 'PRESIDENCIA DA REPUBLICA', '10000010'),
('02A000121', 'GABINETE DO PRIMEIRO MINISTRO', '10000020'),
('05A000121', 'ASSEMBLEIA DA REPUBLICA', '10000050'),
('07A000121', 'TRIBUNAL SUPREMO', '10000070'),
('11A000121', 'TRIBUNAL ADMINISTRATIVO', '10000110'),
('13A000121', 'PROCURADORIA GERAL DA REPUBLICA', '10000130'),
('15A000121', 'MINISTERIO DA DEFESA NACIONAL', '10000150'),
('17A000121', 'MINISTERIO DO INTERIOR', '10000170'),
('21A000121', 'MINISTERIO DOS NEGOCIOS ESTRANGEIROS E COOPERACAO', '10000210'),
('23A000121', 'MINISTERIO DA JUSTICA E ASSUNTOS CONSTITUCIONAIS E RELIGIOSOS', '10000230'),
('25A000121', 'MINISTERIO DA ADMINISTRACAO ESTATAL E FUNCAO PUBLICA', '10000250'),
('26A000121', 'MINISTERIO DA PLANIFICACAO E DESENVOLVIMETO', '10000260'),
('27A000121', 'MINISTERIO DAS FINANCAS', '10000270'),
('27A000521', 'DIRECÇÃO NACIONAL DE PLANIFICAÇÃO E ORCAMENTO', '10000270'),
('28A000121', 'INSPECCAO GERAL DE SEGURANCA ALIMENTAR E ECONOMICA - IGSAE - UI', '10000280'),
('29A000121', 'INSPECCAO GERAL DO ESTADO - UI', '10000290'),
('31A000121', 'MINISTERIO DO TRABALHO GENERO E ACÇAO SOCIAL', '10000310'),
('35A000121', 'MINISTERIO DA AGRICULTURA AMBIENTE E PESCAS (MAAP)', '10000350'),
('39A000121', 'MINISTERIO DOS RECURSOS MINERAIS E ENERGIA', '10000390'),
('41A000121', 'MINISTERIO DA ECONOMIA', '10000410'),
('43A000121', 'MINISTERIO DA CULTURA E TURISMO', '10000430'),
('45A000121', 'MINISTERIO DOS TRANSPORTES E LOGISTICA', '10000450'),
('47A000121', 'MINISTERIO DAS OBRAS PUBLICAS E HABITACAO E RECURSOS HIDRICOS', '10000470'),
('50A000121', 'MINISTERIO DA EDUCACAO E CULTURA', '10000500'),
('52A000121', 'MINISTERIO DAS COMUNICACOES E TRANSFORMACAO DIGITAL', '10000520'),
('54A000121', 'MINISTERIO DA JUVENTUDE E DESPORTO', '10000540'),
('58A000121', 'MINISTERIO DA SAUDE', '10000580'),
('60A000121', 'MINISTERIO DOS COMBATENTES', '10000600'),
('62A000121', 'MINISTERIO DO GENERO, CRIANCA E ACCAO SOCIAL', '10000620');

-- Validacao: esta consulta deve devolver ZERO linhas.
-- Se devolver resultados, ha sectores em falta ou codigos de sector duplicados.
SELECT src.code AS main_unit_code, src.sector_code,
       COUNT(s.id) AS matching_sectors
FROM tmp_main_unit_import src
LEFT JOIN sector s ON s.code = src.sector_code
GROUP BY src.code, src.sector_code
HAVING COUNT(s.id) <> 1;

-- Verificar unidades que ja existem e serao ignoradas.
SELECT mu.id, mu.code, mu.description
FROM main_unit mu
JOIN tmp_main_unit_import src ON src.code = mu.code;

-- Inserir apenas quando existir exactamente um sector correspondente.
INSERT INTO main_unit (
    is_active, code, created_at, description, status, version, sector_id
)
SELECT
    b'1',
    src.code,
    CURRENT_TIMESTAMP(6),
    src.description,
    'ACTIVE',
    0,
    s.id
FROM tmp_main_unit_import src
JOIN sector s ON s.code = src.sector_code
WHERE NOT EXISTS (
    SELECT 1 FROM main_unit existing WHERE existing.code = src.code
)
AND (
    SELECT COUNT(*) FROM sector s2 WHERE s2.code = src.sector_code
) = 1;

-- Confirmacao dos registos correspondentes aos codigos fornecidos.
SELECT mu.id, mu.code, mu.description, mu.sector_id, s.code AS sector_code
FROM main_unit mu
JOIN tmp_main_unit_import src ON src.code = mu.code
JOIN sector s ON s.id = mu.sector_id
ORDER BY mu.code;

DROP TEMPORARY TABLE tmp_main_unit_import;
