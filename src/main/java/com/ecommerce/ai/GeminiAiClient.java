package com.ecommerce.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class GeminiAiClient {
    @Value("${app.gemini.api-key}") private String apiKey;
    @Value("${app.gemini.model}") private String model;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String convertQueryToFilters(String userQuery) {
        String prompt = buildPrompt(userQuery);
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", new Object[]{Map.of("parts", new Object[]{Map.of("text", prompt)})});
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                JsonNode root = objectMapper.readTree(response.getBody());
                String aiText = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
                return extractJson(aiText);
            } else {
                log.error("Gemini API error: {}", response.getBody());
                return "{}";
            }
        } catch (Exception e) {
            log.error("Failed to call Gemini API", e);
            return "{}";
        }
    }
    private String buildPrompt(String query) {
        return "You are an e-commerce search assistant. Convert the user's natural language query into a JSON object with possible fields: category (string), minPrice (number), maxPrice (number), keyword (string). Output only valid JSON. Example: \"gaming laptop under 60000\" -> {\"category\":\"laptop\",\"keyword\":\"gaming\",\"maxPrice\":60000}\nUser query: \"" + query + "\"\nJSON:";
    }
    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start != -1 && end != -1) return text.substring(start, end + 1);
        return "{}";
    }
}
