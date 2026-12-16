# RESUMO GERAL DO PROJETO - CAD RIBEIRÃO

**Sistema de Gestão Socioassistencial**
**Versão**: 2.4
**Última atualização**: 14/12/2026

> **Mudança principal desta versão:** squash da cadeia de migrations e equalização completa entre banco, migrations e entidades Java (PR nº 1, mergeado em 14/12/2026). A cadeia antiga (V2–V22, sem V1) foi substituída por uma nova `V1__schema_inicial.sql` + `V2__dados_iniciais.sql`; o banco de desenvolvimento foi recriado, a aplicação subiu sem erros e o login do admin de primeiro acesso foi confirmado. Detalhes nas seções 6, 10, 11 e 12.

> Legenda de marcação: ⚠️ = informação pendente de confirmação no código (ver seção 12).

---

## ÍNDICE

1. [Visão Geral](#visão-geral)
2. [Stack Tecnológica](#stack-tecnológica)
3. [Status de Implementação](#status-de-implementação)
4. [Entidades Principais](#entidades-principais)
5. [Segurança](#segurança)
6. [Padrões Arquiteturais](#padrões-arquiteturais)
7. [Regras de Negócio](#regras-de-negócio-implementadas)
8. [Frontend - Detalhamento](#frontend---detalhamento)
9. [Próximos Módulos](#próximos-módulos)
10. [Banco de Dados](#banco-de-dados)
11. [Como Executar](#como-executar)
12. [Pendências e Pontos de Atenção](#pendências-e-pontos-de-atenção)
13. [Próximos Passos](#próximos-passos)

---

## VISÃO GERAL

Sistema de **Gestão Socioassistencial** desenvolvido para acompanhamento de famílias e pessoas em situação de vulnerabilidade social, seguindo os princípios do **SUAS (Sistema Único de Assistência Social)**.

### O sistema permite:

- Cadastro unificado de famílias e pessoas
- Gestão de equipamentos socioassistenciais (CRAS, CREAS, SCFV, etc.)
- Prontuários e atendimentos
- Encaminhamentos entre equipamentos
- Vínculos com programas sociais e serviços
- Acompanhamento especializado (Gestação; demais tipos de acompanhamento classificam o serviço — ver entidade Serviço)
- Auditoria completa de todas as operações

---

## STACK TECNOLÓGICA

### BACKEND

**Framework e Linguagem:**

- Spring Boot 3.5.12
- Java 21

**Banco de Dados:**

- MySQL 8.0
- Flyway (Migrations)

**Persistência:**

- JPA/Hibernate
- Spring Data JPA

**Segurança:**

- Spring Security
- JWT (Auth0 java-jwt 4.4.0)
- BCrypt (senhas)

**Validação:**

- Bean Validation (jakarta.validation)

**Utilitários:**

- Lombok
- Logback (logging)

**Dependências principais (pom.xml):**

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>com.auth0</groupId>
        <artifactId>java-jwt</artifactId>
        <version>4.4.0</version>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-mysql</artifactId>
    </dependency>
</dependencies>
```

### FRONTEND

**Framework e Linguagem:**

- Next.js 16.2.2 (App Router)
- React 19.2.4
- TypeScript 5

**Gerenciamento de Estado:**

- TanStack Query (React Query) 5.99.2 — em uso nos módulos de Prontuários e Atendimentos
- Hooks customizados (`useState + useCallback + useEffect`) — módulos administrativos

**Formulários:**

- Módulos administrativos: `useState` + validação manual nos hooks/componentes, com inputs HTML nativos (ex.: `familia-form.tsx`)
- ⚠️ `react-hook-form` 7.72.1, `zod` 4.3.6 e `@hookform/resolvers` 5.2.2 estão instalados, mas não são utilizados nos formulários atuais (decisão pendente: adotar ou remover)

**UI/Componentes:**

- Radix UI (`@radix-ui/react-*` e `radix-ui` ^1.4.3)
- shadcn/ui 4.1.2
- Lucide React 1.8.0 (ícones)

**Estilização:**

- Tailwind CSS 4
- tw-animate-css 1.4.0
- class-variance-authority 0.7.1
- clsx 2.1.1
- tailwind-merge 3.5.0

**HTTP Client:**

- Wrapper próprio sobre `fetch` nativo (`src/lib/api.ts`)
- ⚠️ `axios` 1.15.0 está instalado, mas não é utilizado (a confirmar com `grep` e remover)

**Utilitários:**

- date-fns 4.1.0 (manipulação de datas)
- Sonner 2.0.7 (notificações toast)

**Dependências principais (package.json atual):**

```json
{
  "name": "frontend",
  "version": "0.1.0",
  "private": true,
  "scripts": {
    "dev": "next dev",
    "build": "next build",
    "start": "next start",
    "lint": "eslint"
  },
  "dependencies": {
    "@hookform/resolvers": "^5.2.2",
    "@radix-ui/react-checkbox": "^1.3.3",
    "@radix-ui/react-label": "^2.1.8",
    "@radix-ui/react-slot": "^1.2.4",
    "@tanstack/react-query": "^5.99.2",
    "axios": "^1.15.0",
    "class-variance-authority": "^0.7.1",
    "clsx": "^2.1.1",
    "date-fns": "^4.1.0",
    "lucide-react": "^1.8.0",
    "next": "16.2.2",
    "radix-ui": "^1.4.3",
    "react": "19.2.4",
    "react-dom": "19.2.4",
    "react-hook-form": "^7.72.1",
    "shadcn": "^4.1.2",
    "sonner": "^2.0.7",
    "tailwind-merge": "^3.5.0",
    "tw-animate-css": "^1.4.0",
    "zod": "^4.3.6"
  },
  "devDependencies": {
    "@tailwindcss/postcss": "^4",
    "@types/node": "^20",
    "@types/react": "^19",
    "@types/react-dom": "^19",
    "eslint": "^9",
    "eslint-config-next": "16.2.2",
    "tailwindcss": "^4",
    "typescript": "^5"
  }
}
```

---

## STATUS DE IMPLEMENTAÇÃO

### BACKEND - MÓDULOS

| Módulo | Domain | Repository | Service | Controller | Migration | Auditoria | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Equipamento | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Técnico | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| TécnicoEquipamento | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Usuário | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Família | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Pessoa | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Programa Social | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| VinculoFamiliaPrograma | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Serviço | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| VinculoPessoaServico | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Prontuário | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Atendimento | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% |
| Encaminhamento | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | 100% (frontend não iniciado) |
| AuditLog | ✅ | ✅ | ✅ | — | ✅ | — | 100% |
| Gestacao | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | Em desenvolvimento e teste |
| GestacaoAcompanhamento | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | Em desenvolvimento e teste |

**Observação — Gestação:** as tabelas `gestacao` e `gestacao_acompanhamento` fazem parte do schema inicial (nova V1). A funcionalidade como um todo ainda está em desenvolvimento e teste; as regras de negócio 19 a 23 permanecem 🔄 até a validação final.

### FRONTEND - CRUD IMPLEMENTADOS

| Módulo | Listagem | Criação | Edição | Exclusão | Status |
| --- | --- | --- | --- | --- | --- |
| Equipamento | ✅ | ✅ | ✅ | ✅ | Completo |
| Técnico | ✅ | ✅ | ✅ | ✅ | Completo |
| Usuário | ✅ | ✅ | ✅ | ✅ | Completo |
| Programa Social | ✅ | ✅ | ✅ | ✅ | Completo |
| Serviço | ✅ | ✅ | ✅ | ✅ | Completo |
| Família/Pessoa | ✅ | ✅ | ✅ | ✅ | Completo |
| Prontuário | 🔄 | 🔄 | 🔄 | — | Em desenvolvimento |
| Atendimento | 🔄 | 🔄 | — | — | Em desenvolvimento |
| Encaminhamento | 🔴 | 🔴 | 🔴 | — | Não iniciado (backend 100%) |
| Vínculo Família/Programa | 🔴 | 🔴 | 🔴 | — | Não iniciado |
| Vínculo Pessoa/Serviço | 🔴 | 🔴 | 🔴 | — | Não iniciado |
| Gestação | 🔴 | 🔴 | 🔴 | — | Não iniciado |

> ⚠️ Confirmar se a "Exclusão" nos módulos marcados com ✅ é *soft delete* (inativação), conforme a regra de preservação do histórico.

**Legenda:**

- ✅ Implementado e funcionando
- 🔄 Em desenvolvimento
- 🔴 Não iniciado
- — Não aplicável

---

## ENTIDADES PRINCIPAIS

### 1. FAMÍLIA

**Descrição:** Núcleo familiar cadastrado no sistema. Pode estar vinculada a múltiplos equipamentos via prontuários.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único (AUTO_INCREMENT) |
| codigo_cadunico | VARCHAR(255) | ❌ | Código de registro no CadÚnico |
| situacao | ENUM | ✅ | ATIVA, INATIVA, SUSPENSA, DESLIGADA |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- 1:N com Pessoa
- 1:N com Prontuario
- 1:N com Encaminhamento
- 1:N com VinculoFamiliaPrograma

**Regras:**

- Situação padrão: ATIVA
- Apenas uma pessoa pode ser referência (is_referencia = true)
- Histórico preservado mesmo após inativação

### 2. PESSOA

**Descrição:** Membro de uma família. Pode ser a pessoa de referência ou dependente.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| familia_id | BIGINT | ✅ | FK para Familia |
| nome | VARCHAR(300) | ✅ | Nome completo |
| cpf | VARCHAR(14) | ❌ | CPF (único quando informado) |
| nis | VARCHAR | ❌ | Número de Identificação Social |
| rg_numero | VARCHAR | ❌ | Número do RG |
| rg_orgao_expeditor | VARCHAR | ❌ | Órgão expeditor do RG |
| rg_data_expedicao | DATE | ❌ | Data de expedição do RG |
| data_nascimento | DATE | ✅ | Data de nascimento |
| is_referencia | BOOLEAN | ✅ | Se é a pessoa de referência da família |
| parentesco | ENUM | ❌ | CONJUGE, FILHO, PAI_MAE, OUTRO ⚠️ |
| telefone | VARCHAR | ❌ | Telefone de contato |
| sexo | ENUM | ❌ | MASCULINO, FEMININO |
| renda_mensal | BIGINT | ❌ | Renda mensal em centavos ⚠️ |
| logradouro | VARCHAR | ❌ | Endereço - Logradouro |
| numero_endereco | VARCHAR | ❌ | Endereço - Número |
| bairro | VARCHAR | ❌ | Endereço - Bairro |
| cidade | VARCHAR | ❌ | Endereço - Cidade |
| uf | VARCHAR(2) | ❌ | Endereço - UF |
| cep | VARCHAR(9) | ❌ | Endereço - CEP |
| ponto_referencia | VARCHAR | ❌ | Ponto de referência |
| localizacao_domicilio | ENUM | ❌ | ZONA_URBANA, ZONA_RURAL, ABRIGO |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

> ⚠️ A unidade de `renda_mensal` ainda diverge do que o formulário do frontend envia (ver seção 12). O `parentesco` já foi alinhado entre frontend e backend, e o backend força `parentesco = null` na pessoa de referência.

**Relacionamentos:**

- N:1 com Familia
- 1:N com Atendimento (opcional)
- 1:N com VinculoPessoaServico

**Regras:**

- CPF único quando informado
- Se is_referencia = true, parentesco deve ser null
- Pessoa de referência deve ter endereço preenchido
- Idade calculada dinamicamente a partir de data_nascimento

### 3. EQUIPAMENTO

**Descrição:** Unidade física onde são prestados os serviços socioassistenciais.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| nome | VARCHAR(300) | ✅ | Nome do equipamento |
| tipo | ENUM | ✅ | CRAS, CREAS, SCFV, ACOLHIMENTO, OUTRO |
| cep | VARCHAR(9) | ❌ | CEP do equipamento |
| logradouro | VARCHAR | ❌ | Endereço - Logradouro |
| numero | VARCHAR(20) | ❌ | Endereço - Número |
| complemento | VARCHAR | ❌ | Endereço - Complemento |
| bairro | VARCHAR | ❌ | Endereço - Bairro |
| cidade | VARCHAR | ❌ | Endereço - Cidade |
| estado | VARCHAR(2) | ❌ | Endereço - UF |
| telefone | VARCHAR(20) | ❌ | Telefone de contato |
| email | VARCHAR | ❌ | E-mail do equipamento |
| ativo | BOOLEAN | ✅ | Se está em operação |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- 1:N com Servico
- 1:N com Prontuario
- N:N com Tecnico (via TecnicoEquipamento)
- 1:N com Encaminhamento (origem e destino)

**Tipos de Equipamento:**

- CRAS: Centro de Referência de Assistência Social (proteção básica)
- CREAS: Centro de Referência Especializado (proteção especial de média complexidade)
- SCFV: Serviço de Convivência e Fortalecimento de Vínculos
- ACOLHIMENTO: Abrigos e casas de acolhimento (alta complexidade)
- OUTRO: Outros tipos de equipamentos

### 4. TÉCNICO

**Descrição:** Profissional que atua nos equipamentos (assistente social, psicólogo, etc.).

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| nome | VARCHAR(300) | ✅ | Nome completo |
| cpf | VARCHAR(14) | ✅ | CPF (único) |
| registro_profissional | VARCHAR | ❌ | CRESS, CRP, etc. |
| especialidade | ENUM | ✅ | ASSISTENTE_SOCIAL, PSICOLOGO, OUTRO |
| ativo | BOOLEAN | ✅ | Se está em atividade |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- 1:N com Atendimento
- 1:N com Prontuario
- 1:N com Encaminhamento
- N:N com Equipamento (via TecnicoEquipamento)
- 1:1 com Usuario

**Regras:**

- CPF único
- Pode estar vinculado a múltiplos equipamentos simultaneamente

### 5. TECNICO_EQUIPAMENTO

**Descrição:** Tabela associativa que registra os vínculos entre técnicos e equipamentos.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| tecnico_id | BIGINT | ✅ | FK para Tecnico |
| equipamento_id | BIGINT | ✅ | FK para Equipamento |
| data_inicio | DATE | ✅ | Início do vínculo |
| data_fim | DATE | ❌ | Fim do vínculo (null = ativo) |
| ativo | BOOLEAN | ✅ | Se o vínculo está ativo |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |

**Regras:**

- Constraint única sobre coluna gerada (`vinculo_ativo_key`): no máximo um vínculo **ativo** por par (técnico, equipamento); vínculos inativos anteriores não bloqueiam um novo vínculo (histórico preservado)
- Um técnico pode ter múltiplos vínculos ativos (um por equipamento)
- data_fim = null indica vínculo ativo

### 6. USUÁRIO

**Descrição:** Credenciais de acesso ao sistema. Todo usuário está vinculado a um técnico.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| tecnico_id | BIGINT | ✅ | FK para Tecnico (único) |
| nome_usuario | VARCHAR | ✅ | Username para login (único) |
| senha | VARCHAR | ✅ | Senha criptografada (BCrypt) |
| perfil | ENUM | ✅ | ADMIN, USUARIO |
| ativo | BOOLEAN | ✅ | Se pode acessar o sistema |
| ultimo_acesso | DATETIME | ❌ | Data/hora do último login |
| criado_em | DATETIME | ✅ | Data de cadastro |
| atualizado_em | DATETIME | ❌ | Data da última atualização |

**Relacionamentos:**

- 1:1 com Tecnico
- 1:N com AuditLog

**Regras:**

- JWT gerado no login
- Senhas armazenadas com BCrypt
- Username único

### 7. SERVIÇO

**Descrição:** Atividades/grupos oferecidos pelos equipamentos (ex.: SCFV, grupos de convivência).

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| equipamento_id | BIGINT | ✅ | FK para Equipamento |
| nome | VARCHAR(300) | ✅ | Nome do serviço |
| descricao | TEXT | ❌ | Descrição detalhada |
| publico_alvo | VARCHAR(300) | ❌ | Ex.: "crianças de 6 a 15 anos" |
| faixa_etaria_min | INTEGER | ❌ | Idade mínima |
| faixa_etaria_max | INTEGER | ❌ | Idade máxima |
| dia_semana | VARCHAR(100) | ❌ | Ex.: "segunda, quarta" |
| horario | VARCHAR(100) | ❌ | Ex.: "14h às 16h" |
| tem_lista_presenca | BOOLEAN | ✅ | Se o serviço gera lista de presença/chamada |
| tipo_acompanhamento | ENUM | ✅ | GERAL, GESTACAO, SAUDE_MENTAL, DEPENDENCIA_QUIMICA, IDOSO, CRIANCA_ADOLESCENTE (conjunto canônico do enum Java, decisão de 14/12/2026) |
| ativo | BOOLEAN | ✅ | Se está em funcionamento |
| criado_em | TIMESTAMP | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | TIMESTAMP | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

> **Nome físico da tabela:** `servico` (singular, como as demais). O nome antigo `servicos` foi renomeado ainda na cadeia antiga de migrations e não existe mais.

**Relacionamentos:**

- 1:N com Atendimento (quando modalidade = GRUPO)
- 1:N com VinculoPessoaServico
- N:1 com Equipamento

**Constraints:**

- CHECK (faixa_etaria_min <= faixa_etaria_max)
- Unique: (nome, equipamento_id)

**Comportamento por tipo_acompanhamento:**

| Valor | Comportamento |
| --- | --- |
| GERAL | Apenas vínculo + presença (se habilitado) |
| GESTACAO | Ao vincular pessoa, cria Gestacao automaticamente |
| SAUDE_MENTAL, DEPENDENCIA_QUIMICA, IDOSO, CRIANCA_ADOLESCENTE | Classificação do público do serviço; nenhum módulo automático é criado hoje |

**Validação de dados faltantes:**

O sistema não bloqueia o vínculo, mas retorna alertas no response caso campos relevantes estejam ausentes na Pessoa:

| tipo_acompanhamento | Campos verificados |
| --- | --- |
| GESTACAO | data_nascimento, sexo |

### 8. VINCULO_PESSOA_SERVICO

**Descrição:** Registra a participação de pessoas em serviços/grupos.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| pessoa_id | BIGINT | ✅ | FK para Pessoa |
| servico_id | BIGINT | ✅ | FK para Servico |
| data_entrada | DATE | ✅ | Início da participação |
| data_saida | DATE | ❌ | Fim da participação |
| status | ENUM | ✅ | ATIVO, SUSPENSO, CANCELADO |
| motivo_saida | TEXT | ❌ | Razão do desligamento |
| criado_em | TIMESTAMP | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | TIMESTAMP | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Constraints:**

- Unique sobre coluna gerada (`vinculo_ativo_key`): no máximo um vínculo **ATIVO ou SUSPENSO** por par (pessoa, serviço). Vínculos CANCELADO não bloqueiam — o segundo ciclo de entrada e saída funciona e o histórico é preservado.

**Regras:**

- data_entrada padrão = data atual
- Status padrão = ATIVO
- Validação de faixa etária (se definida no serviço)
- Se o serviço tiver tipo_acompanhamento = GESTACAO, a Gestacao correspondente é criada automaticamente após a criação do vínculo

**Response do POST (quando tipo_acompanhamento = GESTACAO):**

```json
{
  "vinculo": { "..." },
  "gestacao": { "..." },
  "alertas": [
    "Campo 'sexo' não preenchido na pessoa",
    "Campo 'data_nascimento' não preenchido na pessoa"
  ]
}
```

### 9. GESTACAO

**Descrição:** Módulo de acompanhamento gestacional. Criado automaticamente ao vincular uma pessoa a um serviço com tipo_acompanhamento = GESTACAO.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| vinculo_id | BIGINT | ✅ | FK para VinculoPessoaServico (1:1) |
| data_ultima_menstruacao | DATE | ❌ | Pode ser desconhecida |
| data_prevista_parto | DATE | ❌ | Pode ser desconhecida |
| status | ENUM | ✅ | EM_ACOMPANHAMENTO, POS_PARTO, ENCERRADO, INTERRUPCAO |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Constraints:**

- UNIQUE (vinculo_id) — 1 gestação por vínculo

**Regras:**

- Criada automaticamente com status = EM_ACOMPANHAMENTO
- data_ultima_menstruacao e data_prevista_parto são opcionais — a gestante pode não ter feito pré-natal, não saber a data, etc.
- Pode ser atualizada posteriormente via endpoint próprio
- Não é bloqueada por dados incompletos da Pessoa — apenas alertas são retornados

### 10. GESTACAO_ACOMPANHAMENTO

**Descrição:** Registros periódicos de evolução da gestação. Imutável após criação (sem UPDATE).

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| gestacao_id | BIGINT | ✅ | FK para Gestacao |
| data_registro | DATE | ✅ | Data do registro |
| semanas_gestacao | INT | ❌ | Semanas de gestação |
| numero_consultas | INT | ❌ | Consultas de pré-natal realizadas |
| alto_risco | BOOLEAN | ✅ | Se é gravidez de alto risco |
| motivo_alto_risco | VARCHAR(500) | ❌ | Obrigatório se alto_risco = true |
| peso_kg | DECIMAL(5,2) | ❌ | Peso em kg |
| pressao_arterial | VARCHAR(20) | ❌ | Ex.: "120/80" |
| observacoes | TEXT | ❌ | Observações do técnico |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |

**Regras:**

- Sem endpoint de UPDATE — cada registro é um snapshot imutável
- motivo_alto_risco obrigatório quando alto_risco = true

### 11. PROGRAMA SOCIAL

**Descrição:** Programas de transferência de renda e benefícios (ex.: Bolsa Família, BPC).

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| nome | VARCHAR(300) | ✅ | Nome do programa |
| criterios | TEXT | ❌ | Descrição dos critérios de elegibilidade |
| orgao_gestor | VARCHAR | ❌ | Órgão responsável pelo programa |
| ativo | BOOLEAN | ✅ | Se o programa está vigente |
| criado_em | TIMESTAMP | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | TIMESTAMP | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- 1:N com VinculoFamiliaPrograma
- 1:N com Atendimento

### 12. VINCULO_FAMILIA_PROGRAMA

**Descrição:** Registra a participação de famílias em programas sociais.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| familia_id | BIGINT | ✅ | FK para Familia |
| programa_id | BIGINT | ✅ | FK para ProgramaSocial |
| data_entrada | DATE | ✅ | Quando entrou no programa |
| data_saida | DATE | ❌ | Quando saiu |
| status | ENUM | ✅ | ATIVO, SUSPENSO, CANCELADO |
| motivo_saida | TEXT | ❌ | Razão da saída |
| criado_em | TIMESTAMP | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | TIMESTAMP | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Constraints:**

- Unique sobre coluna gerada (`vinculo_ativo_key`): no máximo um vínculo **ATIVO ou SUSPENSO** por par (família, programa). Vínculos CANCELADO não bloqueiam o reingresso da família no programa.

### 13. PRONTUÁRIO

**Descrição:** Registro de acompanhamento de uma família em um equipamento específico. Uma família pode ter múltiplos prontuários (em equipamentos diferentes).

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| familia_id | BIGINT | ✅ | FK para Familia |
| equipamento_id | BIGINT | ✅ | FK para Equipamento |
| tecnico_id | BIGINT | ✅ | FK para Tecnico (responsável) |
| data_abertura | DATE | ✅ | Quando foi aberto |
| data_fechamento | DATE | ❌ | Quando foi encerrado |
| status | ENUM | ✅ | ABERTO, ENCERRADO, SUSPENSO |
| motivo_encerramento | TEXT | ❌ | Razão do encerramento |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- 1:N com Atendimento
- N:1 com Tecnico
- N:1 com Equipamento
- N:1 com Familia

**Regras:**

- Status padrão: ABERTO
- Uma família pode ter prontuários simultâneos em diferentes equipamentos
- Histórico nunca é deletado

### 14. ATENDIMENTO

**Descrição:** Registro de cada atendimento/contato realizado. Pode ser individual (pessoa específica), familiar (toda a família), relacionado a um serviço ou a um programa social.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| prontuario_id | BIGINT | ✅ | FK para Prontuario |
| tecnico_id | BIGINT | ✅ | FK para Tecnico (quem realizou) |
| pessoa_id | BIGINT | ❌ | FK para Pessoa (null = atendimento familiar) |
| servico_id | BIGINT | ❌ | FK para Servico (atendimento em grupo) |
| programa_id | BIGINT | ❌ | FK para ProgramaSocial (orientações, etc.) |
| data | DATETIME | ✅ | Data/hora do atendimento |
| tipo | ENUM | ✅ | VISITA_DOMICILIAR, ATENDIMENTO_PRESENCIAL, CONTATO_TELEFONICO, OUTRO |
| modalidade | ENUM | ✅ | INDIVIDUAL, GRUPO |
| descricao | TEXT | ✅ | Registro detalhado do atendimento |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- N:1 com ProgramaSocial (opcional)
- N:1 com Servico (opcional)
- N:1 com Pessoa (opcional)
- N:1 com Tecnico
- N:1 com Prontuario

**Regras:**

- Se modalidade = GRUPO, servico_id pode ser preenchido ⚠️ não há validação cruzada confirmada entre modalidade e servico_id
- pessoa_id = null indica atendimento à família toda
- Todos os atendimentos são auditados

**Exemplos de uso:**

- Atendimento individual à criança → pessoa_id preenchido
- Atendimento familiar → pessoa_id = null
- Atividade em grupo SCFV → servico_id preenchido
- Orientação sobre Bolsa Família → programa_id preenchido

### 15. ENCAMINHAMENTO

**Descrição:** Registra o encaminhamento de uma família de um equipamento para outro.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| familia_id | BIGINT | ✅ | FK para Familia |
| equipamento_origem_id | BIGINT | ✅ | FK para Equipamento (origem) |
| equipamento_destino_id | BIGINT | ✅ | FK para Equipamento (destino) |
| tecnico_id | BIGINT | ✅ | FK para Tecnico (quem encaminhou) |
| data | DATETIME | ✅ | Data do encaminhamento |
| motivo | TEXT | ✅ | Justificativa |
| status | ENUM | ✅ | PENDENTE, ACEITO, RECUSADO, CONCLUIDO |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

**Relacionamentos:**

- N:1 com Tecnico
- N:1 com Equipamento (destino)
- N:1 com Equipamento (origem)
- N:1 com Familia

**Fluxo:**

1. Técnico cria encaminhamento (status = PENDENTE)
2. Equipamento destino aceita/recusa
3. Se aceito, pode evoluir para CONCLUIDO

### 16. AUDIT_LOG

**Descrição:** Tabela de auditoria que registra todas as operações (INSERT, UPDATE, DELETE) realizadas no sistema.

**Campos:**

| Campo | Tipo | Obrigatório | Descrição |
| --- | --- | --- | --- |
| id | BIGINT | ✅ | Identificador único |
| tabela | VARCHAR(100) | ✅ | Nome da tabela afetada |
| registro_id | BIGINT | ✅ | ID do registro afetado |
| acao | ENUM | ✅ | INSERT, UPDATE, DELETE |
| dados_antes | JSON | ❌ | Snapshot anterior (null em INSERT) |
| dados_depois | JSON | ❌ | Snapshot novo (null em DELETE) |
| usuario_id | BIGINT | ✅ | FK para Usuario (quem realizou) |
| feito_em | DATETIME | ✅ | Timestamp da ação |

**Relacionamentos:**

- N:1 com Usuario

**Regras:**

- Registro automático via AuditService
- Snapshots em formato JSON para flexibilidade
- Nunca é deletado
- ⚠️ Os snapshots podem conter dados sensíveis (ex.: `descricao` de atendimentos); o acesso à tabela deve ser restrito e a retenção definida

---

## SEGURANÇA

### AUTENTICAÇÃO

**JWT (JSON Web Token):**

- Biblioteca: Auth0 java-jwt 4.4.0
- Token gerado no login com claims personalizados
- Refresh token implementado

**Senha:**

- Criptografia: BCrypt
- Nunca armazenada em texto plano

**Filtro de Segurança:**

- FiltroTokenAcesso: intercepta requisições e valida JWT
- Anotação customizada @UsuarioLogado para injetar o ID do usuário autenticado
- O token é enviado pelo frontend no header customizado `authtoken` (e não em `Authorization: Bearer`)

**Endpoints públicos:**

- POST /auth/login
- POST /auth/refresh

**Exemplo de login:**

```json
POST /auth/login
{
  "username": "maria.silva",
  "password": "senha-de-exemplo"
}

Response:
{
  "token": "<jwt>",
  "refreshToken": "<jwt>",
  "usuario": {
    "id": 1,
    "username": "maria.silva",
    "perfil": "USUARIO",
    "tecnico": { ... }
  }
}
```

### AUTORIZAÇÃO

**Perfis:**

- ADMIN: Acesso total ao sistema
- USUARIO: Acesso limitado (conforme regras de negócio)

**Spring Security:**

- Configuração customizada em SecurityConfiguration
- Filtros encadeados
- CORS configurado

**Planejado (próximas versões):**

- Permissões granulares por módulo
- Perfis adicionais (ex.: GESTOR, COORDENADOR)
- Restrição de acesso por equipamento (perfil TECNICO)

### AUDITORIA

**AuditService:**

- Método centralizado: registrar(tabela, registroId, acao, dadosAntes, dadosDepois, usuario)
- Invocado automaticamente nos Services após INSERT/UPDATE/DELETE

**Exemplo:**

```java
// Captura estado ANTES
AtendimentoRespostaDTO estadoAnterior = AtendimentoRespostaDTO.fromEntity(atendimento);

// Executa alteração
atendimento.setDescricao("Nova descrição");
Atendimento salvo = repository.save(atendimento);

// Captura estado DEPOIS
AtendimentoRespostaDTO estadoNovo = AtendimentoRespostaDTO.fromEntity(salvo);

// Registra auditoria
auditService.registrar(
    "atendimento",
    salvo.getId(),
    AcaoAudit.UPDATE,
    estadoAnterior,
    estadoNovo,
    usuario
);
```

**Benefícios:**

- Rastreabilidade completa
- Apoio à conformidade com a LGPD
- Histórico imutável

---

## PADRÕES ARQUITETURAIS

### ARQUITETURA EM CAMADAS

```
┌─────────────────────────────────────────┐
│          CONTROLLER LAYER               │
│  - Recebe requisições HTTP              │
│  - Valida entrada (Bean Validation)     │
│  - Retorna DTOs                         │
└─────────────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────┐
│           SERVICE LAYER                 │
│  - Lógica de negócio                    │
│  - Validações complexas                 │
│  - Orquestração de operações            │
│  - Auditoria                            │
└─────────────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────┐
│         REPOSITORY LAYER                │
│  - Spring Data JPA                      │
│  - Queries customizadas (JPQL/SQL)      │
│  - Acesso ao banco de dados             │
└─────────────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────┐
│           DOMAIN LAYER                  │
│  - Entidades JPA                        │
│  - Enums                                │
│  - Value Objects (Embeddables)          │
└─────────────────────────────────────────┘
```

### DTOs (DATA TRANSFER OBJECTS)

**Convenções adotadas:**

1. Request DTOs (Entrada):
   - Sufixo: CadastroDTO, AtualizacaoDTO, CreateRequest, UpdateRequest
   - Validações via Bean Validation
   - Exemplos: AtendimentoCadastroDTO, ProgramaSocialCreateRequest, UsuarioAtualizacaoDTO

2. Response DTOs (Saída):
   - Sufixo: RespostaDTO, Response, DTO
   - Método estático fromEntity(Entity)
   - Exemplos: AtendimentoRespostaDTO, FamiliaDTO, ServicoResponse

3. Resumo DTOs (Listas/Combos):
   - Sufixo: ResumoDTO
   - Apenas campos essenciais
   - Exemplos: TecnicoResumoDTO (id, nome, especialidade)

**Tipos:**

- Records (Java 14+): para DTOs imutáveis
- Classes com Lombok: para DTOs mutáveis

**Exemplo (Record):**

```java
public record AtendimentoCadastroDTO(
    @NotNull Long prontuarioId,
    Long pessoaId,
    Long servicoId,
    Long programaId,
    @NotNull LocalDateTime data,
    @NotNull TipoAtendimento tipo,
    @NotNull ModalidadeAtendimento modalidade,
    @NotBlank String descricao
) {}
```

**Exemplo (Classe com Lombok):**

```java
@Getter
@Setter
public class ServicoUpdateRequest {
    private Long equipamentoId;

    @Size(max = 300)
    private String nome;

    private String descricao;

    @Min(0)
    private Integer faixaEtariaMin;

    @Min(0)
    private Integer faixaEtariaMax;

    private Boolean ativo;
}
```

### VALIDAÇÕES

**Bean Validation (Jakarta):**

```java
@NotNull(message = "Campo obrigatório")
@NotBlank(message = "Campo não pode ser vazio")
@Size(min = 3, max = 300, message = "Tamanho inválido")
@Min(value = 0, message = "Valor mínimo: 0")
@Email(message = "E-mail inválido")
@Pattern(regexp = "...", message = "Formato inválido")
```

**Validações Customizadas (Service Layer):**

```java
// Exemplo: validar se técnico está vinculado ao equipamento
boolean vinculado = tecnicoEquipamentoRepository
    .existsByTecnicoIdAndEquipamentoIdAndAtivoTrue(tecnicoId, equipamentoId);

if (!vinculado) {
    throw new IllegalStateException("Técnico não vinculado ao equipamento");
}
```

### CONVENÇÕES DE CÓDIGO

**Nomenclatura (backend):**

- Entidades: PascalCase, singular (ex.: Familia, Pessoa)
- Tabelas: snake_case, singular (ex.: familia, pessoa, servico)
- Repositories: [Entidade]Repository (ex.: FamiliaRepository)
- Services: [Entidade]Service (ex.: FamiliaService)
- Controllers: [Entidade]Controller (ex.: FamiliaController)

**Métodos:**

- CRUD básico: cadastrar, buscarPorId, listar, atualizar, deletar
- Queries: buscarPor..., listarPor..., existe...

**Exceções:**

- EntityNotFoundException (JPA)
- IllegalStateException (regras de negócio)
- IllegalArgumentException (validação de parâmetros)
- Exceções customizadas: [Entidade]NaoEncontradoException

### MIGRATIONS (FLYWAY)

**Convenção de nomenclatura:**

`V[número]__[descrição].sql`

Exemplos (cadeia atual, pós-squash de 14/12/2026):

- `V1__schema_inicial.sql` — schema completo das 16 tabelas, equalizado
- `V2__dados_iniciais.sql` — sem inserts; registra a decisão de não haver seed
- A próxima mudança de schema entra como `V3__descricao.sql`, e assim por diante

> A cadeia antiga (V2–V22, sem V1) foi removida no squash e está preservada apenas no histórico do Git. Nunca editar a V1/V2 já aplicadas.

**Regras:**

- Nunca alterar migrations já aplicadas
- Sempre criar nova migration para mudanças
- Usar sintaxe MySQL (não PostgreSQL)
- Definir constraints e índices
- Testar antes de commitar

**Estrutura padrão:**

```sql
-- V[N]__[descrição].sql

CREATE TABLE nome_tabela (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    campo VARCHAR(255) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criado_por BIGINT NOT NULL
);

CREATE INDEX idx_nome_tabela_campo ON nome_tabela(campo);

ALTER TABLE nome_tabela
ADD CONSTRAINT fk_nome_tabela_outra
    FOREIGN KEY (outra_id) REFERENCES outra_tabela(id);
```

---

## REGRAS DE NEGÓCIO IMPLEMENTADAS

| # | Regra | Status | Observação |
| --- | --- | --- | --- |
| 1 | Apenas uma pessoa de referência ativa por família | ✅ | Constraint no banco (coluna gerada `referencia_ativa_key` + UNIQUE) e validação no Service |
| 2 | Pessoa de referência deve ter endereço | ✅ | Validado no Service |
| 3 | Parentesco é null quando is_referencia = true | ✅ | Backend força `parentesco = null` na referência; frontend e backend com os mesmos valores de parentesco |
| 4 | CPF único quando informado | ✅ | Constraint UNIQUE |
| 5 | Técnico vinculado a múltiplos equipamentos | ✅ | Tabela TecnicoEquipamento |
| 6 | Histórico nunca é apagado | ✅ | Soft delete via status |
| 7 | Família pode ter prontuários em múltiplos equipamentos | ✅ | Sem constraint UNIQUE |
| 8 | Atendimento individual pode ter pessoa_id | ✅ | Campo opcional |
| 9 | Atendimento em grupo pode ter servico_id | ✅ | Campo opcional |
| 10 | Atendimento relacionado a programa pode ter programa_id | ✅ | Campo opcional |
| 11 | Validação de faixa etária em VinculoPessoaServico | ✅ | Validado no Service |
| 12 | Não permitir vínculo duplicado bloqueante | ✅ | Constraint UNIQUE sobre coluna gerada: ATIVO e SUSPENSO bloqueiam novo vínculo; CANCELADO não bloqueia (reingresso permitido). Decisão de 14/12/2026 — revisitar se o usuário final pedir mudança |
| 13 | Todas as ações são auditadas | ✅ | AuditService centralizado |
| 14 | Senhas nunca salvas em texto puro | ✅ | BCrypt |
| 15 | Todo usuário vinculado a um técnico | ✅ | FK obrigatória + UNIQUE |
| 16 | Prontuário só criado por técnico vinculado ao equipamento | ✅ | Validado no Service |
| 17 | Atendimento só em prontuário ABERTO | ✅ | Validado no Service |
| 18 | faixa_etaria_min <= faixa_etaria_max | ✅ | Constraint CHECK |
| 19 | Gestação vinculada 1:1 ao VinculoPessoaServico | 🔄 | Constraint UNIQUE no banco |
| 20 | Acompanhamento de gestação é imutável (snapshot) | 🔄 | Sem endpoint de UPDATE |
| 21 | motivo_alto_risco obrigatório quando alto_risco = true | 🔄 | Validado no Service |
| 22 | Serviço GESTACAO cria Gestacao automaticamente ao vincular pessoa | 🔄 | Validado no Service |
| 23 | Ao vincular em serviço especial, sistema alerta sobre dados faltantes da Pessoa | 🔄 | Não bloqueia — apenas alerta no response |
| 24 | data_ultima_menstruacao e data_prevista_parto são opcionais na criação da Gestacao | ✅ | Decisão de negócio — realidade de campo |
| 25 | tem_lista_presenca habilita geração de lista de chamada | 🔴 | Placeholder — próxima iteração |

---

## FRONTEND - DETALHAMENTO

### ESTRUTURA DE PASTAS

> ⚠️ **A confirmar:** o documento anterior descrevia `src/modules/`, mas o formulário de famílias está em `src/features/familias/`. Os itens `main.tsx` e `routes/` parecem resquícios de Vite e não pertencem a um projeto Next.js (App Router). Gerar a árvore real (`tree src /F` no Windows) e atualizar esta seção.

Estrutura documentada (a validar):

```
src/
├── main.tsx                              # ⚠️ possível resquício de Vite
├── app/
│   ├── globals.css
│   ├── layout.tsx                        # Layout raiz
│   ├── (painel)/                         # Grupo de rotas autenticadas
│   │   ├── layout.tsx                    # Layout com sidebar + header
│   │   ├── page.tsx                      # Dashboard
│   │   ├── administracao/
│   │   │   ├── page.tsx
│   │   │   ├── equipamentos/page.tsx
│   │   │   ├── programas/page.tsx
│   │   │   ├── servicos/page.tsx
│   │   │   ├── tecnicos/page.tsx
│   │   │   └── usuarios/page.tsx
│   │   └── familias/
│   │       ├── page.tsx                  # Listagem de famílias
│   │       ├── nova/page.tsx             # Cadastro
│   │       └── [id]/
│   │           ├── layout.tsx
│   │           ├── page.tsx              # Detalhe da família
│   │           ├── editar/page.tsx
│   │           └── prontuarios/page.tsx
│   └── login/
│       ├── page.tsx
│       ├── components/
│       │   ├── LoginBanner.tsx
│       │   └── LoginForm.tsx
│       ├── esqueci-senha/page.tsx
│       └── hooks/
│           └── useLoginForm.ts
├── components/
│   └── ui/                               # Componentes base (shadcn/ui)
│       ├── breadcrumb.tsx
│       ├── button.tsx
│       ├── checkbox.tsx
│       ├── input.tsx
│       ├── label.tsx
│       └── status-badge.tsx              # Componente customizado de status
├── layouts/
│   ├── header.tsx
│   └── sidebar.tsx
├── lib/
│   ├── api.ts                            # HTTP client (fetch nativo)
│   └── utils.ts
├── modules/ (⚠️ ou features/)            # Módulos de negócio
│   ├── atendimentos/
│   │   ├── components/
│   │   │   ├── FormAtendimento.tsx
│   │   │   ├── FormAbrirProntuario.tsx
│   │   │   ├── FormEncerrarProntuario.tsx
│   │   │   ├── ProntuariosPage.tsx
│   │   │   ├── SeletorPessoa.tsx
│   │   │   ├── SeletorEquipamento.tsx
│   │   │   └── SeletorServico.tsx
│   │   ├── hooks/
│   │   │   ├── useAtendimentos.ts
│   │   │   ├── useProntuarios.ts
│   │   │   ├── useEquipamentosDoTecnico.ts
│   │   │   └── useServicosDoEquipamento.ts
│   │   ├── services/
│   │   │   ├── atendimentoService.ts
│   │   │   └── prontuarioService.ts
│   │   └── types/
│   │       ├── atendimento.ts
│   │       ├── prontuario.ts
│   │       └── enums.ts
│   ├── encaminhamentos/                  # Placeholder — não iniciado
│   ├── equipamentos/
│   ├── familias/                         # Ex.: components/familia-form.tsx, services/familia-service.ts
│   ├── pessoas/                          # Placeholder — em avaliação
│   ├── programas/
│   ├── servicos/
│   ├── tecnicos/
│   └── usuarios/
├── routes/                               # ⚠️ possível resquício de Vite
└── shared/
    ├── components/
    │   └── auth-guard.tsx
    ├── providers/
    │   └── QueryProvider.tsx
    ├── services/
    │   └── auth-service.ts
    ├── types/
    │   └── auth.ts
    └── utils/
```

### HTTP CLIENT

O projeto adota um wrapper próprio sobre o `fetch` nativo, em `src/lib/api.ts`.

**Características (confirmadas no código):**

- URL base: `NEXT_PUBLIC_API_URL` (padrão `http://localhost:8080`)
- Injeção automática do JWT no header customizado `authtoken`
- Tratamento centralizado de erro 401 (logout + redirect para `/login`)
- Classe `ApiError` customizada com `status` e `message` (usa o campo `message` do corpo do erro, quando existir)
- Suporte a respostas vazias (ex.: DELETE que retorna 204 No Content)
- Tipos de opções: `method`, `body` (serializado com `JSON.stringify`) e `headers`

```typescript
// Uso nos services
const data = await api<Equipamento[]>("/api/equipamentos");

const novo = await api<Equipamento>("/api/equipamentos", {
  method: "POST",
  body: payload,
});
```

### GERENCIAMENTO DE ESTADO

O projeto adota **dois padrões**, dependendo da natureza do módulo.

**1. Módulos administrativos (CRUD simples)**

Utilizam hooks customizados com `useState + useCallback + useEffect`.

**Cada módulo possui três camadas de hooks:**

| Hook | Responsabilidade | Exemplo |
| --- | --- | --- |
| use-[modulo].ts | Estado dos dados, chamadas à API, CRUD | use-equipamentos.ts |
| use-[modulo]-page.ts | Estado da UI (modais, filtros, submitting) | use-equipamentos-page.ts |
| use-[modulo]-form.ts | Estado e lógica do formulário | use-equipamento-form.ts |

**Fluxo de dados:**

```
Page Component
└── use-[modulo]-page.ts  ← UI state (modais, busca, submitting)
    └── use-[modulo].ts   ← Data state (lista, loading, error, CRUD)
        └── [modulo]-service.ts ← Chamadas HTTP via api.ts
```

**Módulos que seguem esse padrão:** Equipamentos, Técnicos, Usuários, Programas, Serviços, Famílias/Pessoas.

**2. Módulos de fluxo clínico/histórico (dados reativos)**

Utilizam **TanStack Query** diretamente nos hooks, sem a camada intermediária `use-[modulo]-page.ts`. Cache, invalidação e refetch são gerenciados pela própria biblioteca, o que é mais adequado a dados que mudam com frequência e dependem de sincronização entre componentes (ex.: lista de atendimentos após cadastro).

O `QueryProvider.tsx` (`shared/providers`) é o provider global e **já está em uso** pelos módulos de Prontuários e Atendimentos.

**Novos módulos que devem seguir este padrão:** Encaminhamentos, Gestação, Vínculo Pessoa/Serviço e Vínculo Família/Programa.

**Estrutura:**

```
Component
└── use[Modulo].ts (TanStack Query)
    ├── useQuery     ← leitura (listar, buscar)
    └── useMutation  ← escrita (cadastrar, atualizar, encerrar)
        └── [modulo]Service.ts ← Chamadas HTTP via api.ts
```

**Exemplo — `useProntuarios.ts`:**

```typescript
export function useProntuariosDaFamilia(familiaId: number) {
  return useQuery({
    queryKey: ['prontuarios', familiaId],
    queryFn: () => prontuarioService.listarPorFamilia(familiaId),
    enabled: !!familiaId,
  })
}

export function useCadastrarProntuario() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (dto: ProntuarioCadastroDTO) => prontuarioService.cadastrar(dto),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['prontuarios', data.familiaId] })
    },
  })
}
```

**Exemplo — `use-equipamentos-page.ts`:**

```typescript
// Gerencia a UI: modais, filtros, handlers de interação
export function useEquipamentosPage() {
  const { equipamentos, loading, error, criar, atualizar, mudarStatus } =
    useEquipamentos();

  const [busca, setBusca] = useState("");
  const [formOpen, setFormOpen] = useState(false);
  const [editando, setEditando] = useState<Equipamento | null>(null);
  // handleSubmit, handleEditar, handleNovo, enderecoFormatado...
}
```

**Reset de formulário sem useEffect:** adota o padrão recomendado pelo React de reset síncrono por comparação de chave:

```typescript
// use-equipamento-form.ts
const formKey = `${equipamento?.id ?? "novo"}-${open}`;
if (formKey !== prevFormKey) {
  setPrevFormKey(formKey);
  setForm(criarFormInicial(equipamento));  // reset síncrono
}
```

### FORMULÁRIOS E VALIDAÇÃO

- O estado e a validação dos formulários são feitos com `useState` e atributos HTML nativos (`required`, `maxLength`, `min`), em hooks `use-[modulo]-form.ts` ou diretamente no componente (ex.: `familia-form.tsx`, que usa inputs nativos e classes Tailwind, sem os componentes shadcn).
- Formulários de dados aninhados (ex.: família + membros) usam modal para edição de itens e mantêm a lista em estado local até o submit.
- ⚠️ React Hook Form + Zod estão instalados, mas não utilizados. Decisão pendente: adotar nos próximos formulários (ex.: Encaminhamentos) ou remover as dependências.

### COMPONENTES UI

**Base:** componentes do shadcn/ui em `src/components/ui/`.

**Customizados:**

- `status-badge.tsx` — exibe o status das entidades com estilização por tipo (ATIVO, INATIVO, SUSPENSO, etc.)

**Layout padrão (rotas autenticadas):**

```
(painel)/layout.tsx
├── sidebar.tsx     ← Navegação lateral com módulos do sistema
└── header.tsx      ← Cabeçalho com usuário logado, breadcrumb
```

### AUTENTICAÇÃO (FRONTEND)

- `auth-service.ts` — armazena/recupera o JWT, realiza logout, expõe `getAccessToken()`
- `auth-guard.tsx` — protege as rotas autenticadas, redireciona para `/login` se não houver token
- `QueryProvider.tsx` — provider global do TanStack Query (em uso)
- O token é enviado no header customizado `authtoken` em todas as requisições

### MÓDULOS — STATUS DETALHADO

| Módulo | Components | Hooks | Service | Types | Status |
| --- | --- | --- | --- | --- | --- |
| Equipamentos | ✅ | ✅ | ✅ | ✅ | Completo |
| Técnicos | ✅ | ✅ | ✅ | ✅ | Completo |
| Usuários | ✅ | ✅ | ✅ | ✅ | Completo |
| Programas | ✅ | ✅ | ✅ | ✅ | Completo |
| Serviços | ✅ | ✅ | ✅ | ✅ | Completo |
| Famílias/Pessoas | ✅ | ✅ | ✅ | ✅ | Completo |
| Atendimentos | 🔄 | 🔄 | 🔄 | ✅ | Em desenvolvimento |
| Prontuários | 🔄 | 🔄 | 🔄 | ✅ | Em desenvolvimento |
| Encaminhamentos | 🔴 | 🔴 | 🔴 | 🔴 | Não iniciado |
| Vínculo Família/Programa | 🔴 | 🔴 | 🔴 | 🔴 | Não iniciado |
| Vínculo Pessoa/Serviço | 🔴 | 🔴 | 🔴 | 🔴 | Não iniciado |
| Gestação | 🔴 | 🔴 | 🔴 | 🔴 | Não iniciado |

### PADRÕES DE NOMENCLATURA (FRONTEND)

Os dois padrões coexistem hoje, conforme o tipo de módulo:

| Tipo | Módulos administrativos | Módulos clínicos (TanStack Query) |
| --- | --- | --- |
| Páginas (Next.js) | `page.tsx` obrigatório | `page.tsx` obrigatório |
| Componentes | kebab-case (`familia-form.tsx`) | PascalCase (`FormAtendimento.tsx`) |
| Hooks | `use-` + kebab-case (`use-equipamentos-page.ts`) | camelCase (`useAtendimentos.ts`) |
| Services | kebab-case + `-service` (`equipamento-service.ts`) | camelCase (`atendimentoService.ts`) |
| Types | kebab-case (`equipamento.ts`) | camelCase/kebab-case conforme o módulo |
| Componentes de Login | PascalCase (`LoginForm.tsx`) | — |

> Decisão pendente: manter os dois padrões ou unificar. Como Atendimentos/Prontuários ainda estão em desenvolvimento, o custo de renomear agora é baixo.

---

## PRÓXIMOS MÓDULOS

### PENDENTES (Backend + Frontend)

#### 1. RELATÓRIOS

**Estatísticas planejadas:**

- Famílias atendidas por equipamento/período
- Atendimentos por técnico/tipo/modalidade
- Programas sociais: famílias vinculadas, desligamentos
- Serviços: frequência, faixa etária predominante

**Tecnologias:**

- Backend: queries customizadas, agregações
- Frontend: gráficos (Chart.js ou Recharts)
- Export: PDF (JasperReports - fase 5), Excel

#### 2. PERMISSÕES GRANULARES

**Objetivo:** sistema de permissões mais detalhado que ADMIN/USUARIO.

**Perfis planejados:**

- ADMIN: Acesso total
- GESTOR: Visualização de relatórios, configurações
- COORDENADOR: Gestão de equipe, validação de encaminhamentos
- TECNICO: Atendimentos, prontuários (apenas seu equipamento)
- CONSULTA: Apenas leitura

**Permissões por módulo:**

- equipamento:criar, equipamento:editar, equipamento:deletar
- familia:criar, familia:editar, familia:deletar
- atendimento:criar, atendimento:editar
- prontuario:criar, prontuario:encerrar

**Implementação:**

- Tabelas: perfil, permissao, perfil_permissao
- Anotações customizadas: `@RequirePermission("atendimento:criar")`

---

## BANCO DE DADOS

### CONFIGURAÇÃO

**MySQL 8.0**, configuração em YAML por perfil (`application.yml`, `application-local.yml`, `application-docker.yml`):

```yaml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:local}   # local é o perfil padrão de desenvolvimento
  datasource:
    url: jdbc:mysql://localhost:3306/cad_familias
    username: ${DATABASE_USERNAME:root}
    # senha via variável de ambiente — nunca versionar credencial real
  jpa:
    hibernate:
      ddl-auto: validate   # o Hibernate confere o schema, quem cria é o Flyway
  flyway:
    enabled: true
    locations: classpath:db/migration
```

- Sem `baseline-on-migrate`: a cadeia atual começa na V1 e um banco vazio sobe só pelas migrations.
- Schema com collation uniforme `utf8mb4_0900_ai_ci`, nomes padronizados de FKs/constraints/índices (`fk_`, `uk_`/`uq_`, `idx_`, `ck_`) e enums do Java como ENUM no banco.
- **Zero `ON DELETE CASCADE`**: `RESTRICT` é a regra (histórico preservado); única exceção `atendimento.servico_id/programa_id` com `SET NULL`.
- Só existe o banco de **desenvolvimento** (único desenvolvedor); ele foi recriado em 14/12/2026 após o squash, com backup prévio, e a aplicação subiu sem erros. A validação pós-squash (`Documentos/validacao-pos-squash.sql`) foi executada em 16/12/2026 com resultado limpo; restam os smoke tests do roteiro em `Documentos/Equalizacao-Squash.md`.

### MIGRATIONS APLICADAS

Cadeia atual (pós-squash de 14/12/2026, PR nº 1):

| Versão | Descrição | Status |
| --- | --- | --- |
| V1 | Schema inicial completo: 16 tabelas equalizadas, constraints B1–B4 por coluna gerada + UNIQUE, SUSPENSO bloqueando novos vínculos, `tipo_acompanhamento` no conjunto do Java, zero CASCADE | ✅ aplicada no banco de desenvolvimento recriado |
| V2 | Dados iniciais — intencionalmente sem inserts (não há seed; o primeiro admin nasce pelo `AdminBootstrapRunner`) | ✅ aplicada |

> **Histórico:** a cadeia antiga ia de V2 a V22 sem nunca ter tido uma V1 (o schema inicial nasceu fora do Flyway), então um banco vazio não subia pelas migrations e banco, migrations e entidades divergiam em vários pontos. Como só existia o banco de desenvolvimento e os dados eram descartáveis, a cadeia foi recomeçada do zero (squash). As migrations antigas foram removidas da pasta `db/migration` e estão preservadas no histórico do Git. Próximas mudanças de schema: V3, V4, ... — nunca editar V1/V2 já aplicadas.

### ÍNDICES CRIADOS

**Performance otimizada para:**

- Buscas por CPF (pessoa)
- Buscas por família
- Listagens de atendimentos por prontuário
- Listagens de prontuários por equipamento/técnico
- Vínculos ativos (servico/programa)
- Encaminhamentos por status

**Exemplos:**

```sql
CREATE INDEX idx_pessoa_cpf ON pessoa(cpf);
CREATE INDEX idx_atendimento_prontuario ON atendimento(prontuario_id);
CREATE INDEX idx_vinculo_pessoa_servico_status ON vinculo_pessoa_servico(status);
CREATE INDEX idx_servico_equipamento_id ON servico(equipamento_id);
```

### CONSTRAINTS

**Foreign Keys:**

- ON DELETE RESTRICT: regra geral (impede deleção se houver dependentes, preservando o histórico)
- ON DELETE SET NULL: só em `atendimento.servico_id` e `atendimento.programa_id`
- ON DELETE CASCADE: **não é usado** em nenhuma FK

**Uniques de vínculo (coluna gerada + UNIQUE):**

```sql
-- B1: no máximo um vínculo ATIVO/SUSPENSO por (pessoa, serviço)
-- vinculo_pessoa_servico.vinculo_ativo_key é coluna gerada a partir de
-- pessoa_id, servico_id e status; CANCELADO gera NULL e não bloqueia.
ALTER TABLE vinculo_pessoa_servico
ADD CONSTRAINT uk_pessoa_servico_ativo UNIQUE (vinculo_ativo_key);

-- B2: idem para técnico/equipamento ativo (tecnico_equipamento)
-- B3: idem para família/programa ATIVO/SUSPENSO (vinculo_familia_programa)
-- B4: no máximo uma pessoa de referência ativa por família
--     (pessoa.referencia_ativa_key + UNIQUE)
```

**Outras uniques:**

```sql
-- CPF único quando informado
ALTER TABLE pessoa ADD CONSTRAINT uq_pessoa_cpf UNIQUE (cpf);

-- Usuário: nome_usuario único e um usuário por técnico
-- (uk_usuario_nome_usuario, uk_usuario_tecnico)

-- Serviço: nome único dentro do equipamento
-- (uk_servico_nome_equipamento)
```

**Check Constraints:**

```sql
-- Faixa etária lógica
ALTER TABLE servico
ADD CONSTRAINT ck_servico_faixa_etaria
CHECK (faixa_etaria_min IS NULL OR faixa_etaria_max IS NULL
       OR faixa_etaria_min <= faixa_etaria_max);
```

### BACKUP E MANUTENÇÃO

**Recomendações:**

- Backup diário automatizado
- Retenção de 30 dias
- Teste de restore semanal
- Monitoramento de espaço em disco
- Análise de slow queries

**Script exemplo (mysqldump):**

```bash
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u root -p cad_familias > backup_$DATE.sql
```

---

## COMO EXECUTAR

### REQUISITOS

**Backend:**

- Java 21 ou superior
- Maven 3.8+
- MySQL 8.0+

**Frontend:**

- Node.js 20+ (requisito do Next.js 16; confirmar a versão mínima na documentação oficial)
- npm ou yarn

### BACKEND

1. Configurar banco de dados:

```sql
CREATE DATABASE cad_familias CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

2. Configuração em `application.yml` (perfil `local` é o padrão de desenvolvimento); usuário/senha do banco vêm de variáveis de ambiente (`DATABASE_USERNAME` etc.). Não é preciso criar tabela nenhuma na mão: na primeira subida o Flyway aplica a V1 e a V2.

3. Executar:

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

**Backend rodando em:** http://localhost:8080

**Endpoints principais:**

- POST   /api/atendimentos
- GET    /api/equipamentos
- POST   /api/familias
- GET    /api/familias
- POST   /auth/refresh
- POST   /auth/login

### FRONTEND

1. Instalar dependências:

```bash
cd frontend
npm install
```

2. Configurar variáveis de ambiente:

```bash
# .env.local
NEXT_PUBLIC_API_URL=http://localhost:8080
```

3. Executar:

```bash
npm run dev
```

**Frontend rodando em:** http://localhost:3000

### PRIMEIRO ACESSO

O primeiro admin nasce automaticamente pelo `AdminBootstrapRunner`: na subida, se a tabela `usuario` estiver vazia, ele cria o técnico inicial e o usuário ADMIN; se já existir qualquer usuário, não faz nada. Não há seed com senha conhecida em migration (o repositório é público) nem inserção manual.

- **Desenvolvimento (perfil `local`, o padrão):** login `admin`, senha `123456`, definidos em `application-local.yml`. Só vale localmente.
- **Qualquer outro ambiente:** definir as variáveis `APP_ADMIN_USERNAME` e `APP_ADMIN_PASSWORD` (opcionalmente `APP_ADMIN_NOME` e `APP_ADMIN_CPF`) antes da primeira subida. Sem elas, nenhum admin com senha padrão é criado e a subida falha explicando o que falta.
- Depois de entrar e configurar o básico (equipamentos, técnicos, serviços e usuários reais), inativar o admin de bootstrap se for o caso e remover as variáveis `APP_ADMIN_*` do ambiente.

> Nunca versionar senhas, hashes reais ou credenciais de banco no repositório.

---

## PENDÊNCIAS E PONTOS DE ATENÇÃO

Revisado na v2.4 (14/12/2026), depois do squash/equalização (PR nº 1). O que foi resolvido saiu da lista e está registrado no fim desta seção.

### A. Divergências de documentação/projeto (a confirmar)

| # | Item | Ação sugerida |
| --- | --- | --- |
| 1 | `axios` instalado, mas o client é `fetch` | `grep -rn "axios" src`; se vazio, `npm uninstall axios` |
| 2 | `react-hook-form`, `zod`, `@hookform/resolvers` instalados e não usados | Decidir: adotar nos novos formulários ou remover |
| 3 | Estrutura de pastas do frontend descrita na seção 8 pode estar desatualizada (`main.tsx`/`routes/` parecem resquícios de Vite; `src/main.tsx` importa coisas que não existem no fluxo Next) | Gerar a árvore real e atualizar a seção 8; remover resquícios |
| 4 | Dois padrões de nomenclatura no frontend | Decidir entre manter ou unificar |
| 5 | "Exclusão" no frontend vs regra de não apagar histórico | Confirmar se é soft delete (inativação) em todos os módulos marcados com ✅ |

### B. Vínculos e formulário de serviço

1. **Atendimento:** sem validação cruzada confirmada entre `modalidade = GRUPO` e `servico_id` (os dois sentidos passam hoje).

### C. Segurança e privacidade

- Token em header customizado `authtoken` (não padrão `Authorization: Bearer`).
- O perfil USUARIO ainda não restringe acesso por equipamento (só há trava de vínculo técnico↔equipamento no cadastro de atendimento); também não há regras por papel de forma geral.
- `audit_log` guarda snapshots JSON completos, inclusive texto de atendimentos: definir controle de acesso e política de retenção.

### D. Formulário de Família (`familia-form.tsx`) — divergências confirmadas com o backend

1. **Renda:** convenção definida em 15/12/2026 — a renda é guardada em reais inteiros, sem centavos (`Long` no backend); o form mostra máscara de moeda (digitar 800 exibe R$ 800,00 e envia 800). Se um dia precisar de centavos, é mudança de banco e backend.

### E. Validação pós-squash (banco novo)

- Executar os smoke tests do roteiro `Documentos/Equalizacao-Squash.md` (login do admin já confirmado em 14/12/2026; faltam os cadastros e testes de vínculo/reingresso/referência). A conferência do banco por `Documentos/validacao-pos-squash.sql` foi feita em 16/12/2026 (ver "Resolvido depois da v2.4").

### Resolvido depois da v2.4

- **Validação pós-squash e desenho do prontuário/atendimento (16/12/2026):** `Documentos/validacao-pos-squash.sql` executado com resultado limpo (Flyway só com V1/V2 aplicadas com sucesso, 16 tabelas na mesma collation, colunas geradas/uniques B1–B4 no lugar, sem CASCADE indevido e verificações B1–B4 zeradas). Na mesma data, a partir dos formulários coletados na Secretaria de Assistência Social, ficou decidido que tudo que acontece com pessoa/família é registrado no prontuário da família, sem atendimento avulso fora do histórico, e que grupo é encontro ligado a serviço ou programa (cesta básica em campanha é programa; atendimento psicológico é serviço, individual ou para a família inteira), com presença gerando registro no prontuário de cada família participante, sem vazar informação entre famílias. Desenho completo, modelo de dados proposto e ordem de implementação em `Documentos/Desenho-Prontuario-Atendimento-Grupo.md`.

- **Senha do banco de desenvolvimento trocada (16/12/2026):** a senha do MySQL local foi trocada e o backend subiu com a nova; a senha do datasource vem só da variável de ambiente `DATABASE_PASSWORD`, e o valor padrão em texto que existia no `application.yml` foi removido — sem a variável definida, o backend não conecta. A senha antiga, que estava no histórico público do repositório, não serve mais. Na mesma rodada, os testes automatizados do backend rodaram sem erros e a validação no sistema local passou (NIS, CPF opcional, máscaras, vínculo suspender/reativar e as correções do PR #13 revalidadas). Continuam pendentes só os smoke tests (item E).

- **Correções da validação de 16/12/2026:** modal de membro voltou a mostrar Nome e CPF (um comentário JSX mal fechado escondia os dois campos) e o backend passou a recusar pessoa sem nome; data de nascimento e de entrada em serviço exibem o dia digitado, sem deslocamento de fuso; CPF do cabeçalho da família formatado como nas outras telas; botão Desligar da aba Serviços abre a confirmação de desligamento; localização vazia não vira mais zona urbana sozinha no formulário (campo fica em "Selecione" até alguém escolher — dado antigo sem localização continua sem localização até ser preenchido na edição).

- **CPF opcional e erro do formulário de Família (15 e 16/12/2026):** o CPF é opcional para todas as pessoas da família, inclusive a de referência — decisão de 16/12/2026, porque o cadastro é de pessoas em situação vulnerável e haverá crianças sem registro que mesmo assim precisam ser cadastradas. CPF vazio grava `null` (vários cadastros sem CPF coexistem com a unique); quando informado, guarda só os dígitos, precisa estar completo e a unicidade continua valendo, com CPF duplicado voltando 409 e mensagem clara. Sem validação de dígitos verificadores. Erro de validação/regra de negócio volta como 400 com a mensagem e o formulário mostra a mensagem do backend em vez da genérica.

- **Máscaras no frontend (15/12/2026):** telefone, CEP, CPF e renda formatados na digitação e na exibição (formulário de família, modal de membro, detalhe, listagens, equipamento e técnico), com utilitário único em `frontend/src/lib/formatacao.ts`. Para a API continua indo só dígitos em telefone, CEP e CPF, como já era, e a busca por CPF aceita com ou sem máscara. A renda usa máscara de moeda e segue em reais inteiros, sem centavos (ver item D.1).
- **Frontend de `tipo_acompanhamento` alinhado (15/12/2026):** o formulário de serviço passou a oferecer o conjunto atual (`GERAL`, `GESTACAO`, `SAUDE_MENTAL`, `DEPENDENCIA_QUIMICA`, `IDOSO`, `CRIANCA_ADOLESCENTE`), igual ao enum Java e ao banco; o aviso de criação automática de módulo ficou só para `GESTACAO`, que é o único tipo com esse comportamento.
- **Vínculo SUSPENSO com caminho de saída (15/12/2026):** a criação de vínculo (pessoa×serviço e família×programa) recusa com mensagem orientando reativar quando já existe vínculo suspenso para o par, em vez de estourar na constraint; encerrar (desligar) passou a aceitar vínculo ATIVO ou SUSPENSO direto, sem precisar reativar antes; e as telas de vínculo de serviço (modal do serviço e modal da família) listam os suspensos com status visível e ações de reativar/encerrar; os vínculos ativos também têm botão de suspender nos dois modais, com confirmação. O módulo de programas ainda não tem tela de vínculos — no backend o comportamento já vale para `vinculo_familia_programa`.

- **Localização do domicílio (15/12/2026):** o contrato JSON de `LocalizacaoDomicilio` passou a ser o nome do enum (`ZONA_URBANA`, `ZONA_RURAL`, `ABRIGO`), igual ao banco e ao frontend; os códigos antigos (`zonaUrbana` etc.) continuam aceitos na leitura e valor desconhecido agora falha com erro em vez de gravar `null`. O fallback residual `"URBANA"` do form foi removido.
- **NIS na edição de família (15/12/2026):** `nis` entrou no DTO/mapper e nos formulários (referência e membro); editar sem enviar o campo preserva o valor gravado. Complemento no mesmo dia: teste de criação com NIS e releitura, e NIS visível no detalhe e na listagem expandida. Atenção ao testar local: o backend não recarrega sozinho (sem devtools), então depois de atualizar o código é preciso reiniciar o backend — cadastro feito com backend antigo fica sem NIS e precisa ser preenchido de novo. A coluna CadÚnico da lista é o `codigoCadunico` da família, não o NIS da pessoa.

### Resolvido na v2.4 (squash/equalização, 14/12/2026)

- **Constraints B1–B4:** uniques antigas que impediam segundo ciclo/reingresso e a referência única só no Service foram substituídas por coluna gerada + UNIQUE na nova V1 (ATIVO/SUSPENSO bloqueiam; CANCELADO/inativo não bloqueia; uma referência ativa por família garantida no banco).
- **V1 inexistente:** a cadeia antiga (V2–V22 sem V1, sem baseline) foi substituída pela nova V1/V2; banco vazio sobe só pelas migrations.
- **`tipo_acompanhamento` divergente** entre banco, migration antiga e enum Java: conjunto canônico é o do Java, gravado como ENUM na nova V1 (formulário do frontend alinhado depois, ver "Resolvido depois da v2.4").
- **Uniques e NOT NULL de `usuario`**, `uq_pessoa_cpf` e `uk_servico_nome_equipamento` criados/documentados; zero `ON DELETE CASCADE`.
- **Tabela `servico`** (singular) confirmada; o nome antigo `servicos` não existe mais.
- **Parentesco:** frontend e backend alinhados, sem `RESPONSAVEL`; backend força `parentesco = null` na referência.
- **`rendaFamiliar`** calculada no backend; o valor enviado pelo cliente é ignorado.
- **Remoção de membro na edição** inativa a pessoa, nunca apaga, com auditoria.
- **Primeiro acesso:** admin criado automaticamente pelo `AdminBootstrapRunner`, sem inserção manual e sem seed com senha em migration.

---

## PRÓXIMOS PASSOS

### CURTO PRAZO (1-2 meses)

| # | Tarefa | Responsável | Status |
| --- | --- | --- | --- |
| 1 | Resolver pendências da seção 12 (B, C e D) e a validação pós-squash (E) | — | 🔄 |
| 2 | Finalizar Prontuário (frontend) | — | 🔄 |
| 3 | Finalizar Atendimento (frontend) | — | 🔄 |
| 4 | Finalizar e validar Gestação (backend) e iniciar o frontend | — | 🔄 |
| 5 | Testes de integração (backend) | — | 🔴 |
| 6 | Documentação com Swagger/OpenAPI | — | 🔴 |
| 7 | Deploy em homologação | — | 🔴 |

### MÉDIO PRAZO (3-6 meses)

| # | Tarefa | Status |
| --- | --- | --- |
| 1 | Frontend de Encaminhamentos, Vínculo Pessoa/Serviço e Vínculo Família/Programa | 🔴 |
| 2 | Implementar MedidaSocioeducativa (backend + frontend) | 🔴 |
| 3 | Implementar TrabalhoInfantil (backend + frontend) | 🔴 |
| 4 | Módulo de Relatórios (estatísticas básicas) | 🔴 |
| 5 | Permissões granulares (perfis adicionais) | 🔴 |
| 6 | Notificações (alertas de prazos) | 🔴 |
| 7 | Testes automatizados (JUnit + Mockito) | 🔴 |
| 8 | Deploy em produção | 🔴 |

### LONGO PRAZO (6-12 meses)

| # | Tarefa | Status |
| --- | --- | --- |
| 1 | Integração com CadÚnico federal | 🔴 |
| 2 | Relatórios avançados (gráficos, dashboards) | 🔴 |
| 3 | App mobile (React Native ou Flutter) | 🔴 |
| 4 | Sistema de mensageria (e-mail, SMS) | 🔴 |
| 5 | BI/Analytics | 🔴 |

### REPOSITÓRIO

```
projeto/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── README.md
├── frontend/
│   ├── src/
│   ├── package.json
│   └── README.md
└── docs/
    ├── RESUMO_GERAL.md
    ├── DIAGRAMA_ER.md
    ├── FLUXOS.md
    └── API.md
```