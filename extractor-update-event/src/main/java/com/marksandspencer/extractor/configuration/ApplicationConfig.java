package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;


import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.extractorevents.kafka.domain.KafkaEventMessage;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;


@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor"})
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Live Price persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;


	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
						databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
				.build();
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return MongoClients.create(mongoClientSettings(databaseConfig));
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}

	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */


	@Bean
	MessageHandler updateEventMessageHandler(MessageParser parser, KafkaEventMessage kafkaEventMessage) {
		return new MessageHandler(parser, kafkaEventMessage);
	}

	@Bean
	public KafkaEventMessage kafkaEventMessage() {
		return new AdminPriceLabelUpdateEventMessage();
	}

	@Bean
	public String getString() {
		return new String();
	}


	//For testing purpose
	@Bean
	public GenericListener genericListener(MessageHandler updateEventMessageHandler) {
		return new GenericListener(updateEventMessageHandler);
	}
}
