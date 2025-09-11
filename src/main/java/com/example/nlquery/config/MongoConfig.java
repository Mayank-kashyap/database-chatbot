package com.example.nlquery.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * MongoDB configuration
 */
@Configuration
public class MongoConfig {
    
    @Autowired
    private MongoClient mongoClient;
    
    @Value("${spring.data.mongodb.database}")
    private String databaseName;
    
    @Bean
    public MongoDatabase mongoDatabase() {
        return mongoClient.getDatabase(databaseName);
    }

}
