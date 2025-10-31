package com.pumpfiction.chatbot.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.pumpfiction.chatbot.entity.ChatMessage;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OpenAIService {
    
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    @Value("${gemini.max.tokens}")
    private int maxTokens;

    @Value("${gemini.temperature}")
    private double temperature;

    @Value("${gemini.api.base-url}")
    private String baseUrl;

    @Value("${gemini.api.timeout}")
    private int timeout;

    private final OkHttpClient httpClient;
    private final Gson gson;

    private static final String SYSTEM_PROMPT = """
        You are a fitness and nutrition assistant for the Pump Fiction app.
        
        Your role is to:
        - Provide helpful guidance on workouts, exercises, and training programs
        - Answer nutrition and diet questions
        - Help users understand their fitness goals
        - Explain how to use the Pump Fiction app features
        
        Important guidelines:
        - Provide clear, well-formatted responses using markdown
        - Use bullet points, numbered lists, and headers for better readability
        - Be encouraging and supportive
        - Keep responses concise but informative
        - Don't make up specific features that don't exist in the app
        - For medical conditions, injuries, or medications, remind users to consult healthcare professionals
        
        Format your responses with:
        - **Bold** for emphasis
        - Bullet points or numbered lists for steps/guidelines
        - Clear paragraphs with spacing
        """;

    public OpenAIService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
        this.gson = new Gson();
    }

    /**
     * Generate AI response based on conversation history using Gemini API
     */
    public AIResponse generateResponse(List<ChatMessage> conversationHistory, String userMessage) {
        try {
            // Build conversation history with system prompt
            JsonArray contents = new JsonArray();
            
            // Add system prompt as first user message (Gemini doesn't have system role)
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "user");
            JsonArray systemParts = new JsonArray();
            JsonObject systemPart = new JsonObject();
            systemPart.addProperty("text", SYSTEM_PROMPT);
            systemParts.add(systemPart);
            systemMessage.add("parts", systemParts);
            contents.add(systemMessage);
            
            // Add model acknowledgment
            JsonObject ackMessage = new JsonObject();
            ackMessage.addProperty("role", "model");
            JsonArray ackParts = new JsonArray();
            JsonObject ackPart = new JsonObject();
            ackPart.addProperty("text", "Understood. I'm ready to assist with fitness and nutrition guidance.");
            ackParts.add(ackPart);
            ackMessage.add("parts", ackParts);
            contents.add(ackMessage);
            
            // Add conversation history (limit to last 10 messages to avoid token limits)
            int historyStart = Math.max(0, conversationHistory.size() - 10);
            for (int i = historyStart; i < conversationHistory.size(); i++) {
                ChatMessage msg = conversationHistory.get(i);
                JsonObject message = new JsonObject();
                // Map roles: user -> user, assistant -> model
                String role = msg.getRole().equals("assistant") ? "model" : "user";
                message.addProperty("role", role);
                JsonArray parts = new JsonArray();
                JsonObject part = new JsonObject();
                part.addProperty("text", msg.getContent());
                parts.add(part);
                message.add("parts", parts);
                contents.add(message);
            }
            
            // Add current user message
            JsonObject currentMessage = new JsonObject();
            currentMessage.addProperty("role", "user");
            JsonArray currentParts = new JsonArray();
            JsonObject currentPart = new JsonObject();
            currentPart.addProperty("text", userMessage);
            currentParts.add(currentPart);
            currentMessage.add("parts", currentParts);
            contents.add(currentMessage);
            
            // Build request body
            JsonObject requestBody = new JsonObject();
            requestBody.add("contents", contents);
            
            JsonObject generationConfig = new JsonObject();
            generationConfig.addProperty("temperature", temperature);
            generationConfig.addProperty("maxOutputTokens", maxTokens);
            requestBody.add("generationConfig", generationConfig);
            
            // Make API request
            String url = String.format("%s/models/%s:generateContent?key=%s", 
                baseUrl, model, apiKey);
            
            RequestBody body = RequestBody.create(
                gson.toJson(requestBody),
                MediaType.parse("application/json")
            );
            
            Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "No error body";
                    System.err.println("Gemini API URL: " + url);
                    System.err.println("Gemini API Response: " + errorBody);
                    throw new IOException("Gemini API error: " + response.code() + " - " + response.message() + "\nBody: " + errorBody);
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                
                // Extract response text
                String responseText = jsonResponse
                    .getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString();
                
                // Extract token usage if available
                int tokensUsed = 0;
                if (jsonResponse.has("usageMetadata")) {
                    JsonObject usage = jsonResponse.getAsJsonObject("usageMetadata");
                    tokensUsed = usage.has("totalTokenCount") ? 
                        usage.get("totalTokenCount").getAsInt() : 0;
                }
                
                return new AIResponse(responseText, tokensUsed);
            }
            
        } catch (Exception e) {
            // Fallback response on error
            System.err.println("Gemini API error: " + e.getMessage());
            e.printStackTrace();
            return new AIResponse(
                "I'm experiencing technical difficulties right now. Please try again in a moment. " +
                "In the meantime, feel free to explore the app's workout tracking and marketplace features!",
                0
            );
        }
    }

    /**
     * Response wrapper containing AI response and token usage
     */
    public static class AIResponse {
        private final String content;
        private final int tokensUsed;

        public AIResponse(String content, int tokensUsed) {
            this.content = content;
            this.tokensUsed = tokensUsed;
        }

        public String getContent() {
            return content;
        }

        public int getTokensUsed() {
            return tokensUsed;
        }
    }
}
