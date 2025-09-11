package com.example.nlquery.service;

import com.example.nlquery.model.QueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Main service for processing natural language queries
 */
@Slf4j
@Service
public class QueryService {
    
    @Autowired
    private LocalLLMService localLLMService;
    
    @Autowired
    private MongoService mongoService;
    
    public QueryResponse processQuery(String question) {
        try {
            log.info("Processing query: {}", question);
            
            // Convert natural language to MongoDB query using Local LLM
            Map<String, Object> mongoQuery = localLLMService.convertToMongoQuery(question);
            
            String database = (String) mongoQuery.get("database");
            @SuppressWarnings("unchecked")
            List<String> collections = (List<String>) mongoQuery.get("collections");
            Object queryObj = mongoQuery.get("query");
            
            List<Map<String, Object>> results;
            
            // Execute the query based on its type
            if (queryObj instanceof List) {
                // Aggregation pipeline
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> pipeline = (List<Map<String, Object>>) queryObj;
                log.info("Executing aggregation pipeline: {}", pipeline);
                results = mongoService.executeAggregation(collections.get(0), pipeline);
            } else {
                // Simple query
                @SuppressWarnings("unchecked")
                Map<String, Object> query = (Map<String, Object>) queryObj;
                if (isAggregationMap(query)) {
                    List<Map<String, Object>> pipeline = convertToPipeline(query);
                    log.info("Detected aggregation map. Converted pipeline: {}", pipeline);
                    results = mongoService.executeAggregation(collections.get(0), pipeline);
                } else {
                    log.info("Executing simple query: {}", query);
                    results = mongoService.executeQuery(collections.get(0), query);
                }
            }
            
            // Return just the query part, not the entire LLM response
            return new QueryResponse(database, collections, queryObj, results);
            
        } catch (IOException e) {
            log.error("Error processing query: {}", e.getMessage(), e);
            return QueryResponse.error("Failed to convert question to MongoDB query using Local LLM: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error executing MongoDB query: {}", e.getMessage(), e);
            return QueryResponse.error("Failed to execute MongoDB query: " + e.getMessage());
        }
    }

    private static final Set<String> AGG_STAGE_KEYS = Set.of(
        "$match", "$group", "$project", "$sort", "$limit", "$skip",
        "$count", "$unwind", "$lookup", "$addFields", "$set", "$unset",
        "$replaceRoot", "$replaceWith"
    );

    private boolean isAggregationMap(Map<String, Object> map) {
        // If any key starts with a known aggregation stage, treat as aggregation
        for (String key : map.keySet()) {
            if (AGG_STAGE_KEYS.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private List<Map<String, Object>> convertToPipeline(Map<String, Object> map) {
        // Convert a single-stage aggregation map into a one-element pipeline
        List<Map<String, Object>> pipeline = new ArrayList<>();
        pipeline.add(map);
        return pipeline;
    }
}
