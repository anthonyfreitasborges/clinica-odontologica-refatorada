### 3.3.3 Processo 3 – Gerenciamento de Horários

O processo de **Gerenciamento de Horários** tem como objetivo permitir que o **dentista** realize, de forma centralizada, a **criação** de novos horários disponíveis, a **edição** de horários existentes e a **exclusão** de registros, conforme a necessidade da clínica. O fluxo inicia com a visualização dos horários já cadastrados; em seguida, cada ramo aplica validações específicas e confirma as ações sensíveis (exclusão) antes de persistir no banco de dados. Assim, o modelo organiza responsabilidades, evita alterações acidentais e mantém rastreabilidade das ações sobre a agenda.

Como oportunidade de melhoria, a informatização substitui o controle manual de agenda por um sistema único: o dentista cadastra vários horários de uma vez informando início, fim e intervalo, o sistema separa automaticamente os turnos da manhã e da tarde, e ações destrutivas pedem confirmação. Dias que já têm consultas ficam travados para edição e exclusão, para não afetar pacientes já agendados. Isso reduz inconsistências, suporta auditoria e alinha a rotina do consultório ao diagrama de processo.

![Diagrama BPMN do Processo 3](../images/P3-GerenciamentoDeHorario/P3–GerenciamentoDeHorários.png "Modelo BPMN do Processo 3.")

> **Diagrama corrigido em dezembro de 2026:** a tarefa do caminho "Excluir" estava com o nome "editar horario" e passou a se chamar "Excluir horario". O fluxo do diagrama continua válido. Diferenças de detalhe em relação à versão antiga desta documentação: o cadastro não pede mais **especialidade** (ela é do dentista) nem turno separado, porque o turno é definido pelo horário (antes de 12:00 é manhã); a tela ganhou um **filtro por período**; e cada data só pode ter um cadastro por dentista (para mudar, edita-se o dia).

#### Detalhamento das atividades

A seguir, são descritas as **tarefas de usuário** e o contexto das decisões do modelo BPMN do processo (pista **Dentista**). As propriedades de cada atividade estão relacionadas ao modelo de processo apresentado anteriormente. Os **service tasks** (armazenar, consultar, atualizar ou excluir no banco) complementam o fluxo mas não são detalhados como telas próprias nesta especificação.

_Os tipos de dados a serem utilizados são:_

_* **Área de texto** – campo texto de múltiplas linhas_

_* **Caixa de texto** – campo texto de uma linha_

_* **Número** – campo numérico_

_* **Data** – campo do tipo data (dd-mm-aaaa)_

_* **Hora** – campo do tipo hora (hh:mm:ss)_

_* **Data e Hora** – campo do tipo data e hora (dd-mm-aaaa, hh:mm:ss)_

_* **Imagem** – campo contendo uma imagem_

_* **Seleção única** – campo com várias opções de valores que são mutuamente exclusivas (tradicional radio button ou combobox)_

_* **Seleção múltipla** – campo com várias opções que podem ser selecionadas mutuamente (tradicional checkbox ou listbox)_

_* **Arquivo** – campo de upload de documento_

_* **Link** – campo que armazena uma URL_

_* **Tabela** – campo formado por uma matriz de valores_

**1. Visualizar horários disponíveis**  
O dentista acessa **Horários** no painel do dentista e vê os dias futuros com horários cadastrados, em ordem de data, separados em Manhã e Tarde. É possível filtrar por período. Dias que já têm consultas mostram um cadeado e não podem ser editados nem excluídos.

![Meus horários](../images/P3-GerenciamentoDeHorario/01-meus-horarios.png "Lista de horários do dentista.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Data inicial (filtro) | Data | Opcional | — |
| Data final (filtro) | Data | Opcional; igual ou posterior à data inicial | — |
| Período exibido | Caixa de texto | Somente leitura (ex.: "17 a 22 de dezembro de 2026") | — |
| Total de dias e de horários | Número | Somente leitura | — |
| Data e dia da semana | Data | Somente leitura | — |
| Quantidade de horários do dia | Número | Somente leitura | — |
| Horários da manhã | Tabela | Somente leitura | "Sem horários" |
| Horários da tarde | Tabela | Somente leitura | "Sem horários" |
| Aviso de consultas vinculadas | Caixa de texto | Somente leitura; aparece quando o dia tem consultas | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Adicionar horários | 2. Preencher dados do novo horário | default |
| Filtrar | 1. Visualizar horários disponíveis (filtrado) | default |
| Limpar | 1. Visualizar horários disponíveis (sem filtro) | cancel |
| Editar (por dia) | 3. Alterar horário | default |
| Excluir (por dia) | 4. Excluir horário | danger |

**2. Preencher dados do novo horário**  
O dentista escolhe a data de atendimento e adiciona horários informando início, fim e intervalo entre os atendimentos (o horário final não entra na lista). Pode adicionar mais de um período e remover horários individualmente clicando neles. Se já existir cadastro para a data, o sistema avisa para editar esse dia.

![Adicionar horários](../images/P3-GerenciamentoDeHorario/02-adicionar-horarios.png "Janela de cadastro de horários.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Data de atendimento | Data | Obrigatório; a partir de hoje; uma data por dentista | — |
| Início | Hora | Obrigatório para adicionar um período | — |
| Fim | Hora | Obrigatório; posterior ao início | — |
| A cada | Seleção única | 15 minutos / 30 minutos / 45 minutos / 1 hora | 1 hora |
| Horários selecionados – Manhã | Seleção múltipla | Horários antes de 12:00; sem repetição | — |
| Horários selecionados – Tarde | Seleção múltipla | Horários a partir de 12:00; sem repetição | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Adicionar | 2. Preencher dados do novo horário (horários incluídos na lista) | default |
| × em um horário | Remove o horário da lista | default |
| Salvar horários | 1. Visualizar horários disponíveis; mensagem "Horários cadastrados." | default |
| Cancelar | 1. Visualizar horários disponíveis | cancel |
| × (fechar) | 1. Visualizar horários disponíveis | cancel |

**3. Alterar horário**  
O dentista edita um dia sem consultas vinculadas: pode trocar a data, adicionar novos períodos e remover horários. A mesma janela do cadastro é aberta com os dados atuais.

![Editar horários](../images/P3-GerenciamentoDeHorario/03-editar-horarios.png "Edição dos horários de um dia.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Data de atendimento | Data | Obrigatório; não pode ser uma data que o dentista já tenha cadastrada | Data atual do registro |
| Início, Fim, A cada | Hora / Seleção única | Iguais ao cadastro | — / 1 hora |
| Horários selecionados (Manhã e Tarde) | Seleção múltipla | Ao menos um horário para salvar | Horários atuais |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Salvar horários | 1. Visualizar horários disponíveis; mensagem "Horários atualizados." | default |
| Cancelar | 1. Visualizar horários disponíveis | cancel |

**4. Excluir horário**  
O sistema mostra a data que será removida e pede confirmação. Só dias sem consultas vinculadas podem ser excluídos.

![Confirmar exclusão de horários](../images/P3-GerenciamentoDeHorario/04-confirmar-exclusao.png "Confirmação de exclusão.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Mensagem de confirmação | Caixa de texto | Somente leitura: "Todos os horários de [data] serão removidos. Esta ação não pode ser desfeita." | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar | 1. Visualizar horários disponíveis (atualizado); mensagem "Horários excluídos." | danger |
| Voltar | 1. Visualizar horários disponíveis | cancel |

#### Considerações sobre o processo

O modelo concentra as interações na pista do **dentista**, com um ponto único de **visualização dos horários** que ramifica três fluxos: **criação** (data e períodos de atendimento → salvar), **edição** (carregar o dia → alterar → salvar) e **exclusão** (exibir a data → confirmar ou voltar). Os horários cadastrados aqui são os que o paciente vê no Processo 1; horários já reservados ou que já passaram não aparecem para ele.
