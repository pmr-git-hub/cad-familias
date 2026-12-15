# Roteiro de recriação (squash) — Cad Ribeirão

Contexto: só existe o banco de desenvolvimento, um único desenvolvedor e os
dados atuais são **descartáveis** (decisões do Silvinho, 14/12/2026). Mesmo
assim, o roteiro começa com backup — descartável não é sinônimo de
irrecuperável sem querer.

Pré-requisitos: os arquivos deste pacote revisados
(`V1__schema_inicial.sql`, `V2__dados_iniciais.sql`, `ajustes-entidades.md`,
`Documentos/validacao-pos-squash.sql`) e os ajustes de entidade aplicados numa branch.

---

## 1. Backup do banco atual (por segurança)

```powershell
cmd /c '"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -h localhost -P 3306 -u SEU_USUARIO -p --routines --triggers cad_familias > backup-cad-familias-antes-squash.sql'
```

Guarde o arquivo fora da pasta do projeto. Ele é a volta atrás completa:
restaurar esse dump devolve schema, dados e histórico V2–V22 como estavam.

## 2. O que esta branch já fez

- As migrations antigas `V2__*.sql` até `V22__*.sql` foram removidas de
  `backend/src/main/resources/db/migration/`. Elas continuam no histórico
  do Git (commit anterior ao squash na `main`: `0dc4f6dafa79082c3ba2947e861c4e8b05ea41fa`),
  de onde podem ser recuperadas se um dia for preciso consultar o passado.
- `V1__schema_inicial.sql` (schema equalizado das 16 tabelas, B1–B4 por
  coluna gerada, SUSPENSO bloqueando novo vínculo,
  `tipo_acompanhamento` no conjunto do Java) e
  `V2__dados_iniciais.sql` (sem inserts) estão na pasta de migrations.
- Os ajustes de mapeamento nas entidades Java foram aplicados.
- O primeiro admin nasce pelo `AdminBootstrapRunner` (passo 5), sem seed
  com senha conhecida em migration — o repositório é público.

## 3. Recriar o schema

Com a aplicação parada:

```sql
DROP DATABASE cad_familias;
CREATE DATABASE cad_familias
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Não criar tabela nenhuma na mão: quem cria é o Flyway na subida.

## 4. Subir a aplicação

Subir o backend do jeito habitual (IDE ou `mvnw spring-boot:run` em
`backend/`). Esperado no log:

- Flyway aplicando V1 e V2, sem baseline, sem `out-of-order`;
- Hibernate subindo com `ddl-auto: validate` sem erro de schema
  (se acusar coluna/tabela faltando, parar e comparar com a entidade —
  não trocar para `update` para "resolver", isso recria o problema original).

## 5. Primeiro acesso (admin bootstrap)

Na primeira subida com a tabela `usuario` vazia, o
`AdminBootstrapRunner` cria o técnico inicial e o usuário ADMIN
automaticamente — nada de inserção manual. Se já existir qualquer
usuário, ele não faz nada.

- **Desenvolvimento (perfil `local`, o padrão):** login `admin`, senha
  `123456`, definidos em `application-local.yml`. Só vale localmente.
- **Qualquer outro ambiente:** defina as variáveis `APP_ADMIN_USERNAME`
  e `APP_ADMIN_PASSWORD` (opcionalmente `APP_ADMIN_NOME` e
  `APP_ADMIN_CPF`) antes da primeira subida. Sem elas, a aplicação não
  cria admin com senha padrão e a subida falha explicando o que falta.
- Depois de entrar e configurar o básico (equipamentos, técnicos,
  serviços e usuários reais), inative o admin de bootstrap se for o
  caso e remova as variáveis `APP_ADMIN_*` do ambiente.

## 6. Validar

- Rodar `Documentos/validacao-pos-squash.sql` no banco novo e conferir: histórico começando na V1,
  16 tabelas, collation uniforme, colunas geradas e uniques B1–B4 presentes,
  nenhuma constraint com nome gerado, nenhum `ON DELETE CASCADE`, enums
  batendo com o Java e invariantes zerados.
- Smoke tests mínimos pela aplicação:
  1. login do admin e listagem vazia de equipamentos/famílias;
  2. cadastrar equipamento, técnico, serviço (incluindo um serviço com
     `tipo_acompanhamento = SAUDE_MENTAL`, que antes falhava no banco);
  3. cadastrar família com pessoa de referência e tentar uma segunda
     referência ativa na mesma família — deve ser recusada;
  4. vincular pessoa a serviço, cancelar, vincular de novo — deve funcionar
     (segundo ciclo); tentar dois vínculos ATIVO/SUSPENSO ao mesmo tempo —
     deve ser recusado;
  5. mesmo teste de reingresso em programa social e de vínculo
     técnico/equipamento inativado e recriado;
  6. abrir prontuário sem motivo de encerramento — deve salvar.

## 7. Se algo falhar (volta atrás)

Como os dados são descartáveis e o backup existe, a volta é simples:

1. Parar a aplicação e voltar o código para a branch anterior ao squash
   (migrations V2–V22 de volta em `db/migration`).
2. Recriar o banco a partir do backup:
   `mysql -u SEU_USUARIO -p cad_familias < backup-cad-familias-antes-squash.sql`
   (com o `DROP/CREATE DATABASE` do passo 3 antes, se o schema novo já tiver
   sido criado).
3. Subir a aplicação e conferir o login com o usuário antigo.

Nunca rodar `flyway repair` para "consertar" divergência entre histórico e
arquivos sem entender antes o que divergiu.

## 8. Depois que estiver estável

- Apagar o backup antigo quando não houver mais dúvida (ele contém dados,
  mesmo de desenvolvimento).
- Próximas mudanças de schema voltam ao fluxo normal: migration nova
  (V3, V4, ...), nunca editar V1/V2 já aplicadas.
- Se um dia SUSPENSO deixar de bloquear novo vínculo, é uma migration que
  recria as colunas geradas de B1/B3 só com `status = 'ATIVO'` — desenho
  já preparado para isso.
