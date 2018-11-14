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

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    @Bean
    public MongoClientURI mongoClientUri(final MongoDbConfig mongoDbConfig) {
        return new MongoClientURI(mongoDbConfig.getUri(), MongoClientOptions.builder().sslEnabled(azureConn).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    public MongoClient mongoClient(final MongoDbConfig mongoDbConfig) {
        return new MongoClient(mongoClientUri(mongoDbConfig));
    }


}
