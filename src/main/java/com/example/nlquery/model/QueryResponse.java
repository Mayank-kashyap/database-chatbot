package com.example.nlquery.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for query results
 */
@Data
public class QueryResponse {
    
    private String database;
    private List<String> collections;
    private Object query;
    private List<Map<String, Object>> results;
    private String error;
    
    public QueryResponse() {}
    
    public QueryResponse(String database, List<String> collections, Object query, List<Map<String, Object>> results) {
        this.database = database;
        this.collections = collections;
        this.query = query;
        this.results = results;
    }
    
    public static QueryResponse error(String error) {
        QueryResponse response = new QueryResponse();
        response.setError(error);
        return response;
    }
}
