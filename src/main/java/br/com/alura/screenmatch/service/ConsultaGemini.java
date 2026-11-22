package br.com.alura.screenmatch.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ConsultaGemini {

    // Reutiliza o cliente HTTP e o mapeador JSON em todas as chamadas
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String obterTraducao(String texto) {
        // Lê a chave da API configurada nas variáveis de ambiente do IntelliJ/sistema
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Aviso: variável GEMINI_API_KEY não configurada. Mantendo texto original.");
            return texto;
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + apiKey;

        try {
            // Formata o texto como string JSON válida (escapa aspas e quebras de linha)
            String promptFormatado = MAPPER.writeValueAsString(
                    "Traduza para o português do Brasil apenas o texto a seguir, sem comentários extras: " + texto
            );

            // Monta o corpo da requisição no padrão esperado pela API do Gemini
            String jsonBody = """
                    {
                      "contents": [{
                        "parts": [{"text": %s}]
                      }]
                    }
                    """.formatted(promptFormatado);

            // Cria e envia a requisição POST
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            // Navega na árvore do JSON retornado para extrair apenas o texto da resposta
            JsonNode root = MAPPER.readTree(response.body());

            if (root.has("error")) {
                System.out.println("Erro da API Gemini: " + root.path("error").path("message").asText());
                return texto;
            }

            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText()
                    .trim();

        } catch (Exception e) {
            // Em caso de falha na rede ou na API, devolve a sinopse original sem quebrar o programa
            System.out.println("Erro ao traduzir sinopse: " + e.getMessage());
            return texto;
        }
    }
}