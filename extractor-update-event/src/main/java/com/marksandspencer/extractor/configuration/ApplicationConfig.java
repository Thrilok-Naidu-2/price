package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;


import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.extractorevents.kafka.domain.KafkaEventMessage;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.mongodb.MongoClientOptions;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor"})
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	/**
	 * This is used in the Live Price persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Bean
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
	}

	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
	}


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
