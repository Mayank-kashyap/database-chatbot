package com.example.nlquery;

import com.example.nlquery.config.OpenAIConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Main application class for the Natural Language MongoDB Query Service
 */
@SpringBootApplication
@EnableConfigurationProperties(OpenAIConfig.class)
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
