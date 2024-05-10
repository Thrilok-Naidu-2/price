package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.validation.constraints.NotNull;


@EnableScheduling
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware"})
public class ApplicationConfig {

	@Value("${spring.data.mongodb.priceCollectionName}")
	private String collectionName;

	@NotNull
	@Value("${spring.data.mongodb.database}")
	private String database;

	public String getCollectionName() {
		return collectionName;
	}

	public String getDatabase() {
		return database;
	}


}
