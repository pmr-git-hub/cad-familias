-- ============================================================================
-- validacao.sql — conferência do banco novo depois da subida (somente leitura)
-- Rode no schema recriado, do mesmo jeito que o coletar-schema.sql.
-- Esperado: Flyway começando na V1, 16 tabelas, colunas geradas presentes,
-- nenhuma constraint com nome gerado pelo Hibernate (FK.../UK...), nenhum
-- ON DELETE CASCADE.
-- ============================================================================

-- 1) Histórico do Flyway: deve começar na V1, tudo success = 1
SELECT installed_rank, version, description, script, success
FROM flyway_schema_history
ORDER BY installed_rank;

-- 2) Tabelas: 16 de domínio + flyway_schema_history, collation uniforme
SELECT table_name, table_collation
FROM information_schema.tables
WHERE table_schema = DATABASE()
ORDER BY table_name;

-- 3) Colunas geradas B1–B4 e suas uniques
SELECT table_name, column_name, generation_expression
FROM information_schema.columns
WHERE table_schema = DATABASE()
  AND column_name IN ('vinculo_ativo_key', 'referencia_ativa_key')
ORDER BY table_name;

SELECT table_name, index_name, column_name
FROM information_schema.statistics
WHERE table_schema = DATABASE()
  AND non_unique = 0
ORDER BY table_name, index_name, seq_in_index;

-- 4) Nenhuma constraint com nome gerado (FK.../UK... do Hibernate)
SELECT constraint_name, table_name
FROM information_schema.table_constraints
WHERE table_schema = DATABASE()
  AND (constraint_name REGEXP '^FK[0-9a-z]{20,}$'
       OR constraint_name REGEXP '^UK[0-9a-z]{20,}$');

-- 5) Regras de exclusão: nenhum CASCADE; SET NULL só em atendimento
SELECT constraint_name, table_name, delete_rule
FROM information_schema.referential_constraints
WHERE constraint_schema = DATABASE()
ORDER BY delete_rule, table_name;

-- 6) Enums conferindo com o Java (tipo_acompanhamento no conjunto novo)
SELECT table_name, column_name, column_type
FROM information_schema.columns
WHERE table_schema = DATABASE()
  AND data_type = 'enum'
ORDER BY table_name, column_name;

-- 7) usuario: uniques e NOT NULL presentes
SELECT column_name, is_nullable
FROM information_schema.columns
WHERE table_schema = DATABASE()
  AND table_name = 'usuario'
ORDER BY ordinal_position;

-- 8) Invariantes B1–B4 nos dados (tudo deve vir zero)
SELECT 'B1 duplicado ativo/suspenso' AS verificacao, COUNT(*) AS total
FROM (
    SELECT pessoa_id, servico_id FROM vinculo_pessoa_servico
    WHERE status IN ('ATIVO', 'SUSPENSO')
    GROUP BY pessoa_id, servico_id HAVING COUNT(*) > 1
) t;

SELECT 'B3 duplicado ativo/suspenso' AS verificacao, COUNT(*) AS total
FROM (
    SELECT familia_id, programa_id FROM vinculo_familia_programa
    WHERE status IN ('ATIVO', 'SUSPENSO')
    GROUP BY familia_id, programa_id HAVING COUNT(*) > 1
) t;

SELECT 'B2 duplicado ativo' AS verificacao, COUNT(*) AS total
FROM (
    SELECT tecnico_id, equipamento_id FROM tecnico_equipamento
    WHERE ativo = TRUE
    GROUP BY tecnico_id, equipamento_id HAVING COUNT(*) > 1
) t;

SELECT 'B4 familia com 2+ referencias ativas' AS verificacao, COUNT(*) AS total
FROM (
    SELECT familia_id FROM pessoa
    WHERE is_referencia = TRUE AND ativo = TRUE
    GROUP BY familia_id HAVING COUNT(*) > 1
) t;
