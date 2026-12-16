# Desenho — prontuário, atendimento e grupo

Data: 16/12/2026. Documento de desenho, ainda sem implementação.
Base: formulários e fichas coletados na Secretaria de Assistência Social do
município e decisões tomadas com o Silvinho em 16/12/2026.

## Decisões

1. **Tudo fica no prontuário.** Tudo que acontece com uma pessoa ou família é
   registrado no prontuário da família, aberto para ficar sempre no histórico.
   Não existe atendimento avulso fora do prontuário.
2. **Grupo pode ser serviço ou programa.** Família inteira recebendo cesta
   básica numa campanha é programa social. Uma pessoa em atendimento
   psicológico é serviço — e a família inteira também pode receber esse
   atendimento. Grupo não é um módulo separado: é um encontro ligado a um
   serviço ou a um programa.
3. **Quem pode participar vem do vínculo.** Serviço e programa definem a
   elegibilidade pelo vínculo que já existe (pessoa×serviço,
   família×programa), com ciclo ativo/suspenso/encerrado e reingresso.
4. **Encontro diz quando e quem veio. Atendimento diz o que foi feito.**
   Presença e atendimento geram registro no prontuário de cada família
   participante.

Motivo: no papel, o centro do trabalho é o registro continuado — atendimento,
visita, grupo, benefício entregue, encaminhamento — e não o cadastro. O
sistema já cobre bem cadastro e vínculos; falta o histórico utilizável, sem
criar uma ficha separada para cada formulário da Secretaria.

## Conceitos

- **Prontuário:** histórico único da família num equipamento. Uma família pode
  ter prontuários em equipamentos diferentes (CRAS e CREAS, por exemplo), mas
  cada fato entra no prontuário do equipamento onde aconteceu. Status aberto,
  suspenso ou encerrado; histórico nunca é apagado.
- **Registro (evento do prontuário):** cada fato datado dentro do prontuário —
  atendimento, visita, presença em encontro, encaminhamento, entrega de
  benefício, documento emitido. Quando o fato é de uma pessoa específica, o
  registro aponta para ela; quando é da família inteira, fica como fato da
  família. A tela do prontuário é a linha do tempo desses registros.
- **Atendimento:** o que foi feito, por quem, quando e com quem.
  Modalidades: individual (uma pessoa), familiar (a família) e grupo (várias
  pessoas, de uma ou mais famílias, num encontro). Tipos: presencial, visita
  domiciliar, contato telefônico e outros que a prática pedir. Texto separado
  em situação apresentada, intervenção e observações, como na ficha do CRAS.
- **Encontro/grupo:** atividade datada de um serviço ou programa, com tema,
  responsável, local e horário. É o equivalente digital da ata de presença e
  das relações de grupo: a lista de quem pode vir sai dos vínculos ativos, sem
  redigitar cadastro.
- **Presença:** marcação de quem veio, faltou ou justificou em cada encontro.
  Presença confirmada gera registro no prontuário da família da pessoa.
- **Vínculo:** continua como está. É ele que diz quem está no serviço ou no
  programa, desde quando, se está suspenso e por que saiu.
- **Benefício/entrega (fato futuro):** requerimento, parecer, aprovação,
  entrega com itens e assinatura, ou recusa — fluxo da Lei Municipal
  nº 1.582/2018. Quando existir, a entrega também vira registro no
  prontuário, como a tabela de entregas da ficha do CRAS.

## Como os formulários se encaixam

| Formulário da Secretaria | Onde mora no desenho |
| --- | --- |
| Ficha de atendimento individual do CRAS | Cadastro da família/pessoa + atendimento no prontuário (situação, intervenção, observações) + entregas de benefício |
| Relatório de visita domiciliar | Atendimento tipo visita domiciliar, com campos guiados (presentes, moradia, contextos) e encaminhamentos gerados |
| Ata de presença e relações de grupo (Gerando Vidas, idosos, Luluzinha) | Encontro do serviço/programa + presença; relação e ata geradas dos vínculos e das presenças |
| Ficha cadastral de idoso e de gestante | Cadastro da pessoa + vínculo com o serviço/programa do grupo; gestação já tem acompanhamento próprio no backend |
| Registro mensal de atendimentos individuais e em grupos | Consulta sobre atendimentos e presenças do mês, sem redigitar; violação classificada quando for CREAS |
| Acompanhamento de casos LA/PSC e ficha de trabalho infantil | Prontuário no CREAS + atendimento + dados específicos da medida/caso, sobre a mesma fundação |
| Ficha de criança/adolescente da psicologia | Atendimento em serviço, se esse atendimento existir na rede municipal (confirmar; a ficha é modelo externo) |
| Encaminhamento CRAS/CREAS | Registro no prontuário com destino interno ou da rede externa, retorno e documento imprimível |
| Termo de doação e termo de recusa de benefício | Fluxo de benefício eventual, com entrega/recusa como registro no prontuário e termo gerado |
| Declaração de residência e declaração marital | Documento gerado do cadastro, registrado no prontuário e ligado à visita/averiguação que o fundamentou |

Regra geral: formulário de papel não vira tela própria. Vira cadastro único +
registro no prontuário + documento gerado quando precisar sair impresso.

## Modelo de dados proposto

A partir do schema atual (V1), sem recomeçar nada:

- `prontuario` **já existe** (família, equipamento, técnico responsável,
  abertura/fechamento, status). Falta garantir um prontuário aberto por
  família e equipamento e a tela de linha do tempo.
- `atendimento` **já existe** (prontuário, técnico, pessoa opcional,
  serviço/programa opcionais, data, tipo, modalidade, descrição). Ajustes
  previstos: separar situação/intervenção/observações, classificar violação
  quando for o caso e validar modalidade × serviço/programa — grupo exige
  encontro ou serviço/programa de grupo; individual/familiar não se mistura
  com encontro de várias famílias.
- `atendimento_participante` **nova**: quem participou de cada atendimento
  (pessoa, e a família dela pelo cadastro). É o que permite atendimento
  familiar e de grupo sem duplicar o texto, e gerar o registro em cada
  prontuário participante.
- `encontro` **nova**: serviço ou programa (um dos dois), equipamento, data,
  horário, tema, responsável e observação comum do encontro.
- `presenca` **nova**: encontro × pessoa, situação (presente, falta,
  justificada), observação individual opcional e o atendimento/registro
  gerado no prontuário da família.
- `encaminhamento` **já existe**, mas só entre equipamentos. Ajustes
  previstos: pessoa encaminhada opcional, destino externo (órgão, serviço ou
  profissional), prazo, retorno/contra-referência e ligação com o prontuário.
- Benefício eventual fica para a etapa própria: tabelas de requerimento,
  itens e entrega/recusa, ligadas à família/pessoa e ao prontuário.
- Documento emitido (declaração, termo, ata) fica para a etapa de geração:
  registro de emissão com tipo, emissor, data e o registro do prontuário que
  o fundamentou.

Nomes e colunas exatas se fecham no PR de cada etapa, com migration nova por
etapa. Nada de mudar a V1 já aplicada.

## Privacidade entre famílias

- Atendimento em grupo com várias famílias **não vaza** informação de uma
  família para o prontuário da outra.
- O registro comum do encontro (tema, atividade, observação geral) fica no
  encontro. No prontuário de cada família entra só a participação daquela
  família: data, serviço/programa, presença e a observação individual, se
  houver.
- Texto de atendimento é dado sensível: acesso por equipamento e papel
  precisa estar resolvido antes de abrir módulo de CREAS/psicologia. Auditoria
  já grava antes/depois; falta consulta e retenção definidas.
- Histórico não se apaga: correção de registro é edição auditada ou novo
  registro, nunca exclusão silenciosa.

## Ordem de implementação, em PRs pequenos

1. **Cerca mínima de acesso** por equipamento para o perfil USUARIO, antes de
   encher o prontuário de texto sensível.
2. **Prontuário utilizável:** abrir/encerrar prontuário da família no
   equipamento e linha do tempo dos registros.
3. **Atendimento de ponta a ponta:** registrar individual/familiar, situação ×
   intervenção × observações, visita domiciliar guiada e validação
   modalidade × serviço/programa.
4. **Encaminhamento com tela:** destino da rede externa, retorno e impressão
   simples, registrado no prontuário.
5. **Encontro e presença:** criar encontro de serviço/programa, marcar
   presença a partir dos vínculos, gerar ata e relação do grupo.
6. **Benefício eventual:** requerimento, parecer/aprovação, entrega e recusa,
   com termo gerado e histórico de entregas.
7. **Documentos gerados** do cadastro: declarações e ficha/resumo da família,
   com registro de emissão.
8. **Cadastro socioeconômico por blocos** (escolaridade, trabalho, moradia,
   benefícios recebidos), só o que a equipe realmente preenche.
9. **Módulos específicos** sobre a fundação: gestação com tela, CREAS
   (violação, LA/PSC, trabalho infantil), idoso/criança se o cadastro comum
   não bastar.
10. **Relatórios e consolidação mensal** a partir dos registros estruturados.

## Decisões ainda abertas

- Documento gerado e assinado em papel basta, ou a Secretaria aceita registro
  eletrônico sem assinatura física para declaração, termo e entrega?
- Benefício eventual precisa controlar estoque e valor, ou só requerimento,
  aprovação, entrega e recusa? Quem aprova?
- Quem vê o quê entre CRAS, CREAS e demais equipamentos? Coordenação vê tudo?
- A ficha de psicologia é serviço real da rede de Ribeirão ou referência
  externa? Se for real, quem guarda esses dados?
- Quais campos da ficha socioeconômica do CRAS a equipe realmente preenche, e
  quais estão no papel mas ninguém usa?
- Presença em grupo precisa de assinatura do participante ou a marcação da
  equipe basta?
