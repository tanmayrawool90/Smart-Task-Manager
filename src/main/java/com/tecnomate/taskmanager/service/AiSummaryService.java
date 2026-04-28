package com.tecnomate.taskmanager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Service that calls Google Gemini API (free tier) to generate
 * a concise one-liner summary of a task description.
 */
@Service
public class AiSummaryService {

    private static final Logger log = LoggerFactory.getLogger(AiSummaryService.class);

    private static final int DESCRIPTION_LENGTH_THRESHOLD = 50;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    public AiSummaryService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Generate a short, actionable one-liner from the given description.
     * Returns null if description is blank, too short, or API call fails.
     * AI failure never blocks task creation.
     */
    public String generateSummary(String title, String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        if (description.length() <= DESCRIPTION_LENGTH_THRESHOLD) {
            log.debug("Description under 50 chars (length={}), skipping AI call", description.length());
            return null;
        }

        try {
            return callGeminiApi(title, description);
        } catch (Exception e) {
            log.error("Failed to generate AI summary for task '{}': {}", title, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private String callGeminiApi(String title, String description) {
        // Gemini uses API key as a query param, not a header
        String urlWithKey = apiUrl + "?key=" + apiKey.trim();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Gemini request body structure
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", buildPrompt(title, description))
                ))
            ),
            "generationConfig", Map.of(
                "maxOutputTokens", 100,
                "temperature", 0.3   // lower = more focused, less creative
            )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
            urlWithKey,
            HttpMethod.POST,
            request,
            Map.class
        );

        // Parse Gemini response: candidates[0].content.parts[0].text
        List<Map<String, Object>> candidates =
            (List<Map<String, Object>>) response.getBody().get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            log.warn("Gemini API returned no candidates for task '{}'", title);
            return null;
        }

        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

        if (parts == null || parts.isEmpty()) {
            return null;
        }

        String rawSummary = (String) parts.get(0).get("text");
        return rawSummary != null ? rawSummary.trim() : null;
    }

    private String buildPrompt(String title, String description) {
        return String.format(
            "You are a productivity assistant. Given a task title and description, " +
            "write a single concise actionable one-liner summary (max 20 words) capturing the core action. " +
            "Return only the summary sentence, nothing else.\n\n" +
            "Task Title: %s\n" +
            "Task Description: %s\n\n" +
            "One-liner summary:",
            title, description
        );
    }
}