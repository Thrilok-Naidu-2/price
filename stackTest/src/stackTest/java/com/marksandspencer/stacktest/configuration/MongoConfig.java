package com.marksandspencer.stacktest.configuration;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@EnableAutoConfiguration()
@EnableMongoRepositories(basePackages = "com.marksandspencer.stacktest.repository")
public class MongoConfig {

    @Bean
    public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true));
    }

    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientUri(databaseConfig));
    }

}

