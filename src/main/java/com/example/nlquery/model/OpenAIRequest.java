package com.example.nlquery.model;

import lombok.Data;
import java.util.List;

/**
 * OpenAI API request model
 */
@Data
public class OpenAIRequest {
    
    private String model = "gpt-3.5-turbo";
    private List<Message> messages;
    private double temperature = 0.1;
    
    @Data
    public static class Message {
        private String role;
        private String content;
        
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
