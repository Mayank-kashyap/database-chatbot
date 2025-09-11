package com.example.nlquery.service;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for interacting with local LLM to convert natural language to MongoDB queries
 */
@Slf4j

@Service
public class LocalLLMService {
    
    @Value("${local.llm.url:http://localhost:11434/api/generate}")
    private String localLLMUrl;
    
    @Value("${local.llm.model:llama2}")
    private String model;
    
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson gson = new Gson();
    
    private static final String SYSTEM_PROMPT = 
        "You are a MongoDB query generator. Convert natural language questions into MongoDB queries or aggregation pipelines.\n\n" +
        "CRITICAL RULES:\n" +
        "1. Return only valid JSON with the following structure:\n" +
        "{\n" +
        "    \"database\": \"icc_staging_sprint3\",\n" +
        "    \"collections\": [\"collection_name\"],\n" +
        "    \"query\": { /* MongoDB query or aggregation pipeline */ }\n" +
        "}\n\n" +
        "2. For simple queries, use the \"query\" field with a MongoDB filter object\n" +
        "3. For complex queries, use the \"query\" field with an aggregation pipeline array\n" +
        "4. ALWAYS use database name 'icc_staging_sprint3'\n" +
        "5. Return only the JSON, no explanations or additional text\n" +
        "6. For dates, use ONLY YYYY-MM-DD format (e.g., \"2025-08-17\")\n" +
        "7. NEVER use timestamps or timezone information\n" +
        "8. Use simple string comparisons for dates\n" +
        "9. For outward orders, use collection name 'outward_orders' or 'outwardorders'\n" +
        "10. For ObjectId queries, use just the string value (e.g., \"67725e7822bb2216b0f4f627\"), not ObjectId() wrapper\n\n" +
        "Examples:\n" +
        "- \"Show me all users\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"users\"], \"query\": {}}\n" +
        "- \"Find outward orders with status CREATED\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"outward_orders\"], \"query\": {\"orderStatus\": \"CREATED\"}}\n" +
        "- \"Find outward orders from SHOPIFY\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"outward_orders\"], \"query\": {\"channelAlias\": \"SHOPIFY\"}}\n" +
        "- \"Find outward order by ID 67725e7822bb2216b0f4f627\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"outward_orders\"], \"query\": {\"_id\": \"67725e7822bb2216b0f4f627\"}}\n" +
        "- \"Find users created after 2025-08-10\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"users\"], \"query\": {\"createdAt\": {\"$gte\": \"2025-08-10\"}}}\n" +
        "- \"Find active users\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"users\"], \"query\": {\"status\": \"active\"}}\n" +
        "- \"Find top 5 products\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"products\"], \"query\": [{\"$sort\": {\"sales\": -1}}, {\"$limit\": 5}]}\n" +
        "- \"Count outward orders with status CREATED\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"outward_orders\"], \"query\": [{\"$match\": {\"orderStatus\": \"CREATED\"}}, {\"$count\": \"total\"}]}\n" +
        "- \"Find count of users\" → {\"database\": \"icc_staging_sprint3\", \"collections\": [\"users\"], \"query\": [{\"$count\": \"total\"}]}";
    
    public Map<String, Object> convertToMongoQuery(String question) throws IOException {
        log.info("Converting question to MongoDB query using local LLM: {}", question);
        log.info("Local LLM URL: {}", localLLMUrl);
        log.info("Local LLM Model: {}", model);
        
        // Prepare the prompt
        String fullPrompt = SYSTEM_PROMPT + "\n\nUser question: " + question + "\n\nJSON response:";
        
        // Create request for local LLM (Ollama format)
        LocalLLMRequest request = new LocalLLMRequest();
        request.setModel(model);
        request.setPrompt(fullPrompt);
        request.setStream(false);
        
        String requestBody = gson.toJson(request);
        log.info("Local LLM request body: {}", requestBody);
        
        Request httpRequest = new Request.Builder()
            .url(localLLMUrl)
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(requestBody, MediaType.get("application/json")))
            .build();
        
        try (Response response = httpClient.newCall(httpRequest).execute()) {
            log.info("Local LLM response code: {}", response.code());
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("Local LLM error response: {}", errorBody);
                throw new IOException("Local LLM request failed: " + response.code() + " - " + errorBody);
            }
            
            String responseBody = response.body().string();
            log.info("Local LLM raw response: {}", responseBody);
            
            LocalLLMResponse localLLMResponse = gson.fromJson(responseBody, LocalLLMResponse.class);
            
            if (localLLMResponse.getResponse() == null || localLLMResponse.getResponse().trim().isEmpty()) {
                throw new IOException("No response from Local LLM");
            }
            
            String content = localLLMResponse.getResponse().trim();
            log.info("Local LLM processed response: {}", content);
            
            // Extract JSON from the response (in case there's extra text)
            String jsonContent = extractJsonFromResponse(content);
            log.info("Extracted JSON content: {}", jsonContent);
            
            // Parse the JSON response from Local LLM
            @SuppressWarnings("unchecked")
            Map<String, Object> mongoQuery = gson.fromJson(jsonContent, Map.class);
            
            // Validate and clean the query
            mongoQuery = cleanAndValidateQuery(mongoQuery);
            
            return mongoQuery;
        }
    }
    
    private String extractJsonFromResponse(String response) {
        // Try to find JSON in the response
        int startIndex = response.indexOf("{");
        int endIndex = response.lastIndexOf("}");
        
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            return response.substring(startIndex, endIndex + 1);
        }
        
        // If no JSON found, return the original response
        return response;
    }
    
    private Map<String, Object> cleanAndValidateQuery(Map<String, Object> query) {
        // Ensure database name is set
        if (query.get("database") == null) {
            query.put("database", "icc_staging_sprint3");
        }
        
        // Clean up collections if needed
        if (query.get("collections") == null) {
            query.put("collections", new String[]{"users"});
        }
        
        // Clean up the query part
        Object queryObj = query.get("query");
        if (queryObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> queryMap = (Map<String, Object>) queryObj;
            
            // Check if this is a mixed query (filter + aggregation stages)
            if (isMixedQuery(queryMap)) {
                log.info("Detected mixed query, converting to aggregation pipeline: {}", queryMap);
                query.put("query", convertMixedQueryToPipeline(queryMap));
            } else {
                cleanQueryMap(queryMap);
            }
        }
        
        return query;
    }
    
    private boolean isMixedQuery(Map<String, Object> queryMap) {
        boolean hasFilterFields = false;
        boolean hasAggregationStages = false;
        
        for (String key : queryMap.keySet()) {
            if (key.startsWith("$")) {
                hasAggregationStages = true;
            } else {
                hasFilterFields = true;
            }
        }
        
        return hasFilterFields && hasAggregationStages;
    }
    
    private List<Map<String, Object>> convertMixedQueryToPipeline(Map<String, Object> mixedQuery) {
        List<Map<String, Object>> pipeline = new ArrayList<>();
        
        // Extract filter conditions
        Map<String, Object> matchStage = new HashMap<>();
        Map<String, Object> aggregationStages = new HashMap<>();
        
        for (Map.Entry<String, Object> entry : mixedQuery.entrySet()) {
            if (entry.getKey().startsWith("$")) {
                aggregationStages.put(entry.getKey(), entry.getValue());
            } else {
                matchStage.put(entry.getKey(), entry.getValue());
            }
        }
        
        // Add $match stage if there are filter conditions
        if (!matchStage.isEmpty()) {
            pipeline.add(Map.of("$match", matchStage));
        }
        
        // Add aggregation stages
        for (Map.Entry<String, Object> entry : aggregationStages.entrySet()) {
            pipeline.add(Map.of(entry.getKey(), entry.getValue()));
        }
        
        return pipeline;
    }
    
    private void cleanQueryMap(Map<String, Object> queryMap) {
        for (Map.Entry<String, Object> entry : queryMap.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                cleanQueryMap(nestedMap);
            } else if (value instanceof String) {
                String strValue = (String) value;
                // Remove timezone info from date strings if present
                if (strValue.contains("T") && strValue.contains("Z")) {
                    // Extract just the date part (YYYY-MM-DD)
                    String[] parts = strValue.split("T")[0].split("-");
                    if (parts.length >= 3) {
                        entry.setValue(parts[0] + "-" + parts[1] + "-" + parts[2]);
                    }
                }
                // Clean ObjectId strings - remove ObjectId() wrapper
                else if (strValue.startsWith("ObjectId(") && strValue.endsWith(")")) {
                    String objectId = strValue.substring(10, strValue.length() - 1); // Remove "ObjectId(" and ")"
                    entry.setValue(objectId);
                }
            }
        }
    }
    
    // Request/Response classes for local LLM
    public static class LocalLLMRequest {
        private String model;
        private String prompt;
        private boolean stream;
        
        // Getters and setters
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public boolean isStream() { return stream; }
        public void setStream(boolean stream) { this.stream = stream; }
    }
    
    public static class LocalLLMResponse {
        private String model;
        private String response;
        private String created_at;  // Changed from long to String to handle timestamp
        
        // Getters and setters
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getResponse() { return response; }
        public void setResponse(String response) { this.response = response; }
        public String getCreated_at() { return created_at; }
        public void setCreated_at(String created_at) { this.created_at = created_at; }
    }
}
