## 4. Projeto da solução

### 4.1. Modelo de dados

_Apresente o modelo de dados por meio de um modelo relacional que contemple todos os conceitos e atributos apresentados na modelagem dos processos._ 

<img width="520" height="332" alt="{A1E84C46-D39A-4FFD-A8FF-DC8861ED4E91}" src="https://github.com/user-attachments/assets/effdc290-651b-423b-ac99-372378c62ac4" />








---

### 4.2. Tecnologias

| **Dimensão** | **Tecnologia** |
| --- | --- |
| SGBD | MariaDB 11, executado com Docker Compose |
| Front end | React 19, React Router e Vite |
| Back end | Java 21, Spring Boot 3.5, Spring Security com JWT, Spring Data JPA |
| Assistente virtual | Spring AI com Azure AI Foundry |
| Integração contínua | GitHub Actions |
| Deploy | Execução local (backend na porta 7001 e frontend com Vite); ainda não há ambiente publicado |

> O modelo relacional acima é anterior à refatoração de novembro de 2026. Ele ainda não mostra as tabelas `registros_clinicos`, `tratamentos`, `revisoes_tratamento` e `equipamentos`, nem as colunas `valor_cobrado` e `status_pagamento` de `agendamentos`. Atualize a imagem quando o diagrama for refeito.
