package com.tecnomate.taskmanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiSummaryServiceTest {

    private AiSummaryService aiSummaryService;

    @BeforeEach
    void setUp() {
        aiSummaryService = new AiSummaryService();
        // We only test the guard logic here (null / short description).
        // Actual API call is tested via integration tests with WireMock.
    }

    @Test
    void generateSummary_shouldReturnNull_whenDescriptionIsNull() {
        String result = aiSummaryService.generateSummary("Some title", null);
        assertThat(result).isNull();
    }

    @Test
    void generateSummary_shouldReturnNull_whenDescriptionIsBlank() {
        String result = aiSummaryService.generateSummary("Some title", "   ");
        assertThat(result).isNull();
    }

    @Test
    void generateSummary_shouldReturnNull_whenDescriptionIsTooShort() {
        // Under 50 chars — no AI call should be made
        String result = aiSummaryService.generateSummary("Some title", "Short desc");
        assertThat(result).isNull();
    }
}
