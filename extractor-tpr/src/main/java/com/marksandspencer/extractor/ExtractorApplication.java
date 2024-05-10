package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
@EnableScheduling
@EnableKafka
public class ExtractorApplication {

	public static void main(final String[] args) {
		System.setProperty("spring.profiles.active", "dev");
		SpringApplication.run(ExtractorApplication.class, args);
	}
}
