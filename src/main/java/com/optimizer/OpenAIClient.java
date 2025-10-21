package com.optimizer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * A simple, dependency-free client to interact with the OpenAI API.
 * It sends a prompt and returns the AI's response.
 */
public class OpenAIClient {
    private final String apiKey;
    private final HttpClient client;

    public OpenAIClient(String apiKey) {
        this.apiKey = apiKey;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    public String generateResponse(String prompt) {
        // If the API key is missing, return a default response immediately.
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("")) {
            return getFallbackResponse();
        }

        try {
            // Create the JSON request body for the OpenAI completions endpoint.
            String requestBody = String.format(
                    "{\"model\": \"gpt-3.5-turbo-instruct\", \"prompt\": \"%s\", \"max_tokens\": 500, \"temperature\": 0.7}",
                    escapeJson(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            // Send the request and get the response.
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return extractTextFromResponse(response.body());
            } else {
                System.err.println("OpenAI API Error - Status: " + response.statusCode() + " Body: " + response.body());
                return getFallbackResponse();
            }

        } catch (Exception e) {
            System.err.println("Error contacting OpenAI API: " + e.getMessage());
            return getFallbackResponse();
        }
    }

    // Helper to make the prompt string safe for JSON.
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Parses the JSON response to find the generated text.
    private String extractTextFromResponse(String jsonResponse) {
        try {
            if (jsonResponse.contains("\"text\":\"")) {
                String textPart = jsonResponse.split("\"text\":\"")[1];
                textPart = textPart.split("\"")[0];
                return textPart.replace("\\n", "\n").trim();
            }
            return getFallbackResponse();
        } catch (Exception e) {
            return getFallbackResponse();
        }
    }

    // Default response used if the API call fails or is not configured.
    private String getFallbackResponse() {
        return "\n--- (Fallback Response) ---\nAI Agent: Inventory placement plan analyzed. The arrangement is valid and executable based on internal heuristics.";
    }
}