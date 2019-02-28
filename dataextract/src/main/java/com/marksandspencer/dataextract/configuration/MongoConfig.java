package com.marksandspencer.dataextract.configuration;


import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class MongoConfig {
    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Bean
    public MongoClientURI mongoClientUri(final MongoDbConfig mongoDbConfig, final SecurityConfig securityConfig) {
        return new MongoClientURI(mongoDbConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    public MongoClient mongoClient(final MongoDbConfig mongoDbConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientUri(mongoDbConfig, securityConfig));
    }


}
