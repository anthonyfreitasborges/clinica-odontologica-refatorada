# Frontend React

O frontend usa somente a API Spring Boot e os dados persistidos no MariaDB. Inicie o banco e o backend conforme `src/back/README.md` antes do Vite.

Na pasta `src/front-react`:

```powershell
npm install
npm run dev
```

O proxy de desenvolvimento encaminha `/api` para `http://localhost:7001`. Para uma implantação separada, configure `VITE_API_URL` na compilação ou encaminhe `/api` ao backend no servidor web. Nunca coloque senhas, JWT_SECRET ou a chave Azure em variáveis `VITE_*`.

O cadastro público cria somente pacientes. A primeira conta da secretaria é criada pelas variáveis `BOOTSTRAP_SECRETARIO_*` no backend. Depois de entrar, a secretaria pode cadastrar dentistas em `/secretario/dentistas`. Os dentistas entram com o e-mail e a senha inicial definidos nesse cadastro.

Pacientes podem consultar e criar agendamentos, acompanhar tratamentos e conversar com o assistente. Dentistas gerenciam disponibilidade, consultas e prontuários autorizados. A secretaria gerencia pacientes, dentistas, serviços, pagamentos, equipamentos e indicadores. Esses fluxos usam as rotas do backend; uma falha de conexão deve ser corrigida no servidor, não substituída por dados locais.

No chat, perguntas sobre serviços usam o catálogo cadastrado e perguntas sobre funcionamento usam a configuração da clínica. Pedidos de agendamento abrem as mesmas quatro etapas da tela de agendamento: serviço, profissional, data e horário, confirmação. O paciente é identificado pelo token; não digita CPF no chat. Perguntas sobre credenciais e detalhes técnicos recebem uma resposta fixa. A orientação geral de urgência aparece na abertura e volta a ser mostrada quando a mensagem relata sintomas de alerta.

`npm run check:report` valida os cálculos puros do relatório. O inventário e a previsão mensal vêm da API de equipamentos. A previsão não agenda compras nem pagamentos, e o sistema ainda não registra consumo de materiais.
