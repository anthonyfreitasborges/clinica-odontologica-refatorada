### 3.3.4 Processo 4 – Gerenciamento De Serviços

O processo de **Gerenciamento de Serviços** é realizado pelo **secretário** e mantém o catálogo de atendimentos da clínica: nome, preço, duração, descrição, orientações para o paciente e os **dentistas que realizam** cada serviço. O processo começa na visualização dos serviços já registrados; a partir dela, o secretário escolhe, por um ponto de decisão exclusivo, **adicionar**, **editar** ou **excluir** um serviço. Após a execução da ação escolhida, o processo é finalizado.

Como oportunidade de melhoria, o catálogo passa a ser a fonte única para o agendamento: só os serviços cadastrados aqui aparecem para o paciente no Processo 1, e só os dentistas vinculados a cada serviço podem ser escolhidos. O preço é copiado para a consulta no momento do agendamento, então alterar o preço não muda consultas que já existem. Um serviço com consultas não pode ser excluído, e um dentista com consultas naquele serviço não pode ser desvinculado.

![Diagrama BPMN do Processo 4](../images/P4-GerenciamentoDeServiços/P4–GerenciamentoDeServiços.png)

> O diagrama continua válido para o sistema atual. Um detalhe que ele não mostra: o vínculo dos dentistas com o serviço é feito dentro do próprio formulário de cadastro e edição (seção "Profissionais vinculados"), e a exclusão pede confirmação em uma janela.

#### Detalhamento das atividades

A seguir, são descritas as **tarefas de usuário** do processo (pista **secretário**), relacionadas ao modelo apresentado anteriormente.

_Os tipos de dados a serem utilizados são:_

_* **Área de texto** - campo texto de múltiplas linhas_

_* **Caixa de texto** - campo texto de uma linha_

_* **Número** - campo numérico_

_* **Data** - campo do tipo data (dd-mm-aaaa)_

_* **Hora** - campo do tipo hora (hh:mm:ss)_

_* **Data e Hora** - campo do tipo data e hora (dd-mm-aaaa, hh:mm:ss)_

_* **Imagem** - campo contendo uma imagem_

_* **Seleção única** - campo com várias opções de valores que são mutuamente exclusivas (tradicional radio button ou combobox)_

_* **Seleção múltipla** - campo com várias opções que podem ser selecionadas mutuamente (tradicional checkbox ou listbox)_

_* **Arquivo** - campo de upload de documento_

_* **Link** - campo que armazena uma URL_

_* **Tabela** - campo formado por uma matriz de valores_


---

**1. Visualizar serviços**  
O secretário acessa **Serviços** no painel da secretaria e vê o catálogo com nome, preço e duração de cada serviço. Ao abrir um serviço, os detalhes aparecem ao lado da lista.

![Visualizar serviços](../images/P4-GerenciamentoDeServiços/01-visualizar-servicos.png "Catálogo de serviços e detalhes.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Catálogo (nome, preço e duração) | Tabela | Somente leitura; ordem alfabética | "Nenhum serviço cadastrado." |
| Preço | Número | Somente leitura (R$) | — |
| Duração | Caixa de texto | Somente leitura | "Não informada" |
| Descrição | Área de texto | Somente leitura | "Não informada" |
| Orientações | Área de texto | Somente leitura | "Não informadas" |
| Profissionais | Caixa de texto | Somente leitura | "Nenhum vínculo" |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Cadastrar serviço | 2. Adicionar serviço | default |
| Abrir serviço | 1. Visualizar serviços (detalhes do serviço) | default |
| Editar serviço | 3. Editar serviço | default |
| Excluir | 4. Excluir serviço | danger |

**2. Adicionar serviço**  
O secretário preenche os dados do novo serviço e marca os dentistas que o realizam. Ao salvar, o serviço entra no catálogo e fica disponível para agendamento.

![Cadastrar serviço](../images/P4-GerenciamentoDeServiços/02-cadastrar-servico.png "Formulário de cadastro de serviço.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome do serviço | Caixa de texto | Obrigatório; até 80 caracteres | — |
| Preço (R$) | Número | Obrigatório; maior que zero; duas casas decimais | — |
| Duração estimada | Caixa de texto | Obrigatório (ex.: 45 min) | — |
| Descrição | Área de texto | Opcional; até 300 caracteres | — |
| Orientações para o paciente | Área de texto | Opcional; até 200 caracteres | — |
| Profissionais vinculados | Seleção múltipla | Dentistas cadastrados | Nenhum marcado |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Salvar serviço | 1. Visualizar serviços; mensagem "Serviço salvo." | default |
| Cancelar | 1. Visualizar serviços | cancel |

**3. Editar serviço**  
O mesmo formulário é aberto com os dados atuais. O secretário pode alterar qualquer campo e marcar ou desmarcar dentistas. Não é possível desmarcar um dentista que já tenha consultas desse serviço.

![Editar serviço](../images/P4-GerenciamentoDeServiços/03-editar-servico.png "Edição de serviço.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome do serviço | Caixa de texto | Obrigatório; até 80 caracteres | Valor atual |
| Preço (R$) | Número | Obrigatório; maior que zero; não altera consultas já agendadas | Valor atual |
| Duração estimada | Caixa de texto | Obrigatório | Valor atual |
| Descrição | Área de texto | Opcional; até 300 caracteres | Valor atual |
| Orientações para o paciente | Área de texto | Opcional; até 200 caracteres | Valor atual |
| Profissionais vinculados | Seleção múltipla | Dentista com consultas desse serviço não pode ser desmarcado | Vínculos atuais |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Salvar serviço | 1. Visualizar serviços; mensagem "Serviço salvo." | default |
| Cancelar | 1. Visualizar serviços | cancel |

**4. Excluir serviço**  
O sistema pede confirmação antes de remover o serviço do catálogo. Se houver consultas desse serviço, a exclusão é bloqueada e aparece a mensagem "Não foi possível excluir o serviço. Verifique se há consultas vinculadas."

![Confirmar exclusão de serviço](../images/P4-GerenciamentoDeServiços/04-confirmar-exclusao.png "Confirmação de exclusão.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Mensagem de confirmação | Caixa de texto | Somente leitura: "O serviço [nome] será removido do catálogo. Esta ação não pode ser desfeita." | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar | 1. Visualizar serviços; mensagem "Serviço excluído." | danger |
| Voltar | 1. Visualizar serviços | cancel |
