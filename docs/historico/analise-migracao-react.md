# Análise da migração do frontend para React


> Documento histórico, escrito antes da refatoração de novembro de 2026. Vários pontos citados aqui (modo demonstração, `permitAll`, cadastro público de dentistas e secretários) já foram corrigidos. As contas de demonstração foram removidas deste arquivo.

## 1. Problemas e oportunidades identificados

1. **Responsabilidades distribuídas:** há scripts compartilhados, scripts por tela e código JavaScript inline no HTML. Isso dificulta localizar uma funcionalidade e aplicar mudanças de modo consistente.
2. **Chamadas à API duplicadas:** páginas diferentes repetem `fetch`, headers e URLs. A base da API também aparece hard-coded em alguns scripts.
3. **Possível inconsistência de endpoints:** o cliente compartilhado implementa `atualizarAgendamento` com `PATCH /api/agendamentos/{id}`, mas o [AgendamentoController.java][agendamento-controller] não declara esse endpoint. É preciso confirmar se a edição de agendamento está implementada e utilizada.
4. **Configuração de URL divergente:** [front/shared/js/config.js][config-js] indica `localhost:7001`, igual à porta do Spring em `application.properties`, mas `pacientes-api.js` usa `8080` como fallback. O valor central atual reduz o impacto em páginas que carregam `config.js`, mas essa duplicação é frágil.
5. **Verificação de acesso no navegador não é autorização:** `auth.js` protege o fluxo de navegação do frontend, enquanto a autorização real precisa continuar no backend. Em [SecurityConfig.java][security-config], há regras por perfil, mas também uma regra final `anyRequest().permitAll()`. Vale revisar se cada endpoint deve realmente permitir acesso sem autenticação.
6. **CORS precisa ser ajustado para a nova origem:** [CorsConfig.java][cors-config] permite origens de portas `5500` e `5501`. Um servidor de desenvolvimento React costuma usar outra porta, por exemplo `5173`; a origem exata deve ser incluída ou a estratégia de hospedagem deve evitar essa separação.
7. **Estado distribuído entre armazenamento, DOM e backend:** parte do fluxo depende de valores temporários no `localStorage`, enquanto outras telas buscam novamente os dados. A migração deve definir quais dados são estado de tela, quais precisam sobreviver à navegação e quais vêm da API.

O backend já oferece serviços REST em áreas como pacientes, serviços, dentistas, disponibilidades, agendamentos e indicadores. Exemplos: [PacienteController.java][paciente-controller], [ServicoController.java][servico-controller] e [DisponibilidadeController.java][disponibilidade-controller]. Isso permite tratar React como uma camada de interface, mantendo o Spring como backend.

## 2. Benefícios da migração para React

Para este sistema, os benefícios mais concretos seriam:

- **Reutilização visível entre perfis:** cabeçalho, navegação, mensagens de erro, formulários, modais e cartões poderiam virar componentes usados em várias telas.
- **Atualizações de interface mais previsíveis:** telas de agenda, disponibilidade e gerenciamento de serviços poderiam refletir estado de carregamento, sucesso e erro sem reconstruir manualmente trechos do DOM.
- **Melhor organização de fluxos:** o agendamento do paciente pode ser tratado como um conjunto de páginas dentro de uma aplicação, com estado explícito e rotas nomeadas.
- **Manutenção mais consistente:** quando um componente compartilhado mudar, todas as telas que o utilizam podem receber o mesmo ajuste.
- **Gerenciamento de estado local integrado:** campos de formulário, seleção de horários, abertura de modais e resultados de pesquisa são casos adequados para o estado do React.

[agendamento-controller]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/agendamento/AgendamentoController.java>
[config-js]: <../../src/front/shared/js/config.js>
[security-config]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/auth/SecurityConfig.java>
[cors-config]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/CorsConfig.java>
[paciente-controller]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/paciente/PacienteController.java>
[servico-controller]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/servico/ServicoController.java>
[disponibilidade-controller]: <../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/disponibilidade/DisponibilidadeController.java>

possivel ajsutes:

Arquitetura atual
O projeto usa um monólito Spring Boot organizado por áreas do negócio: auth, paciente, dentista, secretario, servico, disponibilidade, agendamento, clinica e indicador. Em cada área há controllers REST, regras em services e persistência com Spring Data JPA. O backend usa Java 21, Spring Boot 3.4, MariaDB, Spring Security e JWT; o React consome a API por HTTP. Arquivos centrais: [pom.xml](../../src/back/clinicaodontologica/pom.xml), [SecurityConfig.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/auth/SecurityConfig.java) e [api.js](../../src/front-react/src/api.js).

Distinção essencial: o React inicia em modo demonstração, salvo quando VITE_DEMO_MODE=false. Nesse modo, várias funções usam localStorage; uma tela funcionando visualmente ainda não comprova que seu fluxo funciona com MariaDB.
Já implementado no backend
Área	Estado encontrado
Autenticação	Login por e-mail e senha, identificação automática do perfil, cadastro de conta de paciente e emissão de JWT. [AuthService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/auth/AuthService.java)
Pacientes	Cadastro, busca, atualização, inativação e exclusão condicionada à ausência de consultas e dados clínicos. [PacienteController.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/paciente/PacienteController.java)
Serviços e profissionais	Cadastro de serviços, vínculo com dentistas e consulta dos profissionais. [ServicoService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/servico/ServicoService.java)
Agenda e consultas	Disponibilidades por dentista; solicitação, aprovação, recusa, cancelamento e conclusão de consultas. [DisponibilidadeService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/disponibilidade/DisponibilidadeService.java), [AgendamentoService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/agendamento/AgendamentoService.java)
Ficha clínica	Prontuário compartilhado entre profissionais autorizados, registros vinculados a consultas realizadas, tratamentos e revisões. [ClinicalService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/clinica/ClinicalService.java)
Indicadores	Endpoints para serviços solicitados, receita potencial e percentual de pacientes com alertas clínicos. [IndicadorService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/indicador/IndicadorService.java)


Precisa de ajustes
1. Segurança — prioridade máxima. POST /dentistas e POST /secretarios estão públicos. Esses controllers recebem e devolvem entidades que contêm o campo senha, inclusive seu hash. Além disso, anyRequest().permitAll() deixa uma rota nova pública caso sua proteção seja esquecida. É necessário restringir o cadastro da equipe, usar DTOs sem senha na resposta e fechar a política padrão. [SecurityConfig.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/auth/SecurityConfig.java), [DentistaController.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/dentista/DentistaController.java), [SecretarioController.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/secretario/SecretarioController.java).
2. Credenciais e legado. A chave JWT está fixa em application.properties; o Docker aceita senha vazia de root. O login também aceita senhas antigas em texto puro e, para paciente sem senha, o CPF como senha. Isso precisa de configuração por ambiente e migração segura das contas antigas antes de usar dados reais. [application.properties](../../src/back/clinicaodontologica/src/main/resources/application.properties), [docker-compose.yml](../../src/back/docker-compose.yml), [AuthService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/auth/AuthService.java).
3. Integridade da agenda. A reserva verifica se o horário está ocupado antes de salvar, mas não há uma proteção transacional ou restrição de banco visível para duas solicitações simultâneas. Também faltam validações completas de horários e bloqueio, no serviço, de alteração ou exclusão de uma disponibilidade vinculada a consultas. [AgendamentoService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/agendamento/AgendamentoService.java), [DisponibilidadeService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/disponibilidade/DisponibilidadeService.java).
4. Histórico consistente. A atualização de um serviço apaga e recria seus vínculos com dentistas; consultas existentes referenciam esses vínculos. Esse fluxo precisa preservar os vínculos usados por consultas. A resposta da consulta também não guarda valor cobrado nem situação de pagamento; os indicadores usam o preço atual do serviço, que pode mudar depois do atendimento. [ServicoService.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/servico/ServicoService.java), [AgendamentoResponse.java](../../src/back/clinicaodontologica/src/main/java/com/stravarengoefreitas/clinicaodontologica/domain/agendamento/dto/AgendamentoResponse.java).
5. Persistência e validação. O esquema depende de spring.jpa.hibernate.ddl-auto=update; não encontrei migrações versionadas. Vale padronizar validação dos dados recebidos, erros da API, formato de CPF e regras de mudança de status antes de conectar todos os fluxos ao banco.
Ainda precisa implementar no backend
- Equipamentos e materiais: cadastro, edição, exclusão, recorrência e dados para os indicadores. Hoje o inventário é salvo no navegador, inclusive fora do modo demonstração. [equipmentStore.js](../../src/front-react/src/secretary/equipmentStore.js).
- Pagamentos: persistir situação, valor e alterações; a tela de consultas mostra pagamento, mas a API de agendamentos não o fornece. [ConsultationsPage.jsx](../../src/front-react/src/ConsultationsPage.jsx).
- Uso e consumo de materiais: o relatório informa explicitamente “sem registro”; isso requer eventos próprios se a clínica quiser números reais. [SecretaryReport.jsx](../../src/front-react/src/secretary/SecretaryReport.jsx).
- Chat com IA: existe somente uma prévia visual; a mensagem e a imagem não são enviadas. [AssistantDialog.jsx](../../src/front-react/src/AssistantDialog.jsx). Como o pedido anterior foi apenas o pop-up, eu trataria a integração como etapa futura, se ela continuar no escopo.
- Testes de integração reais: autenticação por perfil, agendamento concorrente, ficha compartilhada, tratamentos e indicadores contra um banco de teste.
Recomendação e sequência
Manteria o monólito modular atual. O tamanho do sistema ainda não justifica separar serviços. Começaria por: (1) fechar segurança e credenciais; (2) estabilizar banco com migrações; (3) corrigir integridade de consultas, horários e preços históricos; (4) conectar e testar os fluxos clínicos existentes; (5) implementar equipamentos e pagamentos; (6) validar o React inteiro com VITE_DEMO_MODE=false.

Executei os testes atuais do backend: 12 passaram, sem falhas. Isso confirma os testes unitários existentes, mas não valida a integração com MariaDB, que continua pendente conforme sua decisão de deixar o banco para depois.

