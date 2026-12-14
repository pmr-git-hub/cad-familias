-- V22__adicionar_inativacao_em_pessoa.sql
ALTER TABLE pessoa
    ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN inativado_em DATETIME NULL,
    ADD COLUMN inativado_por BIGINT NULL;

CREATE INDEX idx_pessoa_familia_ativo ON pessoa(familia_id, ativo);
