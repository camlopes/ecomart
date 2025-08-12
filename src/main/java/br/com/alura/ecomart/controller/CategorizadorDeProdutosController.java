package br.com.alura.ecomart.controller;

import br.com.alura.ecomart.token.ContadorDeTokens;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("categorizador")
public class CategorizadorDeProdutosController {

    @Autowired
    private ContadorDeTokens contadorDeTokens;

    private final ChatClient chatClient;

    public CategorizadorDeProdutosController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultOptions(VertexAiGeminiChatOptions
                        .builder()
                        .model("gemini-2.5-pro")
                        .build())
                .build();
    }

    @GetMapping
    public String categorizar(String produto) {
        var system = """
                Você é um categorizador de produtos e deve responder apenas o nome da categoria do produto informado

                Escolha uma categoria dentre a lista abaixo:

                1. Higiene pessoal
                2. Eletronicos
                3. Esportes
                4. Outros

                ###### exemplo de uso:

                Pergunta: Bola de futebol
                Resposta: Esportes
                """;

        var tokens = contadorDeTokens.contarTokens(system, produto);
        System.out.println("Total de Tokens: " + tokens);

        return this.chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .system(system)
                .user(produto)
                .options(VertexAiGeminiChatOptions
                        .builder()
                        .temperature(0.8d)
                        .build())
                .call()
                .content();
    }
}
