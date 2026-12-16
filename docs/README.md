# Sistema de Gestão para a Clínica Stavarengo & Freitas Odontologia


**Ana Carolina Couto Machado, accmachado5@gmail.com**

**Anthony Freitas Borges, anthonyfreitasborges123@gmail.com**

**Lucas Arcanjo Ferreira Silva, lucasf.arcanjo@gmail.com**

**Marcos Paulo Da Silva Laine, marcospslaine@gmail.com**

**Otávio Augusto Dutra Costa, dutracostaotavio@gmail.com**

**Pedro Henrique Medina dos Passos, pedrohenriquemedina360@gmail.com**

---

Professores:

** Eveline Alonso Veloso **

** Juliana Amaral Baroni de Carvalho **

---

_Curso de Engenharia de Software_

_Instituto de Informática e Ciências Exatas – Pontifícia Universidade Católica de Minas Gerais (PUC MINAS), Belo Horizonte – MG – Brasil_

---

_**Resumo:**. Este trabalho apresenta o desenvolvimento de um sistema para automação e centralização dos processos administrativos da clínica odontológica Stavarengo & Freitas Odontologia, que atualmente utiliza diferentes ferramentas para gerenciar consultas, pacientes e profissionais. O sistema integra agendamento de consultas, cadastro de pacientes, seleção de dentistas e controle de serviços em uma única plataforma, reduzindo falhas e otimizando o atendimento. Como resultado, foi desenvolvido um sistema funcional que centraliza as informações da clínica e melhora a gestão administrativa e a qualidade do atendimento prestado._

---


## 1. Introdução

Este trabalho apresenta o desenvolvimento de um sistema para automação de processos
em uma clínica odontológica.

### 1.1 Contextualização

Nos últimos anos, o setor odontológico tem apresentado um crescimento significativo,
tanto no número de clínicas quanto na quantidade de pacientes atendidos. Esse aumento
na demanda traz novas responsabilidades e desafios para a gestão das clínicas, especialmente no que diz respeito à organização administrativa e ao controle eficiente das informações. Segundo dados do Conselho Federal de Odontologia, o Brasil possui mais de 441
mil cirurgiões-dentistas registrados, evidenciando a expansão do setor no país [Conselho
Federal de Odontologia 2024].

### 1.2 Problema

Atualmente, a clínica Stavarengo & Freitas Odontologia utiliza diferentes sistemas
para organizar consultas, pacientes e controle de equipamentos. A ausência de um sistema
único gera desorganização e dificuldade na gestão das informações.
Segundo informações da Clinicorp [Clinicorp 2023], a falta de organização é um dos
principais desafios enfrentados por clínicas odontológicas. Diante disso, torna-se necessária a criação de um sistema integrado que centralize essas informações.

### 1.3 Objetivo geral

Desenvolver um sistema para automatizar e centralizar os processos administrativos
de uma clínica odontológica.

#### 1.3.1 Objetivos específicos

• Desenvolver um módulo de agendamento de consultas;

• Criar cadastro de pacientes;

• Implementar controle de serviços realizados;

• Centralizar todas as informações em um único sistema.

### 1.4 Justificativas

O desenvolvimento do sistema é necessário para melhorar a organização da clínica,
reduzir falhas e otimizar o atendimento aos pacientes.

## 2. Participantes do processo

• Paciente: faixa etária estimada entre 18 e 80 anos, podendo consultar informações e agendar consultas;
• Dentista: responsável por gerenciar consultas, registrar atendimentos e serviços realizados;
• Secretário(a): responsável por organizar cadastros de pacientes, dentistas e serviços, preços, pagamentos, equipamentos e indicadores da clínica.

## 3. Modelagem do processo de negócio

### 3.1. Análise da situação atual

Hoje a clínica Stavarengo & Freitas Odontologia organiza seu trabalho com ferramentas separadas: planilhas, agendas e aplicativos de listas. Consultas, cadastro de pacientes, horários dos dentistas, serviços e controle de equipamentos ficam em lugares diferentes, e a mesma informação muitas vezes é anotada mais de uma vez. Isso gera retrabalho, dificulta saber quais horários estão livres e aumenta o risco de dados desatualizados ou perdidos.

### 3.2. Descrição geral da proposta de solução

A proposta é um sistema web único, com acesso por perfil (paciente, dentista e secretário), que reúne os processos da clínica: o paciente agenda consultas escolhendo serviço, dentista e horário; o dentista publica seus horários, confirma ou recusa solicitações e registra o atendimento no prontuário; a secretaria mantém os cadastros, os serviços e preços, os pagamentos, os equipamentos e acompanha os indicadores. Isso atende diretamente aos objetivos específicos do projeto (agendamento, cadastro de pacientes, controle de serviços e centralização das informações).

Limites desta versão: não há pagamento on-line nem chat entre paciente e dentista, e o sistema ainda não registra o consumo de materiais. Esses pontos ficam como oportunidades de melhoria, junto com notificações automáticas de consultas para os pacientes.

### 3.3. Modelagem dos processos

[PROCESSO 1 - Agendamento de Consultas](process1/P1-AgendamendoDeConsultas.md "Detalhamento do Processo 1 – Agendamento de Consultas.")

[PROCESSO 2 - Gerenciamento de pacientes](process2/P2-GerenciamentoDePacientes.md "Detalhamento do Processo 2 – Gerenciamento de pacientes.")

[PROCESSO 3 - Gerenciamento de Horários](process3/P3-GerenciamentoDeHorario.md "Detalhamento do Processo 3.")

[PROCESSO 4 - Gerenciamento De Serviços](process4/GerenciamentoDeServiços.md "Detalhamento do Processo 4.")

## 4. Projeto da solução

_O documento a seguir apresenta o detalhamento do projeto da solução. São apresentadas duas seções que descrevem, respectivamente: modelo relacional e tecnologias._

[Projeto da solução](solution-design.md "Detalhamento do projeto da solução: modelo relacional e tecnologias.")


## 5. Indicadores de desempenho

_O documento a seguir apresenta os indicadores de desempenho dos processos._

[Indicadores de desempenho dos processos](performance-indicators.md)


## 6. Interface do sistema

_A sessão a seguir apresenta a descrição do produto de software desenvolvido._ 

[Documentação da interface do sistema](interface.md)

## 7. Conclusão

_O desenvolvimento deste trabalho resultou em um sistema capaz de automatizar e centralizar os processos administrativos da clínica odontológica Stavarengo & Freitas Odontologia, integrando agendamento de consultas, cadastro de pacientes e controle de serviços em uma única plataforma. A equipe pôde aplicar na prática conceitos de modelagem de processos e desenvolvimento de software, enfrentando desafios reais de levantamento de requisitos e integração entre front-end e back-end._

# REFERÊNCIAS

_Como um projeto de software não requer revisão bibliográfica, a inclusão das referências não é obrigatória. No entanto, caso você deseje incluir referências relacionadas às tecnologias, padrões, ou metodologias que serão usadas no seu trabalho, relacione-as de acordo com a ABNT._

_Verifique no link abaixo como devem ser as referências no padrão ABNT:_

http://portal.pucminas.br/imagedb/documento/DOC_DSC_NOME_ARQUI20160217102425.pdf

**[1.1]** - _ELMASRI, Ramez; NAVATHE, Sham. **Sistemas de banco de dados**. 7. ed. São Paulo: Pearson, c2019. E-book. ISBN 9788543025001._

**[1.2]** - _COPPIN, Ben. **Inteligência artificial**. Rio de Janeiro, RJ: LTC, c2010. E-book. ISBN 978-85-216-2936-8._

**[1.3]** - _CORMEN, Thomas H. et al. **Algoritmos: teoria e prática**. Rio de Janeiro, RJ: Elsevier, Campus, c2012. xvi, 926 p. ISBN 9788535236996._

**[1.4]** - _SUTHERLAND, Jeffrey Victor. **Scrum: a arte de fazer o dobro do trabalho na metade do tempo**. 2. ed. rev. São Paulo, SP: Leya, 2016. 236, [4] p. ISBN 9788544104514._

**[1.5]** - _RUSSELL, Stuart J.; NORVIG, Peter. **Inteligência artificial**. Rio de Janeiro: Elsevier, c2013. xxi, 988 p. ISBN 9788535237016._



# APÊNDICES




## Apêndice A - Código fonte

[Código do front-end](../src/front-react) -- aplicação React

[Código do back-end](../src/back) -- API Spring Boot e Docker Compose do banco


## Apêndice B - Apresentação final


[Slides da apresentação final](presentations/)


[Vídeo da apresentação final](video/)






