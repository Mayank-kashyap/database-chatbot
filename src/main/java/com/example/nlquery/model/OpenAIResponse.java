package com.example.nlquery.model;

import lombok.Data;
import java.util.List;

/**
 * OpenAI API response model
 */
@Data
public class OpenAIResponse {
    
    private List<Choice> choices;
    private String error;
    
    @Data
    public static class Choice {
        private Message message;
    }
    
    @Data
    public static class Message {
        private String content;
    }
}
