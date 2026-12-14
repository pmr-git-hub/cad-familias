# RESUMO GERAL DO PROJETO - CAD RIBEIRÃO

**Sistema de Gestão Socioassistencial**
**Versão**: 2.3
**Última atualização**: 11/11/2026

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
- Acompanhamento especializado (Gestação, MSE, Trabalho Infantil)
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

**Observação — Gestação:** as migrations V18 e V19 já estão aplicadas. A funcionalidade como um todo ainda está em desenvolvimento e teste; as regras de negócio 19 a 23 permanecem 🔄 até a validação final.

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
| localizacao_domicilio | ENUM | ❌ | ZONA_URBANA, ZONA_RURAL, ABRIGO ⚠️ |
| criado_em | DATETIME | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | DATETIME | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

> ⚠️ Os valores dos enums `parentesco` e `localizacao_domicilio`, e a unidade de `renda_mensal`, divergem do que o formulário do frontend envia (ver seção 12).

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

- Constraint única: (tecnico_id, equipamento_id, ativo) ⚠️ impede dois vínculos inativos do mesmo par (ver seção 12)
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
| tipo_acompanhamento | ENUM | ✅ | NENHUM, GESTACAO, MSE, TRABALHO_INFANTIL |
| ativo | BOOLEAN | ✅ | Se está em funcionamento |
| criado_em | TIMESTAMP | ✅ | Data de cadastro |
| criado_por | BIGINT | ✅ | Usuário que cadastrou |
| atualizado_em | TIMESTAMP | ❌ | Data da última atualização |
| atualizado_por | BIGINT | ❌ | Usuário que atualizou |

> ⚠️ **Nome físico da tabela:** a convenção é singular (`servico`), mas índices e constraints referenciam `servicos`. Confirmar o `@Table(name = ...)` da entidade e `SHOW TABLES LIKE 'servico%'` (ver seção 12).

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
| NENHUM | Apenas vínculo + presença (se habilitado) |
| GESTACAO | Ao vincular pessoa, cria Gestacao automaticamente |
| MSE | Ao vincular pessoa, cria módulo de medida socioeducativa (futuro) |
| TRABALHO_INFANTIL | Ao vincular pessoa, cria módulo de trabalho infantil (futuro) |

**Validação de dados faltantes:**

O sistema não bloqueia o vínculo, mas retorna alertas no response caso campos relevantes estejam ausentes na Pessoa:

| tipo_acompanhamento | Campos verificados |
| --- | --- |
| GESTACAO | data_nascimento, sexo |
| MSE | cpf, data_nascimento |
| TRABALHO_INFANTIL | data_nascimento |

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

- Unique: (pessoa_id, servico_id, status) ⚠️ impede dois vínculos CANCELADO da mesma pessoa no mesmo serviço (ver seção 12)

**Regras:**

- data_entrada padrão = data atual
- Status padrão = ATIVO
- Validação de faixa etária (se definida no serviço)
- Se o serviço tiver tipo_acompanhamento != NENHUM, o módulo correspondente é criado automaticamente após a criação do vínculo

**Response do POST (quando tipo_acompanhamento != NENHUM):**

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

- Unique: (familia_id, programa_id) ⚠️ impede reingresso da família no mesmo programa (ver seção 12)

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
- Tabelas: snake_case, singular (ex.: familia, pessoa) ⚠️ exceção a confirmar: `servicos`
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

Exemplos:

- `V1__criar_tabela_equipamento.sql`
- `V2__criar_tabela_tecnico.sql`
- `V12__adicionar_servico_e_programa_em_atendimento.sql`

**Regras:**

- Nunca alterar migrations já aplicadas
- Sempre criar nova migration para mudanças
- Usar sintaxe MySQL (não PostgreSQL)
- Definir constraints e índices
- Testar antes de commitar

**Estrutura padrão:**

```sql
-- V[N]__[descrição].sql

CREATE TABLE IF NOT EXISTS nome_tabela (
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
| 1 | Apenas uma pessoa de referência por família | ✅ | Validado no Service (sem constraint desde a V6) |
| 2 | Pessoa de referência deve ter endereço | ✅ | Validado no Service |
| 3 | Parentesco é null quando is_referencia = true | ✅ | Validado no Service ⚠️ o formulário envia `RESPONSAVEL` |
| 4 | CPF único quando informado | ✅ | Constraint UNIQUE |
| 5 | Técnico vinculado a múltiplos equipamentos | ✅ | Tabela TecnicoEquipamento |
| 6 | Histórico nunca é apagado | ✅ | Soft delete via status |
| 7 | Família pode ter prontuários em múltiplos equipamentos | ✅ | Sem constraint UNIQUE |
| 8 | Atendimento individual pode ter pessoa_id | ✅ | Campo opcional |
| 9 | Atendimento em grupo pode ter servico_id | ✅ | Campo opcional |
| 10 | Atendimento relacionado a programa pode ter programa_id | ✅ | Campo opcional |
| 11 | Validação de faixa etária em VinculoPessoaServico | ✅ | Validado no Service |
| 12 | Não permitir vínculo duplicado ativo | ✅ | Constraint UNIQUE |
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

**MySQL 8.0:**

```properties
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/cad_familias
spring.datasource.username=root
spring.datasource.password=sua_senha
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
```

### MIGRATIONS APLICADAS

| Versão | Descrição | Status |
| --- | --- | --- |
| V1 | Criação inicial (fora do Flyway) | ✅ |
| V2 | Refactor familia/pessoa | ✅ |
| V3 | Ajuste coluna criado_em em usuario | ✅ |
| V4 | Update table equipamento | ✅ |
| V5 | Update table usuario drop nome | ✅ |
| V6 | Remove constraint referencia por familia | ✅ |
| V7 | Add modalidade to atendimento | ✅ |
| V8 | Create tecnico equipamento | ✅ |
| V9 | Remover equipamento_id de tecnico | ✅ |
| V10 | Insert table servico | ✅ |
| V11 | Add motivo encerramento prontuario | ✅ |
| V12 | Criar tabela vinculo_pessoa_servico | ✅ |
| V13 | Adicionar servico e programa em atendimento | ✅ |
| V14 | Criar tabela programa_social | ✅ |
| V15 | Criar tabela vinculo_familia_programa | ✅ |
| V16 | Criar tabela audit_log | ✅ |
| V17 | Adicionar tem_lista_presenca e tipo_acompanhamento em servicos | ✅ |
| V18 | Criar tabela gestacao | ✅ (funcionalidade em teste) |
| V19 | Criar tabela gestacao_acompanhamento | ✅ (funcionalidade em teste) |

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
CREATE INDEX idx_servicos_equipamento_id ON servicos(equipamento_id);
```

### CONSTRAINTS

**Foreign Keys:**

- ON DELETE CASCADE: quando apropriado (ex.: pessoa → família)
- ON DELETE SET NULL: para relacionamentos opcionais (ex.: atendimento → serviço)
- ON DELETE RESTRICT: padrão (impede deleção se houver dependentes)

```sql
-- CPF único
ALTER TABLE pessoa ADD CONSTRAINT uq_pessoa_cpf UNIQUE (cpf);

-- Técnico-Equipamento ativo único
ALTER TABLE tecnico_equipamento
ADD CONSTRAINT uk_tecnico_equipamento_ativo
UNIQUE (tecnico_id, equipamento_id, ativo);

-- Vínculo família-programa único
ALTER TABLE vinculo_familia_programa
ADD CONSTRAINT uk_familia_programa_ativo
UNIQUE (familia_id, programa_id);
```

**Check Constraints:**

```sql
-- Faixa etária lógica
ALTER TABLE servicos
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
CREATE DATABASE cad_familias CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Configurar `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cad_familias
spring.datasource.username=root
spring.datasource.password=sua_senha_aqui
```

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

**Criar usuário administrador inicial (ambiente de desenvolvimento):**

```sql
-- 1. Criar técnico
INSERT INTO tecnico (nome, cpf, especialidade, ativo, criado_em, criado_por)
VALUES ('Admin Sistema', '00000000000', 'OUTRO', 1, NOW(), 1);

-- 2. Criar usuário (trocar a senha depois!)
INSERT INTO usuario (tecnico_id, nome_usuario, senha, perfil, ativo, criado_em)
VALUES (
    1,
    'admin',
    '<hash-bcrypt-gerado>',
    'ADMIN',
    1,
    NOW()
);
```

**Gerar o hash BCrypt:**

```java
String senhaCriptografada = new BCryptPasswordEncoder().encode("<senha-escolhida>");
System.out.println(senhaCriptografada);
```

> Nunca versionar senhas, hashes reais ou credenciais de banco no repositório.

---

## PENDÊNCIAS E PONTOS DE ATENÇÃO

Itens levantados na revisão da v2.3. Nenhum foi corrigido ainda; os de código dependem de verificação nos arquivos reais.

### A. Divergências de documentação/projeto (a confirmar)

| # | Item | Ação sugerida |
| --- | --- | --- |
| 1 | `axios` instalado, mas o client é `fetch` | `grep -rn "axios" src`; se vazio, `npm uninstall axios` |
| 2 | `react-hook-form`, `zod`, `@hookform/resolvers` instalados e não usados | Decidir: adotar nos novos formulários ou remover |
| 3 | `src/modules/` (doc) vs `src/features/` (código) | Gerar a árvore real e padronizar |
| 4 | `main.tsx` e `routes/` em projeto Next.js | Confirmar se são resquícios de Vite e remover |
| 5 | Tabela `servico` vs `servicos` | `SHOW TABLES LIKE 'servico%'` e conferir o `@Table`; corrigir a doc ou criar migration de rename |
| 6 | Dois padrões de nomenclatura no frontend | Decidir entre manter ou unificar |
| 7 | "Exclusão" no frontend vs regra de não apagar histórico | Confirmar se é soft delete |

### B. Riscos técnicos de banco (prioridade alta)

1. **`UNIQUE (pessoa_id, servico_id, status)`** em `vinculo_pessoa_servico`: impede dois vínculos CANCELADO da mesma pessoa no mesmo serviço (segundo ciclo de entrada e saída falha).
2. **`UNIQUE (tecnico_id, equipamento_id, ativo)`** em `tecnico_equipamento`: impede dois vínculos inativos do mesmo par.
3. **`UNIQUE (familia_id, programa_id)`** em `vinculo_familia_programa`: impede reingresso da família no programa, conflitando com a preservação do histórico.
4. **Pessoa de referência única** validada apenas no Service (constraint removida na V6): requisições concorrentes podem violar a regra.
5. **Atendimento:** sem validação cruzada confirmada entre `modalidade = GRUPO` e `servico_id`.

Qualquer correção deve ser feita com **novas migrations Flyway** (nunca alterando migrations aplicadas).

### C. Segurança e privacidade

- Token em header customizado `authtoken` (não padrão `Authorization: Bearer`).
- O perfil USUARIO ainda não restringe acesso por equipamento.
- `audit_log` guarda snapshots JSON completos, inclusive texto de atendimentos: definir controle de acesso e política de retenção.

### D. Formulário de Família (`familia-form.tsx`) — a validar com o backend

1. **Enums divergentes:** o form usa `localizacaoDomicilio: "URBANA"` e `parentesco: "RESPONSAVEL"`; o documento descreve `ZONA_URBANA` e `CONJUGE/FILHO/PAI_MAE/OUTRO`.
2. **Regra 3:** a pessoa de referência é criada com `parentesco: "RESPONSAVEL"`, mas a regra exige `parentesco = null`.
3. **Renda:** o documento diz centavos (BIGINT); o form envia e exibe o valor digitado como reais.
4. **`rendaFamiliar`** é calculada no cliente e enviada no payload; o ideal é o backend calcular e ignorar o valor recebido.
5. **Remoção de membro na edição:** o form apenas remove do array. Verificar se o `FamiliaService` apaga pessoas ausentes do payload (violaria a preservação do histórico).
6. **CPF obrigatório** no form para a referência, mas opcional no modelo de dados.
7. **Tratamento de erro:** o `catch` exibe mensagem genérica e ignora o `ApiError.message` do backend (ex.: CPF duplicado).

---

## PRÓXIMOS PASSOS

### CURTO PRAZO (1-2 meses)

| # | Tarefa | Responsável | Status |
| --- | --- | --- | --- |
| 1 | Resolver pendências da seção 12 (A e B) | — | 🔄 |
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