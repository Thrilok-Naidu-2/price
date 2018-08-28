package com.marksandspencer.price;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
public class WebserviceApplicationMeta {
    public static void main(final String[] args) {
        SpringApplication.run(WebserviceApplicationMeta.class, args);
    }
}
