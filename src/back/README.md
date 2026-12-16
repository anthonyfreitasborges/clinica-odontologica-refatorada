# Backend da clínica

## Configuração local

1. Copie `.env.example` para `.env` e substitua todas as senhas e a chave JWT. Não versione `.env`.
2. Na pasta `src/back`, execute `docker compose --env-file .env up -d`. Este Compose usa projeto e volume próprios e publica o banco somente em `127.0.0.1:33306`; os outros bancos Docker não são alterados.
3. O Spring importa `src/back/.env` automaticamente na execução local, inclusive pelo botão Run da IDE. O Docker continua usando o mesmo arquivo via `--env-file`. Para criar a primeira conta da secretaria em um banco vazio, inclua nele `BOOTSTRAP_SECRETARIO_NOME`, `BOOTSTRAP_SECRETARIO_EMAIL` e `BOOTSTRAP_SECRETARIO_SENHA` (mínimo de 12 caracteres).
4. Execute `./mvnw spring-boot:run` na pasta `src/back/clinicaodontologica`. No Windows, use `mvnw.cmd`.
5. Remova as variáveis de bootstrap depois da primeira inicialização. O bootstrap só cria a conta quando não existe secretário.

Se já existe um volume MariaDB, as variáveis do Docker não alteram as senhas das contas existentes. Altere as credenciais no próprio banco e confira o acesso antes de reiniciar a aplicação; não apague o volume para fazer essa troca.

O React usa a API real. Durante o desenvolvimento, o proxy do Vite encaminha `/api` para `http://localhost:7001`. Em produção, defina `CORS_ALLOWED_ORIGINS` com as origens permitidas, separadas por vírgula.

## Assistente com Microsoft Foundry

O chat do paciente envia ao backend a mensagem de texto e, se o paciente anexar, uma **foto da boca** (JPEG ou PNG de até 5 MB). O backend chama o Azure; o navegador nunca fala direto com ele. A chave nunca deve ser colocada em `VITE_*` ou no código React. O backend não grava o histórico de conversa. Há limite de cinco mensagens por minuto por paciente.

1. No [portal Microsoft Foundry](https://ai.azure.com/), crie um projeto e abra **Build > Catalog > Model Catalog**. Procure um modelo vendido diretamente pelo Azure com suporte a chat, por exemplo `gpt-4o-mini`, se estiver disponível para sua assinatura e região. Implante-o e teste uma pergunta no Playground. Não escolha um modelo de parceiro que exija Marketplace para esta assinatura estudantil.
2. Na página da implantação, copie o **nome da implantação**, o **endpoint do recurso ou projeto** e a **chave**. O endpoint deve ter formato `https://<recurso>.services.ai.azure.com`, `https://<recurso>.services.ai.azure.com/api/projects/<projeto>` ou `https://<recurso>.openai.azure.com`. Não inclua `/openai/v1` no valor.
3. Defina `AZURE_FOUNDRY_ENDPOINT`, `AZURE_FOUNDRY_DEPLOYMENT` e `AZURE_FOUNDRY_KEY` no `.env` (ou no ambiente do processo Spring), além de `CLINICA_NOME`, `CLINICA_ENDERECO`, `CLINICA_HORARIO` e `CLINICA_TELEFONE` com dados confirmados. No PowerShell, use `$env:AZURE_FOUNDRY_ENDPOINT='https://...'` e comandos equivalentes para as outras variáveis antes de `./mvnw.cmd spring-boot:run`.
4. Execute o React com `npm run dev`. Entre como paciente e envie uma mensagem. Sem as três variáveis `AZURE_FOUNDRY_*`, a aplicação sobe normalmente e o chat responde que o assistente não está configurado (HTTP 503). As respostas fixas (catálogo, horário de funcionamento, início do agendamento) continuam funcionando.

Assinaturas Azure for Students podem ter restrições de região e quota; confirme no portal a disponibilidade do modelo antes de tentar chamar a API. As [instruções de implantação da Microsoft](https://learn.microsoft.com/en-us/azure/foundry/foundry-models/how-to/deploy-foundry-models) mostram onde encontrar endpoint e chave.

**Radiografias e tomografias não são enviadas nem interpretadas pela IA**: quando o paciente marca a imagem como radiografia, o sistema só sugere uma avaliação com o dentista. Fotos da boca são enviadas ao modelo apenas para sugerir um serviço inicial, sem diagnóstico. A [documentação de visão da Microsoft](https://learn.microsoft.com/en-us/azure/ai-services/openai/quickstart?pivots=programming-language-python) informa que modelos gerais não são adequados para interpretar tomografias e não devem ser usados para orientação médica. O assistente sugere serviços a partir do relato do paciente; um dentista precisa avaliar o exame e definir o atendimento.

## Contas antigas

O login aceita somente hashes BCrypt. Contas com senha em texto puro e pacientes sem senha não conseguem entrar; CPF não serve mais como senha. Antes de usar dados reais, faça backup do banco, identifique essas contas e redefina suas senhas por um processo administrativo que confirme a identidade do titular. Grave somente hashes BCrypt; não copie a senha antiga nem use CPF como senha temporária. O banco antigo pode conter segredos em texto puro e deve ser tratado como dado sensível até a limpeza e rotação das credenciais.

## Estado do esquema

O projeto ainda usa `spring.jpa.hibernate.ddl-auto=update`. Isso permite desenvolvimento local, mas não constitui migração versionada nem valida uma atualização de um banco existente. Antes de implantação com dados reais, é preciso criar migrações para o esquema completo, revisar os dados existentes e então trocar para `validate`.

## Erros da API

Todas as respostas de erro seguem o formato `{"mensagem": "texto para o usuário"}`, com o código HTTP adequado (400 dados inválidos, 403 sem permissão, 404 não encontrado, 409 conflito, 429 muitas tentativas, 503 serviço indisponível). Isso é feito em `TratamentoDeErros.java`; o frontend mostra o campo `mensagem`.

## Login

Depois de 5 senhas erradas para o mesmo e-mail, o login fica bloqueado por 15 minutos. O mesmo e-mail não pode ser usado em dois perfis (paciente, dentista e secretário). Um paciente inativado perde o acesso imediatamente, mesmo com o token ainda válido.
