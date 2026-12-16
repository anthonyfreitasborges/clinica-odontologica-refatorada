package com.stravarengoefreitas.clinicaodontologica.assistente;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Cliente do Azure AI Foundry. Usa somente as propriedades azure.foundry.*.
 * O cliente é criado na primeira chamada: assim a aplicação sobe mesmo sem as variáveis do Azure,
 * e o AssistenteService responde 503 enquanto o assistente não estiver configurado.
 */
@Component
public class AssistenteIaClient {

    private final String endpoint;
    private final String key;
    private final String deployment;
    private ChatClient chatClient;

    public AssistenteIaClient(
            @Value("${azure.foundry.endpoint:}") String endpoint,
            @Value("${azure.foundry.key:}") String key,
            @Value("${azure.foundry.deployment:}") String deployment) {
        this.endpoint = endpoint;
        this.key = key;
        this.deployment = deployment;
    }

    public boolean configurado() {
        return !endpoint.isBlank() && !key.isBlank() && !deployment.isBlank();
    }

    public String responder(List<Message> mensagens) {
        return cliente().prompt()
                .messages(mensagens)
                .call()
                .content();
    }

    private synchronized ChatClient cliente() {
        if (!configurado()) {
            throw new IllegalStateException("Assistente não configurado");
        }
        if (chatClient == null) {
            OpenAiApi api = OpenAiApi.builder()
                    .baseUrl(baseUrl(endpoint))
                    .apiKey(key.trim())
                    .completionsPath("/openai/v1/chat/completions")
                    .build();

            OpenAiChatOptions opcoes = OpenAiChatOptions.builder()
                    .model(deployment.trim())
                    .maxCompletionTokens(1000)
                    .build();

            OpenAiChatModel modelo = OpenAiChatModel.builder()
                    .openAiApi(api)
                    .defaultOptions(opcoes)
                    .build();

            chatClient = ChatClient.create(modelo);
        }
        return chatClient;
    }

    /** Remove barras finais e um "/openai/v1" colado por engano no fim do endpoint. */
    static String baseUrl(String endpoint) {
        String base = endpoint.trim().replaceAll("/+$", "");
        if (base.endsWith("/openai/v1")) {
            base = base.substring(0, base.length() - "/openai/v1".length());
        }
        return base;
    }
}
