# Planejamento da Sprint 5 – Processo 1

##  Período da Sprint
Início: 24/04/2026  
Fim: 30/04/2026  

---

##  Objetivo da Sprint
Realizar a implementação do back-end e integração com o front-end de duas atividades do Processo 1, além de atualizar a documentação de modelagem de processos e modelo de dados.

---

##  Modelagem dos Processos (Processo 1)

### Atividades:
- Revisar o BPMN do Processo 1
- Ajustar fluxos incorretos ou incompletos
- Garantir que as atividades implementadas estejam representadas corretamente
  
---

##  Modelagem de Dados

### Atividades:
- Revisar entidades relacionadas ao Processo 1
- Ajustar atributos e relacionamentos
- Garantir compatibilidade com as funcionalidades implementadas

---

##  Implementação (Processo 1)

### Atividades selecionadas:
- Confirmar Cancelamento
- Escolher Dentista

###  Atividade 1: Confirmar Cancelamento

#### Back-end:
- Criar endpoint para confirmação de cancelamento
- Validar se o agendamento existe
- Atualizar status para "Cancelado"
- Registrar motivo (se aplicável)

#### Front-end:
- Criar tela/modal de confirmação
- Botão de confirmar cancelamento
- Exibir mensagem de sucesso ou erro

---

###  Atividade 2: Escolher Dentista

#### Back-end:
- Criar endpoint para listar dentistas disponíveis
- Criar lógica para seleção de dentista
- Relacionar dentista ao agendamento

#### Front-end:
- Tela de listagem de dentistas
- Seleção via botão ou dropdown
- Exibir confirmação da escolha


---

### Ferramentas:

| **Ferramentas** |
| ---             | 
| MySQL           | 
| HTML+CSS+JS     | 
| Java SpringBoot | 
| Github Pages    | 



---

##  Riscos

- Integração entre front-end e back-end não funcionar corretamente
- Inconsistência entre modelo de dados e implementação
- Falta de tempo para finalizar ambas as atividades

---

##  Critérios de Conclusão

- BPMN do processo 1 atualizado
- Modelo de dados revisado e corrigido
- Duas atividades implementadas completamente (back + front)
- Integração funcionando corretamente
- Código testado
