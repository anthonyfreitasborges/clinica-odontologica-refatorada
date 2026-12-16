### 3.3.1 Processo 1 – Agendamento de Consultas

O processo de **Agendamento de Consultas** permite que o Paciente solicite um atendimento na clínica de forma estruturada: ele escolhe o **serviço**, o **profissional** que realiza esse serviço, a **data e o horário** disponíveis e **confirma** a solicitação. A consulta nasce com a situação *Pendente*; em seguida, o **dentista confirma ou recusa** o pedido. O Paciente acompanha a situação de cada consulta e do pagamento e pode **cancelar** uma consulta pendente ou confirmada que ainda não aconteceu. Depois do atendimento, o dentista marca a consulta como **realizada**, o que libera o prontuário do paciente para ele.

Como oportunidade de melhoria, a informatização substitui controles dispersos por um sistema único: o Paciente só vê horários realmente livres (horários já reservados ou que já passaram não aparecem), o sistema impede duas reservas para o mesmo horário e todas as mudanças de situação ficam registradas. Isso torna o processo mais rastreável e previsível para a rotina da clínica.

![Diagrama BPMN do Processo 1](../images/P1-AgendamentoDeConsultas/P1–AgendamentoDeConsultas.png "Modelo BPMN do Processo 1.")

> **Diagrama atualizado em dezembro de 2026** para refletir o sistema em React: saiu a decisão "Tem dentista de preferência?" (o Paciente sempre escolhe um profissional entre os que realizam o serviço) e a opção de alterar um agendamento (para mudar, ele cancela e agenda de novo); entrou a tarefa do dentista **Marcar consulta como realizada**. O arquivo editável é `P1–AgendamentoDeConsultas.bpmn`, nesta mesma pasta.

#### Detalhamento das atividades

A seguir, são descritas as atividades do processo nas pistas **Paciente** e **Dentista**, com as telas atuais do sistema.

**Tipos de dados (legenda para as tabelas de campos):** Área de texto e Caixa de texto (texto multi ou uma linha); Número; Data (dd-mm-aaaa); Hora (hh:mm); Data e Hora; Imagem; Seleção única; Seleção múltipla; Arquivo; Link; Tabela (matriz ou lista estruturada).

**1. Visualizar tela inicial**  
O processo inicia quando o Paciente entra no sistema. A tela inicial mostra a próxima consulta e dá acesso ao agendamento, às consultas marcadas e ao assistente virtual.

![Tela inicial do paciente](../images/P1-AgendamentoDeConsultas/01-inicio-paciente.png "Tela inicial do paciente.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome do paciente | Caixa de texto | Somente leitura (primeiro nome da conta) | — |
| Próxima consulta – serviço | Caixa de texto | Somente leitura; próxima consulta não cancelada nem recusada | "Você ainda não tem consultas agendadas." |
| Próxima consulta – profissional, data e horário | Data e Hora | Somente leitura | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Agendar consulta | 3. Escolher serviço | default |
| Minhas consultas | 2. Visualizar consultas | default |
| Ver consulta | 2. Visualizar consultas | default |
| Conversar com a IA | Assistente virtual (janela) | default |
| Sair | Tela de login | default |

**2. Visualizar consultas e cancelar** *(caminho consulta existente)*  
O Paciente vê todas as suas consultas, com a situação da consulta e do pagamento, e pode filtrar por período e por situação. Ao abrir uma consulta, vê os detalhes. Se ela estiver **Pendente** ou **Aprovada** e ainda não tiver acontecido, aparece o botão **Cancelar consulta**.

![Lista de consultas do paciente](../images/P1-AgendamentoDeConsultas/02-minhas-consultas.png "Consultas do paciente.")

![Detalhes da consulta com opção de cancelar](../images/P1-AgendamentoDeConsultas/03-detalhes-da-consulta.png "Detalhes da consulta.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Período | Seleção única | Todos os períodos / Este mês / Este ano | Todos os períodos |
| Situação da consulta | Seleção única | Todas / Realizada / Cancelada ou recusada / Aprovada / Pendente | Todas |
| Data e horário | Data e Hora | Somente leitura | — |
| Atendimento (serviço e profissional) | Caixa de texto | Somente leitura | — |
| Valor | Número | Somente leitura; valor gravado na consulta | — |
| Consulta | Caixa de texto | Somente leitura: Pendente, Aprovada, Realizada, Cancelada, Recusada | — |
| Pagamento | Caixa de texto | Somente leitura: Pendente, Pago, Sem cobrança | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| › (abrir consulta) | Detalhes da consulta (janela) | default |
| Cancelar consulta | Consulta cancelada; volta à lista | danger |
| × (fechar detalhes) | 2. Visualizar consultas | cancel |
| Agendar consulta | 3. Escolher serviço | default |
| Voltar ao início | 1. Visualizar tela inicial | default |

**3. Escolher serviço**  
O agendamento é feito em quatro etapas. Na primeira, o Paciente escolhe o serviço odontológico no catálogo cadastrado pela secretaria.

![Escolher serviço](../images/P1-AgendamentoDeConsultas/04-escolher-servico.png "Etapa 1: serviço.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Serviço (nome, descrição e preço) | Seleção única | Obrigatório; serviços do catálogo | Primeiro serviço da lista |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Continuar | 4. Escolher profissional | default |
| Voltar ao início | 1. Visualizar tela inicial | cancel |

**4. Escolher profissional**  
O sistema mostra apenas os dentistas vinculados ao serviço escolhido. A escolha do profissional define quais horários aparecem na etapa seguinte.

![Escolher profissional](../images/P1-AgendamentoDeConsultas/05-escolher-profissional.png "Etapa 2: profissional.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Profissional (nome e especialidade) | Seleção única | Obrigatório; dentistas que realizam o serviço | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Continuar | 5. Escolher data e horário | default |
| Voltar | 3. Escolher serviço | default |
| Voltar ao início | 1. Visualizar tela inicial | cancel |

**5. Escolher data e horário**  
O calendário destaca os dias com horários livres do profissional. Ao escolher um dia, o Paciente vê os horários da manhã e da tarde que ainda não foram reservados.

![Escolher data e horário](../images/P1-AgendamentoDeConsultas/06-escolher-data-e-horario.png "Etapa 3: data e horário.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Dia | Data | Obrigatório; só dias com horários livres a partir de hoje | Primeiro dia disponível |
| Horário | Seleção única | Obrigatório; horários livres do dia, separados em Manhã e Tarde | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| ‹ / › (mês anterior / próximo) | 5. Escolher data e horário | default |
| Continuar | 6. Confirmar agendamento | default |
| Voltar | 4. Escolher profissional | default |

**6. Confirmar agendamento** *(Paciente)*  
O Paciente revisa os dados e envia a solicitação. A consulta é criada com situação *Pendente* e pagamento *Pendente*. Se outro paciente tiver reservado o mesmo horário no mesmo instante, o sistema avisa e o Paciente escolhe outro horário.

![Confirmar agendamento](../images/P1-AgendamentoDeConsultas/07-confirmar-agendamento.png "Etapa 4: confirmação.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Serviço | Caixa de texto | Somente leitura | — |
| Profissional | Caixa de texto | Somente leitura | — |
| Data e horário | Data e Hora | Somente leitura | — |
| Valor | Número | Somente leitura; preço do serviço no momento do agendamento | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar agendamento | 2. Visualizar consultas (nova consulta como Pendente) | default |
| Voltar | 5. Escolher data e horário | default |

**7. Confirmar ou recusar agendamento** *(Dentista)*  
O dentista vê as solicitações vinculadas à sua agenda, separadas em Pendentes, Confirmadas e Todas, e pode buscar pelo nome do paciente. Ao **confirmar**, a consulta passa para *Aprovada*. Ao **recusar**, o sistema pede confirmação e a consulta passa para *Recusada*, sem cobrança.

![Consultas recebidas pelo dentista](../images/P1-AgendamentoDeConsultas/08-consultas-recebidas-dentista.png "Consultas pendentes do dentista.")

![Confirmar recusa da consulta](../images/P1-AgendamentoDeConsultas/09-confirmar-recusa.png "Confirmação de recusa.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Situação (abas) | Seleção única | Pendentes / Confirmadas / Todas | Pendentes |
| Buscar paciente por nome | Caixa de texto | Opcional; ignora acentos e maiúsculas | — |
| Paciente | Caixa de texto | Somente leitura | — |
| Serviço | Caixa de texto | Somente leitura | — |
| Data | Data | Somente leitura | — |
| Horário | Hora | Somente leitura | — |
| Situação | Caixa de texto | Somente leitura | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar consulta | Consulta aprovada; mensagem "Consulta confirmada." | default |
| Recusar | Janela "Recusar consulta?" | default |
| Confirmar (na janela) | Consulta recusada; mensagem "Consulta recusada." | danger |
| Voltar (na janela) | 7. Confirmar ou recusar agendamento | cancel |
| Limpar (busca) | 7. Confirmar ou recusar agendamento | default |

**8. Marcar consulta como realizada** *(Dentista)*  
Na aba Confirmadas, depois do dia da consulta, o dentista marca o atendimento como realizado. A partir daí o paciente aparece em "Meus pacientes" e o dentista pode abrir o prontuário.

![Consultas confirmadas do dentista](../images/P1-AgendamentoDeConsultas/10-consultas-confirmadas-dentista.png "Consultas confirmadas.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Paciente, serviço, data e horário | Caixa de texto | Somente leitura | — |
| Situação | Caixa de texto | Somente leitura (Confirmada) | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Marcar realizada | Consulta realizada; mensagem de sucesso | default |
| Abrir prontuário (consultas realizadas) | Prontuário do paciente | default |
