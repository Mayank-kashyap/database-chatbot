package com.example.nlquery.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for natural language queries
 */
@Data
public class QueryRequest {
    
    @NotBlank(message = "Question is required")
    private String question;
}
