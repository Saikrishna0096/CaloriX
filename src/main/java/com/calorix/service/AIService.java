
package com.calorix.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.HttpRetryOptions;

import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final Client client;

    public AIService() {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY environment variable is missing"
            );
        }

        HttpRetryOptions retryOptions =
                HttpRetryOptions.builder()
                        .attempts(3)
                        .httpStatusCodes(
                                408, 429, 500, 502, 503, 504, 529
                        )
                        .build();

        HttpOptions httpOptions =
                HttpOptions.builder()
                        .timeout(180000)
                        .retryOptions(retryOptions)
                        .build();

        this.client = Client.builder()
                .apiKey(apiKey)
                .httpOptions(httpOptions)
                .build();
    }

    public String generateMealPlan(String prompt) {

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3.5-flash-lite",
                        prompt,
                        null
                );

        String result = response.text();

        if (result == null || result.isBlank()) {
            throw new RuntimeException(
                    "Gemini returned an empty meal plan. Please try again."
            );
        }

        return result;
    }
}
