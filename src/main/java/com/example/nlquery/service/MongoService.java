package com.example.nlquery.service;

import com.mongodb.client.MongoDatabase;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for executing MongoDB queries and aggregations
 */
@Slf4j
@Service
public class MongoService {
    
    @Autowired
    private MongoDatabase mongoDatabase;
    
    public List<Map<String, Object>> executeQuery(String collectionName, Map<String, Object> query) {
        log.info("Executing query on collection {}: {}", collectionName, query);
        
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            // Convert the query map to a Document, handling any date parsing issues
            Document queryDoc = convertQueryToDocument(query);
            log.info("Converted query Document: {}", queryDoc.toJson());
            log.info("Query Document class: {}", queryDoc.getClass().getName());
            
            mongoDatabase.getCollection(collectionName)
                .find(queryDoc)
                .into(new ArrayList<>())
                .forEach(doc -> results.add(doc));
                
            log.info("Query executed successfully, returned {} documents", results.size());
        } catch (Exception e) {
            log.error("Error executing query: {}", e.getMessage(), e);
            log.error("Query that failed: {}", query);
            throw new RuntimeException("Failed to execute MongoDB query: " + e.getMessage());
        }
        
        return results;
    }
    
    private Document convertQueryToDocument(Map<String, Object> query) {
        Document doc = new Document();
        for (Map.Entry<String, Object> entry : query.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Map) {
                // Handle nested objects (like $gte, $lt, etc.)
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                doc.put(entry.getKey(), convertQueryToDocument(nestedMap));
            } else {
                doc.put(entry.getKey(), value);
            }
        }
        return doc;
    }
    
    public List<Map<String, Object>> executeAggregation(String collectionName, List<Map<String, Object>> pipeline) {
        log.info("Executing aggregation on collection {}: {}", collectionName, pipeline);
        
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            List<Document> documents = pipeline.stream().map(Document::new).toList();
            log.info("Aggregation pipeline Documents: {}", documents.stream().map(Document::toJson).toList());
            
            mongoDatabase.getCollection(collectionName)
                .aggregate(documents)
                .into(new ArrayList<>())
                .forEach(doc -> results.add(doc));
            
            log.info("Aggregation executed successfully, returned {} documents", results.size());
        } catch (Exception e) {
            log.error("Error executing aggregation: {}", e.getMessage(), e);
            log.error("Pipeline that failed: {}", pipeline);
            throw new RuntimeException("Failed to execute MongoDB aggregation: " + e.getMessage());
        }
        
        return results;
    }
    
    public String getDatabaseName() {
        return mongoDatabase.getName();
    }
    
    public List<String> listCollections() {
        List<String> collectionNames = new ArrayList<>();
        mongoDatabase.listCollectionNames().into(collectionNames);
        return collectionNames;
    }
}
