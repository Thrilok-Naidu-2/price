package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories(basePackages = {"com.marksandspencer.extractor.repository"})
@EnableMongoAuditing
@EnableAutoConfiguration
public class UpdateAveragePriceExtractorApplication {

	public static void main(final String[] args) {
		SpringApplication.run(UpdateAveragePriceExtractorApplication.class, args);
	}
}
