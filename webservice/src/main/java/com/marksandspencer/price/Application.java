package com.marksandspencer.price;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories(basePackages = {"com.marksandspencer.price.*", "com.marksandspencer.kafkaeventhub.*"})
public class Application {
	public static void main(final String[] args) {
		SpringApplication.run(Application.class, args);
	}
}