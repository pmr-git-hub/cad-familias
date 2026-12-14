-- V20__renomear_servicos_para_servico.sql
RENAME TABLE servicos TO servico;

ALTER TABLE servico RENAME INDEX idx_servicos_equipamento_id TO idx_servico_equipamento_id;
ALTER TABLE servico RENAME INDEX idx_servicos_ativo TO idx_servico_ativo;
ALTER TABLE servico RENAME INDEX idx_servicos_nome TO idx_servico_nome;
