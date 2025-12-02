package com.mdcorporation.Mark1.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;

@Service
public class AiModelCall {

    @Value("${google.ai.api-key}")
    private String apiKey;
    
    @Value("${google.ai.model}")
    private String modelName;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/";

    public AiModelCall(@Value("${google.ai.api-key}") String apiKey) {
        // Constructor with API key injection
    }

    public String getResponse(String prompt) {
        try {
            // Create the request payload
            String requestBody = "{\n" +
                    "  \"contents\": [{\n" +
                    "    \"parts\":[{\n" +
                    "      \"text\": \"" + prompt.replace("\"", "\\\"") + "\"\n" +
                    "    }]\n" +
                    "  }]\n" +
                    "}";

            // Build the HTTP request
            String url = GEMINI_ENDPOINT + modelName + ":generateContent?key=" + apiKey;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            // Send the request
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            // Check if request was successful
            if (response.statusCode() != 200) {
                System.err.println("Gemini API request failed with status: " + response.statusCode());
                System.err.println("Response body: " + response.body());
                return "Error: Gemini API request failed with status: " + response.statusCode();
            }

            // Parse the response
            JsonNode rootNode = objectMapper.readTree(response.body());
            
            // Extract the text response
            String responseText = extractResponseText(rootNode);
            if (responseText == null || responseText.isEmpty()) {
                System.err.println("Failed to extract response text from Gemini API");
                return "Error: Failed to extract response text from Gemini API";
            }
            
            return responseText;
            
        } catch (Exception e) {
            // Handle exceptions (network, quota, etc.)
            return "Error: " + e.getMessage();
        }
    }
    
    /**
     * Extract the response text from Gemini API response
     */
    private String extractResponseText(JsonNode rootNode) {
        try {
            if (rootNode.has("candidates") && rootNode.get("candidates").isArray()) {
                JsonNode firstCandidate = rootNode.get("candidates").get(0);
                if (firstCandidate.has("content") && firstCandidate.get("content").has("parts") && 
                    firstCandidate.get("content").get("parts").isArray()) {
                    JsonNode firstPart = firstCandidate.get("content").get("parts").get(0);
                    if (firstPart.has("text")) {
                        return firstPart.get("text").asText();
                    }
                }
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error extracting response text: " + e.getMessage());
            return null;
        }
    }
}