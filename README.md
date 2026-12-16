# Sistema de Gestão — Stavarengo & Freitas Odontologia

O projeto tem como objetivo desenvolver uma aplicação web para a clínica Stavarengo & Freitas Odontologia capaz de centralizar, integrar e automatizar os principais processos operacionais atualmente realizados de forma manual ou com ferramentas isoladas, como planilhas, agendas e aplicativos de listas. A proposta busca reunir, em um único sistema, o controle de pacientes, agendamentos, atendimentos, serviços prestados e horários de funcionamento da clínica, promovendo maior organização, confiabilidade das informações, redução de retrabalho e mais eficiência na gestão das atividades diárias.

O sistema tem três perfis de acesso:

- **Paciente:** cria a própria conta, agenda e cancela consultas, acompanha tratamentos e conversa com o assistente virtual da clínica.
- **Dentista:** gerencia seus horários de atendimento, aprova, recusa e conclui consultas e mantém o prontuário dos pacientes que atendeu.
- **Secretário(a):** gerencia pacientes, dentistas, serviços, preços, pagamentos, equipamentos e acompanha os indicadores da clínica.

Pagamento on-line e chat entre paciente e dentista não fazem parte desta versão e ficam como possibilidades de evolução.

## Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Frontend | React 19, React Router, Vite |
| Backend | Java 21, Spring Boot 3.5, Spring Security com JWT, Spring Data JPA |
| Banco de dados | MariaDB 11 (Docker) |
| Assistente virtual | Spring AI + Azure AI Foundry |
| Integração contínua | GitHub Actions (build e testes do frontend e do backend) |

## Como executar

1. **Banco e backend:** siga o passo a passo em [`src/back/README.md`](src/back/README.md) (arquivo `.env`, Docker Compose e `mvnw spring-boot:run`).
2. **Frontend:** siga [`src/front-react/README.md`](src/front-react/README.md) (`npm install` e `npm run dev`).
3. Acesse `http://localhost:5173`. A primeira conta da secretaria é criada pelas variáveis `BOOTSTRAP_SECRETARIO_*`; pacientes criam a própria conta na tela de cadastro.

## Estrutura do repositório

| Pasta | Conteúdo |
| --- | --- |
| `src/back` | API Spring Boot e Docker Compose do banco |
| `src/front-react` | Aplicação React |
| `docs` | Documentação do projeto: processos (BPMN), projeto da solução, indicadores, interface e apresentações |

## Integrantes

* Ana Carolina Couto Machado
* Anthony Freitas Borges
* Lucas Arcanjo Ferreira Silva
* Marcos Paulo Da Silva Laine
* Otávio Augusto Dutra Costa
* Pedro Henrique Medina dos Passos

## Professoras

* Eveline Alonso Veloso
* Juliana Amaral Baroni de Carvalho

## Histórico de versões

* 1.1.0 (em desenvolvimento)
    * Frontend migrado para React; front antigo em HTML/JS removido.
    * Segurança: rotas fechadas por padrão, senhas somente com BCrypt, segredos fora do código.
    * Prontuário, tratamentos, pagamentos, equipamentos e assistente virtual.
    * Tratamento padronizado de erros da API e correções de regras de agendamento.
* 1.0.0
    * Entrega final da disciplina, com os processos de agendamento, pacientes, horários e serviços.
