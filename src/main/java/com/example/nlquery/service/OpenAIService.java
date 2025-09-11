package com.example.nlquery.service;

import com.example.nlquery.config.OpenAIConfig;
import com.example.nlquery.model.OpenAIRequest;
import com.example.nlquery.model.OpenAIResponse;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

/**
 * Service for interacting with OpenAI API to convert natural language to MongoDB queries
 */
@Slf4j
@Service
public class OpenAIService {
    
    @Autowired
    private OpenAIConfig openAIConfig;
    
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson gson = new Gson();
    
    private static final String SYSTEM_PROMPT = 
        "You are a MongoDB query generator. Convert natural language questions into MongoDB queries or aggregation pipelines.\n\n" +
        "Rules:\n" +
        "1. Return only valid JSON with the following structure:\n" +
        "{\n" +
        "    \"database\": \"database_name\",\n" +
        "    \"collections\": [\"collection1\", \"collection2\"],\n" +
        "    \"query\": { /* MongoDB query or aggregation pipeline */ }\n" +
        "}\n\n" +
        "2. For simple queries, use the \"query\" field with a MongoDB filter object\n" +
        "3. For complex queries, use the \"query\" field with an aggregation pipeline array\n" +
        "4. Always specify the database and collections that would be involved\n" +
        "5. Use realistic database and collection names based on the question context\n" +
        "6. Return only the JSON, no explanations or additional text\n\n" +
        "Examples:\n" +
        "- \"Show me all users who registered in the last 7 days\" → {\"database\": \"mydatabase\", \"collections\": [\"users\"], \"query\": {\"createdAt\": {\"$gte\": \"2025-08-11T00:00:00Z\"}}}\n" +
        "- \"Find top 5 products with highest sales\" → {\"database\": \"mydatabase\", \"collections\": [\"products\", \"sales\"], \"query\": [{\"$sort\": {\"sales\": -1}}, {\"$limit\": 5}]}";
    
    public Map<String, Object> convertToMongoQuery(String question) throws IOException {
        log.info("Converting question to MongoDB query: {}", question);
        log.info("OpenAI API Key configured: {}", openAIConfig.getKey() != null ? "YES" : "NO");
        log.info("OpenAI API URL: {}", openAIConfig.getUrl());
        
        OpenAIRequest request = new OpenAIRequest();
        request.setMessages(Arrays.asList(
            new OpenAIRequest.Message("system", SYSTEM_PROMPT),
            new OpenAIRequest.Message("user", question)
        ));
        
        String requestBody = gson.toJson(request);
        log.info("Request body: {}", requestBody);
        
        Request httpRequest = new Request.Builder()
            .url(openAIConfig.getUrl())
            .addHeader("Authorization", "Bearer " + openAIConfig.getKey())
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(requestBody, MediaType.get("application/json")))
            .build();
        
        try (Response response = httpClient.newCall(httpRequest).execute()) {
            log.info("OpenAI API response code: {}", response.code());
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("OpenAI API error response: {}", errorBody);
                throw new IOException("OpenAI API request failed: " + response.code() + " - " + errorBody);
            }
            
            String responseBody = response.body().string();
            OpenAIResponse openAIResponse = gson.fromJson(responseBody, OpenAIResponse.class);
            
            if (openAIResponse.getChoices() == null || openAIResponse.getChoices().isEmpty()) {
                throw new IOException("No response from OpenAI API");
            }
            
            String content = openAIResponse.getChoices().get(0).getMessage().getContent();
            log.info("OpenAI response: {}", content);
            
            // Parse the JSON response from OpenAI
            @SuppressWarnings("unchecked")
            Map<String, Object> mongoQuery = gson.fromJson(content, Map.class);
            
            return mongoQuery;
        }
    }
}
