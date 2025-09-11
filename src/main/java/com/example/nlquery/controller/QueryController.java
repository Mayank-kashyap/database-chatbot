package com.example.nlquery.controller;

import com.example.nlquery.model.QueryRequest;
import com.example.nlquery.model.QueryResponse;
import com.example.nlquery.service.QueryService;
import com.example.nlquery.service.LocalLLMService;
import com.example.nlquery.service.MongoService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

/**
 * REST Controller for natural language query processing
 */
@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class QueryController {
    
    @Autowired
    private QueryService queryService;
    
    @Autowired
    private LocalLLMService localLLMService;
    
    @Autowired
    private MongoService mongoService;
    
    /**
     * Process a natural language query
     */
    @PostMapping("/query")
    public ResponseEntity<QueryResponse> processQuery(@Valid @RequestBody QueryRequest request) {
        log.info("Received query request: {}", request.getQuestion());
        
        QueryResponse response = queryService.processQuery(request.getQuestion());
        
        if (response.getError() != null) {
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Natural Language MongoDB Query Service is running!");
    }
    
    /**
     * Get service information
     */
    @GetMapping("/info")
    public ResponseEntity<String> getInfo() {
        return ResponseEntity.ok("Natural Language MongoDB Query Service v1.0.0 - Ready to process queries!");
    }
    
    /**
     * List all collections in the database
     */
    @GetMapping("/collections")
    public ResponseEntity<List<String>> listCollections() {
        try {
            List<String> collections = mongoService.listCollections();
            return ResponseEntity.ok(collections);
        } catch (Exception e) {
            log.error("Error listing collections: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(List.of("Error: " + e.getMessage()));
        }
    }
    
    /**
     * Test LLM conversion only (without executing MongoDB query)
     */
    @PostMapping("/test-llm")
    public ResponseEntity<Map<String, Object>> testLLM(@Valid @RequestBody QueryRequest request) {
        log.info("Testing LLM conversion for: {}", request.getQuestion());
        
        try {
            Map<String, Object> result = localLLMService.convertToMongoQuery(request.getQuestion());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error testing LLM: {}", e.getMessage(), e);
            Map<String, Object> error = Map.of("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
