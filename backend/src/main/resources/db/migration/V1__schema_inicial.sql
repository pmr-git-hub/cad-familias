-- ============================================================================
-- V1__schema_inicial.sql — Cad Ribeirão (squash da cadeia antiga V2–V22)
-- ----------------------------------------------------------------------------
-- Schema inicial equalizado, gerado a partir da comparação entre o banco de
-- desenvolvimento, as migrations antigas e as entidades Java
-- (ver comparacao-banco-migrations-entidades.md, 14/12/2026).
--
-- Decisões embutidas neste schema:
--   * Convenções uniformes: InnoDB, utf8mb4 / utf8mb4_0900_ai_ci,
--     nomes fk_* / uk_* / uq_* / idx_* / ck_*, BOOLEAN para booleanos,
--     DATETIME(6) para LocalDateTime, DATE para LocalDate.
--   * Enums do Java como ENUM no banco (conjuntos fechados; valor novo exige
--     migration, o que é intencional: protege contra escrita fora da aplicação).
--     Inclui atendimento.modalidade e vinculo_pessoa_servico.status, que antes
--     eram VARCHAR por acidente histórico.
--   * servico.tipo_acompanhamento usa o conjunto canônico do Java:
--     GERAL, GESTACAO, SAUDE_MENTAL, DEPENDENCIA_QUIMICA, IDOSO,
--     CRIANCA_ADOLESCENTE (decisão do Silvinho, 14/12/2026).
--   * B1–B4 (unicidade "só entre ativos") via coluna gerada + UNIQUE:
--     linhas fora do estado bloqueante geram NULL e o MySQL aceita vários
--     NULL num índice único, preservando o histórico sem limite.
--     Vínculo SUSPENSO BLOQUEIA novo vínculo (decisão fechada por enquanto,
--     14/12/2026): as colunas geradas de B1/B3 incluem ATIVO e SUSPENSO.
--     Relaxar depois é uma migration simples (recriar a coluna gerada só com
--     ATIVO); apertar depois poderia exigir limpeza de dados. Por isso o
--     desenho conservador agora.
--   * ON DELETE RESTRICT como regra (preservação de histórico), sem CASCADE.
--     Única exceção: atendimento.servico_id / programa_id com SET NULL,
--     para o atendimento histórico sobreviver à remoção do serviço/programa.
--   * Defaults no banco espelham os inicializadores/@PrePersist das
--     entidades, para inserts manuais/scripts se comportarem como a aplicação.
--   * criado_por/atualizado_por/inativado_por continuam BIGINT sem FK
--     (auditoria), como no desenho atual.
--
-- As colunas geradas (*_ativo_key, referencia_ativa_key) NÃO são mapeadas nas
-- entidades Java: o Hibernate em ddl-auto=validate ignora colunas não
-- mapeadas, e coluna gerada não aceita valor em INSERT/UPDATE.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- equipamento
-- ----------------------------------------------------------------------------
CREATE TABLE equipamento (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(300) NOT NULL,
    tipo           ENUM('CRAS', 'CREAS', 'SCFV', 'ACOLHIMENTO', 'OUTRO') NOT NULL,
    cep            VARCHAR(9)   NULL,
    logradouro     VARCHAR(255) NULL,
    numero         VARCHAR(20)  NULL,
    complemento    VARCHAR(255) NULL,
    bairro         VARCHAR(255) NULL,
    cidade         VARCHAR(255) NULL,
    estado         VARCHAR(2)   NULL,
    telefone       VARCHAR(20)  NULL,
    email          VARCHAR(255) NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT       NOT NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por BIGINT       NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- tecnico
-- ----------------------------------------------------------------------------
CREATE TABLE tecnico (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    nome                  VARCHAR(300) NOT NULL,
    cpf                   VARCHAR(14)  NOT NULL,
    registro_profissional VARCHAR(255) NULL,
    especialidade         ENUM('ASSISTENTE_SOCIAL', 'PSICOLOGO', 'OUTRO') NOT NULL,
    ativo                 BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em             DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por            BIGINT       NOT NULL,
    atualizado_em         DATETIME(6)  NULL,
    atualizado_por        BIGINT       NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tecnico_cpf UNIQUE (cpf)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- usuario
-- Unicidades e NOT NULL que a entidade já declarava, mas o banco não tinha.
-- ----------------------------------------------------------------------------
CREATE TABLE usuario (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    tecnico_id    BIGINT       NOT NULL,
    nome_usuario  VARCHAR(255) NOT NULL,
    senha         VARCHAR(255) NOT NULL,
    perfil        ENUM('ADMIN', 'USUARIO') NOT NULL,
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    ultimo_acesso DATETIME(6)  NULL,
    criado_em     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_nome_usuario UNIQUE (nome_usuario),
    CONSTRAINT uk_usuario_tecnico UNIQUE (tecnico_id),
    CONSTRAINT fk_usuario_tecnico
        FOREIGN KEY (tecnico_id) REFERENCES tecnico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- familia
-- ----------------------------------------------------------------------------
CREATE TABLE familia (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    codigo_cadunico VARCHAR(255) NULL,
    situacao        ENUM('ATIVA', 'INATIVA', 'SUSPENSA', 'DESLIGADA')
                    NOT NULL DEFAULT 'ATIVA',
    criado_em       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por      BIGINT       NOT NULL,
    atualizado_em   DATETIME(6)  NULL,
    atualizado_por  BIGINT       NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- pessoa
-- B4: no máximo uma pessoa de referência ATIVA por família, via coluna
-- gerada. Referência inativada gera NULL e libera o posto para outra pessoa.
-- "Exatamente uma" continua sendo regra da aplicação (o banco garante
-- "no máximo uma", nunca "pelo menos uma").
-- ----------------------------------------------------------------------------
CREATE TABLE pessoa (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    familia_id           BIGINT       NOT NULL,
    nome                 VARCHAR(300) NOT NULL,
    cpf                  VARCHAR(14)  NULL,
    nis                  VARCHAR(255) NULL,
    rg_numero            VARCHAR(255) NULL,
    rg_orgao_expeditor   VARCHAR(255) NULL,
    rg_data_expedicao    DATE         NULL,
    data_nascimento      DATE         NOT NULL,
    is_referencia        BOOLEAN      NOT NULL DEFAULT FALSE,
    parentesco           ENUM('CONJUGE', 'FILHO', 'PAI_MAE', 'OUTRO',
                              'FILHA', 'PAI', 'MAE', 'AVO', 'NETO', 'IRMAO',
                              'IRMA', 'TIO', 'TIA', 'SOBRINHO', 'SOBRINHA',
                              'PRIMO', 'PRIMA', 'ENTEADO', 'ENTEADA', 'GENRO',
                              'NORA', 'SOGRO', 'SOGRA', 'CUNHADO', 'CUNHADA')
                         NULL,
    telefone             VARCHAR(255) NULL,
    sexo                 ENUM('MASCULINO', 'FEMININO') NULL,
    renda_mensal         BIGINT       NULL,
    logradouro           VARCHAR(255) NULL,
    numero_endereco      VARCHAR(255) NULL,
    bairro               VARCHAR(255) NULL,
    cidade               VARCHAR(255) NULL,
    uf                   VARCHAR(2)   NULL,
    cep                  VARCHAR(9)   NULL,
    ponto_referencia     VARCHAR(255) NULL,
    localizacao_domicilio ENUM('ZONA_URBANA', 'ZONA_RURAL', 'ABRIGO') NULL,
    ativo                BOOLEAN      NOT NULL DEFAULT TRUE,
    inativado_em         DATETIME(6)  NULL,
    inativado_por        BIGINT       NULL,
    criado_em            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por           BIGINT       NOT NULL,
    atualizado_em        DATETIME(6)  NULL,
    atualizado_por       BIGINT       NULL,
    referencia_ativa_key BIGINT
        GENERATED ALWAYS AS (
            CASE WHEN is_referencia = TRUE AND ativo = TRUE
                 THEN familia_id END
        ) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uq_pessoa_cpf UNIQUE (cpf),
    CONSTRAINT uk_pessoa_referencia_ativa UNIQUE (referencia_ativa_key),
    CONSTRAINT fk_pessoa_familia
        FOREIGN KEY (familia_id) REFERENCES familia (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_pessoa_familia_ativo (familia_id, ativo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- programa_social
-- orgao_gestor VARCHAR(300): intenção da migration antiga (a entidade deve
-- declarar length = 300 — ver ajustes-entidades.md).
-- ----------------------------------------------------------------------------
CREATE TABLE programa_social (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(300) NOT NULL,
    criterios      TEXT         NULL,
    orgao_gestor   VARCHAR(300) NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT       NOT NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_programa_social_ativo (ativo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- servico
-- tipo_acompanhamento: conjunto canônico do Java (decisão de 14/12/2026).
-- equipamento_id continua BIGINT na entidade, mas a FK existe no banco.
-- ----------------------------------------------------------------------------
CREATE TABLE servico (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    equipamento_id      BIGINT       NOT NULL,
    nome                VARCHAR(300) NOT NULL,
    descricao           TEXT         NULL,
    publico_alvo        VARCHAR(300) NULL,
    faixa_etaria_min    INT          NULL,
    faixa_etaria_max    INT          NULL,
    dia_semana          VARCHAR(100) NULL,
    horario             VARCHAR(100) NULL,
    tipo_acompanhamento ENUM('GERAL', 'GESTACAO', 'SAUDE_MENTAL',
                             'DEPENDENCIA_QUIMICA', 'IDOSO',
                             'CRIANCA_ADOLESCENTE')
                        NOT NULL DEFAULT 'GERAL',
    tem_lista_presenca  BOOLEAN      NOT NULL DEFAULT FALSE,
    ativo               BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em           DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por          BIGINT       NOT NULL,
    atualizado_em       DATETIME(6)  NULL,
    atualizado_por      BIGINT       NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_servico_nome_equipamento UNIQUE (nome, equipamento_id),
    CONSTRAINT ck_servico_faixa_etaria CHECK (
        faixa_etaria_min IS NULL
        OR faixa_etaria_max IS NULL
        OR faixa_etaria_min <= faixa_etaria_max
    ),
    CONSTRAINT fk_servico_equipamento
        FOREIGN KEY (equipamento_id) REFERENCES equipamento (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_servico_equipamento_id (equipamento_id),
    KEY idx_servico_ativo (ativo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- tecnico_equipamento (B2)
-- No máximo um vínculo ativo por par técnico/equipamento; inativos ilimitados.
-- ----------------------------------------------------------------------------
CREATE TABLE tecnico_equipamento (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    tecnico_id     BIGINT      NOT NULL,
    equipamento_id BIGINT      NOT NULL,
    data_inicio    DATE        NOT NULL,
    data_fim       DATE        NULL,
    ativo          BOOLEAN     NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT      NOT NULL,
    vinculo_ativo_key VARCHAR(64)
        GENERATED ALWAYS AS (
            CASE WHEN ativo = TRUE
                 THEN CONCAT(tecnico_id, ':', equipamento_id) END
        ) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_tecnico_equipamento_ativo UNIQUE (vinculo_ativo_key),
    CONSTRAINT ck_tecnico_equipamento_periodo CHECK (
        data_fim IS NULL OR data_fim >= data_inicio
    ),
    CONSTRAINT fk_tecnico_equipamento_tecnico
        FOREIGN KEY (tecnico_id) REFERENCES tecnico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tecnico_equipamento_equipamento
        FOREIGN KEY (equipamento_id) REFERENCES equipamento (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_tecnico_equipamento_tecnico (tecnico_id),
    KEY idx_tecnico_equipamento_equipamento (equipamento_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- prontuario
-- motivo_encerramento anulável: prontuário aberto não tem motivo.
-- (A entidade deve passar a nullable = true — ver ajustes-entidades.md.)
-- ----------------------------------------------------------------------------
CREATE TABLE prontuario (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    familia_id          BIGINT      NOT NULL,
    equipamento_id      BIGINT      NOT NULL,
    tecnico_id          BIGINT      NOT NULL,
    data_abertura       DATE        NOT NULL,
    data_fechamento     DATE        NULL,
    status              ENUM('ABERTO', 'ENCERRADO', 'SUSPENSO')
                        NOT NULL DEFAULT 'ABERTO',
    motivo_encerramento TEXT        NULL,
    criado_em           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por          BIGINT      NOT NULL,
    atualizado_em       DATETIME(6) NULL,
    atualizado_por      BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_prontuario_periodo CHECK (
        data_fechamento IS NULL OR data_fechamento >= data_abertura
    ),
    CONSTRAINT fk_prontuario_familia
        FOREIGN KEY (familia_id) REFERENCES familia (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_prontuario_equipamento
        FOREIGN KEY (equipamento_id) REFERENCES equipamento (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_prontuario_tecnico
        FOREIGN KEY (tecnico_id) REFERENCES tecnico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_prontuario_familia (familia_id),
    KEY idx_prontuario_equipamento (equipamento_id),
    KEY idx_prontuario_tecnico (tecnico_id),
    KEY idx_prontuario_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- atendimento
-- servico_id/programa_id com ON DELETE SET NULL (histórico sobrevive);
-- as demais FKs com RESTRICT.
-- ----------------------------------------------------------------------------
CREATE TABLE atendimento (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    prontuario_id  BIGINT      NOT NULL,
    tecnico_id     BIGINT      NOT NULL,
    pessoa_id      BIGINT      NULL,
    servico_id     BIGINT      NULL,
    programa_id    BIGINT      NULL,
    data           DATETIME(6) NOT NULL,
    tipo           ENUM('VISITA_DOMICILIAR', 'ATENDIMENTO_PRESENCIAL',
                        'CONTATO_TELEFONICO', 'OUTRO') NOT NULL,
    modalidade     ENUM('INDIVIDUAL', 'GRUPO') NOT NULL DEFAULT 'INDIVIDUAL',
    descricao      TEXT        NOT NULL,
    criado_em      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT      NOT NULL,
    atualizado_em  DATETIME(6) NULL,
    atualizado_por BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_atendimento_prontuario
        FOREIGN KEY (prontuario_id) REFERENCES prontuario (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_atendimento_tecnico
        FOREIGN KEY (tecnico_id) REFERENCES tecnico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_atendimento_pessoa
        FOREIGN KEY (pessoa_id) REFERENCES pessoa (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_atendimento_servico
        FOREIGN KEY (servico_id) REFERENCES servico (id)
        ON DELETE SET NULL ON UPDATE RESTRICT,
    CONSTRAINT fk_atendimento_programa
        FOREIGN KEY (programa_id) REFERENCES programa_social (id)
        ON DELETE SET NULL ON UPDATE RESTRICT,
    KEY idx_atendimento_prontuario (prontuario_id),
    KEY idx_atendimento_tecnico (tecnico_id),
    KEY idx_atendimento_pessoa (pessoa_id),
    KEY idx_atendimento_servico (servico_id),
    KEY idx_atendimento_programa (programa_id),
    KEY idx_atendimento_data (data)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- encaminhamento
-- ----------------------------------------------------------------------------
CREATE TABLE encaminhamento (
    id                     BIGINT      NOT NULL AUTO_INCREMENT,
    familia_id             BIGINT      NOT NULL,
    equipamento_origem_id  BIGINT      NOT NULL,
    equipamento_destino_id BIGINT      NOT NULL,
    tecnico_id             BIGINT      NOT NULL,
    data                   DATETIME(6) NOT NULL,
    motivo                 TEXT        NOT NULL,
    status                 ENUM('PENDENTE', 'ACEITO', 'RECUSADO', 'CONCLUIDO')
                           NOT NULL DEFAULT 'PENDENTE',
    criado_em              DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por             BIGINT      NOT NULL,
    atualizado_em          DATETIME(6) NULL,
    atualizado_por         BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_encaminhamento_familia
        FOREIGN KEY (familia_id) REFERENCES familia (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_encaminhamento_equipamento_origem
        FOREIGN KEY (equipamento_origem_id) REFERENCES equipamento (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_encaminhamento_equipamento_destino
        FOREIGN KEY (equipamento_destino_id) REFERENCES equipamento (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_encaminhamento_tecnico
        FOREIGN KEY (tecnico_id) REFERENCES tecnico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_encaminhamento_familia (familia_id),
    KEY idx_encaminhamento_equipamento_origem (equipamento_origem_id),
    KEY idx_encaminhamento_equipamento_destino (equipamento_destino_id),
    KEY idx_encaminhamento_tecnico (tecnico_id),
    KEY idx_encaminhamento_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- vinculo_familia_programa (B3)
-- ATIVO e SUSPENSO bloqueiam novo vínculo da mesma família no mesmo programa;
-- CANCELADO libera (reingresso permitido, histórico preservado).
-- ----------------------------------------------------------------------------
CREATE TABLE vinculo_familia_programa (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    familia_id     BIGINT      NOT NULL,
    programa_id    BIGINT      NOT NULL,
    data_entrada   DATE        NOT NULL DEFAULT (CURRENT_DATE),
    data_saida     DATE        NULL,
    status         ENUM('ATIVO', 'SUSPENSO', 'CANCELADO')
                   NOT NULL DEFAULT 'ATIVO',
    motivo_saida   TEXT        NULL,
    criado_em      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT      NOT NULL,
    atualizado_em  DATETIME(6) NULL,
    atualizado_por BIGINT      NULL,
    vinculo_ativo_key VARCHAR(64)
        GENERATED ALWAYS AS (
            CASE WHEN status IN ('ATIVO', 'SUSPENSO')
                 THEN CONCAT(familia_id, ':', programa_id) END
        ) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_familia_programa_ativo UNIQUE (vinculo_ativo_key),
    CONSTRAINT ck_vinculo_familia_programa_periodo CHECK (
        data_saida IS NULL OR data_saida >= data_entrada
    ),
    CONSTRAINT fk_vinculo_familia_programa_familia
        FOREIGN KEY (familia_id) REFERENCES familia (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_vinculo_familia_programa_programa
        FOREIGN KEY (programa_id) REFERENCES programa_social (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_vinculo_familia_programa_familia (familia_id),
    KEY idx_vinculo_familia_programa_programa (programa_id),
    KEY idx_vinculo_familia_programa_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- vinculo_pessoa_servico (B1)
-- ATIVO e SUSPENSO bloqueiam novo vínculo da mesma pessoa no mesmo serviço;
-- CANCELADO libera (segundo ciclo de entrada/saída permitido).
-- ON DELETE RESTRICT (antes era CASCADE, contra a preservação de histórico).
-- ----------------------------------------------------------------------------
CREATE TABLE vinculo_pessoa_servico (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    pessoa_id      BIGINT      NOT NULL,
    servico_id     BIGINT      NOT NULL,
    data_entrada   DATE        NOT NULL DEFAULT (CURRENT_DATE),
    data_saida     DATE        NULL,
    status         ENUM('ATIVO', 'SUSPENSO', 'CANCELADO')
                   NOT NULL DEFAULT 'ATIVO',
    motivo_saida   TEXT        NULL,
    criado_em      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por     BIGINT      NOT NULL,
    atualizado_em  DATETIME(6) NULL,
    atualizado_por BIGINT      NULL,
    vinculo_ativo_key VARCHAR(64)
        GENERATED ALWAYS AS (
            CASE WHEN status IN ('ATIVO', 'SUSPENSO')
                 THEN CONCAT(pessoa_id, ':', servico_id) END
        ) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_pessoa_servico_ativo UNIQUE (vinculo_ativo_key),
    CONSTRAINT ck_vinculo_pessoa_servico_periodo CHECK (
        data_saida IS NULL OR data_saida >= data_entrada
    ),
    CONSTRAINT fk_vinculo_pessoa_servico_pessoa
        FOREIGN KEY (pessoa_id) REFERENCES pessoa (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_vinculo_pessoa_servico_servico
        FOREIGN KEY (servico_id) REFERENCES servico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_vinculo_pessoa_servico_pessoa (pessoa_id),
    KEY idx_vinculo_pessoa_servico_servico (servico_id),
    KEY idx_vinculo_pessoa_servico_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- gestacao
-- ----------------------------------------------------------------------------
CREATE TABLE gestacao (
    id                      BIGINT      NOT NULL AUTO_INCREMENT,
    vinculo_id              BIGINT      NOT NULL,
    data_ultima_menstruacao DATE        NULL,
    data_prevista_parto     DATE        NULL,
    status                  ENUM('EM_ACOMPANHAMENTO', 'POS_PARTO',
                                 'ENCERRADO', 'INTERRUPCAO')
                            NOT NULL DEFAULT 'EM_ACOMPANHAMENTO',
    criado_em               DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por              BIGINT      NOT NULL,
    atualizado_em           DATETIME(6) NULL,
    atualizado_por          BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_gestacao_vinculo UNIQUE (vinculo_id),
    CONSTRAINT fk_gestacao_vinculo
        FOREIGN KEY (vinculo_id) REFERENCES vinculo_pessoa_servico (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_gestacao_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- gestacao_acompanhamento
-- ----------------------------------------------------------------------------
CREATE TABLE gestacao_acompanhamento (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    gestacao_id       BIGINT        NOT NULL,
    data_registro     DATE          NOT NULL,
    semanas_gestacao  INT           NULL,
    numero_consultas  INT           NULL,
    alto_risco        BOOLEAN       NOT NULL DEFAULT FALSE,
    motivo_alto_risco VARCHAR(500)  NULL,
    peso_kg           DECIMAL(5, 2) NULL,
    pressao_arterial  VARCHAR(20)   NULL,
    observacoes       TEXT          NULL,
    criado_em         DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    criado_por        BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_motivo_alto_risco CHECK (
        alto_risco = FALSE OR motivo_alto_risco IS NOT NULL
    ),
    CONSTRAINT fk_gestacao_acompanhamento_gestacao
        FOREIGN KEY (gestacao_id) REFERENCES gestacao (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_gestacao_acompanhamento_gestacao_data (gestacao_id, data_registro)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- audit_log
-- ----------------------------------------------------------------------------
CREATE TABLE audit_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    tabela       VARCHAR(100) NOT NULL,
    registro_id  BIGINT       NOT NULL,
    acao         ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    dados_antes  JSON         NULL,
    dados_depois JSON         NULL,
    usuario_id   BIGINT       NOT NULL,
    feito_em     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_log_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    KEY idx_audit_log_registro (tabela, registro_id),
    KEY idx_audit_log_usuario (usuario_id),
    KEY idx_audit_log_feito_em (feito_em)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
