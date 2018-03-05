package com.marksandspencer.stacktest.configuration;

import com.mongodb.MongoClientOptions;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@EnableAutoConfiguration()
@EnableMongoRepositories(basePackages = "com.marksandspencer.stacktest.repository")
public class MongoConfig {

    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions.builder().sslEnabled(true).build();
    }

}

