package com.example.nlquery.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for OpenAI API
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "openai.api")
public class OpenAIConfig {
    
    private String key;
    private String url = "https://api.openai.com/v1/chat/completions";
}
