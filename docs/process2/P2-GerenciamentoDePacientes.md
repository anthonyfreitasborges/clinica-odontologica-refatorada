### 3.3.2 Processo 2 – Gerenciamento de pacientes

O processo de **Gerenciamento de pacientes** tem como objetivo permitir que o **secretário** realize, de forma centralizada, o **cadastro** de novos pacientes, a **consulta** à ficha, a **atualização** de dados e a **exclusão** ou **inativação** de registros, conforme a necessidade da clínica. O fluxo inicia com a escolha da operação; em seguida, cada ramo aplica validações (por exemplo, dados válidos após preenchimento ou edição) e consultas ao banco quando a operação depende de localizar um paciente existente. Assim, o modelo organiza responsabilidades, evita alterações acidentais e mantém rastreabilidade das ações sobre o cadastro.

Como oportunidade de melhoria, a informatização substitui controles dispersos por um sistema único: o secretário busca o paciente por nome ou CPF, vê a ficha completa ao lado dos resultados, recebe avisos claros quando um paciente não é encontrado e confirma ações sensíveis (inativação ou exclusão) antes de gravar no banco de dados. Um paciente com consultas ou prontuário não pode ser excluído, apenas inativado, para preservar o histórico. Isso reduz inconsistências, suporta auditoria e alinha a rotina administrativa ao diagrama de processo.

<img width="1777" height="647" alt="{669EFB03-3F72-4C35-8130-082D1AE1D9A5}" src="https://github.com/user-attachments/assets/09ebc1cc-5908-4357-b336-e184797195af" />

> **Atenção – diferenças entre o diagrama BPMN acima e o sistema atual.** No sistema em React, cadastrar e buscar ficam na mesma tela (não há uma tela separada para "Escolher operação"), o cadastro é feito em uma janela com os dados essenciais e a senha de acesso do paciente, e a ficha ganhou o botão **Abrir prontuário**. As ações Inativar e Excluir aparecem como botões na própria ficha. O fluxo de decisões continua o mesmo, mas vale atualizar o diagrama.





#### Detalhamento das atividades

A seguir, são descritas as **tarefas de usuário** e o contexto das decisões do modelo BPMN do processo (pista **secretário**). As propriedades de cada atividade estão relacionadas ao modelo de processo apresentado anteriormente. Os **service tasks** (armazenar, consultar, atualizar, inativar ou excluir no banco) e os **eventos de envio** (ex.: exibir aviso “não encontrado”) complementam o fluxo mas não são detalhados como telas próprias nesta especificação.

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

**1. Escolher operação**  
O secretário acessa **Pacientes** no painel da secretaria. Na mesma tela ele pode **cadastrar um paciente** ou **consultar um cadastro** existente pela busca.

![Tela de pacientes](../images/P2-GerenciamentoDePaciente/01-tela-pacientes.png "Tela inicial de pacientes.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Buscar por nome | Caixa de texto | Ao menos 2 letras; ao preencher, limpa o CPF | — |
| Ou por CPF | Caixa de texto | 11 dígitos (aceita com ou sem máscara); ao preencher, limpa o nome | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Cadastrar paciente | 2. Cadastrar paciente | default |
| Buscar | 3. Consultar cadastro | default |

**2. Cadastrar paciente**  
O secretário preenche os dados essenciais do novo paciente em uma janela. A senha informada permite que o paciente entre no portal. Dados complementares (endereço, convênio, informações clínicas) podem ser incluídos depois, em **Editar cadastro**. Ao salvar, o sistema valida o CPF e verifica se o CPF ou o e-mail já existem; em caso de sucesso, a ficha do novo paciente é exibida com a mensagem "Ficha do paciente salva." *(atividades Confirmar cadastro e Ver novo cadastro)*.

![Cadastrar paciente](../images/P2-GerenciamentoDePaciente/02-cadastrar-paciente.png "Janela de cadastro de paciente.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome completo | Caixa de texto | Obrigatório | — |
| CPF | Caixa de texto | Obrigatório; 11 dígitos; CPF válido e não cadastrado | — |
| Data de nascimento | Data | Obrigatório; não pode ser futura | — |
| Telefone | Caixa de texto | Obrigatório; com DDD (10 ou 11 dígitos) | — |
| E-mail | Caixa de texto | Obrigatório; formato de e-mail; não pode estar em uso por outra conta | — |
| Senha | Caixa de texto | Obrigatório; ao menos 8 caracteres; oculta, com botão para mostrar | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Salvar paciente | 4. Ver detalhes do paciente (novo cadastro) | default |
| Cancelar | 1. Escolher operação | cancel |
| × (fechar) | 1. Escolher operação | cancel |

**3. Consultar cadastro**  
O sistema lista os pacientes encontrados (até 20 por busca, em ordem alfabética), mostrando CPF, e-mail e se o cadastro está ativo. Se nenhum paciente for encontrado, aparece o aviso "Nenhum paciente encontrado."

![Resultados da busca](../images/P2-GerenciamentoDePaciente/03-resultados-da-busca.png "Resultados da busca de pacientes.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome | Caixa de texto | Somente leitura | — |
| CPF | Caixa de texto | Somente leitura | — |
| E-mail | Caixa de texto | Somente leitura | "Sem e-mail" |
| Situação | Caixa de texto | Somente leitura: Ativo / Inativo | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Abrir ficha | 4. Ver detalhes do paciente | default |
| Buscar | 3. Consultar cadastro (nova busca) | default |

**4. Ver detalhes do paciente**  
A ficha do paciente aparece ao lado dos resultados. A partir dela o secretário abre o prontuário, edita o cadastro, inativa ou exclui o paciente.

![Ficha do paciente](../images/P2-GerenciamentoDePaciente/04-ficha-do-paciente.png "Ficha do paciente.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome | Caixa de texto | Somente leitura | — |
| CPF | Caixa de texto | Somente leitura | — |
| Status | Caixa de texto | Somente leitura: Ativo / Inativo | — |
| E-mail | Caixa de texto | Somente leitura | "Não informado" |
| Telefone | Caixa de texto | Somente leitura | "Não informado" |
| Nascimento | Data | Somente leitura | "Não informado" |
| Convênio | Caixa de texto | Somente leitura | "Não informado" |
| Endereço | Caixa de texto | Somente leitura (logradouro, número, bairro, cidade, UF) | "Não informado" |
| Alergias | Área de texto | Somente leitura | "Não informado" |
| Medicamentos | Área de texto | Somente leitura | "Não informado" |
| Observações clínicas | Área de texto | Somente leitura | "Não informado" |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Abrir prontuário | Prontuário do paciente | default |
| Editar cadastro | 5. Editar dados | default |
| Inativar (só para cadastro ativo) | 7. Confirmar inativação | default |
| Excluir | 8. Confirmar exclusão | danger |

**5. Editar dados**  
O secretário altera os dados do paciente. Os campos principais ficam sempre visíveis; as demais informações ficam em seções que podem ser abertas. O CPF não pode ser alterado. Ao salvar, a ficha atualizada é exibida com a mensagem "Ficha do paciente salva." *(atividade Ver cadastro atualizado)*.

![Editar paciente](../images/P2-GerenciamentoDePaciente/05-editar-paciente.png "Edição do cadastro do paciente.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Nome completo | Caixa de texto | Obrigatório | Valor atual |
| CPF | Caixa de texto | Bloqueado (não editável) | Valor atual |
| Data de nascimento | Data | Opcional | Valor atual |
| E-mail | Caixa de texto | Formato de e-mail; não pode estar em uso por outra conta | Valor atual |
| Telefone principal | Caixa de texto | Opcional | Valor atual |
| Sexo, RG, Estado civil, Profissão, Preferência de contato | Caixa de texto | Opcionais (seção "Informações adicionais") | Valor atual |
| CEP, Logradouro, Número, Complemento, Bairro, Cidade | Caixa de texto | Opcionais (seção "Endereço") | Valor atual |
| UF | Caixa de texto | Opcional; até 2 letras | Valor atual |
| Convênio, Carteirinha | Caixa de texto | Opcionais (seção "Convênio e informações clínicas") | Valor atual |
| Alergias, Medicamentos em uso, Observações clínicas | Área de texto | Opcionais | Valor atual |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Salvar paciente | 4. Ver detalhes do paciente (cadastro atualizado) | default |
| Cancelar | 4. Ver detalhes do paciente | cancel |

**6. Escolher tipo** *(Inativar ou Excluir)*  
Na ficha, o secretário escolhe entre **Inativar** (o cadastro continua no sistema com status Inativo e o paciente perde o acesso ao portal) ou **Excluir** (o cadastro é removido). Cada opção abre uma janela de confirmação.

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| — | — | Escolha feita pelos botões da ficha | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Inativar | 7. Confirmar inativação | default |
| Excluir | 8. Confirmar exclusão | danger |

**7. Confirmar inativação** *(subfluxo Inativar)*  
O sistema pede confirmação antes de inativar. Depois de confirmar, a ficha mostra o status Inativo e a mensagem "Paciente inativado." *(atividade Ver confirmação de inativação)*.

![Confirmar inativação](../images/P2-GerenciamentoDePaciente/06-confirmar-inativacao.png "Confirmação de inativação.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Mensagem de confirmação | Caixa de texto | Somente leitura: "[nome] deixará de ter um cadastro ativo." | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar | 4. Ver detalhes do paciente (Inativo) | danger |
| Voltar | 4. Ver detalhes do paciente | cancel |

**8. Confirmar exclusão** *(subfluxo Excluir)*  
O sistema pede confirmação antes de excluir. Se o paciente já tiver consultas ou prontuário, a exclusão é bloqueada e aparece a orientação para inativar o cadastro. Quando a exclusão é concluída, o paciente sai da lista e aparece a mensagem "Paciente excluído." *(atividade Ver confirmação de exclusão)*.

![Confirmar exclusão](../images/P2-GerenciamentoDePaciente/07-confirmar-exclusao.png "Confirmação de exclusão.")

| **Campo** | **Tipo** | **Restrições** | **Valor default** |
| --- | --- | --- | --- |
| Mensagem de confirmação | Caixa de texto | Somente leitura: "A ficha de [nome] será removida. Esta ação não pode ser desfeita." | — |

| **Comandos** | **Destino** | **Tipo** |
| --- | --- | --- |
| Confirmar | 1. Escolher operação (paciente removido da lista) | danger |
| Voltar | 4. Ver detalhes do paciente | cancel |
